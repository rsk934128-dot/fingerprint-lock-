package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockStyle
import com.example.ui.theme.DisplayClockFontFamily
import com.example.util.UiStrings
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LockClockDisplay(
    clockStyle: ClockStyle,
    timeMillis: Long,
    strings: UiStrings,
    dimmed: Boolean,
    scale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val textColor = Color.White.copy(alpha = if (dimmed) 0.62f else 1f)
    val accentColor = MaterialTheme.colorScheme.primary.copy(alpha = if (dimmed) 0.68f else 1f)

    when (clockStyle) {
        ClockStyle.DIGITAL_BOLD -> {
            Text(
                text = strings.formatTime(timeMillis),
                fontFamily = DisplayClockFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (74f * scale).sp,
                lineHeight = (76f * scale).sp,
                letterSpacing = (-2).sp,
                color = textColor,
                modifier = modifier
            )
        }
        ClockStyle.STACKED_OLED -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
            ) {
                Text(
                    text = strings.formatHour(timeMillis),
                    fontFamily = DisplayClockFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (64f * scale).sp,
                    lineHeight = (58f * scale).sp,
                    letterSpacing = (-1).sp,
                    color = textColor
                )
                Text(
                    text = strings.formatMinute(timeMillis),
                    fontFamily = DisplayClockFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (64f * scale).sp,
                    lineHeight = (58f * scale).sp,
                    letterSpacing = (-1).sp,
                    color = accentColor
                )
            }
        }
        ClockStyle.ANALOG_MINIMAL -> {
            AnalogMinimalClock(
                timeMillis = timeMillis,
                accentColor = accentColor,
                dialColor = textColor,
                size = (138f * scale).dp,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun AnalogMinimalClock(
    timeMillis: Long,
    accentColor: Color,
    dialColor: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
    val hours = cal.get(Calendar.HOUR) % 12
    val minutes = cal.get(Calendar.MINUTE)
    val seconds = cal.get(Calendar.SECOND)

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension / 2f - 4.dp.toPx()

        // Outer sleek dial ring
        drawCircle(
            color = dialColor.copy(alpha = 0.22f),
            radius = r,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )

        // 12 crisp watch tick marks
        for (i in 0 until 12) {
            val angle = (i * 30f - 90f) * (PI / 180.0)
            val major = i % 3 == 0
            val innerR = r * (if (major) 0.78f else 0.87f)
            val outerR = r * 0.94f
            drawLine(
                color = if (major) accentColor.copy(alpha = 0.9f) else dialColor.copy(alpha = 0.42f),
                start = Offset(
                    center.x + (innerR * cos(angle)).toFloat(),
                    center.y + (innerR * sin(angle)).toFloat()
                ),
                end = Offset(
                    center.x + (outerR * cos(angle)).toFloat(),
                    center.y + (outerR * sin(angle)).toFloat()
                ),
                strokeWidth = if (major) 2.6.dp.toPx() else 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Hour hand
        val hourAngle = ((hours + minutes / 60f) * 30f - 90f) * (PI / 180.0)
        drawLine(
            color = dialColor,
            start = center,
            end = Offset(
                center.x + (r * 0.46f * cos(hourAngle)).toFloat(),
                center.y + (r * 0.46f * sin(hourAngle)).toFloat()
            ),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Minute hand
        val minAngle = ((minutes + seconds / 60f) * 6f - 90f) * (PI / 180.0)
        drawLine(
            color = dialColor.copy(alpha = 0.92f),
            start = center,
            end = Offset(
                center.x + (r * 0.68f * cos(minAngle)).toFloat(),
                center.y + (r * 0.68f * sin(minAngle)).toFloat()
            ),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Sweeping glowing second dot orbiting edge
        val secAngle = (seconds * 6f - 90f) * (PI / 180.0)
        val secPos = Offset(
            center.x + (r * 0.94f * cos(secAngle)).toFloat(),
            center.y + (r * 0.94f * sin(secAngle)).toFloat()
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.35f),
            radius = 7.dp.toPx(),
            center = secPos
        )
        drawCircle(
            color = accentColor,
            radius = 3.2.dp.toPx(),
            center = secPos
        )

        // Center pivot jewel
        drawCircle(color = accentColor, radius = 4.5.dp.toPx(), center = center)
        drawCircle(color = Color.Black, radius = 2.dp.toPx(), center = center)
    }
}
