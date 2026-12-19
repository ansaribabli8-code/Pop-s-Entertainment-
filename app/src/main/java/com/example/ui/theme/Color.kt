package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Obsidian Palette
val VoidObsidian = Color(0xFF09090B)
val VelvetCharcoal = Color(0xFF111115)
val SmokedSlate = Color(0xFF18181E)
val ElevatedCard = Color(0xFF22222B)
val SurfaceHighest = Color(0xFF2B2B36)

// Luxury Brushed Gold Palette
val BrushedGold = Color(0xFFD4AF37)
val ChampagneGold = Color(0xFFF2D57E)
val AntiqueAmber = Color(0xFFA67C2E)
val DeepBronze = Color(0xFF5D4418)
val GoldWash = Color(0xFF261F10)

// Neutrals & Typography Ink
val AlabasterIvory = Color(0xFFF5F2EB)
val WarmParchment = Color(0xFFE0DACD)
val MutedPewter = Color(0xFFA3A09A)
val SubtleGraphite = Color(0xFF6E6B66)
val HairlineGoldSlate = Color(0xFF2E2C26)

// Semantic Accents
val DemoCrimson = Color(0xFFD94A4A)
val EmeraldLive = Color(0xFF3FA676)
val SoftError = Color(0xFFCF6679)
val InfoSlate = Color(0xFF6C9BCF)

// Reusable Cinematic Gradients
val GoldShimmerBrush = Brush.linearGradient(
    colors = listOf(AntiqueAmber, ChampagneGold, BrushedGold)
)

val ObsidianTopFade = Brush.verticalGradient(
    colors = listOf(VoidObsidian.copy(alpha = 0.85f), Color.Transparent)
)

val ObsidianBottomScrim = Brush.verticalGradient(
    colors = listOf(Color.Transparent, VoidObsidian.copy(alpha = 0.65f), VoidObsidian)
)

val GoldBorderBrush = Brush.linearGradient(
    colors = listOf(ChampagneGold.copy(alpha = 0.55f), AntiqueAmber.copy(alpha = 0.18f))
)
