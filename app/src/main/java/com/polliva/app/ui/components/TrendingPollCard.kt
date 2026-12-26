package com.polliva.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HowToVote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.polliva.app.model.Poll
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.VioletMist
import kotlin.math.roundToInt

@Composable
fun TrendingPollCard(
    poll: Poll,
    rank: Int,
    onVoteLeading: () -> Unit,
    onOpenDiscussion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val leading = poll.leadingOption
    val leadingPct = leading?.let { (poll.percentageFor(it) * 100).roundToInt() } ?: 0

    Surface(
        modifier = modifier.width(268.dp),
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, LavenderBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Rank + Hot Badge + Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(PollivaGradients.brandHero),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = IceBlue
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Popular",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Question
            Text(
                text = poll.question,
                style = MaterialTheme.typography.titleMedium,
                color = IndigoInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Leading Option Mini Progress Bar
            if (leading != null) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = leading.text,
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateViolet,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$leadingPct%",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(VioletMist)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((leadingPct / 100f).coerceIn(0.05f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(PollivaGradients.primaryButton)
                        )
                    }
                }
            }

            // Participation Stats & Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HowToVote,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${poll.totalVotes}",
                            style = MaterialTheme.typography.labelSmall,
                            color = IndigoInk,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.clickable(onClick = onOpenDiscussion),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Forum,
                            contentDescription = "Discuss",
                            tint = ElectricBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${poll.totalCommentsCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VioletMist,
                    modifier = Modifier.clickable(onClick = onVoteLeading)
                ) {
                    Text(
                        text = if (poll.hasVoted) "Voted" else "Quick Vote",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalPurple,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
