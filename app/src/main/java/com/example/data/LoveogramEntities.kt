package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val bio: String,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isCurrent: Boolean = false,
    val isFollowing: Boolean = false,
    val isOnline: Boolean = false
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val content: String,
    val mediaUrl: String, // String pointing to mock URL or image category
    val timestamp: Long,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val communityId: String? = null,
    val isFlagged: Boolean = false
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val username: String,
    val avatarUrl: String,
    val content: String,
    val timestamp: Long
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val mediaUrl: String,
    val caption: String,
    val timestamp: Long,
    val isViewed: Boolean = false,
    val viewersCount: Int = 0,
    val reactions: String = "", // comma-separated strings of emojis
    
    // --- Story Interactive Sticker Fields ---
    val storyType: String = "NORMAL", // "NORMAL", "POLL", "QA", "QUIZ"
    val question: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val votesA: Int = 0,
    val votesB: Int = 0,
    val votesC: Int = 0,
    val quizCorrectIndex: Int = 0, // 0 = OptionA, 1 = OptionB, 2 = OptionC
    val answersListString: String = "", // semi-colon separated responses: "Really cool!;Love this!"
    val userSelectedOption: Int = -1 // -1 is none, otherwise chosen index (0, 1, or 2)
)

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarUrl: String,
    val type: String, // "PRIVATE", "GROUP", "AI"
    val lastMessage: String = "",
    val lastTimestamp: Long = 0,
    val isTyping: Boolean = false,
    val unreadCount: Int = 0
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val senderAvatar: String,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val isReplyToId: String? = null,
    val replyText: String? = null,
    val reactions: String = "", // comma-separated list like "❤️,😂"
    val mediaType: String = "TEXT", // "TEXT", "IMAGE", "VOICE"
    val mediaUrl: String = "",
    val isFlagged: Boolean = false
)

@Entity(tableName = "communities")
data class CommunityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val memberCount: Int = 0,
    val isJoined: Boolean = false,
    val creatorId: String = "admin"
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val contentId: String,
    val contentType: String, // "POST", "MESSAGE", "USER"
    val reportReason: String,
    val reporterName: String,
    val itemSnippet: String,
    val timestamp: Long,
    val status: String = "PENDING" // "PENDING", "RESOLVED"
)

@Entity(tableName = "user_behaviors")
data class UserBehaviorEntity(
    @PrimaryKey val id: String,
    val actionType: String, // "LIKE", "COMMENT", "SAVE", "FOLLOW", "VIEW", "JOIN"
    val targetId: String,
    val targetType: String, // "POST", "USER", "COMMUNITY"
    val timestamp: Long,
    val category: String // e.g. "Letters ✉️", "Diaries 📖", "Melodies 🎵", "Artistry 🎨", "Starlight 🌌", "Wanderlust ✈️", or "None"
)

@Entity(tableName = "recommendation_feedback")
data class RecommendationFeedbackEntity(
    @PrimaryKey val id: String,
    val targetId: String,
    val targetType: String, // "POST", "USER", "COMMUNITY"
    val feedbackType: String, // "NOT_INTERESTED"
    val timestamp: Long
)

