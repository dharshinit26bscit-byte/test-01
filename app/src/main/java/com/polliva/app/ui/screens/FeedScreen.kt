package com.polliva.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.polliva.app.model.Poll
import com.polliva.app.model.PollCategory
import com.polliva.app.model.PollivaUiState
import com.polliva.app.ui.components.PollCard
import com.polliva.app.ui.components.TrendingPollCard
import com.polliva.app.ui.theme.CoralAlert
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.LocalPollivaStrings
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.VioletMist

@Composable
fun FeedScreen(
    uiState: PollivaUiState,
    recommendedPolls: List<Pair<Poll, String>> = emptyList(),
    onSelectCategory: (PollCategory) -> Unit,
    onVote: (String, String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleGlobalAnonymous: () -> Unit = {},
    onTogglePollAnonymous: (String) -> Unit = {},
    onOpenDiscussion: (String) -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onDismissVerificationAlert: () -> Unit = {},
    onSpeakPoll: ((Poll) -> Unit)? = null,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalPollivaStrings.current
    val filteredPolls = if (uiState.selectedCategory == PollCategory.ALL) {
        uiState.polls
    } else {
        uiState.polls.filter { it.category == uiState.selectedCategory }
    }

    val trendingPolls = uiState.polls
        .sortedByDescending { it.totalVotes + (it.totalCommentsCount * 20) }
        .take(4)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Branded Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(PollivaGradients.brandHero),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Polliva",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = strings.feedSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val unreadCount = uiState.notifications.count { !it.isRead }
                    Box(
                        modifier = Modifier.clickable(onClick = onOpenNotifications),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PureWhite,
                            border = BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadCount.coerceAtMost(9).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (uiState.isAnonymousVotingEnabled) RoyalPurple else PureWhite,
                        border = if (uiState.isAnonymousVotingEnabled) null else BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.clickable(onClick = onToggleGlobalAnonymous)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VisibilityOff,
                                contentDescription = "Toggle anonymous voting",
                                tint = if (uiState.isAnonymousVotingEnabled) PureWhite else RoyalPurple,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (uiState.isAnonymousVotingEnabled) "Anon On" else "Anon Off",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (uiState.isAnonymousVotingEnabled) PureWhite else RoyalPurple
                            )
                        }
                    }
                }
            }
        }

        // Verification Guard Alert Banner (Duplicate / Rapid Burst Protection)
        if (uiState.verificationAlert != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CoralAlert.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clickable(onClick = onDismissVerificationAlert)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = CoralAlert,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = uiState.verificationAlert,
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralAlert,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Featured Gradient Hero Banner
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(PollivaGradients.brandHero)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.18f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "DAILY PULSE",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Ask the community in seconds.",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Text(
                        text = "Create crisp single or multi-choice polls and watch real-time consensus unfold.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.88f)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite,
                        modifier = Modifier.clickable(onClick = onOpenCreate)
                    ) {
                        Text(
                            text = "+ Launch a Poll",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Trending Polls Section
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
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Trending Polls",
                            style = MaterialTheme.typography.titleLarge,
                            color = IndigoInk
                        )
                    }
                    Text(
                        text = "Popular & high participation",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateViolet
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(trendingPolls, key = { _, poll -> "trending_${poll.id}" }) { index, poll ->
                        TrendingPollCard(
                            poll = poll,
                            rank = index + 1,
                            onVoteLeading = {
                                val targetOption = poll.leadingOption ?: poll.options.firstOrNull()
                                if (targetOption != null) onVote(poll.id, targetOption.id)
                            },
                            onOpenDiscussion = { onOpenDiscussion(poll.id) }
                        )
                    }
                }
            }
        }

        // Recommended For You Section
        if (recommendedPolls.isNotEmpty()) {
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
                                imageVector = Icons.Filled.Recommend,
                                contentDescription = null,
                                tint = RoyalPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Recommended For You",
                                style = MaterialTheme.typography.titleLarge,
                                color = IndigoInk
                            )
                        }
                        Text(
                            text = uiState.userLocationPreference,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recommendedPolls, key = { "rec_${it.first.id}" }) { (poll, reason) ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, LavenderBorder),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .width(268.dp)
                                    .clickable {
                                        val opt = poll.leadingOption ?: poll.options.firstOrNull()
                                        if (opt != null) onVote(poll.id, opt.id)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = VioletMist
                                        ) {
                                            Text(
                                                text = reason,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoyalPurple,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocationOn,
                                                contentDescription = null,
                                                tint = SlateViolet,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = poll.location.substringBefore(","),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SlateViolet
                                            )
                                        }
                                    }

                                    Text(
                                        text = poll.question,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IndigoInk,
                                        maxLines = 2
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${poll.totalVotes} votes • ${poll.displayCategory}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateViolet
                                        )
                                        Text(
                                            text = if (poll.hasVoted) "Voted" else "Vote →",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ElectricBlue,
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

        // Category Filter Pills
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(PollCategory.entries) { category ->
                    val selected = category == uiState.selectedCategory
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) RoyalPurple else PureWhite,
                        border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.clickable { onSelectCategory(category) }
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureWhite else SlateViolet,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // Poll Cards
        items(filteredPolls, key = { it.id }) { poll: Poll ->
            PollCard(
                poll = poll,
                onVote = { optionId -> onVote(poll.id, optionId) },
                onToggleBookmark = { onToggleBookmark(poll.id) },
                onToggleAnonymous = { onTogglePollAnonymous(poll.id) },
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
