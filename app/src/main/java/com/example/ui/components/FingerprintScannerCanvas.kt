package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ScannerStyle
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ScannerPalette
import com.example.ui.theme.SuccessEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ScannerVisualState {
    IDLE,
    SCANNING,
    TARGET_WINDOW,
    SUCCESS,
    ERROR,
    COOLDOWN
}

@Composable
fun FingerprintScannerCanvas(
    style: ScannerStyle,
    visualState: ScannerVisualState,
    progress: Float,
    currentBeat: Int = 0,
    targetBeat: Int = 2,
    showBeatDots: Boolean = false,
    isCharging: Boolean = false,
    dimmed: Boolean = false,
    size: Dp = 110.dp,
    modifier: Modifier = Modifier
) {
    val palette = style.palette()
    val infinite = rememberInfiniteTransition(label = "fp_scanner")

    val breathe by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val ripplePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                if (visualState == ScannerVisualState.SCANNING || visualState == ScannerVisualState.TARGET_WINDOW) 950 else 2100,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple"
    )

    val spinAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                if (visualState == ScannerVisualState.SCANNING || visualState == ScannerVisualState.TARGET_WINDOW) 1800 else 5600,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    val chargeSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "charge_spin"
    )

    val laserPos by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser"
    )

    val activePrimary = when (visualState) {
        ScannerVisualState.SUCCESS -> SuccessEmerald
        ScannerVisualState.ERROR, ScannerVisualState.COOLDOWN -> ErrorCrimson
        ScannerVisualState.TARGET_WINDOW -> SuccessEmerald
        else -> palette.primary
    }

    val activeSecondary = when (visualState) {
        ScannerVisualState.SUCCESS -> Color(0xFF6EE7B7)
        ScannerVisualState.ERROR, ScannerVisualState.COOLDOWN -> Color(0xFFFF8FA3)
        ScannerVisualState.TARGET_WINDOW -> palette.primary
        else -> palette.secondary
    }

    val isScanning = visualState == ScannerVisualState.SCANNING || visualState == ScannerVisualState.TARGET_WINDOW
    val dimAlpha = if (dimmed) 0.58f else 1f

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val minDim = this.size.minDimension
        val coreRadius = minDim * 0.33f
        val ringRadius = minDim * 0.40f

        // 1. Ambient luminous radial halo
        val glowAlpha = when {
            visualState == ScannerVisualState.SUCCESS -> 0.55f
            visualState == ScannerVisualState.ERROR -> 0.50f
            visualState == ScannerVisualState.COOLDOWN -> 0.36f
            visualState == ScannerVisualState.TARGET_WINDOW -> 0.58f
            isScanning -> 0.36f + progress * 0.24f
            else -> 0.14f + breathe * 0.12f
        } * dimAlpha
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    activePrimary.copy(alpha = glowAlpha),
                    activeSecondary.copy(alpha = glowAlpha * 0.35f),
                    Color.Transparent
                ),
                center = center,
                radius = minDim * 0.58f
            ),
            radius = minDim * 0.58f,
            center = center
        )

        // 2. Live charging outer energy ring when device is charging
        if (isCharging && visualState != ScannerVisualState.COOLDOWN && visualState != ScannerVisualState.ERROR) {
            drawChargingRing(
                center = center,
                radius = ringRadius + minDim * 0.088f,
                minDim = minDim,
                angle = chargeSpin,
                dimAlpha = dimAlpha
            )
        }

        // 3. Style-specific ambient & scanning motion effects
        when (style) {
            ScannerStyle.CYBER_CYAN -> drawCyberEffects(center, coreRadius, minDim, ripplePhase, isScanning, activePrimary.copy(alpha = dimAlpha), activeSecondary.copy(alpha = dimAlpha))
            ScannerStyle.SOLAR_GOLD -> drawSolarEffects(center, ringRadius, minDim, spinAngle, breathe, isScanning, activePrimary.copy(alpha = dimAlpha), activeSecondary.copy(alpha = dimAlpha))
            ScannerStyle.EMERALD_PULSE -> drawEmeraldEffects(center, ringRadius, minDim, spinAngle, ripplePhase, isScanning, activePrimary.copy(alpha = dimAlpha), activeSecondary.copy(alpha = dimAlpha))
            ScannerStyle.COSMIC_VIOLET -> drawCosmicEffects(center, ringRadius, minDim, spinAngle, breathe, isScanning, activePrimary.copy(alpha = dimAlpha), activeSecondary.copy(alpha = dimAlpha))
        }

        // 4. Dark frosted glass sensor disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0E1627).copy(alpha = if (dimmed) 0.94f else 0.88f),
                    Color(0xFF060911).copy(alpha = 0.96f)
                ),
                center = center,
                radius = coreRadius
            ),
            radius = coreRadius,
            center = center
        )

        // 5. Outer track ring
        drawCircle(
            color = activePrimary.copy(alpha = (if (isScanning) 0.28f else 0.22f) * dimAlpha),
            radius = ringRadius,
            center = center,
            style = Stroke(width = minDim * 0.018f)
        )

        // 6. Progress sweep arc
        val sweepValue = when (visualState) {
            ScannerVisualState.SUCCESS -> 360f
            ScannerVisualState.ERROR -> 360f
            else -> (progress * 360f).coerceIn(0f, 360f)
        }
        if (sweepValue > 0f) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(activePrimary.copy(alpha = dimAlpha), activeSecondary.copy(alpha = dimAlpha), activePrimary.copy(alpha = dimAlpha)),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = sweepValue,
                useCenter = false,
                topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                size = Size(ringRadius * 2f, ringRadius * 2f),
                style = Stroke(width = minDim * 0.032f, cap = StrokeCap.Round)
            )
        }

        // 7. Identical discrete beat indicator dots for SECRET_BEAT mode
        if (showBeatDots) {
            for (beat in 1..3) {
                val angleDeg = -130f + (beat - 1) * 40f
                val rad = angleDeg * (PI / 180.0)
                val dotR = ringRadius + minDim * 0.068f
                val dotCenter = Offset(
                    center.x + (dotR * cos(rad)).toFloat(),
                    center.y + (dotR * sin(rad)).toFloat()
                )
                val lit = beat <= currentBeat
                drawCircle(
                    color = if (lit) activePrimary.copy(alpha = dimAlpha) else Color.White.copy(alpha = 0.24f * dimAlpha),
                    radius = if (lit) minDim * 0.024f else minDim * 0.017f,
                    center = dotCenter
                )
            }
        }

        // 8. Fingerprint ridges or checkmark on success
        if (visualState == ScannerVisualState.SUCCESS) {
            drawSuccessCheckmark(center, coreRadius * 0.56f, minDim * 0.045f, SuccessEmerald)
        } else {
            drawFingerprintRidges(
                center = center,
                maxRadius = coreRadius * 0.72f,
                strokeWidth = minDim * 0.021f,
                primary = activePrimary.copy(alpha = dimAlpha),
                secondary = activeSecondary.copy(alpha = dimAlpha),
                glowProgress = when {
                    visualState == ScannerVisualState.ERROR -> 1f
                    visualState == ScannerVisualState.COOLDOWN -> 0.25f
                    isScanning -> (0.25f + progress * 0.75f)
                    else -> 0.55f + breathe * 0.25f
                },
                palette = palette
            )
        }

        // 9. Simulated biometric minutiae lock-on points during active scanning
        if (isScanning) {
            drawBiometricMinutiaeNodes(
                center = center,
                maxRadius = coreRadius * 0.72f,
                minDim = minDim,
                progress = progress,
                primary = activePrimary.copy(alpha = dimAlpha),
                secondary = activeSecondary.copy(alpha = dimAlpha)
            )
        }

        // 10. Horizontal biometric laser sweep during active scanning
        if (isScanning) {
            val scanTop = center.y - coreRadius * 0.78f
            val scanBottom = center.y + coreRadius * 0.78f
            val y = scanTop + (scanBottom - scanTop) * laserPos
            val halfW = coreRadius * 0.74f
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, activePrimary, activeSecondary, activePrimary, Color.Transparent),
                    startX = center.x - halfW,
                    endX = center.x + halfW
                ),
                start = Offset(center.x - halfW, y),
                end = Offset(center.x + halfW, y),
                strokeWidth = minDim * 0.024f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawChargingRing(
    center: Offset,
    radius: Float,
    minDim: Float,
    angle: Float,
    dimAlpha: Float
) {
    rotate(degrees = angle, pivot = center) {
        drawArc(
            brush = Brush.sweepGradient(
                0f to Color.Transparent,
                0.28f to SuccessEmerald.copy(alpha = 0.85f * dimAlpha),
                0.35f to Color(0xFF6EE7B7).copy(alpha = 0.95f * dimAlpha),
                0.42f to Color.Transparent,
                0.78f to SuccessEmerald.copy(alpha = 0.65f * dimAlpha),
                0.88f to Color.Transparent,
                1f to Color.Transparent,
                center = center
            ),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = minDim * 0.022f, cap = StrokeCap.Round)
        )
    }
    // Orbiting plasma dots
    for (i in 0 until 4) {
        val deg = angle * 1.25f + i * 90f
        val rad = deg * (PI / 180.0)
        val dotCenter = Offset(
            center.x + (radius * cos(rad)).toFloat(),
            center.y + (radius * sin(rad)).toFloat()
        )
        drawCircle(
            color = SuccessEmerald.copy(alpha = 0.9f * dimAlpha),
            radius = minDim * 0.017f,
            center = dotCenter
        )
    }
}

private fun DrawScope.drawCyberEffects(
    center: Offset,
    coreRadius: Float,
    minDim: Float,
    ripplePhase: Float,
    isScanning: Boolean,
    primary: Color,
    secondary: Color
) {
    val waves = if (isScanning) 3 else 2
    for (i in 0 until waves) {
        val phase = (ripplePhase + i.toFloat() / waves) % 1f
        val r = coreRadius * (0.95f + phase * 0.58f)
        val alpha = (1f - phase) * (if (isScanning) 0.55f else 0.26f)
        drawCircle(
            color = if (i % 2 == 0) primary.copy(alpha = alpha) else secondary.copy(alpha = alpha),
            radius = r,
            center = center,
            style = Stroke(width = minDim * 0.014f * (1f - phase * 0.4f))
        )
    }
}

private fun DrawScope.drawSolarEffects(
    center: Offset,
    ringRadius: Float,
    minDim: Float,
    spinAngle: Float,
    breathe: Float,
    isScanning: Boolean,
    primary: Color,
    secondary: Color
) {
    val orbitCount = if (isScanning) 10 else 6
    val orbitRadius = ringRadius + minDim * (0.045f + breathe * 0.02f)
    for (i in 0 until orbitCount) {
        val angleDeg = spinAngle + (360f / orbitCount) * i
        val rad = angleDeg * (PI / 180.0)
        val px = center.x + (orbitRadius * cos(rad)).toFloat()
        val py = center.y + (orbitRadius * sin(rad)).toFloat()
        drawCircle(
            color = if (i % 2 == 0) primary.copy(alpha = 0.85f) else secondary.copy(alpha = 0.65f),
            radius = minDim * (if (isScanning) 0.019f else 0.013f),
            center = Offset(px, py)
        )
    }
    rotate(degrees = -spinAngle * 0.5f, pivot = center) {
        drawArc(
            color = primary.copy(alpha = if (isScanning) 0.45f else 0.20f),
            startAngle = 0f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(center.x - orbitRadius, center.y - orbitRadius),
            size = Size(orbitRadius * 2f, orbitRadius * 2f),
            style = Stroke(width = minDim * 0.012f, cap = StrokeCap.Round)
        )
        drawArc(
            color = secondary.copy(alpha = if (isScanning) 0.45f else 0.20f),
            startAngle = 180f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(center.x - orbitRadius, center.y - orbitRadius),
            size = Size(orbitRadius * 2f, orbitRadius * 2f),
            style = Stroke(width = minDim * 0.012f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawEmeraldEffects(
    center: Offset,
    ringRadius: Float,
    minDim: Float,
    spinAngle: Float,
    ripplePhase: Float,
    isScanning: Boolean,
    primary: Color,
    secondary: Color
) {
    val bracketR = ringRadius + minDim * 0.058f
    for (corner in 0 until 4) {
        val baseAngle = corner * 90f - 20f
        drawArc(
            color = primary.copy(alpha = if (isScanning) 0.72f else 0.35f),
            startAngle = baseAngle,
            sweepAngle = 40f,
            useCenter = false,
            topLeft = Offset(center.x - bracketR, center.y - bracketR),
            size = Size(bracketR * 2f, bracketR * 2f),
            style = Stroke(width = minDim * 0.016f, cap = StrokeCap.Round)
        )
    }
    rotate(degrees = spinAngle, pivot = center) {
        drawArc(
            brush = Brush.sweepGradient(
                0f to Color.Transparent,
                0.2f to primary.copy(alpha = if (isScanning) 0.55f else 0.22f),
                0.25f to Color.Transparent,
                1f to Color.Transparent,
                center = center
            ),
            startAngle = 0f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(center.x - ringRadius * 1.12f, center.y - ringRadius * 1.12f),
            size = Size(ringRadius * 2.24f, ringRadius * 2.24f),
            style = Stroke(width = minDim * 0.025f, cap = StrokeCap.Round)
        )
    }
    val expand = ringRadius * (0.98f + ripplePhase * 0.28f)
    drawCircle(
        color = secondary.copy(alpha = (1f - ripplePhase) * (if (isScanning) 0.45f else 0.16f)),
        radius = expand,
        center = center,
        style = Stroke(width = minDim * 0.01f)
    )
}

private fun DrawScope.drawCosmicEffects(
    center: Offset,
    ringRadius: Float,
    minDim: Float,
    spinAngle: Float,
    breathe: Float,
    isScanning: Boolean,
    primary: Color,
    secondary: Color
) {
    val vortexR = ringRadius + minDim * (0.048f + breathe * 0.018f)
    rotate(degrees = spinAngle, pivot = center) {
        drawArc(
            brush = Brush.linearGradient(listOf(primary, secondary)),
            startAngle = 0f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(center.x - vortexR, center.y - vortexR),
            size = Size(vortexR * 2f, vortexR * 2f),
            style = Stroke(width = minDim * 0.018f, cap = StrokeCap.Round)
        )
        drawArc(
            brush = Brush.linearGradient(listOf(secondary, primary)),
            startAngle = 180f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(center.x - vortexR, center.y - vortexR),
            size = Size(vortexR * 2f, vortexR * 2f),
            style = Stroke(width = minDim * 0.018f, cap = StrokeCap.Round)
        )
    }
    val innerVortexR = ringRadius + minDim * 0.024f
    rotate(degrees = -spinAngle * 1.4f, pivot = center) {
        drawArc(
            color = primary.copy(alpha = if (isScanning) 0.65f else 0.28f),
            startAngle = 60f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = Offset(center.x - innerVortexR, center.y - innerVortexR),
            size = Size(innerVortexR * 2f, innerVortexR * 2f),
            style = Stroke(width = minDim * 0.012f, cap = StrokeCap.Round)
        )
        drawArc(
            color = secondary.copy(alpha = if (isScanning) 0.65f else 0.28f),
            startAngle = 240f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = Offset(center.x - innerVortexR, center.y - innerVortexR),
            size = Size(innerVortexR * 2f, innerVortexR * 2f),
            style = Stroke(width = minDim * 0.012f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawFingerprintRidges(
    center: Offset,
    maxRadius: Float,
    strokeWidth: Float,
    primary: Color,
    secondary: Color,
    glowProgress: Float,
    palette: ScannerPalette
) {
    val ridgeSpecs = listOf(
        Triple(0.24f, listOf(-25f to 225f), 1.2f),
        Triple(0.42f, listOf(-140f to 150f, 35f to 110f), 1.24f),
        Triple(0.60f, listOf(-175f to 135f, -15f to 125f, 130f to 40f), 1.26f),
        Triple(0.79f, listOf(-160f to 105f, -35f to 130f, 115f to 65f), 1.25f),
        Triple(0.98f, listOf(-145f to 75f, -55f to 80f, 55f to 60f, 135f to 55f), 1.22f)
    )

    ridgeSpecs.forEachIndexed { idx, (ratio, arcs, yStretch) ->
        val rx = maxRadius * ratio
        val ry = maxRadius * ratio * yStretch
        val layerLit = (glowProgress * 5f - idx).coerceIn(0f, 1f)
        val color = if (idx % 2 == 0) {
            primary.copy(alpha = 0.28f + layerLit * 0.72f)
        } else {
            secondary.copy(alpha = 0.25f + layerLit * 0.70f)
        }
        val topLeft = Offset(center.x - rx, center.y - ry)
        val ovalSize = Size(rx * 2f, ry * 2f)
        arcs.forEach { (start, sweep) ->
            drawArc(
                color = color,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = ovalSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
    }

    drawRoundRect(
        color = if (glowProgress > 0.3f) primary else palette.primary.copy(alpha = 0.6f),
        topLeft = Offset(center.x - strokeWidth * 0.55f, center.y - maxRadius * 0.08f),
        size = Size(strokeWidth * 1.1f, maxRadius * 0.28f),
        cornerRadius = CornerRadius(strokeWidth, strokeWidth)
    )
}

private fun DrawScope.drawSuccessCheckmark(
    center: Offset,
    radius: Float,
    strokeWidth: Float,
    color: Color
) {
    val start = Offset(center.x - radius * 0.68f, center.y + radius * 0.05f)
    val mid = Offset(center.x - radius * 0.14f, center.y + radius * 0.58f)
    val end = Offset(center.x + radius * 0.72f, center.y - radius * 0.45f)
    drawLine(color = color, start = start, end = mid, strokeWidth = strokeWidth, cap = StrokeCap.Round)
    drawLine(color = color, start = mid, end = end, strokeWidth = strokeWidth, cap = StrokeCap.Round)
}

private fun DrawScope.drawBiometricMinutiaeNodes(
    center: Offset,
    maxRadius: Float,
    minDim: Float,
    progress: Float,
    primary: Color,
    secondary: Color
) {
    val nodeCoords = listOf(
        Pair(-0.42f, -0.52f),
        Pair(0.36f, -0.44f),
        Pair(-0.56f, 0.08f),
        Pair(0.18f, -0.06f),
        Pair(0.54f, 0.24f),
        Pair(-0.24f, 0.48f),
        Pair(0.28f, 0.56f),
        Pair(-0.08f, -0.28f)
    )
    val litCount = ((progress * (nodeCoords.size + 0.5f)).toInt()).coerceIn(0, nodeCoords.size)
    nodeCoords.forEachIndexed { idx, (nx, ny) ->
        if (idx >= litCount) return@forEachIndexed
        val pos = Offset(center.x + maxRadius * nx, center.y + maxRadius * ny)
        val color = if (idx % 2 == 0) primary else secondary
        drawCircle(
            color = color.copy(alpha = 0.85f),
            radius = minDim * 0.015f,
            center = pos
        )
        drawCircle(
            color = color.copy(alpha = 0.42f),
            radius = minDim * 0.032f,
            center = pos,
            style = Stroke(width = minDim * 0.006f)
        )
    }
}

