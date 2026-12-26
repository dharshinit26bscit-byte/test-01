package com.polliva.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polliva.app.ui.theme.DeepPurple
import com.polliva.app.ui.theme.ElectricBlue
import com.polliva.app.ui.theme.LuminousViolet
import com.polliva.app.ui.theme.PureWhite
import com.polliva.app.ui.theme.RoyalPurple
import com.polliva.app.ui.theme.SkyBlue
import com.polliva.app.ui.theme.SoftViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Entrance animatables
    val logoScale = remember { Animatable(0.6f) }
    val logoAlpha = remember { Animatable(0f) }

    val bar1Progress = remember { Animatable(0f) }
    val bar2Progress = remember { Animatable(0f) }
    val bar3Progress = remember { Animatable(0f) }

    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(24f) }

    val messageAlpha = remember { Animatable(0f) }
    val messageOffsetY = remember { Animatable(20f) }

    val progressBarFill = remember { Animatable(0f) }

    // Ambient floating glow
    val infiniteTransition = rememberInfiniteTransition(label = "splash_ambient")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val orbShift by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_shift"
    )

    LaunchedEffect(Unit) {
        // 1. Logo card pops in smoothly
        launch {
            logoAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        // 2. Staggered poll bars inside the logo
        delay(180)
        launch { bar1Progress.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 260f)) }
        delay(90)
        launch { bar2Progress.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 260f)) }
        delay(90)
        launch { bar3Progress.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 260f)) }

        // 3. Brand title slides up
        delay(120)
        launch { titleAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
        launch { titleOffsetY.animateTo(0f, tween(500, easing = FastOutSlowInEasing)) }

        // 4. Creative welcome message fades in
        delay(180)
        launch { messageAlpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing)) }
        launch { messageOffsetY.animateTo(0f, tween(550, easing = FastOutSlowInEasing)) }

        // 5. Smooth bottom loader fill & exit
        progressBarFill.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
        delay(220)
        onSplashFinished()
    }

    val splashGradient = Brush.linearGradient(
        colors = listOf(
            DeepPurple,
            RoyalPurple,
            LuminousViolet,
            ElectricBlue
        ),
        start = Offset(0f, 0f),
        end = Offset(1100f, 1900f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(splashGradient)
    ) {
        // Ambient translucent orbs for depth
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset { IntOffset(-70 + orbShift.roundToInt(), -60) }
                .scale(glowPulse)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(SoftViolet.copy(alpha = 0.30f), Color.Transparent)
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(300.dp)
                .offset { IntOffset(80 - orbShift.roundToInt(), 90) }
                .scale(glowPulse)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(SkyBlue.copy(alpha = 0.34f), Color.Transparent)
                    )
                )
        )

        // Centerpiece Logo & Welcome Message
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Custom Glassmorphic Polliva Logo Badge
            Surface(
                modifier = Modifier
                    .size(112.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
                shape = RoundedCornerShape(32.dp),
                color = PureWhite.copy(alpha = 0.16f),
                border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.45f)),
                shadowElevation = 0.dp
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(60.dp)) {
                        val barWidth = size.width * 0.22f
                        val gap = size.width * 0.12f
                        val startX = (size.width - (barWidth * 3 + gap * 2)) / 2f
                        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

                        // Bar 1 (medium)
                        val b1Max = size.height * 0.56f
                        val b1Height = b1Max * bar1Progress.value
                        drawRoundRect(
                            color = PureWhite.copy(alpha = 0.88f),
                            topLeft = Offset(startX, size.height - b1Height),
                            size = Size(barWidth, b1Height),
                            cornerRadius = radius
                        )

                        // Bar 2 (tallest center peak)
                        val b2Max = size.height * 0.88f
                        val b2Height = b2Max * bar2Progress.value
                        drawRoundRect(
                            color = PureWhite,
                            topLeft = Offset(startX + barWidth + gap, size.height - b2Height),
                            size = Size(barWidth, b2Height),
                            cornerRadius = radius
                        )

                        // Bar 3 (short-medium accent)
                        val b3Max = size.height * 0.42f
                        val b3Height = b3Max * bar3Progress.value
                        drawRoundRect(
                            color = Color(0xFFDBEAFE),
                            topLeft = Offset(startX + (barWidth + gap) * 2, size.height - b3Height),
                            size = Size(barWidth, b3Height),
                            cornerRadius = radius
                        )

                        // Top-right spark dot above bar 3
                        if (bar3Progress.value > 0.5f) {
                            drawCircle(
                                color = PureWhite,
                                radius = barWidth * 0.34f * bar3Progress.value,
                                center = Offset(
                                    startX + (barWidth + gap) * 2 + barWidth / 2f,
                                    size.height * 0.26f
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Brand Name
            Text(
                text = "Polliva",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 40.sp,
                    letterSpacing = (-1).sp
                ),
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .alpha(titleAlpha.value)
                    .offset { IntOffset(0, titleOffsetY.value.roundToInt()) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Creative Welcome Message
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .alpha(messageAlpha.value)
                    .offset { IntOffset(0, messageOffsetY.value.roundToInt()) }
            ) {
                Text(
                    text = "Every voice sparks a pulse.",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = "Ask boldly  •  Vote live  •  See consensus",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite.copy(alpha = 0.92f),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Bottom Smooth Progress Indicator
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressBarFill.value)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(PureWhite)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Preparing your live feed",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.78f)
                )
            }
        }
    }
}
