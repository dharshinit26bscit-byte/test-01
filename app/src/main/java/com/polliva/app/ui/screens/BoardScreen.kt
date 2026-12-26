package com.polliva.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.HowToVote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.polliva.app.model.BoardTopic
import com.polliva.app.model.DecisionProposal
import com.polliva.app.model.PollOption
import com.polliva.app.model.PollivaUiState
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

@Composable
fun BoardScreen(
    uiState: PollivaUiState,
    onSelectTopic: (BoardTopic) -> Unit,
    onVoteProposal: (String, String) -> Unit,
    onOpenPropose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredProposals = if (uiState.selectedBoardTopic == BoardTopic.ALL) {
        uiState.boardProposals
    } else {
        uiState.boardProposals.filter { it.topic == uiState.selectedBoardTopic }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SoftAlabaster),
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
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
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(PollivaGradients.brandHero),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalance,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Decision Board",
                                style = MaterialTheme.typography.headlineMedium,
                                color = IndigoInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Local issues, facilities, events & ideas",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateViolet
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PollivaGradients.primaryButton)
                            .clickable(onClick = onOpenPropose)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "+ Propose",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Topic Filter Pills
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(BoardTopic.entries) { topic ->
                    val selected = topic == uiState.selectedBoardTopic
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) RoyalPurple else PureWhite,
                        border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.clickable { onSelectTopic(topic) }
                    ) {
                        Text(
                            text = topic.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureWhite else SlateViolet,
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // Proposals List
        items(filteredProposals, key = { it.id }) { proposal ->
            DecisionProposalCard(
                proposal = proposal,
                onVote = { optionId -> onVoteProposal(proposal.id, optionId) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@Composable
private fun DecisionProposalCard(
    proposal: DecisionProposal,
    onVote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (proposal.status) {
        "Approved" -> EmeraldSuccess
        "Under Review" -> ElectricBlue
        else -> RoyalPurple
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, LavenderBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Topic + Neighborhood + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VioletMist
                    ) {
                        Text(
                            text = proposal.topic.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = proposal.neighborhood,
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateViolet
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = proposal.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Title & Description
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = proposal.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = IndigoInk
                )
                if (proposal.description.isNotBlank()) {
                    Text(
                        text = proposal.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateViolet
                    )
                }
            }

            // Voting Options
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                proposal.options.forEach { option ->
                    ProposalOptionRow(
                        option = option,
                        isSelected = option.id == proposal.selectedOptionId,
                        showResults = proposal.hasVoted || proposal.totalVotes > 0,
                        percentage = proposal.percentageFor(option),
                        onClick = { onVote(option.id) }
                    )
                }
            }

            // Footer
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
                    text = "${proposal.totalVotes} community members voted",
                    style = MaterialTheme.typography.labelLarge,
                    color = SlateViolet
                )
            }
        }
    }
}

@Composable
private fun ProposalOptionRow(
    option: PollOption,
    isSelected: Boolean,
    showResults: Boolean,
    percentage: Float,
    onClick: () -> Unit
) {
    val animatedFraction by animateFloatAsState(
        targetValue = if (showResults) percentage.coerceIn(0f, 1f) else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "proposal_bar"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) RoyalPurple else LavenderBorder,
        label = "proposal_border"
    )
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(PureWhite)
            .border(if (isSelected) 1.6.dp else 1.dp, borderColor, shape)
            .clickable(onClick = onClick)
    ) {
        if (showResults && animatedFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .background(
                        if (isSelected) PollivaGradients.voteFillActive
                        else PollivaGradients.voteFillMuted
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
                        contentDescription = null,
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateProposalSheet(
    onDismiss: () -> Unit,
    onCreateProposal: (
        title: String,
        description: String,
        topic: BoardTopic,
        neighborhood: String,
        options: List<String>
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var neighborhood by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf(BoardTopic.LOCAL_PROBLEMS) }
    val options = remember { mutableStateListOf("Approve proposal", "Needs revision") }

    val canSubmit = title.trim().isNotEmpty() && options.count { it.trim().isNotEmpty() } >= 2
    val topics = BoardTopic.entries.filter { it != BoardTopic.ALL }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Submit Community Proposal",
                    style = MaterialTheme.typography.titleLarge,
                    color = IndigoInk
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateViolet)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Proposal Title *") },
                placeholder = { Text("e.g., Add crosswalk lighting near Elm School") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalPurple,
                    unfocusedBorderColor = LavenderBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Details & Impact") },
                placeholder = { Text("Describe the local issue, facility, event, or idea...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = LavenderBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = neighborhood,
                onValueChange = { neighborhood = it },
                label = { Text("Neighborhood / Area") },
                placeholder = { Text("e.g., Oakridge, Downtown, Riverside") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalPurple,
                    unfocusedBorderColor = LavenderBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Board Category",
                style = MaterialTheme.typography.titleMedium,
                color = IndigoInk
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topics.forEach { topic ->
                    val selected = topic == selectedTopic
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) RoyalPurple else IceBlue,
                        modifier = Modifier.clickable { selectedTopic = topic }
                    ) {
                        Text(
                            text = topic.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureWhite else ElectricBlue,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Text(
                text = "Voting Choices (${options.size}/4)",
                style = MaterialTheme.typography.titleMedium,
                color = IndigoInk
            )
            options.forEachIndexed { idx, value ->
                OutlinedTextField(
                    value = value,
                    onValueChange = { options[idx] = it },
                    placeholder = { Text("Choice ${idx + 1}") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalPurple,
                        unfocusedBorderColor = LavenderBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (options.size < 4) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VioletMist,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { options.add("") }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(18.dp))
                        Text(" Add choice", style = MaterialTheme.typography.labelLarge, color = RoyalPurple)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .alpha(if (canSubmit) 1f else 0.45f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PollivaGradients.primaryButton)
                    .clickable(enabled = canSubmit) {
                        onCreateProposal(title, description, selectedTopic, neighborhood, options.toList())
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Publish to Board",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
