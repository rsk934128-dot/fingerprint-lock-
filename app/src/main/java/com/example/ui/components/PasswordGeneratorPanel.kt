package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ObsidianContainerHigh
import com.example.ui.theme.SuccessEmerald
import com.example.util.SecurityUtils
import com.example.util.UiStrings
import kotlin.math.roundToInt

@Composable
fun PasswordStrengthMeter(
    password: String,
    strings: UiStrings,
    modifier: Modifier = Modifier
) {
    val score = remember(password) { SecurityUtils.evaluatePasswordStrength(password) }
    val color = when (score) {
        0, 1 -> ErrorCrimson
        2 -> Color(0xFFFFB74D)
        3 -> Color(0xFF4FC3F7)
        else -> SuccessEmerald
    }
    val fraction = (score / 4f).coerceIn(0.08f, 1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LinearProgressIndicator(
                progress = { if (password.isEmpty()) 0f else fraction },
                color = color,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = strings.upgrades.pwdStrengthLabel(score),
                style = MaterialTheme.typography.labelSmall,
                color = if (password.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else color
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PasswordGeneratorPanel(
    strings: UiStrings,
    onGenerated: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var length by remember { mutableFloatStateOf(16f) }
    var useUpper by remember { mutableStateOf(true) }
    var useLower by remember { mutableStateOf(true) }
    var useDigits by remember { mutableStateOf(true) }
    var useSymbols by remember { mutableStateOf(true) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianContainerHigh,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.upgrades.pwdGenTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = {
                        onGenerated(
                            SecurityUtils.generateStrongPassword(
                                length = length.roundToInt(),
                                useUpper = useUpper,
                                useLower = useLower,
                                useDigits = useDigits,
                                useSymbols = useSymbols
                            )
                        )
                    },
                    modifier = Modifier.testTag("password_generate_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.upgrades.pwdGenButton, style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                text = strings.upgrades.pwdGenLength(length.roundToInt()),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = length,
                onValueChange = { length = it },
                valueRange = 8f..24f,
                steps = 15,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("password_length_slider")
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val chipColors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
                FilterChip(
                    selected = useUpper,
                    onClick = { if (useUpper && !useLower && !useDigits && !useSymbols) return@FilterChip; useUpper = !useUpper },
                    label = { Text("A-Z") },
                    colors = chipColors
                )
                FilterChip(
                    selected = useLower,
                    onClick = { if (useLower && !useUpper && !useDigits && !useSymbols) return@FilterChip; useLower = !useLower },
                    label = { Text("a-z") },
                    colors = chipColors
                )
                FilterChip(
                    selected = useDigits,
                    onClick = { if (useDigits && !useUpper && !useLower && !useSymbols) return@FilterChip; useDigits = !useDigits },
                    label = { Text("0-9") },
                    colors = chipColors
                )
                FilterChip(
                    selected = useSymbols,
                    onClick = { if (useSymbols && !useUpper && !useLower && !useDigits) return@FilterChip; useSymbols = !useSymbols },
                    label = { Text("!@#") },
                    colors = chipColors
                )
            }
        }
    }
}
