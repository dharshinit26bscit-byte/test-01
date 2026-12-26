package com.polliva.app.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Brand Palette: Purple, Blue, Violet & White
val PureWhite = Color(0xFFFFFFFF)
val SoftAlabaster = Color(0xFFF8F7FF)      // Crisp white with a whisper of violet
val VioletMist = Color(0xFFF3F0FF)         // Subtle card/chip tint
val LavenderBorder = Color(0xFFE6E0FF)     // Hairline borders on white cards

val RoyalPurple = Color(0xFF6D28D9)        // Primary brand purple
val DeepPurple = Color(0xFF4C1D95)         // High-emphasis dark purple
val LuminousViolet = Color(0xFF8B5CF6)     // Tertiary / interactive violet
val SoftViolet = Color(0xFFA78BFA)         // Soft accent violet

val ElectricBlue = Color(0xFF2563EB)       // Secondary brand blue
val SkyBlue = Color(0xFF3B82F6)            // Bright highlight blue
val IceBlue = Color(0xFFEFF6FF)            // Subtle blue container

// Text & Neutral Hierarchy
val IndigoInk = Color(0xFF1E1B4B)          // Primary text (deep indigo-slate)
val SlateViolet = Color(0xFF64748B)        // Secondary text
val MutedLilac = Color(0xFF94A3B8)         // Tertiary / placeholder text

// Semantic Colors
val EmeraldSuccess = Color(0xFF10B981)
val CoralAlert = Color(0xFFEF4444)

// Dark Mode Surfaces
val MidnightObsidian = Color(0xFF0F0D1D)
val DeepIndigoCard = Color(0xFF1A1632)
val DarkVioletBorder = Color(0xFF2E2754)
val CrispFrostText = Color(0xFFF8FAFC)
val MutedLavenderText = Color(0xFFCBD5E1)

object PollivaGradients {
    val brandHero = Brush.linearGradient(
        colors = listOf(DeepPurple, RoyalPurple, ElectricBlue),
        start = Offset(0f, 0f),
        end = Offset(1000f, 800f)
    )

    val primaryButton = Brush.horizontalGradient(
        colors = listOf(RoyalPurple, LuminousViolet, ElectricBlue)
    )

    val voteFillActive = Brush.horizontalGradient(
        colors = listOf(
            RoyalPurple.copy(alpha = 0.22f),
            LuminousViolet.copy(alpha = 0.18f),
            ElectricBlue.copy(alpha = 0.16f)
        )
    )

    val voteFillMuted = Brush.horizontalGradient(
        colors = listOf(
            VioletMist,
            IceBlue.copy(alpha = 0.65f)
        )
    )

    val avatarRing = Brush.sweepGradient(
        colors = listOf(RoyalPurple, ElectricBlue, LuminousViolet, RoyalPurple)
    )
}
