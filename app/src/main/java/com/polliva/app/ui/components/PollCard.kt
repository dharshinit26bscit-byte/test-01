package com.polliva.app.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HowToVote
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.polliva.app.model.Poll
import com.polliva.app.model.PollOption
import com.polliva.app.security.ReliabilityTier
import com.polliva.app.security.VoteVerificationEngine
import com.polliva.app.ui.theme.CoralAlert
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
import kotlin.math.roundToInt

@Composable
fun PollCard(
    poll: Poll,
    onVote: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleAnonymous: (() -> Unit)? = null,
    onOpenDiscussion: (() -> Unit)? = null,
    onSpeakPoll: (() -> Unit)? = null,
    currentTimeMillis: Long = System.currentTimeMillis(),
    modifier: Modifier = Modifier,
    rankBadge: Int? = null
) {
    var showCharts by remember { mutableStateOf(false) }
    val remainingMillis = (poll.expiresAtMillis - currentTimeMillis).coerceAtLeast(0L)
    val isExpired = remainingMillis <= 0L
    val isUrgent = !isExpired && remainingMillis < 5 * 60_000L

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Author + Category Pill + Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (rankBadge != null) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PollivaGradients.brandHero),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#$rankBadge",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .border(2.dp, PollivaGradients.avatarRing, CircleShape)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(VioletMist),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = poll.authorInitials,
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = poll.authorName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = poll.authorHandle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (onSpeakPoll != null) {
                    IconButton(
                        onClick = onSpeakPoll,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Read poll aloud",
                            tint = ElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = VioletMist
                ) {
                    Text(
                        text = poll.displayCategory,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalPurple,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (poll.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark poll",
                        tint = if (poll.isBookmarked) RoyalPurple else SlateViolet,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Question & Optional Description
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = poll.question,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (poll.description.isNotBlank()) {
                    Text(
                        text = poll.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (poll.totalVotes > 0) {
                        val pct = (poll.consensusScore * 100).roundToInt()
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = VioletMist
                        ) {
                            Text(
                                text = "Consensus: $pct% • ${poll.consensusLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalPurple,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (poll.allowMultiple) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = IceBlue
                        ) {
                            Text(
                                text = "Multi-select enabled",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    val reliability = VoteVerificationEngine.calculateReliabilityScore(
                        totalVotes = poll.totalVotes,
                        hasSuspiciousActivity = poll.hasSuspiciousActivity
                    )
                    val tier = VoteVerificationEngine.reliabilityTier(reliability, poll.hasSuspiciousActivity)
                    val tierColor = if (tier == ReliabilityTier.FLAGGED) CoralAlert else EmeraldSuccess
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = tierColor.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = tierColor,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "$reliability% Reliable",
                                style = MaterialTheme.typography.labelSmall,
                                color = tierColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Optional Attached Image or Cover Theme
            if (poll.imageUri != null || poll.coverThemeIndex != null) {
                PollImageBanner(
                    imageUri = poll.imageUri,
                    coverThemeIndex = poll.coverThemeIndex
                )
            }

            // Options
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                poll.options.forEachIndexed { index, option ->
                    PollOptionRow(
                        option = option,
                        accentColor = PollChartPalette[index % PollChartPalette.size],
                        isSelected = option.id in poll.selectedOptionIds,
                        showResults = poll.hasVoted || showCharts || isExpired,
                        enabled = !isExpired,
                        percentage = poll.percentageFor(option),
                        onClick = { if (!isExpired) onVote(option.id) }
                    )
                }
            }

            AnimatedVisibility(visible = showCharts) {
                LivePollChartsPanel(poll = poll)
            }

            // Footer: Total votes, charts toggle, anonymous indicator & time remaining
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HowToVote,
                            contentDescription = null,
                            tint = LuminousViolet,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${poll.totalVotes} votes",
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateViolet
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (showCharts) ElectricBlue.copy(alpha = 0.12f) else SoftAlabaster,
                        border = BorderStroke(
                            1.dp,
                            if (showCharts) ElectricBlue.copy(alpha = 0.45f) else LavenderBorder
                        ),
                        modifier = Modifier.clickable { showCharts = !showCharts }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BarChart,
                                contentDescription = "Toggle live charts",
                                tint = if (showCharts) ElectricBlue else SlateViolet,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (showCharts) "Hide" else "Charts",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (showCharts) ElectricBlue else SlateViolet,
                                fontWeight = if (showCharts) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }

                    if (onOpenDiscussion != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VioletMist,
                            border = BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.clickable(onClick = onOpenDiscussion)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Forum,
                                    contentDescription = "Open discussion",
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${poll.totalCommentsCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (poll.allowAnonymous) {
                        val isAnonActive = poll.votedAnonymously
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isAnonActive) RoyalPurple.copy(alpha = 0.12f) else SoftAlabaster,
                            border = BorderStroke(
                                1.dp,
                                if (isAnonActive) RoyalPurple.copy(alpha = 0.4f) else LavenderBorder
                            ),
                            modifier = if (onToggleAnonymous != null) {
                                Modifier.clickable(onClick = onToggleAnonymous)
                            } else Modifier
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VisibilityOff,
                                    contentDescription = "Anonymous voting",
                                    tint = if (isAnonActive) RoyalPurple else SlateViolet,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isAnonActive) "Anon vote" else "Anon",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isAnonActive) RoyalPurple else SlateViolet,
                                    fontWeight = if (isAnonActive) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        isExpired -> CoralAlert.copy(alpha = 0.12f)
                        isUrgent -> CoralAlert.copy(alpha = 0.10f)
                        else -> IceBlue
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpired) Icons.Filled.Lock else Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = if (isExpired || isUrgent) CoralAlert else ElectricBlue,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isExpired) "Closed" else formatCountdown(remainingMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isExpired || isUrgent) CoralAlert else ElectricBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PollOptionRow(
    option: PollOption,
    accentColor: Color,
    isSelected: Boolean,
    showResults: Boolean,
    enabled: Boolean,
    percentage: Float,
    onClick: () -> Unit
) {
    val animatedFraction by animateFloatAsState(
        targetValue = if (showResults) percentage.coerceIn(0f, 1f) else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "vote_bar_fraction"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else LavenderBorder,
        label = "option_border"
    )

    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(PureWhite)
            .border(
                width = if (isSelected) 1.6.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        if (showResults && animatedFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .background(
                        accentColor.copy(alpha = if (isSelected) 0.22f else 0.12f)
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Selected",
                        tint = RoyalPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = option.text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) RoyalPurple else IndigoInk
                )
            }

            if (showResults) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(percentage * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) ElectricBlue else SlateViolet
                )
            }
        }
    }
}

@Composable
fun PollImageBanner(
    imageUri: String?,
    coverThemeIndex: Int?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(imageUri) {
        imageUri?.let { uriString ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriString))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
        }
    }

    val shape = RoundedCornerShape(16.dp)

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Poll attachment",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .fillMaxWidth()
                .height(164.dp)
                .clip(shape)
                .border(1.dp, LavenderBorder, shape)
        )
    } else if (coverThemeIndex != null) {
        val (colors, label) = when (coverThemeIndex) {
            0 -> listOf(RoyalPurple, LuminousViolet, SoftViolet) to "Violet Pulse"
            1 -> listOf(ElectricBlue, SkyBlue, LuminousViolet) to "Electric Sky"
            else -> listOf(DeepPurple, RoyalPurple, ElectricBlue) to "Royal Mesh"
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(116.dp)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = colors,
                        start = Offset(0f, 0f),
                        end = Offset(900f, 400f)
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Polliva • $label",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun formatCountdown(remainingMillis: Long): String {
    val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
    val days = totalSeconds / 86400L
    val hours = (totalSeconds % 86400L) / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
        days > 0 -> "${days}d ${hours}h ${minutes}m"
        hours > 0 -> "%02dh %02dm %02ds".format(hours, minutes, seconds)
        else -> "%02dm %02ds".format(minutes, seconds)
    }
}
