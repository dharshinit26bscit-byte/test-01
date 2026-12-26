package com.polliva.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.polliva.app.model.Poll
import com.polliva.app.ui.theme.CoralAlert
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.EmeraldSuccess
import com.polliva.app.ui.theme.IceBlue
import com.polliva.app.ui.theme.IndigoInk
import com.polliva.app.ui.theme.LavenderBorder
import com.polliva.app.ui.theme.LuminousViolet
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SlateViolet
import com.polliva.app.ui.theme.VioletMist
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ConsensusMeter(
    poll: Poll,
    modifier: Modifier = Modifier
) {
    val score = poll.consensusScore
    val animatedScore by animateFloatAsState(
        targetValue = score,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "consensus_gauge_score"
    )

    val badgeColor = when {
        poll.totalVotes == 0 -> SlateViolet
        score >= 0.75f -> EmeraldSuccess
        score >= 0.45f -> RoyalPurple
        score >= 0.20f -> ElectricBlue
        else -> CoralAlert
    }

    val leading = poll.leadingOption
    val leadingPct = leading?.let { (poll.percentageFor(it) * 100).roundToInt() } ?: 0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, LavenderBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Consensus Meter",
                    style = MaterialTheme.typography.titleMedium,
                    color = IndigoInk
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = poll.consensusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Semi-Circular Arc Gauge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Canvas(
                    modifier = Modifier
                        .size(width = 200.dp, height = 104.dp)
                ) {
                    val strokeWidth = 14.dp.toPx()
                    val diameter = size.width - strokeWidth
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    val arcSize = Size(diameter, diameter)

                    // Background track
                    drawArc(
                        color = VioletMist,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active consensus gradient arc
                    val sweep = (animatedScore * 180f).coerceAtLeast(2f)
                    drawArc(
                        brush = Brush.horizontalGradient(
                            colors = listOf(CoralAlert, ElectricBlue, LuminousViolet, RoyalPurple)
                        ),
                        startAngle = 180f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Glowing tip indicator dot
                    val angleRad = (180.0 + sweep) * (PI / 180.0)
                    val radius = diameter / 2f
                    val centerX = size.width / 2f
                    val centerY = strokeWidth / 2f + radius
                    val tipX = centerX + (radius * cos(angleRad)).toFloat()
                    val tipY = centerY + (radius * sin(angleRad)).toFloat()

                    drawCircle(
                        color = PureWhite,
                        radius = strokeWidth * 0.48f,
                        center = Offset(tipX, tipY)
                    )
                    drawCircle(
                        color = RoyalPurple,
                        radius = strokeWidth * 0.28f,
                        center = Offset(tipX, tipY)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = "${(animatedScore * 100).roundToInt()}%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IndigoInk,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Agreement Index",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateViolet
                    )
                }
            }

            // Split <-> Unified Scale Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Divided", style = MaterialTheme.typography.labelSmall, color = SlateViolet)
                Text("Balanced", style = MaterialTheme.typography.labelSmall, color = SlateViolet)
                Text("Unified", style = MaterialTheme.typography.labelSmall, color = RoyalPurple)
            }

            if (leading != null && poll.totalVotes > 0) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = IceBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Top pick ($leadingPct%): ${leading.text}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}
