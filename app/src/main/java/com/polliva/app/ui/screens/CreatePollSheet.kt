package com.polliva.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.polliva.app.ai.VoicePollParser
import com.polliva.app.model.PollCategory
import com.polliva.app.ui.components.PollImageBanner
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.VioletMist

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreatePollSheet(
    customCategories: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onCreatePoll: (
        question: String,
        description: String,
        options: List<String>,
        category: PollCategory,
        customCategory: String?,
        durationLabel: String,
        allowMultiple: Boolean,
        allowAnonymous: Boolean,
        imageUri: String?,
        coverThemeIndex: Int?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var question by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "") }

    var selectedCategory by remember { mutableStateOf(PollCategory.TECH) }
    var selectedCustomCategory by remember { mutableStateOf<String?>(null) }
    var isAddingCustomCategory by remember { mutableStateOf(false) }
    var customCategoryInput by remember { mutableStateOf("") }

    var selectedDuration by remember { mutableStateOf("24h") }
    var isCustomDeadline by remember { mutableStateOf(false) }
    var customDeadlineInput by remember { mutableStateOf("") }

    var allowMultiple by remember { mutableStateOf(false) }
    var allowAnonymous by remember { mutableStateOf(true) }
    var imageUri by remember { mutableStateOf<String?>(null) }
    var coverThemeIndex by remember { mutableStateOf<Int?>(null) }

    var showAiAssistant by remember { mutableStateOf(false) }
    var aiInitialTab by remember { mutableIntStateOf(0) }
    var voiceStatusBanner by remember { mutableStateOf<String?>(null) }

    val applyVoiceTranscript: (String) -> Unit = { transcript ->
        val parsed = VoicePollParser.parseSpokenText(transcript)
        question = parsed.question
        options.clear()
        options.addAll(parsed.options)
        voiceStatusBanner = "Voice converted & ${parsed.options.size} options auto-generated"
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                applyVoiceTranscript(spoken)
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri.toString()
            coverThemeIndex = null
        }
    }

    val validOptionsCount = options.count { it.trim().isNotEmpty() }
    val canPublish = question.trim().isNotEmpty() && validOptionsCount >= 2

    val durations = listOf("12h", "24h", "3d", "1w")
    val categories = PollCategory.entries.filter { it != PollCategory.ALL }
    val coverThemes = listOf("Violet Pulse", "Electric Sky", "Royal Mesh")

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Create Poll",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IndigoInk
                    )
                    Text(
                        text = "Add context, media, options & a custom deadline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateViolet
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = SlateViolet
                    )
                }
            }

            // AI Poll Assistant Quick Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PollivaGradients.brandHero)
                    .clickable {
                        aiInitialTab = 0
                        showAiAssistant = true
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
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
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "AI Poll Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Generate questions, suggest options & polish clarity",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.86f)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite
                    ) {
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Question Input
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question",
                        style = MaterialTheme.typography.titleMedium,
                        color = IndigoInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = IceBlue,
                            modifier = Modifier.clickable {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(
                                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                    )
                                    putExtra(
                                        RecognizerIntent.EXTRA_PROMPT,
                                        "Speak your poll question..."
                                    )
                                }
                                runCatching {
                                    voiceLauncher.launch(intent)
                                }.onFailure {
                                    // Fallback sample when running on an emulator without speech services
                                    applyVoiceTranscript(
                                        "Should we host our next meetup on Friday evening or Saturday morning"
                                    )
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = "Voice Poll",
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Voice Poll",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VioletMist,
                            modifier = Modifier.clickable {
                                aiInitialTab = 1
                                showAiAssistant = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Polish Question",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (voiceStatusBanner != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = IceBlue,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = voiceStatusBanner ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Poll Question *") },
                    placeholder = { Text("e.g., Which feature should we ship next?") },
                    minLines = 2,
                    maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalPurple,
                    unfocusedBorderColor = LavenderBorder,
                    focusedLabelColor = RoyalPurple
                ),
                modifier = Modifier.fillMaxWidth()
                )
            }

            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                placeholder = { Text("Add helpful background or context for voters...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = LavenderBorder,
                    focusedLabelColor = ElectricBlue
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Image or Cover Banner Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Poll Image / Cover",
                    style = MaterialTheme.typography.titleMedium,
                    color = IndigoInk
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VioletMist,
                        border = BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.clickable { imagePickerLauncher.launch("image/*") }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = RoyalPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Upload Image",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalPurple
                            )
                        }
                    }

                    coverThemes.forEachIndexed { idx, label ->
                        val selected = coverThemeIndex == idx && imageUri == null
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) ElectricBlue else IceBlue,
                            modifier = Modifier.clickable {
                                imageUri = null
                                coverThemeIndex = if (selected) null else idx
                            }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) PureWhite else ElectricBlue,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                if (imageUri != null || coverThemeIndex != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        PollImageBanner(
                            imageUri = imageUri,
                            coverThemeIndex = coverThemeIndex
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureWhite.copy(alpha = 0.9f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clickable {
                                    imageUri = null
                                    coverThemeIndex = null
                                }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Remove image",
                                tint = RoyalPurple,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }
            }

            // Options Builder
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Options (${options.size}/6)",
                            style = MaterialTheme.typography.titleMedium,
                            color = IndigoInk
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = IceBlue,
                            modifier = Modifier.clickable {
                                aiInitialTab = 2
                                showAiAssistant = true
                            }
                        ) {
                            Text(
                                text = "✨ Suggest",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Multi-choice",
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateViolet
                        )
                        Switch(
                            checked = allowMultiple,
                            onCheckedChange = { allowMultiple = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = RoyalPurple
                            )
                        )
                    }
                }

                options.forEachIndexed { index, value ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { options[index] = it },
                        placeholder = { Text("Option ${index + 1}") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            if (options.size > 2) {
                                IconButton(onClick = { options.removeAt(index) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove option",
                                        tint = SlateViolet,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = LavenderBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (options.size < 6) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VioletMist,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { options.add("") }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = RoyalPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = " Add option",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalPurple
                            )
                        }
                    }
                }
            }

            // Category + Custom Category Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleMedium,
                    color = IndigoInk
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val selected = selectedCustomCategory == null && !isAddingCustomCategory && category == selectedCategory
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) RoyalPurple else PureWhite,
                            border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.clickable {
                                selectedCategory = category
                                selectedCustomCategory = null
                                isAddingCustomCategory = false
                            }
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PureWhite else SlateViolet,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    customCategories.forEach { customCat ->
                        val selected = selectedCustomCategory == customCat && !isAddingCustomCategory
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) RoyalPurple else VioletMist,
                            border = if (selected) null else BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.clickable {
                                selectedCustomCategory = customCat
                                isAddingCustomCategory = false
                            }
                        ) {
                            Text(
                                text = customCat,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PureWhite else RoyalPurple,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isAddingCustomCategory) ElectricBlue else IceBlue,
                        modifier = Modifier.clickable {
                            isAddingCustomCategory = !isAddingCustomCategory
                            if (!isAddingCustomCategory) customCategoryInput = ""
                        }
                    ) {
                        Text(
                            text = "+ Custom",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isAddingCustomCategory) PureWhite else ElectricBlue,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                if (isAddingCustomCategory) {
                    OutlinedTextField(
                        value = customCategoryInput,
                        onValueChange = { customCategoryInput = it },
                        label = { Text("Custom category name") },
                        placeholder = { Text("e.g., Campus, Finance, Movies") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = LavenderBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Deadline Picker (Presets + Custom)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Poll Deadline",
                    style = MaterialTheme.typography.titleMedium,
                    color = IndigoInk
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    durations.forEach { dur ->
                        val selected = !isCustomDeadline && dur == selectedDuration
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) ElectricBlue else VioletMist,
                            modifier = Modifier.clickable {
                                selectedDuration = dur
                                isCustomDeadline = false
                            }
                        ) {
                            Text(
                                text = dur,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PureWhite else RoyalPurple,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCustomDeadline) RoyalPurple else IceBlue,
                        modifier = Modifier.clickable { isCustomDeadline = true }
                    ) {
                        Text(
                            text = "Custom",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCustomDeadline) PureWhite else ElectricBlue,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                if (isCustomDeadline) {
                    OutlinedTextField(
                        value = customDeadlineInput,
                        onValueChange = { customDeadlineInput = it },
                        label = { Text("Custom deadline") },
                        placeholder = { Text("e.g., 48h, or Dec 31 6:00 PM") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalPurple,
                            unfocusedBorderColor = LavenderBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Anonymous Voting Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VioletMist,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Allow anonymous voting",
                            style = MaterialTheme.typography.titleMedium,
                            color = IndigoInk
                        )
                        Text(
                            text = "Voters can hide their identity on this poll",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateViolet
                        )
                    }
                    Switch(
                        checked = allowAnonymous,
                        onCheckedChange = { allowAnonymous = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = RoyalPurple
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Gradient Publish Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .alpha(if (canPublish) 1f else 0.45f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PollivaGradients.primaryButton)
                    .clickable(enabled = canPublish) {
                        val finalCustomCat = if (isAddingCustomCategory) {
                            customCategoryInput.trim().takeIf { it.isNotEmpty() }
                        } else {
                            selectedCustomCategory
                        }
                        val finalDeadline = if (isCustomDeadline && customDeadlineInput.isNotBlank()) {
                            customDeadlineInput.trim()
                        } else {
                            selectedDuration
                        }
                        onCreatePoll(
                            question,
                            description,
                            options.toList(),
                            selectedCategory,
                            finalCustomCat,
                            finalDeadline,
                            allowMultiple,
                            allowAnonymous,
                            imageUri,
                            coverThemeIndex
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Publish Poll",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showAiAssistant) {
        AiPollAssistantSheet(
            initialQuestion = question,
            initialCategory = selectedCategory,
            initialTab = aiInitialTab,
            onDismiss = { showAiAssistant = false },
            onApplyFullSuggestion = { suggestion ->
                question = suggestion.question
                description = suggestion.description
                options.clear()
                options.addAll(suggestion.options)
                selectedCategory = suggestion.category
                selectedCustomCategory = null
                isAddingCustomCategory = false
                showAiAssistant = false
            },
            onApplyImprovedQuestion = { improved ->
                question = improved
                showAiAssistant = false
            },
            onApplyOptions = { suggested ->
                options.clear()
                options.addAll(suggested)
                showAiAssistant = false
            }
        )
    }
}
