package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class LoveogramRepository(private val context: Context) {

    private val db = LoveogramDatabase.getDatabase(context)
    private val dao = db.dao()
    val authService = LoveogramAuthService(context)

    // --- Flows exposed to UI ---
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()
    val currentUser: Flow<UserEntity?> = dao.getCurrentUser()
    val allPosts: Flow<List<PostEntity>> = dao.getAllPosts()
    val allStories: Flow<List<StoryEntity>> = dao.getAllStories()
    val allChats: Flow<List<ChatEntity>> = dao.getAllChats()
    val allCommunities: Flow<List<CommunityEntity>> = dao.getAllCommunities()
    val allReports: Flow<List<ReportEntity>> = dao.getAllReports()
    val allBehaviors: Flow<List<UserBehaviorEntity>> = dao.getAllBehaviors()
    val allFeedback: Flow<List<RecommendationFeedbackEntity>> = dao.getAllFeedback()

    fun deriveCategory(content: String): String {
        val text = content.lowercase()
        return when {
            text.contains("letter") || text.contains("envelope") || text.contains("dear") || text.contains("write") || text.contains("✉️") || text.contains("handwritten") -> "Letters ✉️"
            text.contains("diary") || text.contains("page") || text.contains("secret") || text.contains("confession") || text.contains("locked") || text.contains("📖") || text.contains("journal") -> "Diaries 📖"
            text.contains("melody") || text.contains("song") || text.contains("synth") || text.contains("sing") || text.contains("tune") || text.contains("acoustic") || text.contains("vinyl") || text.contains("🎵") || text.contains("beats") -> "Melodies 🎵"
            text.contains("art") || text.contains("watercolor") || text.contains("canvas") || text.contains("brush") || text.contains("paint") || text.contains("🎨") || text.contains("sketch") -> "Artistry 🎨"
            text.contains("star") || text.contains("nebula") || text.contains("constellation") || text.contains("galaxy") || text.contains("night") || text.contains("sky") || text.contains("🌌") || text.contains("moon") -> "Starlight 🌌"
            text.contains("travel") || text.contains("wander") || text.contains("cliff") || text.contains("flight") || text.contains("amalfi") || text.contains("vienna") || text.contains("✈️") || text.contains("explore") -> "Wanderlust ✈️"
            else -> "Diaries 📖"
        }
    }

    suspend fun trackUserBehavior(actionType: String, targetId: String, targetType: String, category: String = "None") {
        try {
            val behavior = UserBehaviorEntity(
                id = UUID.randomUUID().toString(),
                actionType = actionType,
                targetId = targetId,
                targetType = targetType,
                timestamp = System.currentTimeMillis(),
                category = category
            )
            dao.insertBehavior(behavior)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun insertRecommendationFeedback(targetId: String, targetType: String, feedbackType: String = "NOT_INTERESTED") {
        try {
            val feedback = RecommendationFeedbackEntity(
                id = UUID.randomUUID().toString(),
                targetId = targetId,
                targetType = targetType,
                feedbackType = feedbackType,
                timestamp = System.currentTimeMillis()
            )
            dao.insertFeedback(feedback)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteFeedbackForTarget(targetId: String) {
        try {
            dao.deleteFeedbackForTarget(targetId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun isAuthSimulationMode(): Boolean = authService.isSimulationMode

    suspend fun signUp(email: String, username: String, displayName: String, bio: String, avatarUrl: String): AuthResult {
        val result = authService.signUp(email, username, displayName, bio, avatarUrl)
        if (result is AuthResult.Success) {
            dao.clearAllCurrentUsers()
            val newUser = UserEntity(
                id = result.userId,
                username = result.username,
                displayName = result.displayName,
                avatarUrl = result.avatarUrl,
                bio = result.bio,
                isCurrent = true,
                isOnline = true
            )
            dao.insertUser(newUser)
        }
        return result
    }

    suspend fun signIn(email: String): AuthResult {
        val result = authService.signIn(email)
        if (result is AuthResult.Success) {
            val existing = dao.getUserById(result.userId)
            dao.clearAllCurrentUsers()
            if (existing != null) {
                dao.setCurrentUser(result.userId)
            } else {
                val newUser = UserEntity(
                    id = result.userId,
                    username = result.username,
                    displayName = result.displayName,
                    avatarUrl = result.avatarUrl,
                    bio = result.bio,
                    isCurrent = true,
                    isOnline = true
                )
                dao.insertUser(newUser)
            }
        }
        return result
    }

    suspend fun signOut() {
        authService.signOut()
        dao.clearAllCurrentUsers()
    }

    fun getPostsByCommunity(communityId: String): Flow<List<PostEntity>> = dao.getPostsByCommunity(communityId)
    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>> = dao.getCommentsForPost(postId)
    fun getMessagesForChat(chatId: String): Flow<List<ChatMessageEntity>> = dao.getMessagesForChat(chatId)

    // --- User Actions ---
    var isOfflineMode = false

    suspend fun refreshHomeFeed(): Result<List<PostEntity>> {
        if (isOfflineMode) {
            return Result.failure(Exception("Offline mode is active. Displaying cached diaries from Room DBMS."))
        }

        // Simulate small network delay
        kotlinx.coroutines.delay(1200)

        // Predefined list of remote feed updates to cache offline-first
        val remoteNewDiaries = listOf(
            PostEntity(
                id = "post_remote_1",
                userId = "user_sophia",
                username = "@sophia_rose",
                displayName = "Sophia Rose",
                avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
                content = "Found an old record store in Vienna today. Played some classic vintage vinyl love melodies that made my heart flutter! Vienna rules. ✨🎵",
                mediaUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=500&q=80",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 5, // 5 mins ago
                likesCount = 89,
                commentsCount = 0,
                isLiked = false,
                isSaved = false
            ),
            PostEntity(
                id = "post_remote_2",
                userId = "user_liam",
                username = "@liam_carter",
                displayName = "Liam Carter",
                avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
                content = "Sunsets on Amalfi coast with watercolor horizons. Love is in the details, always. 🎨🌅",
                mediaUrl = "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?auto=format&fit=crop&w=500&q=80",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 15, // 15 mins ago
                likesCount = 143,
                commentsCount = 0,
                isLiked = false,
                isSaved = false
            ),
            PostEntity(
                id = "post_remote_3",
                userId = "user_noah",
                username = "@noah_vance",
                displayName = "Noah Vance",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
                content = "Gazing at constellations under the alpine sky. Connecting with nature and silent whispers of starlight. 🌌🗻",
                mediaUrl = "https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?auto=format&fit=crop&w=500&q=80",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 45, // 45 mins ago
                likesCount = 76,
                commentsCount = 0,
                isLiked = false,
                isSaved = false
            )
        )

        // Store remote feed posts directly in local Room Database cache (offline-first single source of truth)
        for (post in remoteNewDiaries) {
            dao.insertPost(post)
        }

        return Result.success(remoteNewDiaries)
    }

    suspend fun createOrUpdateUser(user: UserEntity) {
        dao.insertUser(user)
    }

    suspend fun toggleFollowing(userId: String, isFollowing: Boolean) {
        dao.toggleFollowing(userId, if (isFollowing) 1 else 0)
        if (isFollowing) {
            trackUserBehavior("FOLLOW", userId, "USER", "None")
        }
    }

    // --- Post Actions ---
    suspend fun addNewPost(content: String, mediaUrl: String, communityId: String? = null): PostEntity? {
        val current = currentUser.firstOrNull() ?: return null
        
        // AI CONTENT MODERATION Check
        val safetyResult = GeminiApiClient.performSafetyCheck(content)
        val isFlagged = safetyResult == "HARMFUL" || safetyResult == "SPAM"

        val postId = UUID.randomUUID().toString()
        val post = PostEntity(
            id = postId,
            userId = current.id,
            username = current.username,
            displayName = current.displayName,
            avatarUrl = current.avatarUrl,
            content = content,
            mediaUrl = mediaUrl,
            timestamp = System.currentTimeMillis(),
            likesCount = 0,
            commentsCount = 0,
            isLiked = false,
            isSaved = false,
            communityId = communityId,
            isFlagged = isFlagged
        )
        dao.insertPost(post)

        if (isFlagged) {
            // Log block in reports
            addReport(
                contentId = postId,
                contentType = "POST",
                reason = "AI Auto-Moderation: Detected unsafe language ($safetyResult)",
                reporterName = "AI Safety System",
                itemSnippet = content
            )
        }
        return post
    }

    suspend fun togglePostLike(postId: String, isLiked: Boolean) {
        dao.togglePostLike(postId, if (isLiked) 1 else 0)
        if (isLiked) {
            val postsList = allPosts.firstOrNull() ?: emptyList()
            val post = postsList.find { it.id == postId }
            val cat = if (post != null) deriveCategory(post.content) else "None"
            trackUserBehavior("LIKE", postId, "POST", cat)
        }
    }

    suspend fun togglePostSave(postId: String, isSaved: Boolean) {
        dao.togglePostSave(postId, if (isSaved) 1 else 0)
        if (isSaved) {
            val postsList = allPosts.firstOrNull() ?: emptyList()
            val post = postsList.find { it.id == postId }
            val cat = if (post != null) deriveCategory(post.content) else "None"
            trackUserBehavior("SAVE", postId, "POST", cat)
        }
    }

    suspend fun deletePost(post: PostEntity) {
        dao.deletePost(post)
    }

    // --- Comments ---
    suspend fun addComment(postId: String, content: String) {
        val current = currentUser.firstOrNull() ?: return
        val comment = CommentEntity(
            id = UUID.randomUUID().toString(),
            postId = postId,
            username = current.username,
            avatarUrl = current.avatarUrl,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        dao.insertComment(comment)
        dao.incrementPostCommentCount(postId)

        val postsList = allPosts.firstOrNull() ?: emptyList()
        val post = postsList.find { it.id == postId }
        val cat = if (post != null) deriveCategory(post.content) else "None"
        trackUserBehavior("COMMENT", postId, "POST", cat)
    }

    // --- Stories ---
    suspend fun addStory(
        caption: String,
        mediaUrl: String,
        storyType: String = "NORMAL",
        question: String = "",
        optionA: String = "",
        optionB: String = "",
        optionC: String = "",
        quizCorrectIndex: Int = 0
    ) {
        val current = currentUser.firstOrNull() ?: return
        val story = StoryEntity(
            id = UUID.randomUUID().toString(),
            userId = current.id,
            username = current.username,
            displayName = current.displayName,
            avatarUrl = current.avatarUrl,
            mediaUrl = mediaUrl,
            caption = caption,
            timestamp = System.currentTimeMillis(),
            storyType = storyType,
            question = question,
            optionA = optionA,
            optionB = optionB,
            optionC = optionC,
            votesA = if (storyType == "POLL" || storyType == "QUIZ") (2..8).random() else 0,
            votesB = if (storyType == "POLL" || storyType == "QUIZ") (2..8).random() else 0,
            votesC = if (storyType == "QUIZ") (1..5).random() else 0,
            quizCorrectIndex = quizCorrectIndex,
            answersListString = if (storyType == "QA") "Such a bright vibe!;Where is this located?;So romantic ❤️" else ""
        )
        dao.insertStory(story)
    }

    suspend fun voteStory(storyId: String, optionIndex: Int) {
        val storiesList = dao.getAllStories().firstOrNull() ?: return
        val story = storiesList.find { it.id == storyId } ?: return
        val updated = when (optionIndex) {
            0 -> story.copy(votesA = story.votesA + 1, userSelectedOption = 0)
            1 -> story.copy(votesB = story.votesB + 1, userSelectedOption = 1)
            2 -> story.copy(votesC = story.votesC + 1, userSelectedOption = 2)
            else -> story
        }
        dao.insertStory(updated)
    }

    suspend fun submitStoryAnswer(storyId: String, answer: String) {
        val storiesList = dao.getAllStories().firstOrNull() ?: return
        val story = storiesList.find { it.id == storyId } ?: return
        val currentAnswers = story.answersListString
        val updatedAnswers = if (currentAnswers.isEmpty()) answer else "$currentAnswers;$answer"
        val updated = story.copy(answersListString = updatedAnswers, userSelectedOption = 1)
        dao.insertStory(updated)
    }

    suspend fun markStoryAsViewed(storyId: String) {
        dao.markStoryViewed(storyId)
    }

    // --- communities ---
    suspend fun toggleCommunityJoin(communityId: String, isJoined: Boolean) {
        dao.toggleCommunityJoin(communityId, if (isJoined) 1 else 0)
        if (isJoined) {
            val commList = allCommunities.firstOrNull() ?: emptyList()
            val comm = commList.find { it.id == communityId }
            val cat = comm?.category ?: "None"
            trackUserBehavior("JOIN", communityId, "COMMUNITY", cat)
        }
    }

    suspend fun addCommunity(name: String, description: String, category: String) {
        val current = currentUser.firstOrNull() ?: return
        val community = CommunityEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            description = description,
            category = category,
            memberCount = 1,
            isJoined = true,
            creatorId = current.id
        )
        dao.insertCommunity(community)
    }

    // --- Chat and Messages ---
    suspend fun sendChatMessage(chatId: String, content: String, mediaType: String = "TEXT", mediaUrl: String = "", isReplyToId: String? = null, replyText: String? = null) {
        val current = currentUser.firstOrNull() ?: return
        
        // Prompt Moderator check
        val safetyResult = GeminiApiClient.performSafetyCheck(content)
        val isFlagged = safetyResult == "HARMFUL"

        val msgId = UUID.randomUUID().toString()
        val message = ChatMessageEntity(
            id = msgId,
            chatId = chatId,
            senderId = current.id,
            senderName = current.displayName,
            senderAvatar = current.avatarUrl,
            content = content,
            timestamp = System.currentTimeMillis(),
            isRead = true,
            isReplyToId = isReplyToId,
            replyText = replyText,
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            isFlagged = isFlagged
        )
        dao.insertMessage(message)
        dao.updateChatLastMessage(chatId, content, System.currentTimeMillis(), 0)

        if (isFlagged) {
            addReport(
                contentId = msgId,
                contentType = "MESSAGE",
                reason = "AI Auto-Moderation: Detected harmful or offensive language",
                reporterName = "AI Safety System",
                itemSnippet = content
            )
            return // Skip AI response processing if message was flagged
        }

        // Check if the recipient of the chat is "Cupidon AI"
        if (chatId == "chat_ai") {
            dao.updateChatTypingStatus("chat_ai", 1)
            
            // Call Gemini
            val systemInstruction = "You are Cupidon, the wise and witty Loveogram AI Relationship and Chat Assistant. Help the user with romance, dating, social advice, making friends, writing creative messages, and generating fun talking points. Be charming, warm, and highly engaging. Keep responses concise (under 120 words)."
            val aiResponse = GeminiApiClient.getAiResponse(content, systemPrompt = systemInstruction)
            
            dao.updateChatTypingStatus("chat_ai", 0)

            val aiMessage = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = "chat_ai",
                senderId = "user_cupidon_ai",
                senderName = "Cupidon AI",
                senderAvatar = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=300&q=80",
                content = aiResponse,
                timestamp = System.currentTimeMillis(),
                isRead = false,
                mediaType = "TEXT"
            )
            dao.insertMessage(aiMessage)
            dao.updateChatLastMessage("chat_ai", aiResponse, System.currentTimeMillis(), 1)
        }
    }

    suspend fun addMessageReaction(messageId: String, emoji: String) {
        dao.updateMessageReactions(messageId, emoji)
    }

    suspend fun clearChatUnreads(chatId: String) {
        dao.clearChatUnreadCount(chatId)
    }

    // --- Moderation Reports ---
    suspend fun addReport(contentId: String, contentType: String, reason: String, reporterName: String, itemSnippet: String) {
        val report = ReportEntity(
            id = UUID.randomUUID().toString(),
            contentId = contentId,
            contentType = contentType,
            reportReason = reason,
            reporterName = reporterName,
            itemSnippet = itemSnippet,
            timestamp = System.currentTimeMillis(),
            status = "PENDING"
        )
        dao.insertReport(report)
    }

    suspend fun changeReportStatus(reportId: String, status: String, contentId: String? = null, contentType: String? = null) {
        dao.updateReportStatus(reportId, status)
        if (status == "APPROVED" && contentId != null) {
            if (contentType == "POST") {
                dao.flagPost(contentId)
            } else if (contentType == "MESSAGE") {
                dao.flagMessage(contentId)
            }
        }
    }

    // --- SEED SEED DATA IF DATABASE IS EMPTY ---
    suspend fun checkAndSeedDatabase() {
        val list = allUsers.firstOrNull() ?: emptyList()
        if (list.isNotEmpty()) return // Already seeded

        // 1. Current / Logged-In User
        val loggedUser = UserEntity(
            id = "user_me",
            username = "@bella_rose",
            displayName = "Bella Rose",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
            bio = "Social butterfly, romanticist, exploring beautiful moments ❤️",
            followersCount = 582,
            followingCount = 230,
            isCurrent = true,
            isOnline = true
        )
        dao.insertUser(loggedUser)

        // 2. Discover / Other Users
        val users = listOf(
            UserEntity(
                id = "user_sophia",
                username = "@sophia_rose",
                displayName = "Sophia Rose",
                avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
                bio = "Seeking beautiful stories & warm coffee ☕✨ Travel writer",
                followersCount = 4800,
                followingCount = 312,
                isCurrent = false,
                isFollowing = true,
                isOnline = true
            ),
            UserEntity(
                id = "user_liam",
                username = "@liam_carter",
                displayName = "Liam Carter",
                avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
                bio = "Photographer and acoustic soul. Capturing love frames 📸🎸",
                followersCount = 1240,
                followingCount = 410,
                isCurrent = false,
                isFollowing = false,
                isOnline = true
            ),
            UserEntity(
                id = "user_noah",
                username = "@noah_vance",
                displayName = "Noah Vance",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
                bio = "Adventurer, builder, writing notes on mountains 🗺️🏕️",
                followersCount = 952,
                followingCount = 280,
                isCurrent = false,
                isFollowing = false,
                isOnline = false
            ),
            UserEntity(
                id = "user_cupidon_ai",
                username = "@cupidon_ai",
                displayName = "Cupidon AI Assistant",
                avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=300&q=80",
                bio = "Original Loveogram AI Guide. Talk to me for relationship, dating & chat icebreakers! 💖🤖",
                followersCount = 99999,
                followingCount = 1,
                isCurrent = false,
                isFollowing = true,
                isOnline = true
            )
        )
        users.forEach { dao.insertUser(it) }

        // 3. Communities
        val communities = listOf(
            CommunityEntity(
                id = "comm_1",
                name = "Romance & Bookworms 📖",
                description = "Celebrate modern romance novels, classic love poetry, and share emotional story snippets with fellow readers.",
                category = "Literature",
                memberCount = 4820,
                isJoined = true
            ),
            CommunityEntity(
                id = "comm_2",
                name = "Relationship Icebreakers 💬",
                description = "Post and vote on the best icebreakers, dating tips, dynamic conversation starters, and healthy boundary checklists.",
                category = "Dating Advice",
                memberCount = 12900,
                isJoined = false
            ),
            CommunityEntity(
                id = "comm_3",
                name = "Golden Travel Buddies ✈️",
                description = "Plan romantic getaways, find wanderlust buddies, and post high-contrast snapshots of sunrises from Rome to Bali.",
                category = "Travel",
                memberCount = 6310,
                isJoined = false
            )
        )
        communities.forEach { dao.insertCommunity(it) }

        // 4. Stories
        val stories = listOf(
            StoryEntity(
                id = "story_pom",
                userId = "user_sophia",
                username = "@sophia_rose",
                displayName = "Sophia Rose",
                avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1442512595331-e89e73853f31?auto=format&fit=crop&w=500&q=80",
                caption = "Morning brew in Paris. Best coffee spot! ☕🥐",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 30, // 30 mins ago
                viewersCount = 142,
                reactions = "☕,❤️",
                storyType = "NORMAL"
            ),
            StoryEntity(
                id = "story_poll",
                userId = "user_liam",
                username = "@liam_carter",
                displayName = "Liam Carter",
                avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1510915361894-db8b60106cb1?auto=format&fit=crop&w=500&q=80",
                caption = "Writing a custom melody! What mood should we paint today? 🎹🌻",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60, // 1 hr ago
                viewersCount = 94,
                reactions = "🎹,🌻",
                storyType = "POLL",
                question = "Melody style for my new song draft?",
                optionA = "Sweet Sunset Folk 🌇",
                optionB = "Chill Midnight Jazz 🌌",
                votesA = 12,
                votesB = 18
            ),
            StoryEntity(
                id = "story_qa",
                userId = "user_sophia",
                username = "@sophia_rose",
                displayName = "Sophia Rose",
                avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=500&q=80",
                caption = "Paris travel planning! Ask me any custom travel recommendations 🗺️✈️",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 120, // 2 hrs ago
                viewersCount = 203,
                reactions = "🗺️,✈️",
                storyType = "QA",
                question = "Ask me romantic Paris tips! 🌹",
                answersListString = "Suggest a cute sunset picnic near Seine!;Best croissant bakery?;Is Versailles or Louvre better for dates?"
            ),
            StoryEntity(
                id = "story_quiz",
                userId = "user_cupidon_ai",
                username = "@cupidon_ai",
                displayName = "Cupidon AI Guide",
                avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=300&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=500&q=80",
                caption = "Relationships trivia with Cupidon AI! ❤️ Let's test your connections knowledge",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 180, // 3 hrs ago
                viewersCount = 999,
                reactions = "💖,🤖",
                storyType = "QUIZ",
                question = "Which relationship booster has the highest success rate?",
                optionA = "1. Active Listening Checklists 👂",
                optionB = "2. Frequent Expensive Gifts 🎁",
                optionC = "3. Late Night Texting Arguments 📱",
                votesA = 48,
                votesB = 12,
                votesC = 5,
                quizCorrectIndex = 0 // OptionA
            )
        )
        stories.forEach { dao.insertStory(it) }

        // 5. Feed Posts
        val posts = listOf(
            PostEntity(
                id = "post_1",
                userId = "user_sophia",
                username = "@sophia_rose",
                displayName = "Sophia Rose",
                avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
                content = "Chasing the perfect golden glow over Paris rooftops. Met so many wonderful travelers today! The world is full of romantic corners. 🌅🗺️",
                mediaUrl = "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=500&q=80", // Paris Eifel
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60, // 1 hr ago
                likesCount = 345,
                commentsCount = 2,
                isLiked = true,
                isSaved = false
            ),
            PostEntity(
                id = "post_2",
                userId = "user_liam",
                username = "@liam_carter",
                displayName = "Liam Carter",
                avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
                content = "Folk chords hit differently in old-town coffee shops. Preparing some acoustic tunes. Comment some requests! 🎸☕",
                mediaUrl = "https://images.unsplash.com/photo-1498038432885-c6f3f1b912ee?auto=format&fit=crop&w=500&q=80", // guitar/cafe
                timestamp = System.currentTimeMillis() - 1000 * 60 * 240, // 4 hrs ago
                likesCount = 182,
                commentsCount = 1,
                isLiked = false,
                isSaved = true
            )
        )
        posts.forEach { dao.insertPost(it) }

        // Post Comments
        val comment1 = CommentEntity(
            id = "c_1",
            postId = "post_1",
            username = "@liam_carter",
            avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
            content = "This skyline looks breathtaking! French coffee is something else.",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 45
        )
        val comment2 = CommentEntity(
            id = "c_2",
            postId = "post_1",
            username = "@bella_rose",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
            content = "Take me with you on your next wanderlust trip Sophia!",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 20
        )
        dao.insertComment(comment1)
        dao.insertComment(comment2)

        val comment3 = CommentEntity(
            id = "c_3",
            postId = "post_2",
            username = "@sophia_rose",
            avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
            content = "Please cover 'La Vie En Rose' or some indie folk melodies!",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 180
        )
        dao.insertComment(comment3)

        // 6. Chats
        val chatAi = ChatEntity(
            id = "chat_ai",
            name = "Cupidon AI Chat Assistant",
            avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=300&q=80",
            type = "AI",
            lastMessage = "Hey there! I am Cupidon, your AI love and conversation therapist! How can I fuel your heart today? ❤️🤖",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 10
        )
        dao.insertChat(chatAi)

        val chatLiam = ChatEntity(
            id = "chat_liam",
            name = "Liam Carter",
            avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
            type = "PRIVATE",
            lastMessage = "Sent an acoustic guitar draft. Let me know if you like it!",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 20
        )
        dao.insertChat(chatLiam)

        val chatGroup = ChatEntity(
            id = "chat_group_explorers",
            name = "Weekend Explorers 🗺️",
            avatarUrl = "https://images.unsplash.com/photo-1539650116574-8efeb43e2750?auto=format&fit=crop&w=300&q=80",
            type = "GROUP",
            lastMessage = "Sophia: Let us coordinate Sunday morning trail picnic!",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 50
        )
        dao.insertChat(chatGroup)

        // Chat Initial Messages
        val msgAi1 = ChatMessageEntity(
            id = "m_ai_1",
            chatId = "chat_ai",
            senderId = "user_cupidon_ai",
            senderName = "Cupidon AI",
            senderAvatar = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=300&q=80",
            content = "Hey there! I am Cupidon, your AI love and conversation therapist! How can I fuel your heart today? ❤️🤖",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 10,
            isRead = true
        )
        dao.insertMessage(msgAi1)

        val msgLiam1 = ChatMessageEntity(
            id = "m_liam_1",
            chatId = "chat_liam",
            senderId = "user_liam",
            senderName = "Liam Carter",
            senderAvatar = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
            content = "Hey Bella, did you check the photos I took yesterday?",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
            isRead = true
        )
        val msgLiam2 = ChatMessageEntity(
            id = "m_liam_2",
            chatId = "chat_liam",
            senderId = "user_me",
            senderName = "Bella Rose",
            senderAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
            content = "Yes, they look gorgeous! The exposure is perfect.",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
            isRead = true
        )
        val msgLiam3 = ChatMessageEntity(
            id = "m_liam_3",
            chatId = "chat_liam",
            senderId = "user_liam",
            senderName = "Liam Carter",
            senderAvatar = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
            content = "Awesome! Sent an acoustic guitar draft. Let me know if you like it!",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 20,
            isRead = true
        )
        dao.insertMessage(msgLiam1)
        dao.insertMessage(msgLiam2)
        dao.insertMessage(msgLiam3)

        val msgGroup1 = ChatMessageEntity(
            id = "m_grp_1",
            chatId = "chat_group_explorers",
            senderId = "user_noah",
            senderName = "Noah Vance",
            senderAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
            content = "Whose turn is it to buy snack provisions this Sunday? 🏕️🥪",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 60,
            isRead = true
        )
        val msgGroup2 = ChatMessageEntity(
            id = "m_grp_2",
            chatId = "chat_group_explorers",
            senderId = "user_sophia",
            senderName = "Sophia Rose",
            senderAvatar = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
            content = "Sophia: Let us coordinate Sunday morning trail picnic! I will bake croissants.",
            timestamp = System.currentTimeMillis() - 1000 * 60 * 50,
            isRead = true
        )
        dao.insertMessage(msgGroup1)
        dao.insertMessage(msgGroup2)
    }
}
