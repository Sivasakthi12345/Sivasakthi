package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LoveogramDao {

    // --- Users ---
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE isCurrent = 1 LIMIT 1")
    fun getCurrentUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("UPDATE users SET isCurrent = 0")
    suspend fun clearAllCurrentUsers()

    @Query("UPDATE users SET isCurrent = 1 WHERE id = :userId")
    suspend fun setCurrentUser(userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isFollowing = :isFollowing, followersCount = followersCount + (CASE WHEN :isFollowing = 1 THEN 1 ELSE -1 END) WHERE id = :userId")
    suspend fun toggleFollowing(userId: String, isFollowing: Int)


    // --- Posts ---
    @Query("SELECT * FROM posts WHERE isFlagged = 0 ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE communityId = :communityId AND isFlagged = 0 ORDER BY timestamp DESC")
    fun getPostsByCommunity(communityId: String): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Query("UPDATE posts SET likesCount = likesCount + (CASE WHEN :isLiked = 1 THEN 1 ELSE -1 END), isLiked = :isLiked WHERE id = :postId")
    suspend fun togglePostLike(postId: String, isLiked: Int)

    @Query("UPDATE posts SET isSaved = :isSaved WHERE id = :postId")
    suspend fun togglePostSave(postId: String, isSaved: Int)

    @Query("UPDATE posts SET isFlagged = 1 WHERE id = :postId")
    suspend fun flagPost(postId: String)

    @Delete
    suspend fun deletePost(post: PostEntity)


    // --- Comments ---
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Query("UPDATE posts SET commentsCount = commentsCount + 1 WHERE id = :postId")
    suspend fun incrementPostCommentCount(postId: String)


    // --- Stories ---
    @Query("SELECT * FROM stories ORDER BY timestamp DESC")
    fun getAllStories(): Flow<List<StoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity)

    @Query("UPDATE stories SET isViewed = 1, viewersCount = viewersCount + 1 WHERE id = :storyId")
    suspend fun markStoryViewed(storyId: String)


    // --- Chats ---
    @Query("SELECT * FROM chats ORDER BY lastTimestamp DESC")
    fun getAllChats(): Flow<List<ChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)

    @Query("UPDATE chats SET lastMessage = :lastMessage, lastTimestamp = :timestamp, unreadCount = unreadCount + :unreadDelta WHERE id = :chatId")
    suspend fun updateChatLastMessage(chatId: String, lastMessage: String, timestamp: Long, unreadDelta: Int)

    @Query("UPDATE chats SET isTyping = :isTyping WHERE id = :chatId")
    suspend fun updateChatTypingStatus(chatId: String, isTyping: Int)

    @Query("UPDATE chats SET unreadCount = 0 WHERE id = :chatId")
    suspend fun clearChatUnreadCount(chatId: String)


    // --- Chat Messages ---
    @Query("SELECT * FROM chat_messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun getMessagesForChat(chatId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("UPDATE chat_messages SET reactions = :reactions WHERE id = :messageId")
    suspend fun updateMessageReactions(messageId: String, reactions: String)

    @Query("UPDATE chat_messages SET isFlagged = 1 WHERE id = :messageId")
    suspend fun flagMessage(messageId: String)


    // --- Communities ---
    @Query("SELECT * FROM communities ORDER BY memberCount DESC")
    fun getAllCommunities(): Flow<List<CommunityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunity(community: CommunityEntity)

    @Query("UPDATE communities SET isJoined = :isJoined, memberCount = memberCount + (CASE WHEN :isJoined = 1 THEN 1 ELSE -1 END) WHERE id = :communityId")
    suspend fun toggleCommunityJoin(communityId: String, isJoined: Int)


    // --- Reports ---
    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Query("UPDATE reports SET status = :status WHERE id = :reportId")
    suspend fun updateReportStatus(reportId: String, status: String)

    // --- User Behaviors tracking ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBehavior(behavior: UserBehaviorEntity)

    @Query("SELECT * FROM user_behaviors ORDER BY timestamp DESC")
    fun getAllBehaviors(): Flow<List<UserBehaviorEntity>>

    @Query("SELECT * FROM user_behaviors WHERE targetId = :targetId AND actionType = :actionLimit LIMIT 1")
    suspend fun findSpecificBehavior(targetId: String, actionLimit: String): UserBehaviorEntity?

    // --- Recommendation Feedbacks ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: RecommendationFeedbackEntity)

    @Query("SELECT * FROM recommendation_feedback")
    fun getAllFeedback(): Flow<List<RecommendationFeedbackEntity>>

    @Query("DELETE FROM recommendation_feedback WHERE targetId = :targetId")
    suspend fun deleteFeedbackForTarget(targetId: String)
}
