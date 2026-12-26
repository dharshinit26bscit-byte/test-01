package com.polliva.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.polliva.app.model.CommunityScope
import com.polliva.app.model.PollivaUiState
import com.polliva.app.ui.components.PollCard
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.LuminousViolet
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.VioletMist

@Composable
fun ExploreScreen(
    uiState: PollivaUiState,
    onSearchChange: (String) -> Unit,
    onVote: (String, String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenDiscussion: (String) -> Unit = {},
    onOpenCompare: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val hotTopics = listOf("Oakridge", "Central Campus", "San Francisco", "UI Aesthetic", "Remote Work")
    val sortModes = listOf("Most Voted", "Most Discussed", "High Consensus")
    var selectedSort by remember { mutableIntStateOf(0) }
    var selectedScope by remember { mutableStateOf(CommunityScope.ALL) }

    val query = uiState.searchQuery.trim().lowercase()
    val filteredPolls = uiState.polls.filter { poll ->
        val matchesScope = selectedScope == CommunityScope.ALL || poll.communityScope == selectedScope
        val matchesQuery = if (query.isEmpty()) true
        else poll.question.lowercase().contains(query) ||
            poll.authorName.lowercase().contains(query) ||
            poll.displayCategory.lowercase().contains(query) ||
            poll.location.lowercase().contains(query) ||
            poll.communityHub.lowercase().contains(query)
        matchesScope && matchesQuery
    }
    val rankedPolls = when (selectedSort) {
        1 -> filteredPolls.sortedByDescending { it.totalCommentsCount }
        2 -> filteredPolls.sortedByDescending { it.consensusScore }
        else -> filteredPolls.sortedByDescending { it.totalVotes }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SoftAlabaster),
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IndigoInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Discover top-voted discussions across Polliva",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateViolet
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VioletMist,
                        border = BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.clickable(onClick = onOpenLeaderboard)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Leaderboard",
                                tint = RoyalPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Ranks",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalPurple,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalPurple,
                        modifier = Modifier.clickable(onClick = onOpenCompare)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CompareArrows,
                                contentDescription = "Compare Polls",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Compare",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text("Search polls, creators, or topics...", color = SlateViolet)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = RoyalPurple
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = SlateViolet
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = RoyalPurple,
                    unfocusedBorderColor = LavenderBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }

        // Hot Topics Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = ElectricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Hot Topics",
                        style = MaterialTheme.typography.titleMedium,
                        color = IndigoInk
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hotTopics) { topic ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VioletMist,
                            border = BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.clickable { onSearchChange(topic) }
                        ) {
                            Text(
                                text = "# $topic",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalPurple,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Local & Community Scope Filter (Neighbourhood, City, College, Local Community)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = RoyalPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Discover Nearby & Communities",
                        style = MaterialTheme.typography.titleMedium,
                        color = IndigoInk
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(CommunityScope.entries) { scope ->
                        val selected = scope == selectedScope
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) ElectricBlue else PureWhite,
                            border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.clickable { selectedScope = scope }
                        ) {
                            Text(
                                text = scope.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PureWhite else SlateViolet,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sort / Participation Filter Pills
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sortModes.size) { index ->
                    val selected = index == selectedSort
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) RoyalPurple else PureWhite,
                        border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.clickable { selectedSort = index }
                    ) {
                        Text(
                            text = sortModes[index],
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureWhite else SlateViolet,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Ranked Polls
        if (rankedPolls.isEmpty()) {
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
                            text = "No matching polls",
                            style = MaterialTheme.typography.titleMedium,
                            color = IndigoInk
                        )
                        Text(
                            text = "Try another keyword or clear your search filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateViolet
                        )
                    }
                }
            }
        } else {
            itemsIndexed(rankedPolls, key = { _, poll -> poll.id }) { index, poll ->
                PollCard(
                    poll = poll,
                    onVote = { optionId -> onVote(poll.id, optionId) },
                    onToggleBookmark = { onToggleBookmark(poll.id) },
                    onOpenDiscussion = { onOpenDiscussion(poll.id) },
                    currentTimeMillis = uiState.currentTimeMillis,
                    rankBadge = index + 1,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}
