package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.HapticPattern
import com.example.util.FeedbackHelper
import kotlin.math.abs

@Composable
fun HapticPatternWaveform(
    pattern: HapticPattern,
    strength: Float,
    customPulses: Int = 3,
    customDurationMs: Int = 40,
    customGapMs: Int = 70,
    isPlaying: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    height: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val bars = remember(pattern, strength, customPulses, customDurationMs, customGapMs) {
        FeedbackHelper.previewBarsForPattern(
            pattern = pattern,
            strength = strength,
            customPulses = customPulses,
            customDurationMs = customDurationMs,
            customGapMs = customGapMs
        )
    }

    val infinite = rememberInfiniteTransition(label = "haptic_wave_cursor")
    val sweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 620 else 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val count = bars.size
        if (count == 0) return@Canvas
        val gap = size.width * 0.018f
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)
        val centerY = size.height / 2f
        val minBarH = size.height * 0.14f
        val maxBarH = size.height * 0.88f

        bars.forEachIndexed { index, amplitude ->
            val x = index * (barWidth + gap)
            val normPos = (index + 0.5f) / count.toFloat()
            val dist = abs(normPos - sweep)
            val activeBoost = if (isPlaying) {
                (1f - (dist / 0.16f)).coerceIn(0f, 1f)
            } else {
                0f
            }

            val baseH = minBarH + (maxBarH - minBarH) * amplitude
            val h = (baseH * (1f + activeBoost * 0.22f)).coerceAtMost(size.height)
            val isPulseBar = amplitude > 0.06f

            val barColor = when {
                isPlaying && activeBoost > 0.2f -> accentColor
                isPulseBar -> accentColor.copy(alpha = 0.55f + amplitude * 0.4f)
                else -> Color.White.copy(alpha = 0.16f)
            }

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, centerY - h / 2f),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
