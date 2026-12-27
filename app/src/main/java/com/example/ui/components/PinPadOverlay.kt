package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DisplayClockFontFamily
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ObsidianContainer
import com.example.ui.theme.ObsidianContainerHigh
import com.example.util.UiStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PinPadMode {
    VERIFY,
    CREATE
}

@Composable
fun PinPadPanel(
    mode: PinPadMode,
    strings: UiStrings,
    onTapFeedback: () -> Unit,
    onVerifyPin: (String) -> Boolean = { false },
    onPinCreated: (String) -> Unit = {},
    onCancel: () -> Unit,
    cancelLabel: String,
    modifier: Modifier = Modifier
) {
    var entered by remember { mutableStateOf("") }
    var firstEntry by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val title = when {
        mode == PinPadMode.VERIFY -> strings.pinEnterTitle
        firstEntry == null -> strings.pinCreateTitle
        else -> strings.pinConfirmTitle
    }

    LaunchedEffect(entered) {
        if (entered.length == 4) {
            delay(110)
            if (mode == PinPadMode.VERIFY) {
                val ok = onVerifyPin(entered)
                if (!ok) {
                    errorText = strings.pinWrongError
                    entered = ""
                    scope.launch {
                        shakeOffset.animateTo(18f, tween(55))
                        shakeOffset.animateTo(-18f, tween(55))
                        shakeOffset.animateTo(10f, tween(45))
                        shakeOffset.animateTo(0f, tween(45))
                    }
                }
            } else {
                if (firstEntry == null) {
                    firstEntry = entered
                    entered = ""
                    errorText = null
                } else if (firstEntry == entered) {
                    onPinCreated(entered)
                } else {
                    errorText = strings.pinMismatchError
                    firstEntry = null
                    entered = ""
                    scope.launch {
                        shakeOffset.animateTo(18f, tween(55))
                        shakeOffset.animateTo(-18f, tween(55))
                        shakeOffset.animateTo(10f, tween(45))
                        shakeOffset.animateTo(0f, tween(45))
                    }
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = ObsidianContainer.copy(alpha = 0.90f),
        tonalElevation = 8.dp,
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = RoundedCornerShape(32.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4-dot PIN indicator with shake feedback
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            ) {
                repeat(4) { idx ->
                    val filled = idx < entered.length
                    val dotColor = when {
                        errorText != null -> ErrorCrimson
                        filled -> MaterialTheme.colorScheme.primary
                        else -> Color.White.copy(alpha = 0.2f)
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) dotColor else Color.Transparent)
                            .border(2.dp, dotColor, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = errorText ?: " ",
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorCrimson,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowDigits ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowDigits.forEach { digit ->
                            PinDigitKey(
                                label = strings.formatDigits(digit),
                                onClick = {
                                    if (entered.length < 4) {
                                        onTapFeedback()
                                        errorText = null
                                        entered += digit
                                    }
                                },
                                testTag = "pin_key_$digit"
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(68.dp))
                    PinDigitKey(
                        label = strings.formatDigits("0"),
                        onClick = {
                            if (entered.length < 4) {
                                onTapFeedback()
                                errorText = null
                                entered += "0"
                            }
                        },
                        testTag = "pin_key_0"
                    )
                    Box(
                        modifier = Modifier.size(68.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                if (entered.isNotEmpty()) {
                                    onTapFeedback()
                                    entered = entered.dropLast(1)
                                }
                            },
                            modifier = Modifier.testTag("pin_backspace")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = strings.delete,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onCancel,
                modifier = Modifier.testTag("pin_cancel_button")
            ) {
                Text(
                    text = cancelLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PinDigitKey(
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = ObsidianContainerHigh.copy(alpha = 0.72f),
        modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = DisplayClockFontFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
