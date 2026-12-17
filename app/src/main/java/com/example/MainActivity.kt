package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.FeedPostItem
import com.example.data.ReelItem
import com.example.data.TunisGramRepository
import com.example.ui.TunisGramData
import com.example.ui.TunisGramViewModel
import com.example.ui.UiState
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.EditPostDialog
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.LiquidGlassSettingsSheet
import com.example.ui.components.PostDetailDialog
import com.example.ui.components.StoryViewerDialog
import com.example.ui.components.VerificationSubscriptionSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateMode
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.DirectMessagesScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.theme.AccountModePrefs
import com.example.ui.theme.AccountModeSettings
import com.example.ui.theme.AppColorTheme
import com.example.ui.theme.AppIconPrefs
import com.example.ui.theme.AppIconStyle
import com.example.ui.theme.AppThemePrefs
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassPrefs
import com.example.ui.theme.LiquidGlassSettings
import com.example.ui.theme.LocalAccountModeSettings
import com.example.ui.theme.LocalAppColorTheme
import com.example.ui.theme.LocalAppIconStyle
import com.example.ui.theme.LocalLiquidGlassSettings
import com.example.ui.theme.TunisGramTheme
import com.example.ui.theme.liquidGlassSurface
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TunisGramAppRoot()
        }
    }
}

private enum class AppTab(
    val routeId: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    FEED("feed", R.string.nav_feed, Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("explore", R.string.nav_explore, Icons.Filled.Explore, Icons.Outlined.Explore),
    CREATE("create", R.string.nav_create, Icons.Filled.AddBox, Icons.Outlined.AddBox),
    REELS("reels", R.string.nav_reels, Icons.Filled.Movie, Icons.Outlined.Movie),
    PROFILE("profile", R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
private fun TunisGramAppRoot() {
    val context = LocalContext.current
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var glassSettings by remember { mutableStateOf(LiquidGlassPrefs.load(context)) }
    val updateGlassSettings: (LiquidGlassSettings) -> Unit = { updated ->
        glassSettings = updated
        LiquidGlassPrefs.save(context, updated)
    }

    var appColorTheme by remember { mutableStateOf(AppThemePrefs.load(context)) }
    val updateAppColorTheme: (AppColorTheme) -> Unit = { updated ->
        appColorTheme = updated
        AppThemePrefs.save(context, updated)
    }

    var appIconStyle by remember { mutableStateOf(AppIconPrefs.load(context)) }
    val updateAppIconStyle: (AppIconStyle) -> Unit = { updated ->
        appIconStyle = updated
        AppIconPrefs.saveAndApply(context, updated)
    }

    var accountMode by remember { mutableStateOf(AccountModePrefs.load(context)) }
    val updateAccountMode: (AccountModeSettings) -> Unit = { updated ->
        accountMode = updated
        AccountModePrefs.save(context, updated)
    }

    TunisGramTheme(appColorTheme = appColorTheme) {
        CompositionLocalProvider(
            LocalLiquidGlassSettings provides glassSettings,
            LocalAppColorTheme provides appColorTheme,
            LocalAppIconStyle provides appIconStyle,
            LocalAccountModeSettings provides accountMode
        ) {
            val user = currentUser
            if (user == null) {
                AuthScreen(onAuthSuccess = { /* AuthStateListener updates currentUser reactively */ })
            } else {
                val uid = user.uid
                val displayName = user.displayName ?: "Tunis Explorer"
                val emailPrefix = user.email?.substringBefore("@") ?: "tunis.explorer"
                key(uid) {
                    AuthenticatedTunisGramShell(
                        currentUserId = uid,
                        initialDisplayName = displayName,
                        initialEmailPrefix = emailPrefix,
                        glassSettings = glassSettings,
                        appColorTheme = appColorTheme,
                        appIconStyle = appIconStyle,
                        accountMode = accountMode,
                        onUpdateGlassSettings = updateGlassSettings,
                        onUpdateAppColorTheme = updateAppColorTheme,
                        onUpdateAppIconStyle = updateAppIconStyle,
                        onUpdateAccountMode = updateAccountMode
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedTunisGramShell(
    currentUserId: String,
    initialDisplayName: String,
    initialEmailPrefix: String,
    glassSettings: LiquidGlassSettings,
    appColorTheme: AppColorTheme,
    appIconStyle: AppIconStyle,
    accountMode: AccountModeSettings,
    onUpdateGlassSettings: (LiquidGlassSettings) -> Unit,
    onUpdateAppColorTheme: (AppColorTheme) -> Unit,
    onUpdateAppIconStyle: (AppIconStyle) -> Unit,
    onUpdateAccountMode: (AccountModeSettings) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: TunisGramViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TunisGramViewModel(
                    repository = TunisGramRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialEmailPrefix = initialEmailPrefix
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    var currentTab by remember { mutableStateOf(AppTab.FEED) }
    var createMode by remember { mutableStateOf(CreateMode.POST) }
    var selectedReelId by remember { mutableStateOf<String?>(null) }
    var activeStoryIndex by remember { mutableStateOf<Int?>(null) }
    var commentsTargetId by remember { mutableStateOf<String?>(null) }
    var detailPostId by remember { mutableStateOf<String?>(null) }
    var editingPost by remember { mutableStateOf<FeedPostItem?>(null) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showGlassSettingsSheet by remember { mutableStateOf(false) }
    var showVerificationSheet by remember { mutableStateOf(false) }
    var showDirectMessages by remember { mutableStateOf(false) }

    // Return to Feed when pressing system back from secondary tabs
    BackHandler(enabled = currentTab != AppTab.FEED && !showDirectMessages) {
        currentTab = AppTab.FEED
    }

    val successData = (uiState as? UiState.Success)?.data
    if (showDirectMessages && successData != null) {
        DirectMessagesScreen(
            profile = successData.profile,
            contacts = successData.dmContacts,
            messagesByHandle = successData.messagesByHandle,
            onSendMessage = { handle, name, text ->
                viewModel.sendDirectMessage(handle, name, text)
            },
            onDeleteMessage = { msgId ->
                viewModel.deleteDirectMessage(msgId)
            },
            onBack = { showDirectMessages = false }
        )
        return
    }

    LiquidGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 720.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(bottom = if (!useNavRail && glassSettings.enabled) 76.dp else 0.dp)
                    )
                },
                bottomBar = {
                    if (!useNavRail && !glassSettings.enabled) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab == AppTab.CREATE) createMode = CreateMode.POST
                                        if (tab == AppTab.REELS) selectedReelId = null
                                        currentTab = tab
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag("nav_tab_${tab.routeId}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface.copy(
                                    alpha = if (glassSettings.enabled) 0.72f else 1f
                                ),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            if (tab == AppTab.CREATE) createMode = CreateMode.POST
                                            if (tab == AppTab.REELS) selectedReelId = null
                                            currentTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        modifier = Modifier.testTag("nav_rail_${tab.routeId}")
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            when (val state = uiState) {
                                is UiState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }

                                is UiState.Error -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "Unable to load TunisGram",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = state.message,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                is UiState.Success -> {
                                    TunisGramMainContent(
                                        data = state.data,
                                        currentTab = currentTab,
                                        createMode = createMode,
                                        selectedReelId = selectedReelId,
                                        isBusy = isBusy,
                                        onStoryClicked = { activeStoryIndex = it },
                                        onAddStoryClicked = {
                                            createMode = CreateMode.STORY
                                            currentTab = AppTab.CREATE
                                        },
                                        onOpenGlassSettings = { showGlassSettingsSheet = true },
                                        onOpenMessages = { showDirectMessages = true },
                                        onUpdateGlassSettings = onUpdateGlassSettings,
                                        onToggleLike = { viewModel.toggleLike(it) },
                                        onToggleSave = { viewModel.toggleSave(it) },
                                        onOpenComments = { commentsTargetId = it.id },
                                        onOpenPostDetail = { detailPostId = it.id },
                                        onEditPost = { editingPost = it },
                                        onDeletePost = { viewModel.deletePost(it.id) },
                                        onToggleReelLike = { viewModel.toggleReelLike(it) },
                                        onToggleReelSave = { viewModel.toggleReelSave(it) },
                                        onOpenReelComments = { commentsTargetId = it.id },
                                        onCreateReel = {
                                            createMode = CreateMode.REEL
                                            currentTab = AppTab.CREATE
                                        },
                                        onDeleteReel = { viewModel.deleteReel(it.id) },
                                        onOpenReelInPlayer = { reel ->
                                            selectedReelId = reel.id
                                            currentTab = AppTab.REELS
                                        },
                                        onPublishPost = { location, area, caption, preset, localPath, filter ->
                                            viewModel.publishPost(
                                                location = location,
                                                neighborhoodTag = area,
                                                caption = caption,
                                                imagePreset = preset,
                                                localImagePath = localPath,
                                                filter = filter,
                                                onPublished = { currentTab = AppTab.FEED }
                                            )
                                        },
                                        onPublishStory = { location, caption, preset, localPath, filter ->
                                            viewModel.publishStory(
                                                location = location,
                                                caption = caption,
                                                imagePreset = preset,
                                                localImagePath = localPath,
                                                filter = filter,
                                                onPublished = {
                                                    createMode = CreateMode.POST
                                                    currentTab = AppTab.FEED
                                                }
                                            )
                                        },
                                        onPublishReel = { location, area, caption, audio, preset, localPath, isVideo, filter ->
                                            viewModel.publishReel(
                                                location = location,
                                                neighborhoodTag = area,
                                                caption = caption,
                                                audioTitle = audio,
                                                imagePreset = preset,
                                                localMediaPath = localPath,
                                                isVideo = isVideo,
                                                filter = filter,
                                                onPublished = {
                                                    createMode = CreateMode.POST
                                                    selectedReelId = null
                                                    currentTab = AppTab.REELS
                                                }
                                            )
                                        },
                                        onEditProfile = { showEditProfileDialog = true },
                                        onOpenVerificationSheet = { showVerificationSheet = true },
                                        onCreateFirstPost = {
                                            createMode = CreateMode.POST
                                            currentTab = AppTab.CREATE
                                        },
                                        onSignOut = {
                                            signOutUser(credentialManager, scope)
                                        }
                                    )

                                    // Overlays & Modal Sheets
                                    activeStoryIndex?.let { index ->
                                        StoryViewerDialog(
                                            stories = state.data.stories,
                                            initialIndex = index,
                                            onDeleteStory = { storyId ->
                                                viewModel.deleteStory(storyId) {
                                                    activeStoryIndex = null
                                                }
                                            },
                                            onDismiss = { activeStoryIndex = null }
                                        )
                                    }

                                    detailPostId?.let { postId ->
                                        val selectedPost = state.data.feedPosts.firstOrNull { it.id == postId }
                                        if (selectedPost != null) {
                                            PostDetailDialog(
                                                post = selectedPost,
                                                onToggleLike = { viewModel.toggleLike(selectedPost) },
                                                onToggleSave = { viewModel.toggleSave(selectedPost) },
                                                onOpenComments = { commentsTargetId = selectedPost.id },
                                                onEditPost = if (selectedPost.ownedByCurrentUser) {
                                                    {
                                                        detailPostId = null
                                                        editingPost = selectedPost
                                                    }
                                                } else null,
                                                onDeletePost = if (selectedPost.ownedByCurrentUser) {
                                                    {
                                                        detailPostId = null
                                                        viewModel.deletePost(selectedPost.id)
                                                    }
                                                } else null,
                                                onDismiss = { detailPostId = null }
                                            )
                                        } else {
                                            detailPostId = null
                                        }
                                    }

                                    commentsTargetId?.let { targetId ->
                                        CommentsBottomSheet(
                                            comments = state.data.commentsByPostId[targetId].orEmpty(),
                                            onAddComment = { text ->
                                                viewModel.addComment(targetId, text)
                                            },
                                            onDeleteComment = { commentId ->
                                                viewModel.deleteComment(commentId)
                                            },
                                            onDismiss = { commentsTargetId = null }
                                        )
                                    }

                                    editingPost?.let { postToEdit ->
                                        EditPostDialog(
                                            post = postToEdit,
                                            onSave = { caption, location, neighborhood, filter ->
                                                viewModel.updatePost(
                                                    postId = postToEdit.id,
                                                    caption = caption,
                                                    location = location,
                                                    neighborhoodTag = neighborhood,
                                                    filter = filter,
                                                    onDone = { editingPost = null }
                                                )
                                            },
                                            onDismiss = { editingPost = null }
                                        )
                                    }

                                    if (showEditProfileDialog) {
                                        EditProfileDialog(
                                            profile = state.data.profile,
                                            onSave = { username, name, bio, area, avatar ->
                                                viewModel.updateProfile(
                                                    username = username,
                                                    displayName = name,
                                                    bio = bio,
                                                    neighborhood = area,
                                                    avatarPreset = avatar,
                                                    onDone = { showEditProfileDialog = false }
                                                )
                                            },
                                            onDismiss = { showEditProfileDialog = false }
                                        )
                                    }

                                    if (showVerificationSheet) {
                                        VerificationSubscriptionSheet(
                                            profile = state.data.profile,
                                            membership = state.data.membership,
                                            isBusy = isBusy,
                                            onActivatePlan = { plan, category, fullName, city ->
                                                viewModel.activateVerificationSubscription(
                                                    plan = plan,
                                                    category = category,
                                                    fullName = fullName,
                                                    city = city,
                                                    onDone = { showVerificationSheet = false }
                                                )
                                            },
                                            onCancelSubscription = {
                                                viewModel.cancelVerificationSubscription {
                                                    showVerificationSheet = false
                                                }
                                            },
                                            onDismiss = { showVerificationSheet = false }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Floating Liquid Glass Pill Bottom Navigation Bar (when Liquid Glass is ON)
                    if (!useNavRail && glassSettings.enabled) {
                        FloatingLiquidGlassNavBar(
                            currentTab = currentTab,
                            onSelectTab = { tab ->
                                if (tab == AppTab.CREATE) createMode = CreateMode.POST
                                if (tab == AppTab.REELS) selectedReelId = null
                                currentTab = tab
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    if (showGlassSettingsSheet) {
        LiquidGlassSettingsSheet(
            settings = glassSettings,
            appColorTheme = appColorTheme,
            appIconStyle = appIconStyle,
            accountMode = accountMode,
            onUpdateSettings = onUpdateGlassSettings,
            onUpdateAppColorTheme = onUpdateAppColorTheme,
            onUpdateAppIconStyle = onUpdateAppIconStyle,
            onUpdateAccountMode = onUpdateAccountMode,
            onDismiss = { showGlassSettingsSheet = false }
        )
    }
}

@Composable
private fun FloatingLiquidGlassNavBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(30.dp), elevated = true)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTab.entries.forEach { tab ->
            val selected = currentTab == tab
            IconButton(
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.routeId}")
            ) {
                Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                    tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    },
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun TunisGramMainContent(
    data: TunisGramData,
    currentTab: AppTab,
    createMode: CreateMode,
    selectedReelId: String?,
    isBusy: Boolean,
    onStoryClicked: (Int) -> Unit,
    onAddStoryClicked: () -> Unit,
    onOpenGlassSettings: () -> Unit,
    onOpenMessages: () -> Unit,
    onUpdateGlassSettings: (LiquidGlassSettings) -> Unit,
    onToggleLike: (FeedPostItem) -> Unit,
    onToggleSave: (FeedPostItem) -> Unit,
    onOpenComments: (FeedPostItem) -> Unit,
    onOpenPostDetail: (FeedPostItem) -> Unit,
    onEditPost: (FeedPostItem) -> Unit,
    onDeletePost: (FeedPostItem) -> Unit,
    onToggleReelLike: (ReelItem) -> Unit,
    onToggleReelSave: (ReelItem) -> Unit,
    onOpenReelComments: (ReelItem) -> Unit,
    onCreateReel: () -> Unit,
    onDeleteReel: (ReelItem) -> Unit,
    onOpenReelInPlayer: (ReelItem) -> Unit,
    onPublishPost: (String, String, String, String, String?, com.example.data.TunisFilter) -> Unit,
    onPublishStory: (String, String, String, String?, com.example.data.TunisFilter) -> Unit,
    onPublishReel: (String, String, String, String, String, String?, Boolean, com.example.data.TunisFilter) -> Unit,
    onEditProfile: () -> Unit,
    onOpenVerificationSheet: () -> Unit,
    onCreateFirstPost: () -> Unit,
    onSignOut: () -> Unit
) {
    when (currentTab) {
        AppTab.FEED -> FeedScreen(
            profile = data.profile,
            stories = data.stories,
            posts = data.feedPosts,
            onStoryClicked = onStoryClicked,
            onAddStoryClicked = onAddStoryClicked,
            onOpenGlassSettings = onOpenGlassSettings,
            onOpenMessages = onOpenMessages,
            onToggleLike = onToggleLike,
            onToggleSave = onToggleSave,
            onOpenComments = onOpenComments,
            onEditPost = onEditPost,
            onDeletePost = onDeletePost
        )

        AppTab.EXPLORE -> ExploreScreen(
            posts = data.feedPosts,
            onPostClicked = onOpenPostDetail
        )

        AppTab.CREATE -> CreateScreen(
            initialMode = createMode,
            isBusy = isBusy,
            onPublishPost = onPublishPost,
            onPublishStory = onPublishStory,
            onPublishReel = onPublishReel
        )

        AppTab.REELS -> ReelsScreen(
            reels = data.reels,
            initialReelId = selectedReelId,
            onToggleLike = onToggleReelLike,
            onToggleSave = onToggleReelSave,
            onOpenComments = onOpenReelComments,
            onCreateReel = onCreateReel,
            onDeleteReel = onDeleteReel
        )

        AppTab.PROFILE -> ProfileScreen(
            profile = data.profile,
            membership = data.membership,
            verifiedBadge = data.verifiedBadge,
            userPosts = data.userPosts,
            userReels = data.userReels,
            savedPosts = data.savedPosts,
            totalLikesReceived = data.totalLikesReceived,
            onEditProfile = onEditProfile,
            onSignOut = onSignOut,
            onCreateFirstPost = onCreateFirstPost,
            onCreateFirstReel = onCreateReel,
            onPostClicked = onOpenPostDetail,
            onReelClicked = onOpenReelInPlayer,
            onOpenGlassSettings = onOpenGlassSettings,
            onUpdateGlassSettings = onUpdateGlassSettings,
            onOpenVerificationSheet = onOpenVerificationSheet
        )
    }
}
