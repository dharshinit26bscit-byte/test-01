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
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.polliva.app.model.Poll
import com.polliva.app.model.PollComment
import com.polliva.app.ui.theme.CoralAlert
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.PollivaGradients
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.VioletMist
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscussionSheet(
    poll: Poll,
    onDismiss: () -> Unit,
    onAddComment: (text: String, sharedOptionText: String?, replyToCommentId: String?) -> Unit,
    onToggleCommentLike: (commentId: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var commentText by remember { mutableStateOf("") }
    var selectedSharedOption by remember { mutableStateOf<String?>(null) }
    var replyingTo by remember { mutableStateOf<PollComment?>(null) }

    val leading = poll.leadingOption
    val leadingPct = leading?.let { (poll.percentageFor(it) * 100).roundToInt() } ?: 0
    val consensusPct = (poll.consensusScore * 100).roundToInt()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Forum,
                        contentDescription = null,
                        tint = RoyalPurple,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Discussion (${poll.totalCommentsCount})",
                        style = MaterialTheme.typography.titleLarge,
                        color = IndigoInk
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateViolet)
                }
            }

            // Live Poll Results Summary Strip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftAlabaster,
                border = BorderStroke(1.dp, LavenderBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = poll.question,
                        style = MaterialTheme.typography.titleMedium,
                        color = IndigoInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (leading != null && poll.totalVotes > 0) {
                                "Leading ($leadingPct%): ${leading.text}"
                            } else {
                                "${poll.totalVotes} votes"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VioletMist
                        ) {
                            Text(
                                text = "$consensusPct% ${poll.consensusLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalPurple,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Comments List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 340.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (poll.comments.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftAlabaster,
                            border = BorderStroke(1.dp, LavenderBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Start the conversation",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IndigoInk
                                )
                                Text(
                                    text = "Share which option you're backing or discuss the live results.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateViolet
                                )
                            }
                        }
                    }
                } else {
                    items(poll.comments, key = { it.id }) { comment ->
                        CommentThreadItem(
                            comment = comment,
                            onLike = { onToggleCommentLike(comment.id) },
                            onReply = {
                                replyingTo = comment
                                selectedSharedOption = null
                            },
                            onLikeReply = { replyId -> onToggleCommentLike(replyId) }
                        )
                    }
                }
            }

            HorizontalDivider(color = LavenderBorder)

            // Share Option Tag Picker (when posting a top-level comment)
            if (replyingTo == null) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Share an option you back (optional):",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateViolet,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(poll.options, key = { it.id }) { option ->
                            val selected = selectedSharedOption == option.text
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) RoyalPurple else IceBlue,
                                modifier = Modifier.clickable {
                                    selectedSharedOption = if (selected) null else option.text
                                }
                            ) {
                                Text(
                                    text = option.text,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) PureWhite else ElectricBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Replying To Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VioletMist)
                        .padding(horizontal = 20.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Replying to ${replyingTo?.authorHandle}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPurple
                    )
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateViolet,
                        modifier = Modifier.clickable { replyingTo = null }
                    )
                }
            }

            // Comment Composer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = {
                        Text(
                            if (replyingTo != null) "Write a reply..."
                            else "Share your thoughts on these results..."
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalPurple,
                        unfocusedBorderColor = LavenderBorder
                    ),
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PollivaGradients.primaryButton)
                        .clickable {
                            if (commentText.isNotBlank()) {
                                onAddComment(
                                    commentText,
                                    if (replyingTo == null) selectedSharedOption else null,
                                    replyingTo?.id
                                )
                                commentText = ""
                                selectedSharedOption = null
                                replyingTo = null
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send comment",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentThreadItem(
    comment: PollComment,
    onLike: () -> Unit,
    onReply: () -> Unit,
    onLikeReply: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CommentCard(
            comment = comment,
            onLike = onLike,
            onReply = onReply,
            showReplyButton = true
        )

        if (comment.replies.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(start = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                comment.replies.forEach { reply ->
                    CommentCard(
                        comment = reply,
                        onLike = { onLikeReply(reply.id) },
                        onReply = {},
                        showReplyButton = false
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentCard(
    comment: PollComment,
    onLike: () -> Unit,
    onReply: () -> Unit,
    showReplyButton: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftAlabaster,
        border = BorderStroke(1.dp, LavenderBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(VioletMist),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = comment.authorInitials,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = comment.authorName,
                    style = MaterialTheme.typography.labelLarge,
                    color = IndigoInk
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${comment.authorHandle} • ${comment.timeAgo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateViolet
                )
            }

            if (!comment.sharedOptionText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = IceBlue
                ) {
                    Text(
                        text = "Backing: ${comment.sharedOptionText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium,
                color = IndigoInk
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onLike),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (comment.isLiked) CoralAlert else SlateViolet,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${comment.likes}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (comment.isLiked) CoralAlert else SlateViolet
                    )
                }

                if (showReplyButton) {
                    Row(
                        modifier = Modifier.clickable(onClick = onReply),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = "Reply",
                            tint = RoyalPurple,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Reply",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalPurple,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
