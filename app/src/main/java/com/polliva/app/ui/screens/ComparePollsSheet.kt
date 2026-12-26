package com.polliva.app.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.polliva.app.model.Poll
import com.polliva.app.ui.components.PollChartPalette
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.EmeraldSuccess
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.LuminousViolet
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.VioletMist
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ComparePollsSheet(
    polls: List<Poll>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedIds = remember(polls) {
        mutableStateListOf<String>().apply {
            addAll(polls.take(2).map { it.id })
        }
    }

    val selectedPolls = polls.filter { it.id in selectedIds }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            imageVector = Icons.Filled.CompareArrows,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Compare Polls",
                            style = MaterialTheme.typography.titleLarge,
                            color = IndigoInk
                        )
                        Text(
                            text = "Select 2+ polls to compare charts & opinions",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateViolet
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateViolet)
                }
            }

            // Poll Selector Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                polls.forEachIndexed { idx, poll ->
                    val isSelected = poll.id in selectedIds
                    val accent = PollChartPalette[idx % PollChartPalette.size]
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) accent else SoftAlabaster,
                        border = if (isSelected) null else BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.clickable {
                            if (isSelected) {
                                if (selectedIds.size > 2) selectedIds.remove(poll.id)
                            } else {
                                selectedIds.add(poll.id)
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = poll.question,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) PureWhite else IndigoInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(140.dp)
                            )
                        }
                    }
                }
            }

            if (selectedPolls.size >= 2) {
                // 1. Colorful Grouped Chart: Leading Share vs Consensus Score
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SoftAlabaster,
                    border = BorderStroke(1.dp, LavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Agreement & Top Share",
                                style = MaterialTheme.typography.titleMedium,
                                color = IndigoInk
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LegendDot(color = RoyalPurple, label = "Top %")
                                LegendDot(color = ElectricBlue, label = "Consensus")
                            }
                        }

                        selectedPolls.forEachIndexed { idx, poll ->
                            val topPct = poll.leadingOption?.let { poll.percentageFor(it) } ?: 0f
                            val consensus = poll.consensusScore
                            val barColor = PollChartPalette[idx % PollChartPalette.size]

                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "P${idx + 1}: ${poll.question}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = IndigoInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${poll.totalVotes} votes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = barColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                AnimatedCompareBar(
                                    label = "Top Share",
                                    fraction = topPct,
                                    color = RoyalPurple
                                )
                                AnimatedCompareBar(
                                    label = "Consensus",
                                    fraction = consensus,
                                    color = ElectricBlue
                                )
                            }
                        }
                    }
                }

                // 2. Detailed Option Percentages Breakdown
                selectedPolls.forEachIndexed { idx, poll ->
                    val pollAccent = PollChartPalette[idx % PollChartPalette.size]
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Poll ${idx + 1} • ${poll.displayCategory}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = pollAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${(poll.consensusScore * 100).roundToInt()}% ${poll.consensusLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateViolet
                                )
                            }

                            Text(
                                text = poll.question,
                                style = MaterialTheme.typography.titleMedium,
                                color = IndigoInk
                            )

                            poll.options.forEachIndexed { optIdx, option ->
                                val pct = poll.percentageFor(option)
                                val optColor = PollChartPalette[(idx + optIdx) % PollChartPalette.size]
                                AnimatedCompareBar(
                                    label = option.text,
                                    fraction = pct,
                                    color = optColor
                                )
                            }
                        }
                    }
                }

                // 3. Community Opinions Comparison
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VioletMist,
                    border = BorderStroke(1.dp, LavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Forum,
                                contentDescription = null,
                                tint = RoyalPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Community Opinions",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalPurple
                            )
                        }

                        selectedPolls.forEachIndexed { idx, poll ->
                            val topComment = poll.comments.maxByOrNull { it.likes }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, LavenderBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Poll ${idx + 1} (${poll.totalCommentsCount} comments)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (topComment != null) {
                                        Text(
                                            text = "\"${topComment.text}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = IndigoInk
                                        )
                                        Text(
                                            text = "— ${topComment.authorHandle} • ${topComment.likes} likes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateViolet
                                        )
                                    } else {
                                        val topOpt = poll.leadingOption
                                        Text(
                                            text = if (topOpt != null) {
                                                "Community leans toward \"${topOpt.text}\" (${(poll.percentageFor(topOpt) * 100).roundToInt()}%)."
                                            } else "No opinions posted yet.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SlateViolet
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

@Composable
private fun AnimatedCompareBar(
    label: String,
    fraction: Float,
    color: androidx.compose.ui.graphics.Color
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "compare_bar"
    )
    val pct = (fraction * 100).roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateViolet,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(IceBlue)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated.coerceAtLeast(0.03f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
private fun LegendDot(
    color: androidx.compose.ui.graphics.Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SlateViolet
        )
    }
}
