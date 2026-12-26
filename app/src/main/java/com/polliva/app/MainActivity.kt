package com.polliva.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.polliva.app.ai.VoiceAssistantHelper
import com.polliva.app.model.AppThemeMode
import com.polliva.app.notifications.PollivaNotificationHelper
import com.polliva.app.ui.screens.AdminDashboardSheet
import com.polliva.app.ui.screens.AuthScreen
import com.polliva.app.ui.screens.BoardScreen
import com.polliva.app.ui.screens.ComparePollsSheet
import com.polliva.app.ui.screens.CreatePollSheet
import com.polliva.app.ui.screens.CreateProposalSheet
import com.polliva.app.ui.screens.DiscussionSheet
import com.polliva.app.ui.screens.ExploreScreen
import com.polliva.app.ui.screens.FeedScreen
import com.polliva.app.ui.screens.LeaderboardSheet
import com.polliva.app.ui.screens.NotificationsSheet
import com.polliva.app.ui.screens.ProfileScreen
import com.polliva.app.ui.screens.SplashScreen
import com.polliva.app.ui.theme.LocalPollivaStrings
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PollivaTheme
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.stringsFor
import com.polliva.app.viewmodel.PollivaViewModel

private enum class PollivaTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    FEED(Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE(Icons.Filled.Explore, Icons.Outlined.Explore),
    BOARD(Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
    PROFILE(Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PollivaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()

            PollivaTheme(
                darkTheme = uiState.themeMode == AppThemeMode.DARK,
                fontScale = uiState.fontScale
            ) {
                CompositionLocalProvider(
                    LocalPollivaStrings provides stringsFor(uiState.appLanguage)
                ) {
                    var showSplash by remember { mutableStateOf(true) }
                    Crossfade(
                        targetState = showSplash,
                        animationSpec = tween(durationMillis = 600),
                        label = "splash_to_app"
                    ) { isSplash ->
                        if (isSplash) {
                            SplashScreen(onSplashFinished = { showSplash = false })
                        } else {
                            PollivaApp(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PollivaApp(
    viewModel: PollivaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val voiceAssistant = remember(context) { VoiceAssistantHelper(context) }
    DisposableEffect(voiceAssistant) {
        onDispose { voiceAssistant.shutdown() }
    }

    var currentTab by remember { mutableStateOf(PollivaTab.FEED) }
    var showCompareSheet by remember { mutableStateOf(false) }
    var showLeaderboardSheet by remember { mutableStateOf(false) }

    val latestNotification = uiState.notifications.firstOrNull()
    LaunchedEffect(latestNotification?.id) {
        if (uiState.isAuthenticated && latestNotification != null && !latestNotification.isRead) {
            PollivaNotificationHelper.postSystemNotification(
                context = context,
                id = latestNotification.id.hashCode(),
                title = latestNotification.title,
                message = latestNotification.message
            )
        }
    }

    Crossfade(
        targetState = uiState.isAuthenticated,
        animationSpec = tween(durationMillis = 450),
        label = "auth_to_main"
    ) { authenticated ->
        if (!authenticated) {
            AuthScreen(
                uiState = uiState,
                onLoginWithEmail = viewModel::loginWithEmail,
                onLoginWithGoogle = viewModel::loginWithGoogle,
                onStartOtpLogin = viewModel::startOtpLogin,
                onRegister = viewModel::startRegistration,
                onVerifyOtp = viewModel::verifyOtp,
                onResendOtp = viewModel::resendOtp,
                onSwitchStep = viewModel::switchAuthStep,
                onClearError = viewModel::clearAuthError,
                modifier = Modifier.statusBarsPadding()
            )
        } else {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    PollivaBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { currentTab = it },
                        onOpenCreate = { viewModel.setCreateSheetOpen(true) }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentTab) {
                        PollivaTab.FEED -> FeedScreen(
                            uiState = uiState,
                            recommendedPolls = viewModel.recommendedPollsFor(uiState),
                            onSelectCategory = viewModel::selectCategory,
                            onVote = viewModel::vote,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onToggleGlobalAnonymous = viewModel::toggleGlobalAnonymousMode,
                            onTogglePollAnonymous = viewModel::togglePollAnonymous,
                            onOpenDiscussion = { viewModel.openDiscussion(it) },
                            onOpenNotifications = { viewModel.setNotificationsSheetOpen(true) },
                            onDismissVerificationAlert = viewModel::dismissVerificationAlert,
                            onSpeakPoll = { poll -> voiceAssistant.speakPoll(poll, uiState.appLanguage) },
                            onOpenCreate = { viewModel.setCreateSheetOpen(true) }
                        )

                        PollivaTab.EXPLORE -> ExploreScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onVote = viewModel::vote,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onOpenDiscussion = { viewModel.openDiscussion(it) },
                            onOpenCompare = { showCompareSheet = true },
                            onOpenLeaderboard = { showLeaderboardSheet = true }
                        )

                        PollivaTab.BOARD -> BoardScreen(
                            uiState = uiState,
                            onSelectTopic = viewModel::selectBoardTopic,
                            onVoteProposal = viewModel::voteOnProposal,
                            onOpenPropose = { viewModel.setCreateProposalSheetOpen(true) }
                        )

                        PollivaTab.PROFILE -> ProfileScreen(
                            uiState = uiState,
                            onVote = viewModel::vote,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onToggleInterest = viewModel::toggleInterest,
                            onSelectLocation = viewModel::selectLocationPreference,
                            onToggleFavoriteCategory = viewModel::toggleFavoriteCategory,
                            onCycleAvatar = viewModel::cycleAvatar,
                            onOpenDiscussion = { viewModel.openDiscussion(it) },
                            onOpenLeaderboard = { showLeaderboardSheet = true },
                            onOpenAdminDashboard = { viewModel.setAdminDashboardOpen(true) },
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetFontScale = viewModel::setFontScale,
                            onToggleVoiceAssist = viewModel::toggleVoiceAssist,
                            onSetLanguage = viewModel::setAppLanguage,
                            onSpeakPoll = { poll -> voiceAssistant.speakPoll(poll, uiState.appLanguage) },
                            onLogout = viewModel::logout
                        )
                    }
                }

                if (uiState.isCreateSheetOpen) {
                    CreatePollSheet(
                        customCategories = uiState.customCategories,
                        onDismiss = { viewModel.setCreateSheetOpen(false) },
                        onCreatePoll = { question, description, options, category, customCategory, duration, allowMultiple, allowAnonymous, imageUri, coverThemeIndex ->
                            viewModel.createPoll(
                                question = question,
                                description = description,
                                optionTexts = options,
                                category = category,
                                customCategory = customCategory,
                                durationLabel = duration,
                                allowMultiple = allowMultiple,
                                allowAnonymous = allowAnonymous,
                                imageUri = imageUri,
                                coverThemeIndex = coverThemeIndex
                            )
                            currentTab = PollivaTab.FEED
                        }
                    )
                }

                if (uiState.isCreateProposalSheetOpen) {
                    CreateProposalSheet(
                        onDismiss = { viewModel.setCreateProposalSheetOpen(false) },
                        onCreateProposal = { title, description, topic, neighborhood, options ->
                            viewModel.createProposal(title, description, topic, neighborhood, options)
                        }
                    )
                }

                if (uiState.isAdminDashboardOpen) {
                    AdminDashboardSheet(
                        uiState = uiState,
                        onDismiss = { viewModel.setAdminDashboardOpen(false) },
                        onToggleUserSuspension = viewModel::toggleUserSuspension,
                        onCycleUserRole = viewModel::cycleUserRole,
                        onResolveReport = viewModel::resolveReportedPoll,
                        onModerateComment = viewModel::moderateFlaggedComment,
                        onAddCategory = viewModel::addAdminCategory,
                        onRemoveCategory = viewModel::removeAdminCategory
                    )
                }

                if (uiState.isNotificationsSheetOpen) {
                    NotificationsSheet(
                        notifications = uiState.notifications,
                        onDismiss = { viewModel.setNotificationsSheetOpen(false) },
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onNotificationClick = { notif ->
                            viewModel.markNotificationRead(notif.id)
                            viewModel.setNotificationsSheetOpen(false)
                            if (notif.relatedPollId != null) {
                                viewModel.openDiscussion(notif.relatedPollId)
                            } else {
                                currentTab = PollivaTab.BOARD
                            }
                        }
                    )
                }

                if (showLeaderboardSheet) {
                    LeaderboardSheet(
                        entries = viewModel.leaderboardFor(uiState),
                        onDismiss = { showLeaderboardSheet = false }
                    )
                }

                if (showCompareSheet && uiState.polls.size >= 2) {
                    ComparePollsSheet(
                        polls = uiState.polls,
                        onDismiss = { showCompareSheet = false }
                    )
                }

                val discussionPoll = uiState.polls.find { it.id == uiState.activeDiscussionPollId }
                if (discussionPoll != null) {
                    DiscussionSheet(
                        poll = discussionPoll,
                        onDismiss = { viewModel.openDiscussion(null) },
                        onAddComment = { text, sharedOption, replyToId ->
                            viewModel.addComment(
                                pollId = discussionPoll.id,
                                text = text,
                                sharedOptionText = sharedOption,
                                replyToCommentId = replyToId
                            )
                        },
                        onToggleCommentLike = { commentId ->
                            viewModel.toggleCommentLike(discussionPoll.id, commentId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PollivaBottomBar(
    currentTab: PollivaTab,
    onSelectTab: (PollivaTab) -> Unit,
    onOpenCreate: () -> Unit
) {
    val strings = LocalPollivaStrings.current

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = strings.tabFeed,
                    tab = PollivaTab.FEED,
                    selected = currentTab == PollivaTab.FEED,
                    onClick = { onSelectTab(PollivaTab.FEED) }
                )

                BottomNavItem(
                    label = strings.tabExplore,
                    tab = PollivaTab.EXPLORE,
                    selected = currentTab == PollivaTab.EXPLORE,
                    onClick = { onSelectTab(PollivaTab.EXPLORE) }
                )

                // Central Gradient Create Action
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(PollivaGradients.brandHero)
                        .clickable(onClick = onOpenCreate),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Create Poll",
                        tint = PureWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }

                BottomNavItem(
                    label = strings.tabBoard,
                    tab = PollivaTab.BOARD,
                    selected = currentTab == PollivaTab.BOARD,
                    onClick = { onSelectTab(PollivaTab.BOARD) }
                )

                BottomNavItem(
                    label = strings.tabProfile,
                    tab = PollivaTab.PROFILE,
                    selected = currentTab == PollivaTab.PROFILE,
                    onClick = { onSelectTab(PollivaTab.PROFILE) }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    tab: PollivaTab,
    selected: Boolean,
    onClick: () -> Unit
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) activeColor else inactiveColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
