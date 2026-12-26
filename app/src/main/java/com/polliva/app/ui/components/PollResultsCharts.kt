package com.polliva.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.polliva.app.model.Poll
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.EmeraldSuccess
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.LuminousViolet
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SkyBlue
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.SoftAlabaster
import com.polliva.app.ui.theme.SoftViolet
import kotlin.math.roundToInt

val PollChartPalette: List<Color> = listOf(
    RoyalPurple,
    ElectricBlue,
    LuminousViolet,
    SkyBlue,
    EmeraldSuccess,
    SoftViolet
)

@Composable
fun LivePollChartsPanel(
    poll: Poll,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SoftAlabaster,
        border = BorderStroke(1.dp, LavenderBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = IndigoInk
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite,
                    border = BorderStroke(1.dp, LavenderBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccess)
                        )
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Donut Chart + Color Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedDonutChart(
                    poll = poll,
                    modifier = Modifier.size(112.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    poll.options.forEachIndexed { index, option ->
                        val color = PollChartPalette[index % PollChartPalette.size]
                        val pct = (poll.percentageFor(option) * 100).roundToInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = option.text,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IndigoInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelLarge,
                                color = color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Colorful Vertical Column Chart
            AnimatedColumnChart(poll = poll)

            // Unique Consensus Meter
            ConsensusMeter(poll = poll)

            // Estimated Voting Trend Predictions (clearly distinguished from Actual Results)
            PollPredictionPanel(poll = poll)
        }
    }
}

@Composable
private fun AnimatedDonutChart(
    poll: Poll,
    modifier: Modifier = Modifier
) {
    val total = poll.totalVotes.coerceAtLeast(1)
    val animatedSweepFractions = poll.options.mapIndexed { index, option ->
        val target = option.votes.toFloat() / total.toFloat()
        animateFloatAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            label = "donut_slice_$index"
        ).value
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(108.dp)) {
            val strokeWidth = 18.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            val arcSize = Size(diameter, diameter)

            if (poll.totalVotes == 0) {
                drawArc(
                    color = LavenderBorder,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            } else {
                var startAngle = -90f
                animatedSweepFractions.forEachIndexed { index, fraction ->
                    val sweep = (fraction * 360f).coerceAtLeast(0f)
                    if (sweep > 0.5f) {
                        drawArc(
                            color = PollChartPalette[index % PollChartPalette.size],
                            startAngle = startAngle,
                            sweepAngle = (sweep - 2f).coerceAtLeast(0.5f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                    startAngle += sweep
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${poll.totalVotes}",
                style = MaterialTheme.typography.titleMedium,
                color = IndigoInk,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "votes",
                style = MaterialTheme.typography.labelSmall,
                color = SlateViolet
            )
        }
    }
}

@Composable
private fun AnimatedColumnChart(
    poll: Poll
) {
    val maxVotes = poll.options.maxOfOrNull { it.votes }?.coerceAtLeast(1) ?: 1

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(PureWhite)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        poll.options.forEachIndexed { index, option ->
            val color = PollChartPalette[index % PollChartPalette.size]
            val ratio = (option.votes.toFloat() / maxVotes.toFloat()).coerceIn(0.08f, 1f)
            val animatedHeight by animateFloatAsState(
                targetValue = ratio,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "col_bar_$index"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "${option.votes}",
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.58f)
                        .fillMaxHeight(animatedHeight * 0.72f)
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(color)
                )
            }
        }
    }
}
