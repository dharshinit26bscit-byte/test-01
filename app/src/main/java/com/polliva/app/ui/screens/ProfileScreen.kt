package com.polliva.app.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.polliva.app.model.AppLanguage
import com.polliva.app.model.AppThemeMode
import com.polliva.app.model.Achievement
import com.polliva.app.model.Poll
import com.polliva.app.model.PollCategory
import com.polliva.app.model.PollivaUiState
import com.polliva.app.ui.components.PollCard
import com.polliva.app.ui.theme.LocalPollivaStrings
import com.polliva.app.ui.theme.DeepPurple
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.EmeraldSuccess
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.LuminousViolet
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SkyBlue
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.SoftViolet
import com.polliva.app.ui.theme.VioletMist

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: PollivaUiState,
    onVote: (String, String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleInterest: (String) -> Unit = {},
    onSelectLocation: (String) -> Unit = {},
    onToggleFavoriteCategory: (PollCategory) -> Unit = {},
    onCycleAvatar: () -> Unit = {},
    onOpenDiscussion: (String) -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    onOpenAdminDashboard: () -> Unit = {},
    onSetThemeMode: (AppThemeMode) -> Unit = {},
    onSetFontScale: (Float) -> Unit = {},
    onToggleVoiceAssist: () -> Unit = {},
    onSetLanguage: (AppLanguage) -> Unit = {},
    onSpeakPoll: ((Poll) -> Unit)? = null,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalPollivaStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Voting History", "My Polls", "Saved")

    val votedPolls = uiState.polls.filter { it.hasVoted }
    val myPolls = uiState.polls.filter { it.createdByMe }
    val savedPolls = uiState.polls.filter { it.isBookmarked }

    val activeList = when (selectedTab) {
        0 -> votedPolls
        1 -> myPolls
        else -> savedPolls
    }

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.levelProgress.coerceIn(0.05f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "community_score_progress"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Gradient Profile Header with Profile Picture & Name
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(PollivaGradients.brandHero)
                    .padding(horizontal = 22.dp, vertical = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Tappable Stylized Profile Picture
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clickable(onClick = onCycleAvatar),
                        contentAlignment = Alignment.Center
                    ) {
                        ProfileAvatarPicture(
                            avatarIndex = uiState.userAvatarIndex,
                            userName = uiState.userName
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(PureWhite)
                                .border(1.5.dp, RoyalPurple, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Change avatar",
                                tint = RoyalPurple,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = uiState.userName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${uiState.userHandle}  •  ${uiState.userEmail}",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite.copy(alpha = 0.88f)
                        )
                        Text(
                            text = uiState.userBio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.80f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.18f),
                        modifier = Modifier.clickable(onClick = onLogout)
                    ) {
                        Text(
                            text = "Sign Out",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Community Participation Score Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, LavenderBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Community Participation",
                                style = MaterialTheme.typography.labelLarge,
                                color = SlateViolet
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${uiState.communityScore}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = RoyalPurple,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "pts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ElectricBlue,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VioletMist,
                            border = BorderStroke(1.dp, LavenderBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Level ${uiState.communityLevel} • Pulse Leader",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalPurple
                                )
                            }
                        }
                    }

                    // Gradient Progress Bar to Next Level
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(VioletMist)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(PollivaGradients.primaryButton)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${uiState.communityScore % 200} / 200 XP to Level ${uiState.communityLevel + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateViolet
                            )
                            Text(
                                text = "${uiState.streakDays}-day streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Activity Counters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SoftAlabaster)
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat(value = votedPolls.size.toString(), label = "Votes")
                        ProfileStat(value = myPolls.size.toString(), label = "Created")
                        ProfileStat(value = savedPolls.size.toString(), label = "Saved")
                        ProfileStat(
                            value = "${uiState.achievements.count { it.unlocked }}/${uiState.achievements.size}",
                            label = "Badges"
                        )
                    }

                    // 7-Day Daily Voting Streak Bar
                    val weekDays = listOf("M", "T", "W", "T", "F", "S", "S")
                    val activeDaysCount = uiState.streakDays.coerceIn(1, 7)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Daily Voting Streak",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IndigoInk
                                )
                            }
                            Text(
                                text = if (uiState.votedToday) "Today completed (+25 pts)" else "Vote today to extend!",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.votedToday) EmeraldSuccess else RoyalPurple,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            weekDays.forEachIndexed { idx, day ->
                                val completed = idx < activeDaysCount
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (completed) PollivaGradients.primaryButton
                                                else Brush.linearGradient(listOf(SoftAlabaster, SoftAlabaster))
                                            )
                                            .border(
                                                1.dp,
                                                if (completed) RoyalPurple else LavenderBorder,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (completed) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = PureWhite,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (completed) RoyalPurple else SlateViolet,
                                        fontWeight = if (completed) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    // View Community Leaderboard CTA
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PollivaGradients.brandHero)
                                .clickable(onClick = onOpenLeaderboard),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Leaderboard",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VioletMist,
                            border = BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clickable(onClick = onOpenAdminDashboard)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Admin Console",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Community Trust Score Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, LavenderBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(PollivaGradients.brandHero),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Community Trust Score",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IndigoInk
                                )
                                Text(
                                    text = uiState.trustTier,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = IceBlue
                        ) {
                            Text(
                                text = "${uiState.communityTrustScore} / 100",
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricBlue,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    TrustPillarRow(
                        label = "Genuine Participation",
                        score = uiState.genuineParticipationScore,
                        color = RoyalPurple
                    )
                    TrustPillarRow(
                        label = "Respectful Discussion",
                        score = uiState.respectfulDiscussionScore,
                        color = ElectricBlue
                    )
                    TrustPillarRow(
                        label = "Helpful Contribution",
                        score = uiState.helpfulContributionScore,
                        color = EmeraldSuccess
                    )

                    Text(
                        text = "Rewards authentic voting, respectful dialogue, and constructive proposals.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateViolet
                    )
                }
            }
        }

        // Appearance, Font Size, Voice Assistance & Language Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = strings.appearanceTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Theme Mode: Light / Dark
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.themeModeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                val selected = mode == uiState.themeMode
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) RoyalPurple else MaterialTheme.colorScheme.background,
                                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.clickable { onSetThemeMode(mode) }
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Adjustable Font Size
                    val fontOptions = listOf(
                        "Small" to 0.85f,
                        "Normal" to 1.0f,
                        "Large" to 1.15f,
                        "XL" to 1.30f
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.fontSizeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            fontOptions.forEach { (label, scale) ->
                                val selected = kotlin.math.abs(uiState.fontScale - scale) < 0.03f
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) ElectricBlue else MaterialTheme.colorScheme.background,
                                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.clickable { onSetFontScale(scale) }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Voice Assistance Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.voiceAssistLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = uiState.voiceAssistEnabled,
                            onCheckedChange = { onToggleVoiceAssist() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = RoyalPurple
                            )
                        )
                    }

                    // Multilingual Support
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.languageLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = lang == uiState.appLanguage
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) RoyalPurple else MaterialTheme.colorScheme.background,
                                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.clickable { onSetLanguage(lang) }
                                ) {
                                    Text(
                                        text = lang.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interests Section
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, LavenderBorder),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Interests",
                            style = MaterialTheme.typography.titleLarge,
                            color = IndigoInk
                        )
                        Text(
                            text = "Tap to customize",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateViolet
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.availableInterests.forEach { interest ->
                            val selected = interest in uiState.selectedInterests
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) RoyalPurple else SoftAlabaster,
                                border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                                modifier = Modifier.clickable { onToggleInterest(interest) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = interest,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) PureWhite else SlateViolet
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Location & Favourite Categories Preferences
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, LavenderBorder),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Location Preference",
                        style = MaterialTheme.typography.titleMedium,
                        color = IndigoInk
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.availableLocations.forEach { location ->
                            val selected = location == uiState.userLocationPreference
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) ElectricBlue else SoftAlabaster,
                                border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                                modifier = Modifier.clickable { onSelectLocation(location) }
                            ) {
                                Text(
                                    text = location,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) PureWhite else SlateViolet,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Favourite Categories",
                        style = MaterialTheme.typography.titleMedium,
                        color = IndigoInk
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PollCategory.entries.filter { it != PollCategory.ALL }.forEach { category ->
                            val selected = category in uiState.favoriteCategories
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) RoyalPurple else SoftAlabaster,
                                border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                                modifier = Modifier.clickable { onToggleFavoriteCategory(category) }
                            ) {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) PureWhite else SlateViolet,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Achievements Showcase
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Achievements",
                            style = MaterialTheme.typography.titleLarge,
                            color = IndigoInk
                        )
                    }
                    Text(
                        text = "${uiState.achievements.count { it.unlocked }} unlocked",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricBlue
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.achievements, key = { it.id }) { achievement ->
                        AchievementBadgeCard(achievement = achievement)
                    }
                }
            }
        }

        // Segmented Tabs: Voting History, My Polls, Saved
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, LavenderBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        val selected = index == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) RoyalPurple else PureWhite)
                                .clickable { selectedTab = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PureWhite else SlateViolet,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Tab Content
        if (activeList.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, LavenderBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Nothing here yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = IndigoInk
                        )
                        Text(
                            text = when (selectedTab) {
                                0 -> "Vote on any poll in the Feed to build your voting history."
                                1 -> "Tap + to publish your first Polliva poll."
                                else -> "Bookmark polls you want to revisit later."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateViolet
                        )
                    }
                }
            }
        } else {
            items(activeList, key = { it.id }) { poll ->
                PollCard(
                    poll = poll,
                    onVote = { optionId -> onVote(poll.id, optionId) },
                    onToggleBookmark = { onToggleBookmark(poll.id) },
                    onOpenDiscussion = { onOpenDiscussion(poll.id) },
                    onSpeakPoll = if (uiState.voiceAssistEnabled && onSpeakPoll != null) {
                        { onSpeakPoll(poll) }
                    } else null,
                    currentTimeMillis = uiState.currentTimeMillis,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileAvatarPicture(
    avatarIndex: Int,
    userName: String
) {
    val palette = when (avatarIndex % 4) {
        0 -> listOf(SoftViolet, ElectricBlue)
        1 -> listOf(RoyalPurple, SkyBlue)
        2 -> listOf(LuminousViolet, DeepPurple)
        else -> listOf(ElectricBlue, LuminousViolet)
    }

    val initials = userName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "P" }

    Box(
        modifier = Modifier
            .size(70.dp)
            .border(2.5.dp, PureWhite, CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = palette,
                    start = Offset(0f, 0f),
                    end = Offset(180f, 180f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Stylized portrait silhouette + subtle highlight ring
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.3f, size.height * 0.25f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = size.minDimension * 0.19f,
                center = Offset(size.width * 0.5f, size.height * 0.36f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = size.minDimension * 0.34f,
                center = Offset(size.width * 0.5f, size.height * 0.90f)
            )
        }
        Text(
            text = initials,
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun AchievementBadgeCard(achievement: Achievement) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(
            width = if (achievement.unlocked) 1.3.dp else 1.dp,
            color = if (achievement.unlocked) LuminousViolet else LavenderBorder
        ),
        shadowElevation = if (achievement.unlocked) 2.dp else 0.dp,
        modifier = Modifier
            .width(156.dp)
            .alpha(if (achievement.unlocked) 1f else 0.62f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (achievement.unlocked) PollivaGradients.brandHero
                        else Brush.linearGradient(listOf(VioletMist, IceBlue))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (achievement.unlocked) Icons.Filled.WorkspacePremium else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (achievement.unlocked) PureWhite else SlateViolet,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = achievement.title,
                style = MaterialTheme.typography.titleMedium,
                color = IndigoInk
            )
            Text(
                text = achievement.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = SlateViolet
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = if (achievement.unlocked) IceBlue else SoftAlabaster
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (achievement.unlocked) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = if (achievement.unlocked) "Unlocked" else "Locked",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (achievement.unlocked) ElectricBlue else SlateViolet,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TrustPillarRow(
    label: String,
    score: Int,
    color: Color
) {
    val animated by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "trust_pillar"
    )

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = IndigoInk
            )
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(SoftAlabaster)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = ElectricBlue,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SlateViolet
        )
    }
}
