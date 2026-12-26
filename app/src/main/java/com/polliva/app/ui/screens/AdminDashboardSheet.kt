package com.polliva.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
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
import com.polliva.app.model.PollCategory
import com.polliva.app.model.PollivaUiState
import com.polliva.app.ui.components.PollChartPalette
import com.polliva.app.ui.theme.CoralAlert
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardSheet(
    uiState: PollivaUiState,
    onDismiss: () -> Unit,
    onToggleUserSuspension: (String) -> Unit,
    onCycleUserRole: (String) -> Unit,
    onResolveReport: (String, Boolean) -> Unit,
    onModerateComment: (String, Boolean) -> Unit,
    onAddCategory: (String) -> Unit,
    onRemoveCategory: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Activity", "Users", "Reports", "Moderate", "Categories")
    var newCategoryName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp),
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
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Admin Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Users, reports, moderation & live telemetry",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateViolet)
                }
            }

            // Admin Tab Bar
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs.size) { idx ->
                    val selected = idx == selectedTab
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) RoyalPurple else MaterialTheme.colorScheme.background,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.clickable { selectedTab = idx }
                    ) {
                        Text(
                            text = tabs[idx],
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Tab Body
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp, max = 440.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    // 0: Monitor Application Activity
                    0 -> {
                        item {
                            val totalVotes = uiState.polls.sumOf { it.totalVotes }
                            val pendingReports = uiState.reportedPolls.count { it.status == "Pending" }
                            val totalComments = uiState.polls.sumOf { it.totalCommentsCount }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AdminMetricCard(
                                        title = "Active Polls",
                                        value = "${uiState.polls.size}",
                                        accent = RoyalPurple,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AdminMetricCard(
                                        title = "Total Votes",
                                        value = "$totalVotes",
                                        accent = ElectricBlue,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AdminMetricCard(
                                        title = "Open Reports",
                                        value = "$pendingReports",
                                        accent = if (pendingReports > 0) CoralAlert else EmeraldSuccess,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AdminMetricCard(
                                        title = "Discussions",
                                        value = "$totalComments",
                                        accent = EmeraldSuccess,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        item {
                            val categories = PollCategory.entries.filter { it != PollCategory.ALL }
                            val maxVotes = categories.maxOfOrNull { cat ->
                                uiState.polls.filter { it.category == cat }.sumOf { it.totalVotes }
                            }?.coerceAtLeast(1) ?: 1

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Category Participation Monitor",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    categories.forEachIndexed { idx, cat ->
                                        val catVotes = uiState.polls.filter { it.category == cat }.sumOf { it.totalVotes }
                                        val ratio = (catVotes.toFloat() / maxVotes.toFloat()).coerceIn(0.05f, 1f)
                                        val barColor = PollChartPalette[idx % PollChartPalette.size]
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(cat.label, style = MaterialTheme.typography.labelSmall, color = SlateViolet)
                                                Text("$catVotes votes", style = MaterialTheme.typography.labelSmall, color = barColor, fontWeight = FontWeight.Bold)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(7.dp)
                                                    .clip(CircleShape)
                                                    .background(VioletMist)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(ratio)
                                                        .fillMaxHeight()
                                                        .clip(CircleShape)
                                                        .background(barColor)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 1: Manage Users
                    1 -> {
                        items(uiState.managedUsers, key = { it.id }) { user ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(user.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                            Text("${user.handle} • Trust ${user.trustScore}%", style = MaterialTheme.typography.labelSmall, color = SlateViolet)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (user.isSuspended) CoralAlert.copy(alpha = 0.14f) else IceBlue
                                        ) {
                                            Text(
                                                text = if (user.isSuspended) "Suspended" else user.role,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (user.isSuspended) CoralAlert else ElectricBlue,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = VioletMist,
                                            modifier = Modifier.clickable { onCycleUserRole(user.id) }
                                        ) {
                                            Text(
                                                text = "Cycle Role",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoyalPurple,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (user.isSuspended) EmeraldSuccess.copy(alpha = 0.14f) else CoralAlert.copy(alpha = 0.12f),
                                            modifier = Modifier.clickable { onToggleUserSuspension(user.id) }
                                        ) {
                                            Text(
                                                text = if (user.isSuspended) "Restore User" else "Suspend",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (user.isSuspended) EmeraldSuccess else CoralAlert,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2: Review Reported Polls
                    2 -> {
                        items(uiState.reportedPolls, key = { it.id }) { report ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Reported by ${report.reporterHandle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateViolet
                                        )
                                        Text(
                                            text = report.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (report.status == "Pending") CoralAlert else EmeraldSuccess,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(report.question, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Reason: ${report.reason}", style = MaterialTheme.typography.bodyMedium, color = CoralAlert)

                                    if (report.status == "Pending") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = IceBlue,
                                                modifier = Modifier.clickable { onResolveReport(report.id, false) }
                                            ) {
                                                Text(
                                                    text = "Dismiss",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ElectricBlue,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = CoralAlert.copy(alpha = 0.14f),
                                                modifier = Modifier.clickable { onResolveReport(report.id, true) }
                                            ) {
                                                Text(
                                                    text = "Remove Poll",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CoralAlert,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3: Moderate Discussions
                    3 -> {
                        items(uiState.flaggedComments, key = { it.id }) { item ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(item.authorHandle, style = MaterialTheme.typography.labelLarge, color = RoyalPurple)
                                        Text(
                                            text = item.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.status == "Pending") CoralAlert else EmeraldSuccess,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text("\"${item.commentText}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(item.reason, style = MaterialTheme.typography.labelSmall, color = SlateViolet)

                                    if (item.status == "Pending") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = EmeraldSuccess.copy(alpha = 0.14f),
                                                modifier = Modifier.clickable { onModerateComment(item.id, false) }
                                            ) {
                                                Text(
                                                    text = "Approve",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldSuccess,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = CoralAlert.copy(alpha = 0.14f),
                                                modifier = Modifier.clickable { onModerateComment(item.id, true) }
                                            ) {
                                                Text(
                                                    text = "Remove Comment",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CoralAlert,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4: Manage Categories
                    else -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newCategoryName,
                                    onValueChange = { newCategoryName = it },
                                    placeholder = { Text("New category name...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalPurple,
                                        unfocusedBorderColor = LavenderBorder
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(PollivaGradients.primaryButton)
                                        .clickable {
                                            if (newCategoryName.isNotBlank()) {
                                                onAddCategory(newCategoryName)
                                                newCategoryName = ""
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Add category", tint = PureWhite)
                                }
                            }
                        }

                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PollCategory.entries.filter { it != PollCategory.ALL }.forEach { cat ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = IceBlue
                                    ) {
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ElectricBlue,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                uiState.customCategories.forEach { custom ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = VioletMist
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = custom,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = RoyalPurple
                                            )
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete category",
                                                tint = CoralAlert,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { onRemoveCategory(custom) }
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
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = SlateViolet)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
