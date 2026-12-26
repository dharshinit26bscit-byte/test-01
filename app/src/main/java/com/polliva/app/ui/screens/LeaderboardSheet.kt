package com.polliva.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.polliva.app.model.LeaderboardEntry
import com.polliva.app.ui.theme.ElectricBlue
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardSheet(
    entries: List<LeaderboardEntry>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val topThree = entries.take(3)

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
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Community Leaderboard",
                            style = MaterialTheme.typography.titleLarge,
                            color = IndigoInk
                        )
                        Text(
                            text = "Top contributors by points & daily streaks",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateViolet
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateViolet)
                }
            }

            // Top 3 Gradient Podium
            if (topThree.size >= 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(PollivaGradients.brandHero)
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    PodiumItem(entry = topThree[1], badgeSize = 48)
                    PodiumItem(entry = topThree[0], badgeSize = 58)
                    PodiumItem(entry = topThree[2], badgeSize = 44)
                }
            }

            // Full Ranked List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                entries.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (entry.isCurrentUser) VioletMist else SoftAlabaster,
                        border = BorderStroke(
                            width = if (entry.isCurrentUser) 1.5.dp else 1.dp,
                            color = if (entry.isCurrentUser) RoyalPurple else LavenderBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${entry.rank}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (entry.rank <= 3) RoyalPurple else SlateViolet,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.width(34.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (entry.isCurrentUser) RoyalPurple else PureWhite)
                                    .border(1.dp, LavenderBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = entry.initials,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (entry.isCurrentUser) PureWhite else RoyalPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IndigoInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Lvl ${entry.level} • ${entry.streakDays}d streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateViolet
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = IceBlue
                            ) {
                                Text(
                                    text = "${entry.points} pts",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
private fun PodiumItem(
    entry: LeaderboardEntry,
    badgeSize: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.width(92.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = PureWhite.copy(alpha = 0.22f)
        ) {
            Text(
                text = "#${entry.rank}",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(badgeSize.dp)
                .border(2.dp, PureWhite, CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
                .background(PureWhite),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.initials,
                style = MaterialTheme.typography.titleMedium,
                color = RoyalPurple,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Text(
            text = entry.name.substringBefore(" ("),
            style = MaterialTheme.typography.labelLarge,
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "${entry.points} pts",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.9f)
            )
        }
    }
}
