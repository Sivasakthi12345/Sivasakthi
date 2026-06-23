package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LoveogramViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LoveogramRepository(application)

    // --- Offline Cache States ---
    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode = _isOfflineMode.asStateFlow()

    private val _isRefreshingHomeFeed = MutableStateFlow(false)
    val isRefreshingHomeFeed = _isRefreshingHomeFeed.asStateFlow()

    fun toggleOfflineMode() {
        val next = !_isOfflineMode.value
        _isOfflineMode.value = next
        repository.isOfflineMode = next
    }

    fun syncHomeFeed(onResult: (String) -> Unit) {
        viewModelScope.launch {
            _isRefreshingHomeFeed.value = true
            val result = repository.refreshHomeFeed()
            _isRefreshingHomeFeed.value = false
            if (result.isSuccess) {
                onResult("Synced and cached ${result.getOrNull()?.size ?: 0} new diaries successfully!")
            } else {
                onResult(result.exceptionOrNull()?.message ?: "Offline Cache Mode Active")
            }
        }
    }

    // --- State Streams ---
    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val posts: StateFlow<List<PostEntity>> = repository.allPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stories: StateFlow<List<StoryEntity>> = repository.allStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chats: StateFlow<List<ChatEntity>> = repository.allChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communities: StateFlow<List<CommunityEntity>> = repository.allCommunities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ReportEntity>> = repository.allReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Selected Item States ---
    private val _selectedChatId = MutableStateFlow<String?>(null)
    val selectedChatId = _selectedChatId.asStateFlow()

    val activeMessages: StateFlow<List<ChatMessageEntity>> = _selectedChatId
        .flatMapLatest { chatId ->
            if (chatId != null) repository.getMessagesForChat(chatId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPostForComments = MutableStateFlow<PostEntity?>(null)
    val selectedPostForComments = _selectedPostForComments.asStateFlow()

    val activeComments: StateFlow<List<CommentEntity>> = _selectedPostForComments
        .flatMapLatest { post ->
            if (post != null) repository.getCommentsForPost(post.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Immersive Story viewing state
    private val _viewingStoryId = MutableStateFlow<String?>(null)
    val viewingStoryId = _viewingStoryId.asStateFlow()

    // Gemini states
    private val _aiCaptionResult = MutableStateFlow("")
    val aiCaptionResult = _aiCaptionResult.asStateFlow()

    private val _isGeneratingCaption = MutableStateFlow(false)
    val isGeneratingCaption = _isGeneratingCaption.asStateFlow()

    private val _aiSuggestionResult = MutableStateFlow("")
    val aiSuggestionResult = _aiSuggestionResult.asStateFlow()

    // --- AI Content Recommendation States ---
    val allBehaviors: StateFlow<List<UserBehaviorEntity>> = repository.allBehaviors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFeedback: StateFlow<List<RecommendationFeedbackEntity>> = repository.allFeedback
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userAffinityScores: StateFlow<Map<String, Int>> = allBehaviors
        .map { behaviors ->
            behaviors.filter { it.category != "None" }
                .groupBy { it.category }
                .mapValues { entry ->
                    entry.value.sumOf { b ->
                        when (b.actionType) {
                            "LIKE" -> 3
                            "SAVE" -> 5
                            "COMMENT" -> 4
                            "VIEW" -> 1
                            else -> 2
                        }
                    }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val recommendedPosts: StateFlow<List<PostEntity>> = combine(
        posts,
        allFeedback,
        userAffinityScores
    ) { allPostsList, feedbacks, affinity ->
        val hiddenTargetIds = feedbacks.filter { it.feedbackType == "NOT_INTERESTED" && it.targetType == "POST" }.map { it.targetId }.toSet()
        val current = currentUser.value
        
        allPostsList.filter { post ->
            post.id !in hiddenTargetIds && post.userId != current?.id && !post.isLiked && !post.isFlagged
        }.map { post ->
            val cat = repository.deriveCategory(post.content)
            val score = (affinity[cat] ?: 0) * 10 + (post.likesCount)
            Pair(post, score)
        }.sortedByDescending { it.second }
        .map { it.first }
        .take(10)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recommendedUsers: StateFlow<List<UserEntity>> = combine(
        allUsers,
        allFeedback,
        userAffinityScores,
        posts
    ) { usersList, feedbacks, affinity, allPostsList ->
        val hiddenTargetIds = feedbacks.filter { it.feedbackType == "NOT_INTERESTED" && it.targetType == "USER" }.map { it.targetId }.toSet()
        val current = currentUser.value

        usersList.filter { u ->
            u.id !in hiddenTargetIds && u.id != current?.id && !u.isFollowing && !u.isCurrent
        }.map { u ->
            val userPosts = allPostsList.filter { it.userId == u.id }
            val matchScore = userPosts.sumOf { p ->
                val cat = repository.deriveCategory(p.content)
                affinity[cat] ?: 0
            }
            val finalScore = matchScore + u.followersCount
            Pair(u, finalScore)
        }.sortedByDescending { it.second }
        .map { it.first }
        .take(5)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recommendedCommunities: StateFlow<List<CommunityEntity>> = combine(
        communities,
        allFeedback,
        userAffinityScores
    ) { communitiesList, feedbacks, affinity ->
        val hiddenTargetIds = feedbacks.filter { it.feedbackType == "NOT_INTERESTED" && it.targetType == "COMMUNITY" }.map { it.targetId }.toSet()
        
        communitiesList.filter { c ->
            c.id !in hiddenTargetIds && !c.isJoined
        }.map { c ->
            val catScore = affinity[c.category] ?: 0
            val score = catScore * 5 + c.memberCount
            Pair(c, score)
        }.sortedByDescending { it.second }
        .map { it.first }
        .take(5)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isRefreshingInsight = MutableStateFlow(false)
    val isRefreshingInsight = _isRefreshingInsight.asStateFlow()

    private val _aiRecommendationInsight = MutableStateFlow("Tap 'Spark advice' below to let Cupidon compute a custom cosmic alignment prediction for your soul tonight...")
    val aiRecommendationInsight = _aiRecommendationInsight.asStateFlow()

    fun generateAiRecommendationInsight() {
        _isRefreshingInsight.value = true
        _aiRecommendationInsight.value = "Cupidon is feeling the cosmic gravity pulls..."
        viewModelScope.launch {
            val affinityStr = userAffinityScores.value.entries.joinToString { "${it.key}: ${it.value} pts" }
            val current = currentUser.value
            val userName = current?.displayName ?: "Fellow Lover"
            val userBio = current?.bio ?: "A curious soul on Loveogram"

            val prompt = """
                User Name: $userName
                User Bio: $userBio
                User Category Affinity Profile: $affinityStr
                
                Please generate:
                1. A personalized, beautifully written romantic advice statement explaining why they might feel aligned with their top categories.
                2. A cosmic matching suggestion for which topic to post or read about tonight (e.g., Starlight or Melodies).
                3. A sweet prompt they can use to write a diary or letter.
                Keep the overall message charming, poetic, and under 120 words. Use emojis delightfully.
            """.trimIndent()

            val systemPrompt = "You are Cupidon, the legendary AI Matchmaker and Poet of Loveogram. You write with deep empathy, starry romance, and visual warmth."
            val result = GeminiApiClient.getAiResponse(prompt, systemPrompt)
            _aiRecommendationInsight.value = result
            _isRefreshingInsight.value = false
        }
    }

    fun markNotInterested(targetId: String, targetType: String) {
        viewModelScope.launch {
            repository.insertRecommendationFeedback(targetId, targetType, "NOT_INTERESTED")
        }
    }

    fun removeFeedbackForTarget(targetId: String) {
        viewModelScope.launch {
            repository.deleteFeedbackForTarget(targetId)
        }
    }

    fun trackViewPost(postId: String) {
        viewModelScope.launch {
            val pList = posts.value
            val post = pList.find { it.id == postId }
            val cat = if (post != null) repository.deriveCategory(post.content) else "None"
            repository.trackUserBehavior("VIEW", postId, "POST", cat)
        }
    }

    init {
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    // --- Story Operations ---
    fun setViewingStory(storyId: String?) {
        _viewingStoryId.value = storyId
        if (storyId != null) {
            viewModelScope.launch {
                repository.markStoryAsViewed(storyId)
            }
        }
    }

    fun publishStory(
        caption: String,
        mediaUrl: String,
        storyType: String = "NORMAL",
        question: String = "",
        optionA: String = "",
        optionB: String = "",
        optionC: String = "",
        quizCorrectIndex: Int = 0
    ) {
        viewModelScope.launch {
            repository.addStory(
                caption = caption,
                mediaUrl = mediaUrl,
                storyType = storyType,
                question = question,
                optionA = optionA,
                optionB = optionB,
                optionC = optionC,
                quizCorrectIndex = quizCorrectIndex
            )
        }
    }

    fun voteInStory(storyId: String, optionIndex: Int) {
        viewModelScope.launch {
            repository.voteStory(storyId, optionIndex)
        }
    }

    fun submitStoryQa(storyId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.submitStoryAnswer(storyId, text.trim())
        }
    }

    // --- Post Operations ---
    fun createPost(content: String, mediaUrl: String, communityId: String? = null) {
        viewModelScope.launch {
            repository.addNewPost(content, mediaUrl, communityId)
        }
    }

    fun toggleLikePost(postId: String, isLiked: Boolean) {
        viewModelScope.launch {
            repository.togglePostLike(postId, isLiked)
        }
    }

    fun toggleSavePost(postId: String, isSaved: Boolean) {
        viewModelScope.launch {
            repository.togglePostSave(postId, isSaved)
        }
    }

    fun selectPostForComments(post: PostEntity?) {
        _selectedPostForComments.value = post
    }

    fun addCommentToPost(postId: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.addComment(postId, content)
        }
    }

    // --- Chat Operations ---
    fun selectChat(chatId: String?) {
        _selectedChatId.value = chatId
        _aiSuggestionResult.value = "" // clear previous suggestions
        if (chatId != null) {
            viewModelScope.launch {
                repository.clearChatUnreads(chatId)
            }
        }
    }

    fun sendChatMessage(chatId: String, content: String, mediaType: String = "TEXT", mediaUrl: String = "", isReplyToId: String? = null, replyText: String? = null) {
        if (content.isBlank() && mediaUrl.isBlank()) return
        viewModelScope.launch {
            repository.sendChatMessage(chatId, content, mediaType, mediaUrl, isReplyToId, replyText)
        }
    }

    fun addMessageReaction(messageId: String, emoji: String) {
        viewModelScope.launch {
            repository.addMessageReaction(messageId, emoji)
        }
    }

    // --- Communities ---
    fun toggleJoinCommunity(communityId: String, isJoined: Boolean) {
        viewModelScope.launch {
            repository.toggleCommunityJoin(communityId, isJoined)
        }
    }

    fun createCommunity(name: String, description: String, category: String) {
        viewModelScope.launch {
            repository.addCommunity(name, description, category)
        }
    }

    // --- User following ---
    fun toggleFollowUser(userId: String, isFollowing: Boolean) {
        viewModelScope.launch {
            repository.toggleFollowing(userId, isFollowing)
        }
    }

    // --- AI Features ---
    fun generateCaption(topic: String) {
        if (topic.isBlank()) return
        _isGeneratingCaption.value = true
        _aiCaptionResult.value = "Cupidon is matching some poetic caption lines..."
        viewModelScope.launch {
            val systemInstruction = "You are a social media copywriter for Loveogram. Generate 2 elegant, romantic, witty, or beautifully artistic captions with emojis based on the user's focus keyword. Separate options with a line break. Keep it concise."
            val result = GeminiApiClient.getAiResponse(topic, systemInstruction)
            _aiCaptionResult.value = result
            _isGeneratingCaption.value = false
        }
    }

    fun clearCaptionGenerator() {
        _aiCaptionResult.value = ""
    }

    fun generateIcebreakerSuggestion(contactName: String) {
        _aiSuggestionResult.value = "Cupidon is crafting sweet icebreakers..."
        viewModelScope.launch {
            val systemInstruction = "Generate 3 highly charming, empathetic, or funny conversational icebreakers or relationship talking points to send to $contactName on Loveogram. Separate options with line breaks. Keep them under 40 words each."
            val result = GeminiApiClient.getAiResponse("Help me start a conversation with $contactName", systemInstruction)
            _aiSuggestionResult.value = result
        }
    }

    // --- Admin Panel Operations ---
    fun handleReportAction(reportId: String, approved: Boolean, contentId: String, contentType: String) {
        viewModelScope.launch {
            repository.changeReportStatus(
                reportId = reportId,
                status = if (approved) "APPROVED" else "RESOLVED",
                contentId = contentId,
                contentType = contentType
            )
        }
    }

    fun reportContentManually(contentId: String, contentType: String, reason: String, snippet: String) {
        viewModelScope.launch {
            repository.addReport(
                contentId = contentId,
                contentType = contentType,
                reason = reason,
                reporterName = "User Report",
                itemSnippet = snippet
            )
        }
    }

    // --- Account / Signup setup or mock user update ---
    fun updateMyProfile(displayName: String, bio: String, avatarUrl: String) {
        viewModelScope.launch {
            val current = currentUser.value ?: return@launch
            val updated = current.copy(displayName = displayName, bio = bio, avatarUrl = avatarUrl)
            repository.createOrUpdateUser(updated)
        }
    }

    // --- Authentication Flow States ---
    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading = _isAuthLoading.asStateFlow()

    fun isAuthSimulationMode(): Boolean {
        return repository.isAuthSimulationMode()
    }

    fun signUp(email: String, username: String, displayName: String, bio: String, avatarUrl: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            try {
                val result = repository.signUp(email, username, displayName, bio, avatarUrl)
                if (result is AuthResult.Success) {
                    onSuccess()
                } else if (result is AuthResult.Error) {
                    _authError.value = result.message
                }
            } catch (e: Exception) {
                _authError.value = e.localizedMessage ?: "Unknown registration failure"
            } finally {
                _isAuthLoading.value = false
            }
        }
    }

    fun signIn(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            try {
                val result = repository.signIn(email)
                if (result is AuthResult.Success) {
                    onSuccess()
                } else if (result is AuthResult.Error) {
                    _authError.value = result.message
                }
            } catch (e: Exception) {
                _authError.value = e.localizedMessage ?: "Unknown login failure"
            } finally {
                _isAuthLoading.value = false
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }
}
