package com.polliva.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.polliva.app.ai.AiPollAssistant
import com.polliva.app.ai.AiPollSuggestion
import com.polliva.app.model.PollCategory
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.EmeraldSuccess
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.VioletMist

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiPollAssistantSheet(
    initialQuestion: String,
    initialCategory: PollCategory,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
    onApplyFullSuggestion: (AiPollSuggestion) -> Unit,
    onApplyImprovedQuestion: (String) -> Unit,
    onApplyOptions: (List<String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    val tabs = listOf("Generate", "Improve", "Options")

    var topicInput by remember { mutableStateOf("") }
    var draftInput by remember { mutableStateOf(initialQuestion) }

    val generatedSuggestions = remember(topicInput, initialCategory) {
        AiPollAssistant.generateQuestions(topicInput, initialCategory)
    }
    val questionReview = remember(draftInput) {
        AiPollAssistant.improveQuestion(draftInput)
    }
    val optionSets = remember(draftInput) {
        AiPollAssistant.suggestOptionsFor(draftInput)
    }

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
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "AI Poll Assistant",
                            style = MaterialTheme.typography.titleLarge,
                            color = IndigoInk
                        )
                        Text(
                            text = "Craft clearer, higher-engagement polls",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateViolet
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateViolet)
                }
            }

            // Segmented Tabs
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SoftAlabaster,
                border = BorderStroke(1.dp, LavenderBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        val selected = index == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) RoyalPurple else PureWhite)
                                .clickable { selectedTab = index }
                                .padding(vertical = 9.dp),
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

            when (selectedTab) {
                // TAB 0: Generate Interesting Poll Questions
                0 -> {
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text("Topic or keyword (optional)") },
                        placeholder = { Text("e.g., Remote work, UI design, AI tools...") },
                        leadingIcon = {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = RoyalPurple)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalPurple,
                            unfocusedBorderColor = LavenderBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    generatedSuggestions.forEach { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SoftAlabaster,
                            border = BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = suggestion.question,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IndigoInk
                                )
                                Text(
                                    text = suggestion.options.joinToString("  •  "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateViolet
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(PollivaGradients.primaryButton)
                                        .clickable { onApplyFullSuggestion(suggestion) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Use This Poll",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // TAB 1: Improve Unclear Questions
                1 -> {
                    OutlinedTextField(
                        value = draftInput,
                        onValueChange = { draftInput = it },
                        label = { Text("Your draft question") },
                        placeholder = { Text("Paste an unclear or rough question...") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = LavenderBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = VioletMist,
                        border = BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Psychology,
                                        contentDescription = null,
                                        tint = RoyalPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "AI Clarity Review",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalPurple
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PureWhite
                                ) {
                                    Text(
                                        text = "Clarity ${questionReview.clarityScore}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (questionReview.clarityScore >= 75) EmeraldSuccess else ElectricBlue,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = questionReview.feedback,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateViolet
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, LavenderBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = questionReview.improvedQuestion,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IndigoInk,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PollivaGradients.primaryButton)
                                    .clickable { onApplyImprovedQuestion(questionReview.improvedQuestion) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Apply Polished Question",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // TAB 2: Suggest Answer Options
                else -> {
                    Text(
                        text = if (draftInput.isBlank()) "Suggested option sets:"
                        else "Tailored options for: \"$draftInput\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateViolet
                    )

                    optionSets.forEachIndexed { idx, opts ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = IceBlue,
                            border = BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Option Set ${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricBlue
                                )
                                opts.forEach { opt ->
                                    Text(
                                        text = "• $opt",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IndigoInk
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(RoyalPurple)
                                        .clickable { onApplyOptions(opts) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Use These Options",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite,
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
}
