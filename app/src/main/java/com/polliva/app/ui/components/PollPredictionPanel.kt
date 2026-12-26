package com.polliva.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.polliva.app.model.Poll
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.LuminousViolet
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.VioletMist
import kotlin.math.roundToInt

@Composable
fun PollPredictionPanel(
    poll: Poll,
    modifier: Modifier = Modifier
) {
    val total = poll.totalVotes.coerceAtLeast(1)
    val sortedOptions = poll.options.sortedByDescending { it.votes }
    val first = sortedOptions.getOrNull(0)
    val second = sortedOptions.getOrNull(1)

    val marginPct = if (first != null && second != null) {
        ((first.votes - second.votes).toFloat() / total.toFloat()) * 100f
    } else 0f

    val trendLabel = when {
        poll.totalVotes == 0 -> "Awaiting Votes"
        marginPct < 7f -> "Tight Race"
        poll.consensusScore >= 0.45f -> "Strong Momentum"
        else -> "Steady Lead"
    }

    val confidenceLabel = when {
        poll.totalVotes >= 500 -> "High Confidence"
        poll.totalVotes >= 100 -> "Moderate Confidence"
        else -> "Early Estimate"
    }

    val projectedTotalVotes = if (poll.totalVotes == 0) 0 else (poll.totalVotes * 1.28f).roundToInt()

    // Compute projected shares with momentum weighting for the leading option
    val projectedShares = poll.options.mapIndexed { idx, opt ->
        val actual = poll.percentageFor(opt)
        val isLeader = opt.id == first?.id
        val adjustment = when {
            poll.totalVotes == 0 -> 1f / poll.options.size.coerceAtLeast(1)
            isLeader -> (actual + 0.035f).coerceAtMost(0.95f)
            else -> (actual - (0.035f / (poll.options.size - 1).coerceAtLeast(1))).coerceAtLeast(0.02f)
        }
        Triple(idx, opt.text, actual to adjustment)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.2.dp, LuminousViolet.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Clear Distinction Banner: Estimated Forecast vs Actual Results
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
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = null,
                        tint = LuminousViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Trend Prediction",
                        style = MaterialTheme.typography.titleMedium,
                        color = IndigoInk
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = VioletMist
                ) {
                    Text(
                        text = "ESTIMATE • NOT ACTUAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalPurple,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Summary Metrics: Trend + Projected Turnout + Confidence
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftAlabaster)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Trend", style = MaterialTheme.typography.labelSmall, color = SlateViolet)
                    Text(
                        text = trendLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Est. Turnout", style = MaterialTheme.typography.labelSmall, color = SlateViolet)
                    Text(
                        text = "~$projectedTotalVotes votes",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricBlue,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Confidence", style = MaterialTheme.typography.labelSmall, color = SlateViolet)
                    Text(
                        text = confidenceLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = IndigoInk,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Legend distinguishing Actual vs Predicted
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(ElectricBlue)
                    )
                    Text(
                        text = "Actual Result",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateViolet
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(LuminousViolet.copy(alpha = 0.35f))
                            .border(1.dp, RoyalPurple, CircleShape)
                    )
                    Text(
                        text = "Projected Trend",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalPurple,
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            // Side-by-side Actual vs Projected Bars per Option
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                projectedShares.forEach { (_, text, pair) ->
                    val actual = pair.first
                    val projected = pair.second
                    val actualPct = (actual * 100).roundToInt()
                    val projPct = (projected * 100).roundToInt()

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.labelSmall,
                                color = IndigoInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$actualPct% actual → Est. $projPct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalPurple,
                                fontWeight = FontWeight.SemiBold,
                                fontStyle = FontStyle.Italic
                            )
                        }

                        // Actual Bar (Solid)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(IceBlue)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(actual.coerceIn(0.02f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(ElectricBlue)
                            )
                        }

                        // Projected Bar (Outlined & Translucent to distinguish from Actual)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(SoftAlabaster)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(projected.coerceIn(0.02f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(LuminousViolet.copy(alpha = 0.35f))
                                    .border(1.dp, RoyalPurple.copy(alpha = 0.7f), CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}
