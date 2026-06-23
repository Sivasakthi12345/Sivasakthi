# Loveogram - Firestore Database Schema Design

This document details the production-ready Firestore database schema design for **Loveogram** (Aesthetic Relationships & Chatting Hub). It outlines the collections, subcollections, data types, indexing strategies, and intentional denormalization built to minimize read costs, maximize query speed, and scale seamlessly to millions of active connections.

---

## 1. Core Architecture Design Philosophy

To support rapid feed loads, immersive live stories, private and group chat spaces, and real-time community interactions, this schema leverages the following Firestore best practices:
1. **Intentional Denormalization**: Critical user info (`displayName`, `avatarUrl`, `username`) is duplicated inside post, comment, chat, and story documents to facilitate single-query screens with zero client-side joins.
2. **Subcollection partitioning**: Comments, messages, and story views are stored in subcollections to avoid the 1MB document size limit and provide scalable pagination.
3. **Optimized Increments**: Highly active counter fields (such as post likes, community numbers, and chat unreads) are supported by transactional increments/decrements in cloud functions.

---

## 2. Collections & Document Schemas

### 2.1 Collection: `users`
Represents registered users, custom romance bios, and relationship profiles.

*   **Path**: `/users/{userId}`
*   **Document Structure**:
    ```json
    {
      "uid": "user_sophia_rose_id",
      "username": "@sophia_rose",
      "displayName": "Sophia Rose",
      "email": "sophia@loveogram.app",
      "bio": "Searching for acoustic sunsets and the best almond croissants in Paris ☕🥐",
      "avatarUrl": "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
      "followersCount": 4820,
      "followingCount": 312,
      "isOnline": true,
      "lastActive": 1782010212000,
      "privacySettings": {
        "showOnlineStatus": true,
        "allowDirectMessages": "EVERYONE"
      },
      "createdAt": 1781001110000
    }
    ```

#### Subcollection: `followers`
Tracks who is following this user.
*   **Path**: `/users/{userId}/followers/{followerUserId}`
*   **Fields**:
    ```json
    {
      "uid": "follower_user_id",
      "followedAt": 1782001110000,
      "displayName": "Follower Name",
      "avatarUrl": "https://..."
    }
    ```

#### Subcollection: `following`
Tracks who this user is following.
*   **Path**: `/users/{userId}/following/{followedUserId}`
*   **Fields**:
    ```json
    {
      "uid": "followed_user_id",
      "followedAt": 1782001110000,
      "displayName": "Followed Name",
      "avatarUrl": "https://..."
    }
    ```

---

### 2.2 Collection: `posts`
Represents visual diaries, romance logs, and social posts.

*   **Path**: `/posts/{postId}`
*   **Document Structure**:
    ```json
    {
      "id": "post_paris_sunset_123",
      "userId": "user_sophia_rose_id",
      "username": "@sophia_rose",
      "displayName": "Sophia Rose",
      "avatarUrl": "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
      "content": "Golden hours along the Seine are designed for dreaming 🌅✨ #ParisStories #Loveogram",
      "mediaUrl": "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=500&q=80",
      "timestamp": 1782009000000,
      "likesCount": 1420,
      "commentsCount": 42,
      "communityId": "community_travel_lovers_id",
      "communityName": "Romantic Escapes 🗺️✈️",
      "isFlagged": false,
      "hashtags": ["parisstories", "loveogram"]
    }
    ```

#### Subcollection: `comments`
*   **Path**: `/posts/{postId}/comments/{commentId}`
*   **Document Structure**:
    ```json
    {
      "id": "comment_982nsdk",
      "postId": "post_paris_sunset_123",
      "userId": "user_liam_carter_id",
      "username": "@liam_carter",
      "displayName": "Liam Carter",
      "avatarUrl": "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
      "content": "Incredible colors Sophia! Adding this exact spot to our next map! 🎨",
      "timestamp": 1782009320000,
      "isFlagged": false
    }
    ```

#### Subcollection: `likes`
Provides efficient verification of whether the viewing user has liked the post.
*   **Path**: `/posts/{postId}/likes/{userId}`
*   **Fields**:
    ```json
    {
      "likedAt": 1782009120000
    }
    ```

---

### 2.3 Collection: `chats`
Represents individual private chat lines, public community rooms, or group channels.

*   **Path**: `/chats/{chatId}`
*   **Document Structure**:
    ```json
    {
      "id": "chat_sophia_liam_secret_room",
      "name": "Sophia & Liam Room",
      "avatarUrl": "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
      "type": "PRIVATE", // "PRIVATE" or "GROUP"
      "memberIds": ["user_sophia_rose_id", "user_liam_carter_id"],
      "lastMessage": "Acoustic Sunset sounds incredible! 🎙️🍷",
      "lastMessageTimestamp": 1782010190000,
      "isTypingMap": {
        "user_sophia_rose_id": false,
        "user_liam_carter_id": true
      }
    }
    ```

#### Subcollection: `messages`
*   **Path**: `/chats/{chatId}/messages/{messageId}`
*   **Document Structure**:
    ```json
    {
      "id": "msg_003knskb92",
      "chatId": "chat_sophia_liam_secret_room",
      "senderId": "user_sophia_rose_id",
      "senderName": "Sophia Rose",
      "content": "🎙️ Voice Note (0:08)",
      "mediaType": "VOICE", // "TEXT", "IMAGE", or "VOICE"
      "mediaUrl": "https://example.com/voice_logs/93bb_mock.mp3",
      "timestamp": 1782010190000,
      "isReplyToId": "msg_001_initial_id",
      "replyText": "Send me that lyrics preview please!",
      "isRead": true,
      "isFlagged": false,
      "reactions": {
        "❤️": ["user_liam_carter_id"],
        "✨": ["user_liam_carter_id"]
      }
    }
    ```

---

### 2.4 Collection: `stories`
Represents 24-hour expiring interactive posts supporting custom polls, trivia quizzes, and question-answer widgets.

*   **Path**: `/stories/{storyId}`
*   **Document Structure**:
    ```json
    {
      "id": "story_midnight_melody_poll_id",
      "userId": "user_liam_carter_id",
      "username": "@liam_carter",
      "displayName": "Liam Carter",
      "avatarUrl": "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
      "mediaUrl": "https://images.unsplash.com/photo-1510915361894-db8b60106cb1?auto=format&fit=crop&w=500&q=80",
      "caption": "Writing a custom melody! What mood should we paint today? 🎹🌻",
      "timestamp": 1782010100000,
      "expiresAt": 1782096500000, // timestamp + 24 hours
      "viewersCount": 142,
      "reactions": ["🎹", "🌻"],
      "storyType": "POLL", // "NORMAL", "POLL", "QA", or "QUIZ"
      
      // POLL Specs
      "question": "Melody style for my new song draft?",
      "optionA": "Sweet Sunset Folk 🌇",
      "optionB": "Chill Midnight Jazz 🌌",
      "votesA": 12,
      "votesB": 18,
      
      // QUIZ Specs (if storyType == "QUIZ")
      "optionC": "",
      "quizCorrectIndex": 0,
      
      // Q&A answers aggregated (optionally denormalized or queried from subcollection)
      "answersListString": "Suggest a cute sunset picnic near Seine!;Best croissant bakery?"
    }
    ```

#### Subcollection: `story_views`
Lists viewers who loaded this specific story.
*   **Path**: `/stories/{storyId}/views/{userId}`
*   **Fields**:
    ```json
    {
      "userId": "user_sophia_rose_id",
      "viewedAt": 1782010200000,
      "emojiReaction": "❤️"
    }
    ```

#### Subcollection: `story_answers` (For Q&A sticker types)
*   **Path**: `/stories/{storyId}/answers/{answerId}`
*   **Fields**:
    ```json
    {
      "answerId": "ans_01",
      "userId": "user_sophia_rose_id",
      "displayName": "Sophia Rose",
      "avatarUrl": "https://...",
      "text": "A sweet acoustic jazz lounge near Versailles!",
      "timestamp": 1782010310000
    }
    ```

---

### 2.5 Collection: `communities`
Interactive rooms where users join specific categories and discuss dating, advice, and romance aesthetics.

*   **Path**: `/communities/{communityId}`
*   **Document Structure**:
    ```json
    {
      "id": "community_travel_lovers_id",
      "name": "Romantic Escapes 🗺️✈️",
      "description": "Discussing the world's dreamiest locations, weekend getaways, and sunset proposals.",
      "category": "Travel",
      "membersCount": 3810,
      "createdAt": 1781001110000
    }
    ```

#### Subcollection: `members`
*   **Path**: `/communities/{communityId}/members/{userId}`
*   **Fields**:
    ```json
    {
      "joinedAt": 1782001110000
    }
    ```

---

### 2.6 Collection: `reports` (Moderation Engine)
Enforced safety reports, AI content alerts, and manual flag blocks handled by admins.

*   **Path**: `/reports/{reportId}`
*   **Document Structure**:
    ```json
    {
      "id": "report_paris_spam_994",
      "contentId": "post_paris_sunset_123",
      "contentType": "POST", // "POST", "COMMENT", "MESSAGE", or "STORY"
      "reason": "Spam commercial links or unsafe content.",
      "reportedAt": 1782010200000,
      "reporterName": "User Report Tracker",
      "status": "PENDING", // "PENDING", "APPROVED" (content removed), "RESOLVED" (keep content)
      "itemSnippet": "Golden hours along the Seine are designed..."
    }
    ```

---

## 3. High-Performance Indexing Strategy

To keep query latencies under 50ms, the following Compound Indexes are configured in Firestore:

| Collection Path | Fields Index Pattern (Order) | Primary Query / Real-Life Feature |
| :--- | :--- | :--- |
| **`/posts`** | `communityId` (Ascending) + `timestamp` (Descending) | Paginated posts within a specific room |
| **`/posts`** | `hashtags` (Array-Contains) + `timestamp` (Descending) | Explore section by specific tag |
| **`/stories`** | `expiresAt` (Ascending) + `timestamp` (Descending) | Active 24-hr stories carousel |
| **`/chats/{chatId}/messages`** | `timestamp` (Ascending) | Streaming real-time chat with proper ordering |
| **_Group Index_ `/comments`** | `timestamp` (Descending) | System-wide recent comment feed |

---

## 4. Denormalization Performance Sync Plan

When a user modifies their master profile (`displayName`, `avatarUrl`, or `username` inside `/users/{userId}`), the updates are synchronized using a Cloud Function hook:

```javascript
exports.onUserProfileUpdated = functions.firestore
  .document('users/{userId}')
  .onUpdate(async (change, context) => {
    const newData = change.after.data();
    const userId = context.params.userId;
    const db = admin.firestore();

    // 1. Sync nested displays inside active creator stories
    const storySnapshot = await db.collection('stories').where('userId', '==', userId).get();
    const batch = db.batch();
    storySnapshot.docs.forEach(doc => {
      batch.update(doc.ref, {
        "displayName": newData.displayName,
        "avatarUrl": newData.avatarUrl,
        "username": newData.username
      });
    });

    // 2. Sync inside created posts
    const postSnapshot = await db.collection('posts').where('userId', '==', userId).get();
    postSnapshot.docs.forEach(doc => {
      batch.update(doc.ref, {
        "displayName": newData.displayName,
        "avatarUrl": newData.avatarUrl,
        "username": newData.username
      });
    });

    await batch.commit();
  });
```
