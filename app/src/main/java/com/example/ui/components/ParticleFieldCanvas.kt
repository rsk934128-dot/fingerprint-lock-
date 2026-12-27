package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SuccessEmerald
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val phase: Float,
    val isChargingSpark: Boolean
)

@Composable
fun ParticleFieldCanvas(
    primaryColor: Color,
    secondaryColor: Color,
    isCharging: Boolean,
    dimmed: Boolean,
    modifier: Modifier = Modifier
) {
    val particles = remember {
        val rng = Random(42)
        List(30) { idx ->
            FloatingParticle(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.9f,
                radiusDp = 1.4f + rng.nextFloat() * 2.4f,
                phase = rng.nextFloat() * 6.28f,
                isChargingSpark = idx % 3 == 0
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "particles")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCharging) 5200 else 9500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    val dimFactor = if (dimmed) 0.45f else 1f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        particles.forEachIndexed { idx, p ->
            val progress = (drift * p.speed + p.yOffset) % 1f
            val y = h * (1f - progress)
            val sway = sin((progress * 6.28f + p.phase).toDouble()).toFloat() * 14.dp.toPx()
            val x = (w * p.xFraction + sway).coerceIn(0f, w)
            val edgeFade = when {
                progress < 0.14f -> progress / 0.14f
                progress > 0.86f -> (1f - progress) / 0.14f
                else -> 1f
            }
            val color = when {
                isCharging && p.isChargingSpark -> SuccessEmerald
                idx % 2 == 0 -> primaryColor
                else -> secondaryColor
            }
            val alpha = (if (isCharging && p.isChargingSpark) 0.72f else 0.36f) * edgeFade * dimFactor
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = p.radiusDp.dp.toPx() * (if (isCharging && p.isChargingSpark) 1.25f else 1f),
                center = Offset(x, y)
            )
        }
    }
}
