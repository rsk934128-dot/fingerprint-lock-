package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Obsidian OLED palette
val ObsidianVoid = Color(0xFF060911)
val ObsidianSurface = Color(0xFF0C121E)
val ObsidianContainerLow = Color(0xFF101726)
val ObsidianContainer = Color(0xFF151F33)
val ObsidianContainerHigh = Color(0xFF1D2A42)
val ObsidianBorder = Color(0xFF283857)

val TextPrimary = Color(0xFFF4F7FC)
val TextSecondary = Color(0xFF9BAAC7)
val TextMuted = Color(0xFF697A99)

val SuccessEmerald = Color(0xFF10E8A0)
val ErrorCrimson = Color(0xFFFF4D6D)
val WarningAmber = Color(0xFFFFB703)

// Scanner-specific luminous accent pairs
val CyberCyanPrimary = Color(0xFF00E5FF)
val CyberCyanSecondary = Color(0xFF00F5A0)
val CyberCyanGlow = Color(0xFF00A8CC)

val SolarGoldPrimary = Color(0xFFFFD166)
val SolarGoldSecondary = Color(0xFFFF8C42)
val SolarGoldGlow = Color(0xFFE09F3E)

val EmeraldPulsePrimary = Color(0xFF00F5A0)
val EmeraldPulseSecondary = Color(0xFF00D2FF)
val EmeraldPulseGlow = Color(0xFF059669)

val CosmicVioletPrimary = Color(0xFFC084FC)
val CosmicVioletSecondary = Color(0xFFF472B6)
val CosmicVioletGlow = Color(0xFF7C3AED)

data class ScannerPalette(
    val primary: Color,
    val secondary: Color,
    val glow: Color,
    val container: Color,
    val onPrimary: Color
)
