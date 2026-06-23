package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.*
import com.example.ui.LoveogramViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Custom Romantic Colors for Loveogram
val LoveogramRose = Color(0xFFFF2D7F)
val LoveogramLavender = Color(0xFFBAC3FF)
val LoveogramWine = Color(0xFF4A154B)
val LoveogramDarkBG = Color(0xFF150B18)
val LoveogramSurface = Color(0xFF241527)
val LoveGradientColors = listOf(Color(0xFFFE5F75), Color(0xFFFC9842), Color(0xFFFF2D7F))
val GlowBrush = Brush.linearGradient(LoveGradientColors)

@Composable
fun LoveogramApp(viewModel: LoveogramViewModel) {
    // Current application state mappings
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val stories by viewModel.stories.collectAsState()
    val chats by viewModel.chats.collectAsState()
    val communities by viewModel.communities.collectAsState()
    val reports by viewModel.reports.collectAsState()

    var currentTab by remember { mutableStateOf("feed") }
    var showCreatePostSheet by remember { mutableStateOf(false) }
    var showCreateStorySheet by remember { mutableStateOf(false) }
    var showCreateCommunitySheet by remember { mutableStateOf(false) }

    if (allUsers.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LoveogramDarkBG),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = LoveogramRose)
        }
        return
    }

    if (currentUser == null) {
        AuthScreen(
            viewModel = viewModel,
            onAuthSuccess = {
                currentTab = "feed"
            }
        )
        return
    }

    // Story Viewing Overlay
    val viewingStoryId by viewModel.viewingStoryId.collectAsState()
    val activeStory = stories.find { it.id == viewingStoryId }

    Scaffold(
        containerColor = LoveogramDarkBG,
        topBar = {
            LoveogramTopAppBar(
                currentTab = currentTab,
                onAddStoryClick = { showCreateStorySheet = true },
                onAddPostClick = { showCreatePostSheet = true }
            )
        },
        bottomBar = {
            LoveogramBottomNavBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it },
                unreadChatsCount = chats.sumOf { it.unreadCount },
                reportsCount = reports.count { it.status == "PENDING" }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "feed" -> {
                    FeedScreen(
                        viewModel = viewModel,
                        posts = posts,
                        stories = stories,
                        onStoryClick = { viewModel.setViewingStory(it.id) },
                        onAddStoryClick = { showCreateStorySheet = true }
                    )
                }
                "chat" -> {
                    ChatScreen(
                        viewModel = viewModel,
                        chats = chats
                    )
                }
                "communities" -> {
                    CommunitiesScreen(
                        viewModel = viewModel,
                        communities = communities,
                        onCreateCommunityClick = { showCreateCommunitySheet = true }
                    )
                }
                "explore" -> {
                    ExploreScreen(
                        viewModel = viewModel,
                        posts = posts
                    )
                }
                "admin" -> {
                    AdminDashboard(
                        viewModel = viewModel,
                        reports = reports
                    )
                }
                "profile" -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        currentUser = currentUser
                    )
                }
            }

            // --- Fullscreen View Immersive Interactive Story Overlay ---
            if (activeStory != null) {
                val activeStoryList = stories // get active list
                FullscreenStoryViewer(
                    story = activeStory,
                    storyList = activeStoryList,
                    onClose = { viewModel.setViewingStory(null) },
                    onVote = { index -> viewModel.voteInStory(activeStory.id, index) },
                    onAnswerQa = { text -> viewModel.submitStoryQa(activeStory.id, text) },
                    onNext = {
                        val currIndex = activeStoryList.indexOf(activeStory)
                        if (currIndex < activeStoryList.lastIndex) {
                            viewModel.setViewingStory(activeStoryList[currIndex + 1].id)
                        } else {
                            viewModel.setViewingStory(null) // End
                        }
                    },
                    onPrevious = {
                        val currIndex = activeStoryList.indexOf(activeStory)
                        if (currIndex > 0) {
                            viewModel.setViewingStory(activeStoryList[currIndex - 1].id)
                        }
                    }
                )
            }

            // --- Create Post Bottom Sheet ---
            if (showCreatePostSheet) {
                CreatePostDialog(
                    viewModel = viewModel,
                    onDismiss = { showCreatePostSheet = false }
                )
            }

            // --- Create Story Bottom Sheet ---
            if (showCreateStorySheet) {
                CreateStoryDialog(
                    viewModel = viewModel,
                    onDismiss = { showCreateStorySheet = false }
                )
            }

            // --- Create Community Dialog ---
            if (showCreateCommunitySheet) {
                CreateCommunityDialog(
                    viewModel = viewModel,
                    onDismiss = { showCreateCommunitySheet = false }
                )
            }
        }
    }
}

// ==================== APP BARS ====================

@Composable
fun LoveogramTopAppBar(
    currentTab: String,
    onAddStoryClick: () -> Unit,
    onAddPostClick: () -> Unit
) {
    Surface(
        color = LoveogramSurface,
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, Color(0xFF3B243E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "LoveIcon",
                        tint = LoveogramRose,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Loveogram",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                Text(
                    text = "Aesthetic Relationships Hub",
                    fontSize = 11.sp,
                    color = LoveogramLavender,
                    fontWeight = FontWeight.Light
                )
            }

            Row {
                IconButton(
                    onClick = onAddStoryClick,
                    modifier = Modifier
                        .testTag("top_add_story_btn")
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Add Story",
                        tint = LoveogramLavender
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onAddPostClick,
                    modifier = Modifier
                        .testTag("top_add_post_btn")
                        .size(40.dp)
                        .background(Brush.horizontalGradient(LoveGradientColors), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Post",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun LoveogramBottomNavBar(
    currentTab: String,
    onTabSelected: (String) -> Unit,
    unreadChatsCount: Int,
    reportsCount: Int
) {
    NavigationBar(
        containerColor = LoveogramSurface,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentTab == "feed",
            onClick = { onTabSelected("feed") },
            label = { Text("Feed", fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = LoveogramRose,
                indicatorColor = LoveogramRose,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_home")
        )

        NavigationBarItem(
            selected = currentTab == "chat",
            onClick = { onTabSelected("chat") },
            label = { Text("Chats", fontWeight = FontWeight.Bold) },
            icon = {
                BadgedBox(badge = {
                    if (unreadChatsCount > 0) {
                        Badge(containerColor = LoveogramRose) {
                            Text(unreadChatsCount.toString(), color = Color.White)
                        }
                    }
                }) {
                    Icon(Icons.Default.ChatBubble, contentDescription = "Chats")
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = LoveogramRose,
                indicatorColor = LoveogramRose,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_chat")
        )

        NavigationBarItem(
            selected = currentTab == "explore",
            onClick = { onTabSelected("explore") },
            label = { Text("Explore", fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.Explore, contentDescription = "Explore") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = LoveogramRose,
                indicatorColor = LoveogramRose,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_explore")
        )

        NavigationBarItem(
            selected = currentTab == "communities",
            onClick = { onTabSelected("communities") },
            label = { Text("Rooms", fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.Group, contentDescription = "Rooms") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = LoveogramRose,
                indicatorColor = LoveogramRose,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_communities")
        )

        NavigationBarItem(
            selected = currentTab == "admin",
            onClick = { onTabSelected("admin") },
            label = { Text("Admin", fontWeight = FontWeight.Bold) },
            icon = {
                BadgedBox(badge = {
                    if (reportsCount > 0) {
                        Badge(containerColor = Color.Yellow) {
                            Text(reportsCount.toString(), color = Color.Black)
                        }
                    }
                }) {
                    Icon(Icons.Default.Shield, contentDescription = "Admin")
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = LoveogramRose,
                indicatorColor = LoveogramRose,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_admin")
        )

        NavigationBarItem(
            selected = currentTab == "profile",
            onClick = { onTabSelected("profile") },
            label = { Text("Profile", fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = LoveogramRose,
                indicatorColor = LoveogramRose,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            ),
            modifier = Modifier.testTag("nav_profile")
        )
    }
}

// ==================== FEED SCREEN & STORY ROW ====================

@Composable
fun OfflineCacheHeaderRow(
    isOfflineMode: Boolean,
    isRefreshing: Boolean,
    onToggleOffline: () -> Unit,
    onSyncClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2C102F)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF4A154B))
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isOfflineMode) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = "Connection Status",
                        tint = if (isOfflineMode) Color(0xFFFFB300) else Color(0xFF2DFF7F),
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = if (isOfflineMode) "Offline Mode Enabled" else "Online Sync Enabled",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isOfflineMode) "Displaying local caches from Room database" else "Caching feeds directly to Room local storage",
                            color = Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2
                        )
                    }
                }
                
                Switch(
                    checked = isOfflineMode,
                    onCheckedChange = { onToggleOffline() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFFFF2D7F),
                        checkedTrackColor = Color(0xFF3B1A3D),
                        uncheckedThumbColor = Color.LightGray,
                        uncheckedTrackColor = Color.DarkGray
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Room database is SQLite offline-first source of truth.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                )
                
                Button(
                    onClick = onSyncClick,
                    enabled = !isRefreshing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF2D7F),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = Color.White,
                                strokeWidth = 1.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Sync",
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (isRefreshing) "Syncing..." else "Sync Feed",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeedScreen(
    viewModel: LoveogramViewModel,
    posts: List<PostEntity>,
    stories: List<StoryEntity>,
    onStoryClick: (StoryEntity) -> Unit,
    onAddStoryClick: () -> Unit
) {
    val selectedPostForComments by viewModel.selectedPostForComments.collectAsState()
    val isOfflineMode by viewModel.isOfflineMode.collectAsState()
    val isRefreshingHomeFeed by viewModel.isRefreshingHomeFeed.collectAsState()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("feed_list"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Room Caching Sync Bar
            item {
                OfflineCacheHeaderRow(
                    isOfflineMode = isOfflineMode,
                    isRefreshing = isRefreshingHomeFeed,
                    onToggleOffline = { viewModel.toggleOfflineMode() },
                    onSyncClick = {
                        viewModel.syncHomeFeed { message ->
                            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                )
                HorizontalDivider(color = Color(0xFF331D36), thickness = 1.dp)
            }

            // Stories Header Row
            item {
                StoriesRow(
                    stories = stories,
                    onStoryClick = onStoryClick,
                    onAddStoryClick = onAddStoryClick
                )
                HorizontalDivider(color = Color(0xFF331D36), thickness = 1.dp)
            }

            // Quote and Welcome Section
            item {
                WelcomeCard()
            }

            // Post Items List
            if (posts.isEmpty()) {
                item {
                    EmptyStatePlaceholder(
                        icon = Icons.Default.FavoriteBorder,
                        title = "No posts found",
                        subtitle = "Be the first to publish beautiful romance or connection diaries!"
                    )
                }
            } else {
                items(posts) { post ->
                    PostItemCard(
                        post = post,
                        onLikeClick = { viewModel.toggleLikePost(post.id, !post.isLiked) },
                        onSaveClick = { viewModel.toggleSavePost(post.id, !post.isSaved) },
                        onCommentClick = { viewModel.selectPostForComments(post) },
                        onReportClick = {
                            viewModel.reportContentManually(
                                contentId = post.id,
                                contentType = "POST",
                                reason = "User flagged for inappropriate theme, hate text, or spam format.",
                                snippet = post.content
                            )
                        }
                    )
                }
            }
        }

        // --- Post Comments Sheet Context Overlay ---
        if (selectedPostForComments != null) {
            CommentsDialog(
                viewModel = viewModel,
                post = selectedPostForComments!!,
                onDismiss = { viewModel.selectPostForComments(null) }
            )
        }
    }
}

@Composable
fun StoriesRow(
    stories: List<StoryEntity>,
    onStoryClick: (StoryEntity) -> Unit,
    onAddStoryClick: () -> Unit
) {
    Column {
        Text(
            text = "Active Stories",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = LoveogramLavender,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // "Add Story" Node First
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onAddStoryClick() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color(0xFF341739), CircleShape)
                            .border(BorderStroke(2.dp, Color.Gray), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Story Icon",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("My Story", fontSize = 11.sp, color = Color.White)
                }
            }

            // Existing Active Stories list
            items(stories) { story ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onStoryClick(story) }
                        .testTag("story_item_${story.id}")
                ) {
                    Box(modifier = Modifier.size(74.dp)) {
                        // Rainbow pulsing border if story has interactive content and is unviewed
                        val isInteractive = story.storyType != "NORMAL"
                        val borderBrush = if (isInteractive) {
                            GlowBrush // Interactive has rainbow glow!
                        } else {
                            if (!story.isViewed) Brush.linearGradient(listOf(LoveogramRose, Color.Magenta))
                            else Brush.linearGradient(listOf(Color.Gray, Color.DarkGray))
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(borderBrush, CircleShape)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(LoveogramDarkBG)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(story.avatarUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = story.username,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }

                        // Mini Interactive badge!
                        if (isInteractive) {
                            val (badgeText, badgeColor) = when (story.storyType) {
                                "POLL" -> "📊" to Color(0xFFFFCC00)
                                "QA" -> "❓" to Color(0xFF00FFCC)
                                "QUIZ" -> "🏆" to Color(0xFFFF5E36)
                                else -> "" to Color.Gray
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(22.dp)
                                    .background(badgeColor, CircleShape)
                                    .border(1.dp, LoveogramDarkBG, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(badgeText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = story.displayName,
                        fontSize = 11.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(76.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun WelcomeCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, Color(0xFF4A1A52))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI Sparkle",
                    tint = Color(0xFFFFCC00),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cupidon AI's Daily Quote",
                    color = LoveogramRose,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\"In the arithmetic of love, one plus one equals everything, and two minus one equals nothing.\" ❤️ Enjoy Loveogram's full-screen interactive stories, AI caption assistants, and safety moderation blocks!",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = Color.White,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun EmptyStatePlaceholder(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Empty",
            modifier = Modifier.size(60.dp),
            tint = Color.Gray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            subtitle,
            color = Color.Gray,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

// ==================== IMMERSIVE FULLSCREEN STORY VIEWER ====================

@Composable
fun FullscreenStoryViewer(
    story: StoryEntity,
    storyList: List<StoryEntity>,
    onClose: () -> Unit,
    onVote: (Int) -> Unit,
    onAnswerQa: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    var qaInputText by remember { mutableStateOf("") }
    val keyboardController = LocalContext.current

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .testTag("fullscreen_story_viewer")
        ) {
            // Immersive Media Backdrop (with smart blurred background matching real story)
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = story.mediaUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(20.dp),
                    contentScale = ContentScale.Crop,
                    alpha = 0.5f
                )

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(story.mediaUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = story.caption,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            // Top Gradient HUD & Navigation indicators
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                        )
                    )
                    .padding(16.dp)
                    .statusBarsPadding()
            ) {
                Column {
                    // Story Segment Indicators (based on active stories list)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        storyList.forEach { item ->
                            val isCurrent = item.id == story.id
                            val animValue = remember { Animatable(0f) }

                            LaunchedEffect(key1 = story.id) {
                                if (isCurrent) {
                                    animValue.snapTo(0f)
                                    animValue.animateTo(
                                        targetValue = 1f,
                                        animationSpec = speedSpec()
                                    )
                                    onNext() // Automatically go next after 7 seconds
                                } else {
                                    animValue.snapTo(if (storyList.indexOf(item) < storyList.indexOf(story)) 1f else 0f)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(animValue.value)
                                        .background(LoveogramRose)
                                )
                            }
                        }
                    }

                    // User Details and interactive Close
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = story.avatarUrl,
                                contentDescription = story.username,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = story.displayName,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    if (story.userId == "user_cupidon_ai") {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "Verified AI",
                                            tint = Color(0xFFFFCC00),
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${story.username} • Live Sticker",
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Immersive Mode",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // --- Left/Right Tap zones for quick navigation ---
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .clickable { onPrevious() }
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1.5f) // centered space for content
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .clickable { onNext() }
                )
            }

            // ==================== INTERACTIVE STICKERS PORT ====================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            ) {
                if (story.storyType != "NORMAL") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = LoveogramSurface.copy(alpha = 0.95f)),
                        border = BorderStroke(2.dp, LoveogramRose.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .testTag("sticker_card_${story.storyType}")
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Subtitle header indicating sticker type
                            val typeLabel = when (story.storyType) {
                                "POLL" -> "📊 LOVEOGRAM POLL"
                                "QA" -> "❓ RELATIONSHIP Q&A"
                                "QUIZ" -> "🏆 CUPIDON TRIVIA QUIZ"
                                else -> "❤️ INTERACTIVE"
                            }
                            Text(
                                text = typeLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LoveogramRose,
                                letterSpacing = 1.2.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Question Title
                            Text(
                                text = story.question,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- POLL STICKER INTERACTIVE VIEW ---
                            if (story.storyType == "POLL") {
                                val totalVotes = story.votesA + story.votesB
                                val voted = story.userSelectedOption != -1

                                val percentA = if (totalVotes == 0) 50 else (story.votesA * 100) / totalVotes
                                val percentB = if (totalVotes == 0) 50 else (story.votesB * 100) / totalVotes

                                if (!voted) {
                                    // Voting Choice States
                                    Button(
                                        onClick = { onVote(0) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("poll_opt_a"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B243E))
                                    ) {
                                        Text(story.optionA, color = Color.White, fontWeight = FontWeight.Medium)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = { onVote(1) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("poll_opt_b"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B243E))
                                    ) {
                                        Text(story.optionB, color = Color.White, fontWeight = FontWeight.Medium)
                                    }
                                } else {
                                    // Results rendering with custom progress lines
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        ResultPercentBar(
                                            label = story.optionA,
                                            percent = percentA,
                                            isUserSelected = story.userSelectedOption == 0
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        ResultPercentBar(
                                            label = story.optionB,
                                            percent = percentB,
                                            isUserSelected = story.userSelectedOption == 1
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Anonymous votes saved. Total response size: $totalVotes clicks",
                                            fontSize = 11.sp,
                                            color = Color.LightGray,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.align(Alignment.CenterHorizontally)
                                        )
                                    }
                                }
                            }

                            // --- QUIZ STICKER INTERACTIVE VIEW ---
                            if (story.storyType == "QUIZ") {
                                val voted = story.userSelectedOption != -1
                                val totalQuizVotes = story.votesA + story.votesB + story.votesC

                                val percentValA = if (totalQuizVotes == 0) 33 else (story.votesA * 100) / totalQuizVotes
                                val percentValB = if (totalQuizVotes == 0) 33 else (story.votesB * 100) / totalQuizVotes
                                val percentValC = if (totalQuizVotes == 0) 34 else (story.votesC * 100) / totalQuizVotes

                                val correctIndex = story.quizCorrectIndex

                                val optionTexts = listOf(story.optionA, story.optionB, story.optionC)
                                val optionPercents = listOf(percentValA, percentValB, percentValC)

                                optionTexts.forEachIndexed { i, text ->
                                    if (text.isNotBlank()) {
                                        if (!voted) {
                                            Button(
                                                onClick = { onVote(i) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                                    .testTag("quiz_opt_$i"),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B243E))
                                            ) {
                                                Text(text, color = Color.White)
                                            }
                                        } else {
                                            // Voted: reveal correction
                                            val isSelected = story.userSelectedOption == i
                                            val isCorrectAnswer = correctIndex == i

                                            val outlineColor = when {
                                                isCorrectAnswer -> Color(0xFF4CAF50) // True Green
                                                isSelected -> Color(0xFFF44336) // Wrong Red
                                                else -> Color.Transparent
                                            }

                                            val prefixText = when {
                                                isCorrectAnswer -> "✅ Correct • "
                                                isSelected -> "❌ Your Pick • "
                                                else -> ""
                                            }

                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = when {
                                                        isCorrectAnswer -> Color(0xFF2E5B30)
                                                        isSelected -> Color(0xFF5B2E2E)
                                                        else -> Color(0xFF3B243E)
                                                    }
                                                ),
                                                border = if (outlineColor != Color.Transparent) BorderStroke(2.dp, outlineColor) else null
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "$prefixText$text",
                                                        fontSize = 13.sp,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = "${optionPercents[i]}%",
                                                        fontSize = 13.sp,
                                                        color = LoveogramLavender,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (voted) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (story.userSelectedOption == correctIndex) "Spot on! You understand connectivity." else "Aww, try another quiz!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (story.userSelectedOption == correctIndex) Color.Green else Color.White
                                    )
                                }
                            }

                            // --- Q&A STICKER INTERACTIVE VIEW ---
                            if (story.storyType == "QA") {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Submit Input Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextField(
                                            value = qaInputText,
                                            onValueChange = { qaInputText = it },
                                            placeholder = { Text("Write personal reply...", fontSize = 12.sp, color = Color.Gray) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("qa_input"),
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = Color(0xFF311535),
                                                unfocusedContainerColor = Color(0xFF311535),
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent,
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            maxLines = 1
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        IconButton(
                                            onClick = {
                                                if (qaInputText.isNotBlank()) {
                                                    onAnswerQa(qaInputText)
                                                    qaInputText = ""
                                                }
                                            },
                                            modifier = Modifier
                                                .testTag("qa_submit_btn")
                                                .background(LoveogramRose, RoundedCornerShape(12.dp))
                                        ) {
                                            Icon(Icons.Default.Send, contentDescription = "Submit Answer", tint = Color.White)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Other Viewer Answers Vertical scroll
                                    Text(
                                        text = "Audience Responses (${story.answersListString.split(";").filter { it.isNotEmpty() }.size}):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LoveogramLavender
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 100.dp)
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        val listAnswers = story.answersListString.split(";").filter { it.isNotBlank() }
                                        if (listAnswers.isEmpty()) {
                                            Text(
                                                "Be the first to speak up! Your response is shared with the creator.",
                                                color = Color.Gray,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        } else {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                listAnswers.reversed().forEach { answer ->
                                                    Card(
                                                        shape = RoundedCornerShape(10.dp),
                                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF3D2541))
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Chat,
                                                                contentDescription = "Answer",
                                                                tint = LoveogramRose,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = answer,
                                                                fontSize = 12.sp,
                                                                color = Color.White
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom HUD of Story (Captions & Reactions quick buttons)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                        )
                    )
                    .padding(24.dp)
                    .navigationBarsPadding()
            ) {
                Column {
                    Text(
                        text = story.caption,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Quick emojis reaction buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("❤️", "🔥", "😂", "😢", "🙌").forEach { emoji ->
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                                        .clickable {
                                            onAnswerQa("Reacted with $emoji")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 20.sp)
                                }
                            }
                        }

                        Text(
                            text = "👁️ ${story.viewersCount + 1}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// Visual Helper for Poll Options Percentage bars
@Composable
fun ResultPercentBar(label: String, percent: Int, isUserSelected: Boolean) {
    val activeGrad = if (isUserSelected) GlowBrush else Brush.linearGradient(listOf(Color(0xFF3A243F), Color(0xFF3A243F)))

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isUserSelected) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "My Pick",
                        tint = LoveogramRose,
                        modifier = Modifier
                            .size(12.dp)
                            .padding(end = 2.dp)
                    )
                }
                Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("$percent%", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(percent.toFloat() / 100f)
                    .background(activeGrad)
            )
        }
    }
}

// Delay spec
fun speedSpec(): AnimationSpec<Float> {
    return tween(durationMillis = 7500, easing = LinearEasing)
}

// ==================== POST COMPONENT & DIALOGS ====================

@Composable
fun PostItemCard(
    post: PostEntity,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCommentClick: () -> Unit,
    onReportClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("post_item_${post.id}"),
        colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Header: User credentials with simple Report drop action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = post.avatarUrl,
                        contentDescription = post.username,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(post.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${post.username} • ${formatDate(post.timestamp)}", color = Color.Gray, fontSize = 11.sp)
                    }
                }

                IconButton(onClick = onReportClick) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = "Flag/Censor Content",
                        tint = Color.Gray
                    )
                }
            }

            // Post content text
            Text(
                text = post.content,
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                lineHeight = 20.sp
            )

            // Post visual image attachment
            if (post.mediaUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(post.mediaUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Post Media",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            // Action row: Like, comment, save
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row {
                    IconButton(onClick = onLikeClick, modifier = Modifier.testTag("post_like_btn_${post.id}")) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (post.isLiked) LoveogramRose else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = post.likesCount.toString(),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(onClick = onCommentClick, modifier = Modifier.testTag("post_comment_btn_${post.id}")) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Comment,
                                contentDescription = "Comment",
                                tint = Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = post.commentsCount.toString(),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(onClick = onSaveClick) {
                    Icon(
                        imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save Post",
                        tint = if (post.isSaved) LoveogramRose else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ==================== CREATE POST DIALOG ====================

@Composable
fun CreatePostDialog(
    viewModel: LoveogramViewModel,
    onDismiss: () -> Unit
) {
    var rawText by remember { mutableStateOf("") }
    var selectedPhotoCategory by remember { mutableStateOf("Rose Flowers") }
    var topicForAiCaption by remember { mutableStateOf("") }

    val aiCaptionResult by viewModel.aiCaptionResult.collectAsState()
    val isGeneratingCaption by viewModel.isGeneratingCaption.collectAsState()

    val photoCategories = listOf(
        "Rose Flowers" to "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?auto=format&fit=crop&w=500&q=80",
        "Romantic Sunset" to "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=500&q=80",
        "Coffee Table" to "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=500&q=80",
        "Book Cafe" to "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=500&q=80",
        "Old Guitar" to "https://images.unsplash.com/photo-1510915361894-db8b60106cb1?auto=format&fit=crop&w=500&q=80"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .testTag("create_post_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "New Loveogram Post",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Post Content textfield
                TextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text("What romance thoughts are clicking today?", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("post_text_field"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1F0F21),
                        unfocusedContainerColor = Color(0xFF1F0F21),
                        focusedIndicatorColor = LoveogramRose,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // --- OPTIONAL INTEGRATED AI CAPTION GENERATOR ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF38153B)),
                    border = BorderStroke(1.dp, LoveogramRose.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Sparkle",
                                tint = Color(0xFFFFCC00),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Magic Caption Assistant",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = LoveogramRose
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextField(
                                value = topicForAiCaption,
                                onValueChange = { topicForAiCaption = it },
                                placeholder = { Text("Caption keyword e.g. 'moonlight date'", fontSize = 11.sp, color = Color.Gray) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFF1F0F21),
                                    unfocusedContainerColor = Color(0xFF1F0F21),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                textStyle = TextStyle(fontSize = 11.sp),
                                shape = RoundedCornerShape(6.dp),
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Button(
                                onClick = { viewModel.generateCaption(topicForAiCaption) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(42.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose)
                            ) {
                                Text("Generate", fontSize = 11.sp)
                            }
                        }

                        if (aiCaptionResult.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    Text(aiCaptionResult, color = Color.LightGray, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            rawText = aiCaptionResult
                                            viewModel.clearCaptionGenerator()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                                        contentPadding = PaddingValues(2.dp),
                                        modifier = Modifier.height(24.dp)
                                    ) {
                                        Text("Use Caption Above", fontSize = 10.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Photo Category selector
                Text(
                    text = "Pick Post Media:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoveogramLavender
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(photoCategories) { category ->
                        val isSelected = selectedPhotoCategory == category.first
                        Box(
                            modifier = Modifier
                                .border(
                                    BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) LoveogramRose else Color.Gray
                                    ),
                                    RoundedCornerShape(8.dp)
                                )
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF28112C))
                                .clickable { selectedPhotoCategory = category.first }
                                .padding(8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AsyncImage(
                                    model = category.second,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(45.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    category.first,
                                    fontSize = 10.sp,
                                    color = if (isSelected) LoveogramRose else Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.Gray)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            val mediaToUse = photoCategories.find { it.first == selectedPhotoCategory }?.second ?: ""
                            viewModel.createPost(rawText, mediaToUse)
                            viewModel.clearCaptionGenerator()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose),
                        enabled = rawText.isNotBlank()
                    ) {
                        Text("Publish Post")
                    }
                }
            }
        }
    }
}

// ==================== COMMENTS LAYOUT ====================

@Composable
fun CommentsDialog(
    viewModel: LoveogramViewModel,
    post: PostEntity,
    onDismiss: () -> Unit
) {
    var rawComment by remember { mutableStateOf("") }
    val comments by viewModel.activeComments.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp)
                .testTag("comments_overlay_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Comments to post",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = post.content,
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 180.dp)
                ) {
                    if (comments.isEmpty()) {
                        Text(
                            "No thoughts posted yet. Add yours below!",
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(comments) { comment ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                ) {
                                    AsyncImage(
                                        model = comment.avatarUrl,
                                        contentDescription = comment.username,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(comment.username, color = LoveogramRose, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(formatDate(comment.timestamp), color = Color.Gray, fontSize = 10.sp)
                                        }
                                        Text(comment.content, color = Color.White, fontSize = 13.sp)
                                    }
                                }
                                HorizontalDivider(color = Color(0xFF331D36), thickness = 0.5.dp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = rawComment,
                        onValueChange = { rawComment = it },
                        placeholder = { Text("What is your perspective?", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_input_box"),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF1F0F21),
                            unfocusedContainerColor = Color(0xFF1F0F21),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            if (rawComment.isNotBlank()) {
                                viewModel.addCommentToPost(post.id, rawComment)
                                rawComment = ""
                            }
                        },
                        modifier = Modifier
                            .testTag("comment_send_btn")
                            .background(LoveogramRose, RoundedCornerShape(12.dp))
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Submit Comment", tint = Color.White)
                    }
                }
            }
        }
    }
}

// ==================== CREATE STORY STICKERS DIALOG ====================

@Composable
fun CreateStoryDialog(
    viewModel: LoveogramViewModel,
    onDismiss: () -> Unit
) {
    var captionText by remember { mutableStateOf("") }
    var storyType by remember { mutableStateOf("NORMAL") } // NORMAL, POLL, QA, QUIZ

    // Stickers custom configurations
    var stickerQuestion by remember { mutableStateOf("") }
    var stickerOptA by remember { mutableStateOf("") }
    var stickerOptB by remember { mutableStateOf("") }
    var stickerOptC by remember { mutableStateOf("") }
    var quizCorrectOption by remember { mutableStateOf(0) }

    var mediaCategory by remember { mutableStateOf("Vibrant Garden") }

    val mediaItems = listOf(
        "Vibrant Garden" to "https://images.unsplash.com/photo-1502082553048-f009c37129b9?auto=format&fit=crop&w=500&q=80",
        "Sparkler Sparkles" to "https://images.unsplash.com/photo-1498837167922-ddd27525d352?auto=format&fit=crop&w=500&q=80",
        "Coffee Steam" to "https://images.unsplash.com/photo-1541167760496-1628856ab772?auto=format&fit=crop&w=500&q=80",
        "Cat Sweetness" to "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=500&q=80"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .testTag("create_story_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Add Beautiful Story Sticker",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Selector tabs for Story Sticker formats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val types = listOf(
                        "NORMAL" to "Standard",
                        "POLL" to "📊 Poll",
                        "QA" to "❓ Q&A",
                        "QUIZ" to "🏆 Quiz"
                    )

                    types.forEach { type ->
                        val isSelected = storyType == type.first
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSelected) LoveogramRose else Color(0xFF1C0D1E),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { storyType = type.first }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type.second,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Conditional fields rendering for stickers
                if (storyType != "NORMAL") {
                    Text(
                        text = "Sticker Question Prompt:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = LoveogramLavender
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextField(
                        value = stickerQuestion,
                        onValueChange = { stickerQuestion = it },
                        placeholder = { Text("What do you want to ask?", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sticker_question_field"),
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (storyType == "POLL") {
                    Text("Poll Choices:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LoveogramLavender)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextField(
                            value = stickerOptA,
                            onValueChange = { stickerOptA = it },
                            placeholder = { Text("Option A", color = Color.Gray) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("poll_opt_a_input"),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        )
                        TextField(
                            value = stickerOptB,
                            onValueChange = { stickerOptB = it },
                            placeholder = { Text("Option B", color = Color.Gray) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("poll_opt_b_input"),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (storyType == "QUIZ") {
                    Text("Quiz Choices & Correct answer Configuration:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LoveogramLavender)
                    Spacer(modifier = Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextField(
                            value = stickerOptA,
                            onValueChange = { stickerOptA = it },
                            placeholder = { Text("Choice 1 (Option A)", color = Color.Gray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_opt_1_input"),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        )
                        TextField(
                            value = stickerOptB,
                            onValueChange = { stickerOptB = it },
                            placeholder = { Text("Choice 2 (Option B)", color = Color.Gray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_opt_2_input"),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        )
                        TextField(
                            value = stickerOptC,
                            onValueChange = { stickerOptC = it },
                            placeholder = { Text("Choice 3 (Option C)", color = Color.Gray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_opt_3_input"),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Mark Correct Choice INDEX:", fontSize = 11.sp, color = LoveogramLavender)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(0 to "A", 1 to "B", 2 to "C").forEach { choice ->
                            val active = quizCorrectOption == choice.first
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (active) Color.Green else Color(0xFF1C0D1E),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { quizCorrectOption = choice.first }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Option ${choice.second}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.Black else Color.White
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // General Caption and Media Layouts
                Text(text = "Story Image Scene / Caption:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LoveogramLavender)
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    value = captionText,
                    onValueChange = { captionText = it },
                    placeholder = { Text("Caption overlay text...", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("story_caption_field"),
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(mediaItems) { media ->
                        val isSel = mediaCategory == media.first
                        Box(
                            modifier = Modifier
                                .border(
                                    BorderStroke(
                                        width = if (isSel) 2.dp else 1.dp,
                                        color = if (isSel) LoveogramRose else Color.Gray
                                    ),
                                    RoundedCornerShape(8.dp)
                                )
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { mediaCategory = media.first }
                                .padding(4.dp)
                        ) {
                            AsyncImage(
                                model = media.second,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss", color = Color.Gray)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            val mediaToUse = mediaItems.find { it.first == mediaCategory }?.second ?: ""
                            viewModel.publishStory(
                                caption = captionText,
                                mediaUrl = mediaToUse,
                                storyType = storyType,
                                question = stickerQuestion,
                                optionA = stickerOptA,
                                optionB = stickerOptB,
                                optionC = stickerOptC,
                                quizCorrectIndex = quizCorrectOption
                            )
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose)
                    ) {
                        Text("Add to Stories")
                    }
                }
            }
        }
    }
}

// ==================== CHAT MESSENGER HUB ====================

@Composable
fun ChatScreen(
    viewModel: LoveogramViewModel,
    chats: List<ChatEntity>
) {
    val selectedChatId by viewModel.selectedChatId.collectAsState()
    val activeMessages by viewModel.activeMessages.collectAsState()
    val aiSuggestionResult by viewModel.aiSuggestionResult.collectAsState()

    if (selectedChatId != null) {
        val targetChat = chats.find { it.id == selectedChatId }
        ChatRoomView(
            chat = targetChat ?: ChatEntity(id = selectedChatId!!, name = "Chat room", avatarUrl = "", type = "PRIVATE"),
            messages = activeMessages,
            aiSuggestionResult = aiSuggestionResult,
            onBackClick = { viewModel.selectChat(null) },
            onSendMessage = { text, mediaType, mediaUrl, replyId, replyText -> 
                viewModel.sendChatMessage(selectedChatId!!, text, mediaType, mediaUrl, replyId, replyText) 
            },
            onGenerateIcebreaker = { name -> viewModel.generateIcebreakerSuggestion(name) },
            onReactMessage = { msgId, emoji -> viewModel.addMessageReaction(msgId, emoji) },
            onReportMessage = { msgId, content ->
                viewModel.reportContentManually(
                    contentId = msgId,
                    contentType = "MESSAGE",
                    reason = "Unsafe language flagged inside chat room.",
                    snippet = content
                )
            }
        )
    } else {
        // Chat room index listing
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Messenger Rooms",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("chats_list"),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(chats) { chat ->
                    Surface(
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectChat(chat.id) }
                            .testTag("chat_item_${chat.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(50.dp)) {
                                AsyncImage(
                                    model = chat.avatarUrl,
                                    contentDescription = chat.name,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )

                                if (chat.type == "AI") {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .background(Color.Yellow, CircleShape)
                                            .border(1.dp, LoveogramDarkBG, CircleShape)
                                            .padding(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "AI Bot",
                                            modifier = Modifier.size(10.dp),
                                            tint = Color.Black
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        chat.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    if (chat.lastTimestamp > 0) {
                                        Text(
                                            formatDate(chat.lastTimestamp),
                                            color = Color.Gray,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (chat.isTyping) "Cupidon is thinking..." else chat.lastMessage,
                                        color = if (chat.isTyping) Color.Green else Color.Gray,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (chat.unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .background(LoveogramRose, CircleShape)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                chat.unreadCount.toString(),
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = Color(0xFF2E1931), thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun ChatRoomView(
    chat: ChatEntity,
    messages: List<ChatMessageEntity>,
    aiSuggestionResult: String,
    onBackClick: () -> Unit,
    onSendMessage: (String, String, String, String?, String?) -> Unit,
    onGenerateIcebreaker: (String) -> Unit,
    onReactMessage: (String, String) -> Unit,
    onReportMessage: (String, String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }
    var replyingToMessage by remember { mutableStateOf<ChatMessageEntity?>(null) }
    var showAttachmentMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("chat_room_view")
    ) {
        // Chat Header
        Surface(color = LoveogramSurface, tonalElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(modifier = Modifier.size(38.dp)) {
                    AsyncImage(
                        model = chat.avatarUrl,
                        contentDescription = chat.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    // Verified/Online status green ring
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.BottomEnd)
                            .background(Color.Green, CircleShape)
                            .border(1.5.dp, LoveogramSurface, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(chat.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        text = if (chat.isTyping) "Cupidon is typing..." else "Loveogram secure room • Online",
                        color = if (chat.isTyping) Color.Green else Color.LightGray,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Suggestion Tray Node (Generates Cupidon conversation advice)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF321736))
                .padding(vertical = 8.dp, horizontal = 12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFFCC00), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cupidon AI Icebreaker Desk Idea:", fontSize = 11.sp, color = LoveogramLavender, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { onGenerateIcebreaker(chat.name) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose)
                    ) {
                        Text("Ask Cupidon", fontSize = 10.sp)
                    }
                }

                if (aiSuggestionResult.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF150917)),
                        border = BorderStroke(1.dp, LoveogramRose.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = aiSuggestionResult,
                                fontSize = 11.sp,
                                color = Color.LightGray,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    val lines = aiSuggestionResult.split("\n").filter { it.isNotBlank() }
                                    if (lines.isNotEmpty()) {
                                        rawText = lines.first().replace(Regex("^\\d+\\.\\s*"), "")
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                            ) {
                                Text("Use suggestion snippet", fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        // Messages scrolling log
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            if (messages.isEmpty()) {
                Text(
                    text = "Establish a safe space. Send a welcoming emoji!",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center),
                    fontSize = 12.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        val isMe = msg.senderId == "user_me"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                        ) {
                            if (!isMe) {
                                AsyncImage(
                                    model = msg.senderAvatar,
                                    contentDescription = msg.senderName,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isMe) LoveogramRose else Color(0xFF2E1C31)
                                    ),
                                    modifier = Modifier.widthIn(max = 260.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        // Render reply context if available
                                        if (msg.isReplyToId != null && !msg.replyText.isNullOrBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(bottom = 6.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.White.copy(alpha = 0.12f))
                                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    .fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Replying to: " + msg.replyText,
                                                    color = Color.LightGray,
                                                    fontSize = 10.sp,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        if (msg.isFlagged) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Warning, contentDescription = "Unsafe", tint = Color.Red, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    "[Content Flagged by Assistant Security]",
                                                    color = Color.Red,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        } else if (msg.mediaType == "IMAGE" && msg.mediaUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = msg.mediaUrl,
                                                contentDescription = "Shared Photo",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(160.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                            if (msg.content.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(msg.content, color = Color.White, fontSize = 13.sp)
                                            }
                                        } else if (msg.mediaType == "VOICE") {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            ) {
                                                var isAudioPlaying by remember { mutableStateOf(false) }
                                                IconButton(
                                                    onClick = { isAudioPlaying = !isAudioPlaying },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                        contentDescription = "Play/pause voice note",
                                                        tint = if (isMe) Color.White else LoveogramRose,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(6.dp))

                                                // Dynamic waveform bars
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    val barCount = 12
                                                    for (i in 0 until barCount) {
                                                        val barHeight = if (isAudioPlaying) {
                                                            listOf(18, 28, 12, 22, 10, 24, 14, 16, 20, 12, 18, 10)[i % 12]
                                                        } else {
                                                            listOf(12, 18, 24, 15, 8, 20, 28, 14, 10, 22, 16, 12)[i % 12]
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .width(3.dp)
                                                                .height(barHeight.dp)
                                                                .background(
                                                                    if (isAudioPlaying) {
                                                                        if (isMe) Color.White else LoveogramRose
                                                                    } else {
                                                                        if (isMe) Color.White.copy(alpha = 0.6f) else Color.Gray
                                                                    }
                                                                )
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(6.dp))

                                                Text(
                                                    text = "0:08",
                                                    fontSize = 10.sp,
                                                    color = if (isMe) Color.White.copy(alpha = 0.8f) else Color.Gray
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = msg.content,
                                                color = Color.White,
                                                fontSize = 13.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                formatTime(msg.timestamp),
                                                fontSize = 9.sp,
                                                color = Color.LightGray
                                            )
                                            if (isMe) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Done,
                                                    contentDescription = "Read",
                                                    tint = if (msg.isRead) Color(0xFFBAC3FF) else Color.LightGray.copy(alpha = 0.5f),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Interactive reactions row
                                Row(
                                    modifier = Modifier.padding(top = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (msg.reactions.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF3F1F44), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(msg.reactions, fontSize = 10.sp)
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }

                                    // Quick emoji reaction trigger
                                    listOf("❤️", "👍", "🔥").forEach { emoji ->
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 2.dp)
                                                .clickable { onReactMessage(msg.id, emoji) }
                                        ) {
                                            Text(emoji, fontSize = 11.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Interactive reply trigger
                                    Icon(
                                        imageVector = Icons.Default.Reply,
                                        contentDescription = "Reply to message",
                                        tint = Color.Gray,
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clickable { replyingToMessage = msg }
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Block manual report
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = "Report message",
                                        tint = Color.DarkGray,
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clickable { onReportMessage(msg.id, msg.content) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Replying context bar
        if (replyingToMessage != null) {
            Surface(
                color = Color(0xFF231026),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, LoveogramRose.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Reply,
                            contentDescription = null,
                            tint = LoveogramRose,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Replying to ${replyingToMessage?.senderName}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = LoveogramRose
                            )
                            Text(
                                text = replyingToMessage?.content ?: "",
                                fontSize = 11.sp,
                                color = Color.LightGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = { replyingToMessage = null },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel reply",
                            tint = Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Attachments Panel Tray
        if (showAttachmentMenu) {
            Surface(
                color = LoveogramSurface,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, Color(0xFF3B243E))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Option 1: Share Romantic Unsplash Image
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                val imageUrls = listOf(
                                    "https://images.unsplash.com/photo-1518199266791-5375a83190b7?auto=format&fit=crop&w=500&q=80",
                                    "https://images.unsplash.com/photo-1516589178581-6cd7833ae3b2?auto=format&fit=crop&w=500&q=80",
                                    "https://images.unsplash.com/photo-1513151233558-d860c5398176?auto=format&fit=crop&w=500&q=80"
                                )
                                val randomImage = imageUrls.random()
                                onSendMessage(
                                    "Shared a romantic view 💖☕",
                                    "IMAGE",
                                    randomImage,
                                    replyingToMessage?.id,
                                    replyingToMessage?.content
                                )
                                replyingToMessage = null
                                showAttachmentMenu = false
                            }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Share Photo",
                            tint = LoveogramRose,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Share Photo", fontSize = 11.sp, color = Color.White)
                    }

                    // Option 2: Share Voice Note
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                onSendMessage(
                                    "🎙️ Voice Note (0:08)",
                                    "VOICE",
                                    "https://example.com/mock_voice.mp3",
                                    replyingToMessage?.id,
                                    replyingToMessage?.content
                                )
                                replyingToMessage = null
                                showAttachmentMenu = false
                            }
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Send Voice Note",
                            tint = LoveogramLavender,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Voice Note", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }

        // Chat Input box
        Surface(color = LoveogramSurface, tonalElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showAttachmentMenu = !showAttachmentMenu },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (showAttachmentMenu) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = "Attach media",
                        tint = LoveogramLavender
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                TextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text("Compose romantic thought...", color = Color.Gray, fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF150917),
                        unfocusedContainerColor = Color(0xFF150917),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 2
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (rawText.isNotBlank()) {
                            onSendMessage(rawText, "TEXT", "", replyingToMessage?.id, replyingToMessage?.content)
                            rawText = ""
                            replyingToMessage = null
                        }
                    },
                    modifier = Modifier
                        .testTag("chat_send_button")
                        .size(46.dp)
                        .background(LoveogramRose, CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

// ==================== COMMUNITIES SCREEN ====================

@Composable
fun CommunitiesScreen(
    viewModel: LoveogramViewModel,
    communities: List<CommunityEntity>,
    onCreateCommunityClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Community Circles",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Button(
                onClick = onCreateCommunityClick,
                colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("Start Circle")
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("communities_scroll"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(communities) { community ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
                    border = BorderStroke(1.dp, Color(0xFF331637))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = community.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            // Tag Category
                            Box(
                                modifier = Modifier
                                    .background(LoveogramRose.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(community.category, fontSize = 10.sp, color = LoveogramRose, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = community.description,
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "👥 ${community.memberCount} members",
                                color = LoveogramLavender,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                onClick = { viewModel.toggleJoinCommunity(community.id, !community.isJoined) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (community.isJoined) Color.DarkGray else LoveogramRose
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(
                                    text = if (community.isJoined) "Leave Circle" else "Join Circle",
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateCommunityDialog(
    viewModel: LoveogramViewModel,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Dating Advice") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Start Relationship Circle", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                
                Spacer(modifier = Modifier.height(12.dp))

                TextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Circle name (e.g., 'Love Poetry' 📖)", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(10.dp))

                TextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = { Text("What are the conversations guidelines?", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF1F0F21), unfocusedContainerColor = Color(0xFF1F0F21), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Focus Category:", fontSize = 12.sp, color = LoveogramLavender)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Literature", "Dating Advice", "Travel").forEach { cat ->
                        val isSel = category == cat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSel) LoveogramRose else Color(0xFF1C0D1E),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { category = cat }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat, fontSize = 10.sp, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            viewModel.createCommunity(title, desc, category)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose),
                        enabled = title.isNotBlank()
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}

// ==================== EXPLORE SCREEN ====================

// ==================== EXPLORE SCREEN & AI RECOMMENDER HUB ====================

fun deriveCategoryLocal(content: String): String {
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

@Composable
fun PersonaAffinityBoard(affinity: Map<String, Int>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E0B20)),
        border = BorderStroke(1.dp, Color(0xFF3B1A3C))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Your Aura Profile",
                fontSize = 13.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Your interactions shape your cosmic recommendations in real-time.",
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 10.dp)
            )
            
            if (affinity.isEmpty()) {
                Text(
                    text = "Your aura is waiting for magic. Like or comment on diaries, melodies, or letters to tune your recommendations! ✨",
                    fontSize = 11.sp,
                    color = Color(0xFFFF2D7F),
                    fontStyle = FontStyle.Italic
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    affinity.entries.sortedByDescending { it.value }.forEach { (category, score) ->
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF301533), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFFF2D7F).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = category,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "+$score pts",
                                    fontSize = 10.sp,
                                    color = Color(0xFFFF2D7F),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CosmicSparkBoard(
    insight: String,
    isLoading: Boolean,
    onSparkClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF281329)),
        border = BorderStroke(1.dp, Color(0xFF531E56))
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF281329), Color(0xFF3F1941))
                    )
                )
                .padding(14.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Cosmic matchmaker advice",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Cupidon's AI Cosmic Advice",
                        fontSize = 13.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = insight,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 16.sp,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Button(
                    onClick = onSparkClick,
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF2D7F),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.align(Alignment.End),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = Color.White,
                                strokeWidth = 1.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = if (isLoading) "Aligning Cosmic Waves..." else "Spark Advice",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendedLoversShelf(
    users: List<UserEntity>,
    onFollowClick: (String, Boolean) -> Unit,
    onHideClick: (String) -> Unit
) {
    if (users.isEmpty()) return
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "Suggested Profiles matching your Aura ✨",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            users.forEach { user ->
                Card(
                    modifier = Modifier
                        .width(160.dp)
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1431)),
                    border = BorderStroke(1.dp, Color(0xFF4A1F52))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            IconButton(
                                onClick = { onHideClick(user.id) },
                                modifier = Modifier
                                    .size(24.dp)
                                    .align(Alignment.TopEnd)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Not Interested",
                                    tint = Color.White.copy(alpha = 0.45f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = user.displayName,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color(0xFFFF2D7F), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = user.displayName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "@${user.username}",
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.5f),
                            maxLines = 1
                        )
                        Text(
                            text = "${user.followersCount} followers",
                            fontSize = 9.sp,
                            color = Color(0xFFFF2D7F),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(2.dp))
                        
                        Button(
                            onClick = { onFollowClick(user.id, !user.isFollowing) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (user.isFollowing) Color(0xFF421E47) else Color(0xFFFF2D7F)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                        ) {
                            Text(
                                text = if (user.isFollowing) "Following" else "Follow",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendedCommunitiesShelf(
    communities: List<CommunityEntity>,
    onJoinClick: (String, Boolean) -> Unit,
    onHideClick: (String) -> Unit
) {
    if (communities.isEmpty()) return
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "Sanctuaries Aligning with Your Aura 🌌",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            communities.forEach { comm ->
                Card(
                    modifier = Modifier
                        .width(200.dp)
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1B36)),
                    border = BorderStroke(1.dp, Color(0xFF2C2C54))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF321736), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = comm.category,
                                    fontSize = 8.sp,
                                    color = Color(0xFFFF2D7F),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            IconButton(
                                onClick = { onHideClick(comm.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Not Interested",
                                    tint = Color.White.copy(alpha = 0.45f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = comm.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        Spacer(modifier = Modifier.height(2.dp))
                        
                        Text(
                            text = comm.description,
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.height(26.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${comm.memberCount} members",
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                            
                            Button(
                                onClick = { onJoinClick(comm.id, !comm.isJoined) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (comm.isJoined) Color(0xFF2C2C54) else Color(0xFFFF2D7F)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Text(
                                    text = if (comm.isJoined) "Joined" else "Join",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendedPostCard(
    post: PostEntity,
    category: String,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCommentClick: () -> Unit,
    onHideClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF26122B)),
        border = BorderStroke(1.dp, Color(0xFF4A1A4E))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFF2D7F),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Suggested Match in $category",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF2D7F)
                    )
                }
                
                IconButton(
                    onClick = onHideClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Not Interested",
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = post.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Column {
                    Text(
                        text = post.displayName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "@${post.username}",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = post.content,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f),
                lineHeight = 16.sp
            )
            
            if (post.mediaUrl.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = post.mediaUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.clickable { onLikeClick() },
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLiked) Color(0xFFFF2D7F) else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = post.likesCount.toString(),
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                    
                    Row(
                        modifier = Modifier.clickable { onCommentClick() },
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Comment,
                            contentDescription = "Comment",
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = post.commentsCount.toString(),
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
                
                IconButton(
                    onClick = onSaveClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (post.isSaved) Color(0xFFFFB300) else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ExploreScreen(
    viewModel: LoveogramViewModel,
    posts: List<PostEntity>
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredPosts = posts.filter {
        it.content.lowercase().contains(searchQuery.lowercase()) ||
                it.username.lowercase().contains(searchQuery.lowercase())
    }

    val recommendedPosts by viewModel.recommendedPosts.collectAsState()
    val recommendedUsers by viewModel.recommendedUsers.collectAsState()
    val recommendedCommunities by viewModel.recommendedCommunities.collectAsState()
    val userAffinityScores by viewModel.userAffinityScores.collectAsState()
    val aiRecommendationInsight by viewModel.aiRecommendationInsight.collectAsState()
    val isRefreshingInsight by viewModel.isRefreshingInsight.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Discover Connections",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
        )

        // Search Bar
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search hashtags, users, prompts (e.g. #sunset)...", color = Color.Gray) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("explore_search_bar"),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = LoveogramSurface,
                unfocusedContainerColor = LoveogramSurface,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("explore_scroll"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("#cupidonAI", "#loversCafe", "#parisDawn", "#relationshipQuiz").forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF321736), RoundedCornerShape(12.dp))
                                .clickable { searchQuery = tag }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(tag, fontSize = 11.sp, color = LoveogramRose, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (searchQuery.isNotEmpty()) {
                if (filteredPosts.isEmpty()) {
                    item {
                        EmptyStatePlaceholder(
                            icon = Icons.Default.Search,
                            title = "No matches with '$searchQuery'",
                            subtitle = "Try adjusting your hashtag queries or typing a sweet keyword."
                        )
                    }
                } else {
                    items(filteredPosts) { post ->
                        PostItemCard(
                            post = post,
                            onLikeClick = { viewModel.toggleLikePost(post.id, !post.isLiked) },
                            onSaveClick = { viewModel.toggleSavePost(post.id, !post.isSaved) },
                            onCommentClick = { viewModel.selectPostForComments(post) },
                            onReportClick = {
                                viewModel.reportContentManually(
                                    contentId = post.id,
                                    contentType = "POST",
                                    reason = "User flagged on explore screen.",
                                    snippet = post.content
                                )
                            }
                        )
                    }
                }
            } else {
                // Empty search query -> Show premium custom AI recommender hub boards!
                item {
                    PersonaAffinityBoard(affinity = userAffinityScores)
                }

                item {
                    CosmicSparkBoard(
                        insight = aiRecommendationInsight,
                        isLoading = isRefreshingInsight,
                        onSparkClick = { viewModel.generateAiRecommendationInsight() }
                    )
                }

                item {
                    RecommendedLoversShelf(
                        users = recommendedUsers,
                        onFollowClick = { uid, isF -> viewModel.toggleFollowUser(uid, isF) },
                        onHideClick = { uid -> viewModel.markNotInterested(uid, "USER") }
                    )
                }

                item {
                    RecommendedCommunitiesShelf(
                        communities = recommendedCommunities,
                        onJoinClick = { cid, isJ -> viewModel.toggleJoinCommunity(cid, isJ) },
                        onHideClick = { cid -> viewModel.markNotInterested(cid, "COMMUNITY") }
                    )
                }

                if (recommendedPosts.isNotEmpty()) {
                    item {
                        Text(
                            text = "Cosmic Matches Curated For You ✨",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                        )
                    }

                    items(recommendedPosts) { post ->
                        val cat = deriveCategoryLocal(post.content)
                        // Trigger view tracking on display
                        DisposableEffect(post.id) {
                            viewModel.trackViewPost(post.id)
                            onDispose {}
                        }
                        RecommendedPostCard(
                            post = post,
                            category = cat,
                            onLikeClick = { viewModel.toggleLikePost(post.id, !post.isLiked) },
                            onSaveClick = { viewModel.toggleSavePost(post.id, !post.isSaved) },
                            onCommentClick = { viewModel.selectPostForComments(post) },
                            onHideClick = { viewModel.markNotInterested(post.id, "POST") }
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "Trending Diaries ✨",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                        )
                    }
                    items(posts.take(5)) { post ->
                        PostItemCard(
                            post = post,
                            onLikeClick = { viewModel.toggleLikePost(post.id, !post.isLiked) },
                            onSaveClick = { viewModel.toggleSavePost(post.id, !post.isSaved) },
                            onCommentClick = { viewModel.selectPostForComments(post) },
                            onReportClick = {
                                viewModel.reportContentManually(
                                    contentId = post.id,
                                    contentType = "POST",
                                    reason = "Flagged on custom trending explore",
                                    snippet = post.content
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

// ==================== MY PROFILE SCREEN ====================

@Composable
fun ProfileScreen(
    viewModel: LoveogramViewModel,
    currentUser: UserEntity?
) {
    var showEditProfile by remember { mutableStateOf(false) }

    if (currentUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = LoveogramRose)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            // Profile Card Header with gradients
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(GlowBrush)
            ) {
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.BottomStart)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = currentUser.avatarUrl,
                            contentDescription = currentUser.username,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                currentUser.displayName,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                            Text(
                                currentUser.username,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Followers stats row
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LoveogramSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem(count = currentUser.followersCount.toString(), label = "Followers")
                        ProfileStatItem(count = currentUser.followingCount.toString(), label = "Following")
                        ProfileStatItem(count = "Online", label = "Status", countColor = Color.Green)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bio Description section
                Text("My Biography", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LoveogramRose)
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
                    border = BorderStroke(1.dp, Color(0xFF3E1E41))
                ) {
                    Text(
                        text = currentUser.bio,
                        modifier = Modifier.padding(14.dp),
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { showEditProfile = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("customize_profile_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Customize Profile Card")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { viewModel.signOut() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_session_btn"),
                    border = BorderStroke(1.5.dp, Color.Red.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Sign out", tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out Session", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showEditProfile && currentUser != null) {
        EditProfileDialog(
            viewModel = viewModel,
            user = currentUser,
            onDismiss = { showEditProfile = false }
        )
    }
}

@Composable
fun ProfileStatItem(count: String, label: String, countColor: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, color = countColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun EditProfileDialog(
    viewModel: LoveogramViewModel,
    user: UserEntity,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(user.displayName) }
    var bioText by remember { mutableStateOf(user.bio) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Customize Profile Card", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                TextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Display name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                TextField(
                    value = bioText,
                    onValueChange = { bioText = it },
                    placeholder = { Text("Bio description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            viewModel.updateMyProfile(name, bioText, user.avatarUrl)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

// ==================== ADMIN SYSTEM FOR MODERATION ====================

@Composable
fun AdminDashboard(
    viewModel: LoveogramViewModel,
    reports: List<ReportEntity>
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "AI Safety Moderation Panel",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(16.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF28112C))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = Color.Green,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Loveogram Security Center", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        "Flagged logs count: ${reports.size}. Standard AI agent filters run auto spam/hate block scans.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (reports.isEmpty()) {
            EmptyStatePlaceholder(
                icon = Icons.Default.CheckCircle,
                title = "All clean!",
                subtitle = "No items flagged for content review. AI Safety has full control."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("admin_reports_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(reports) { report ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
                        border = BorderStroke(1.dp, if (report.status == "PENDING") Color.Yellow.copy(alpha = 0.5f) else Color.DarkGray)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${report.contentType} REPORT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (report.contentType == "MESSAGE") Color.Yellow else LoveogramRose,
                                    letterSpacing = 1.1.sp
                                )

                                Text(
                                    text = report.status,
                                    fontSize = 10.sp,
                                    color = if (report.status == "PENDING") Color.Yellow else Color.Green,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Flags: ${report.reportReason}",
                                fontSize = 12.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Snippet: \"${report.itemSnippet}\"",
                                fontSize = 12.sp,
                                color = Color.LightGray,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (report.status == "PENDING") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.handleReportAction(
                                                reportId = report.id,
                                                approved = false,
                                                contentId = report.contentId,
                                                contentType = report.contentType
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Dismiss", fontSize = 10.sp)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            viewModel.handleReportAction(
                                                reportId = report.id,
                                                approved = true,
                                                contentId = report.contentId,
                                                contentType = report.contentType
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Censor / Ban Item", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== TIME FORMATTING HELPERS ====================

fun formatDate(timestamp: Long): String {
    return try {
        val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) {
        "Just now"
    }
}

fun formatTime(timestamp: Long): String {
    return try {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) {
        ""
    }
}

// ==================== AUTHENTICATION SCREEN (FIREBASE) ====================

@Composable
fun AuthScreen(
    viewModel: LoveogramViewModel,
    onAuthSuccess: () -> Unit
) {
    var isSignUpMode by remember { mutableStateOf(false) }
    
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") } // Simulated/Required for firebase auth password
    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    
    val predefinedAvatars = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80"
    )
    var selectedAvatarUrl by remember { mutableStateOf(predefinedAvatars[0]) }

    val authError by viewModel.authError.collectAsState()
    val isAuthLoading by viewModel.isAuthLoading.collectAsState()
    val isSimulatedMode = viewModel.isAuthSimulationMode()

    var showInfoDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LoveogramDarkBG)
            .testTag("auth_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // Brand Header Centered with subtle glowing shadow
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2C102F))
                    .border(2.dp, LoveogramRose, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💖",
                    fontSize = 42.sp,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Loveogram",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )

            Text(
                text = "Where Authentic Connections Blossom",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Material 3 Custom Segmented/Tab Row Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(LoveogramSurface)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(21.dp))
                        .background(if (!isSignUpMode) LoveogramRose else Color.Transparent)
                        .clickable { isSignUpMode = false }
                        .testTag("tab_signin"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign In",
                        color = if (!isSignUpMode) Color.White else Color.White.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(21.dp))
                        .background(if (isSignUpMode) LoveogramRose else Color.Transparent)
                        .clickable { isSignUpMode = true }
                        .testTag("tab_signup"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Create Account",
                        color = if (isSignUpMode) Color.White else Color.White.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Auth Dialog Card container
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LoveogramSurface),
                border = BorderStroke(1.dp, Color(0xFF3B1A3D)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isSimulatedMode) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { showInfoDialog = true },
                            color = LoveogramRose.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LoveogramRose.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Info",
                                    tint = LoveogramRose,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Offline local database simulation mode active",
                                    color = LoveogramRose,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Email field
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LoveogramLavender,
                            unfocusedBorderColor = Color(0xFF3B1A3D),
                            focusedLabelColor = LoveogramLavender,
                            unfocusedLabelColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = LoveogramRose) }
                    )

                    if (isSignUpMode) {
                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom Display Username
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = if (it.startsWith("@")) it else "@$it" },
                            label = { Text("Aesthetic @username", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LoveogramLavender,
                                unfocusedBorderColor = Color(0xFF3B1A3D),
                                focusedLabelColor = LoveogramLavender,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null, tint = LoveogramRose) }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Full Display Name
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Romantic Display Name", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LoveogramLavender,
                                unfocusedBorderColor = Color(0xFF3B1A3D),
                                focusedLabelColor = LoveogramLavender,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("display_name_input"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = LoveogramRose) }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom Bio
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Poetic Introduction Bio", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LoveogramLavender,
                                unfocusedBorderColor = Color(0xFF3B1A3D),
                                focusedLabelColor = LoveogramLavender,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .testTag("bio_input"),
                            maxLines = 3,
                            leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = LoveogramRose) }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Avatar Picker Label
                        Text(
                            text = "Choose Your Avatar Profile",
                            color = LoveogramLavender,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            predefinedAvatars.forEach { url ->
                                val isSelected = selectedAvatarUrl == url
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Avatar Choice",
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) LoveogramLavender else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedAvatarUrl = url },
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (authError != null) {
                        Text(
                            text = authError!!,
                            color = Color.Red,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Sign actions trigger
                    if (isAuthLoading) {
                        CircularProgressIndicator(
                            color = LoveogramRose,
                            modifier = Modifier.size(36.dp)
                        )
                    } else {
                        Button(
                            onClick = {
                                if (email.isBlank() || !email.contains("@")) {
                                    return@Button
                                }
                                if (isSignUpMode) {
                                    val uName = if (username.isBlank()) "@romantic" else username
                                    val dName = if (displayName.isBlank()) "Sweet Soul" else displayName
                                    val finalBio = if (bio.isBlank()) "Exploring love frames on Loveogram 💖" else bio
                                    viewModel.signUp(
                                        email = email,
                                        username = uName,
                                        displayName = dName,
                                        bio = finalBio,
                                        avatarUrl = selectedAvatarUrl,
                                        onSuccess = onAuthSuccess
                                    )
                                } else {
                                    viewModel.signIn(email, onAuthSuccess)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_auth_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = LoveogramRose),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Text(
                                text = if (isSignUpMode) "Begin Love Odyssey ✨" else "Enter Dream hub 💫",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    if (!isSignUpMode && isSimulatedMode) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "💡 Tap 'Enter Dream hub' with any simulated email or use template: bella@loveogram.app",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text("Firebase Authentication Setup Info", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Loveogram is fully configured with modular sign-in and sign-up architecture backing standard Firebase Auth. When google-services.json is configured, it establishes secure live Firebase sessions.\n\nWithout configured Firebase resources, it uses real local Room DBMS simulation so you can freely register multiple accounts, write custom profiles, and toggle between simulated user streams completely offline!",
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Understood", color = LoveogramRose)
                }
            },
            containerColor = LoveogramSurface,
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.8f)
        )
    }
}

