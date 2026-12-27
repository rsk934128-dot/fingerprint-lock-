package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.model.ScannerStyle

val LocalScannerPalette = staticCompositionLocalOf { ScannerStyle.CYBER_CYAN.palette() }

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FingerprintLockTheme(
    scannerStyle: ScannerStyle = ScannerStyle.CYBER_CYAN,
    content: @Composable () -> Unit
) {
    val palette = scannerStyle.palette()

    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.container,
        onPrimaryContainer = palette.primary,
        secondary = palette.secondary,
        onSecondary = palette.onPrimary,
        secondaryContainer = ObsidianContainerHigh,
        onSecondaryContainer = TextPrimary,
        tertiary = palette.glow,
        onTertiary = TextPrimary,
        background = ObsidianVoid,
        onBackground = TextPrimary,
        surface = ObsidianSurface,
        onSurface = TextPrimary,
        surfaceVariant = ObsidianContainer,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = ObsidianVoid,
        surfaceContainerLow = ObsidianContainerLow,
        surfaceContainer = ObsidianContainer,
        surfaceContainerHigh = ObsidianContainerHigh,
        outline = ObsidianBorder,
        outlineVariant = ObsidianBorder.copy(alpha = 0.5f),
        error = ErrorCrimson,
        onError = ObsidianVoid,
        errorContainer = ErrorCrimson.copy(alpha = 0.16f),
        onErrorContainer = ErrorCrimson
    )

    CompositionLocalProvider(LocalScannerPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
