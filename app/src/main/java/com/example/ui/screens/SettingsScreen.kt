package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhotoCameraFront
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.HapticPattern
import com.example.model.LockSettings
import com.example.model.ScanSoundPreset
import com.example.model.UnlockMode
import com.example.ui.components.HapticPatternWaveform
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ObsidianContainer
import com.example.ui.theme.ObsidianContainerHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SuccessEmerald
import com.example.util.IntruderCameraHelper
import com.example.util.UiStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: LockSettings,
    strings: UiStrings,
    onSelectUnlockMode: (UnlockMode) -> Unit,
    onChangeHoldDuration: (Float) -> Unit,
    onSelectSecretBeat: (Int) -> Unit,
    onSelectSecretTapCount: (Int) -> Unit,
    onOpenPinSetup: () -> Unit,
    onRemovePin: () -> Unit,
    onOpenDecoyPinSetup: () -> Unit,
    onRemoveDecoyPin: () -> Unit,
    hasRealBiometricAvailable: Boolean,
    onToggleRealBiometric: (Boolean) -> Unit,
    onOpenRecoverySetup: () -> Unit,
    cloudBackupStatusText: String? = null,
    onOpenBackup: () -> Unit,
    onToggleIntruderSelfie: (Boolean) -> Unit,
    onToggleRequirePinAfterFails: (Boolean) -> Unit,
    onToggleCooldown30s: (Boolean) -> Unit,
    onToggleDoubleTapLock: (Boolean) -> Unit,
    onToggleScreenWakeOverlay: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onChangeVibrationStrength: (Float) -> Unit,
    onSelectHapticPattern: (HapticPattern) -> Unit,
    onChangeCustomHapticPulses: (Int) -> Unit,
    onChangeCustomHapticDurationMs: (Int) -> Unit,
    onChangeCustomHapticGapMs: (Int) -> Unit,
    onPreviewHaptic: () -> Unit,
    onToggleBiometricHud: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onChangeSoundVolume: (Float) -> Unit,
    onSelectSoundPreset: (ScanSoundPreset) -> Unit,
    onPreviewTuning: () -> Unit,
    onToggleShowDateBattery: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var isWaveformPlaying by remember { mutableStateOf(false) }
    var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var pendingEnableOverlay by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onToggleScreenWakeOverlay(true)
    }

    fun requestOverlayPermission() {
        pendingEnableOverlay = true
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        runCatching { context.startActivity(intent) }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = Settings.canDrawOverlays(context)
                hasOverlayPermission = granted
                if (pendingEnableOverlay) {
                    pendingEnableOverlay = false
                    if (granted) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onToggleScreenWakeOverlay(true)
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun triggerWaveformPreview() {
        onPreviewHaptic()
        isWaveformPlaying = true
        scope.launch {
            delay(850L)
            isWaveformPlaying = false
        }
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleIntruderSelfie(true)
        } else {
            onToggleIntruderSelfie(false)
            Toast.makeText(context, strings.cameraPermissionNeeded, Toast.LENGTH_SHORT).show()
        }
    }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Section 1: Security
        item {
            SectionHeader(icon = Icons.Filled.Security, title = strings.sectionSecurity)
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = ObsidianContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.unlockModeTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3 Unlock Modes row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UnlockMode.entries.forEach { mode ->
                            val selected = settings.unlockMode == mode
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else ObsidianContainerHigh,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { onSelectUnlockMode(mode) }
                                    .testTag("mode_${mode.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = strings.modeName(mode),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = when (mode) {
                                            UnlockMode.EASY_HOLD -> strings.easyHoldDesc
                                            UnlockMode.SECRET_BEAT -> strings.secretBeatDesc
                                            UnlockMode.TAP_AND_HOLD -> strings.tapAndHoldDesc
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedVisibility(visible = settings.unlockMode == UnlockMode.EASY_HOLD || settings.unlockMode == UnlockMode.TAP_AND_HOLD) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.holdDurationLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text(strings.formatSeconds(settings.holdDurationSeconds), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = settings.holdDurationSeconds,
                                onValueChange = onChangeHoldDuration,
                                valueRange = 1.0f..3.0f,
                                steps = 7,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = ObsidianContainerHigh
                                ),
                                modifier = Modifier.testTag("hold_duration_slider")
                            )
                        }
                    }

                    AnimatedVisibility(visible = settings.unlockMode == UnlockMode.SECRET_BEAT) {
                        Column {
                            Text(strings.secretBeatPickerLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(1, 2, 3).forEach { beat ->
                                    val selected = settings.secretTargetBeat == beat
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectSecretBeat(beat) },
                                        label = { Text(strings.beatOption(beat), style = MaterialTheme.typography.labelLarge) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("secret_beat_$beat")
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = settings.unlockMode == UnlockMode.TAP_AND_HOLD) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            Text(strings.secretTapPickerLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(1, 2, 3).forEach { taps ->
                                    val selected = settings.secretTapCount == taps
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectSecretTapCount(taps) },
                                        label = { Text(strings.tapOption(taps), style = MaterialTheme.typography.labelLarge) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("secret_tap_$taps")
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), modifier = Modifier.padding(vertical = 14.dp))

                    // Backup PIN Management
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (settings.hasPinSet) SuccessEmerald.copy(alpha = 0.14f) else ObsidianContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Dialpad, null, tint = if (settings.hasPinSet) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.backupPinTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = if (settings.hasPinSet) strings.backupPinSubtitleSet else strings.backupPinSubtitleEmpty,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = onOpenPinSetup, shape = RoundedCornerShape(14.dp), modifier = Modifier.testTag("settings_pin_action_button")) {
                            Text(if (settings.hasPinSet) strings.changePinAction else strings.setPinAction, style = MaterialTheme.typography.labelLarge)
                        }
                        if (settings.hasPinSet) {
                            TextButton(
                                onClick = onRemovePin,
                                colors = ButtonDefaults.textButtonColors(contentColor = ErrorCrimson),
                                modifier = Modifier.testTag("settings_remove_pin_button")
                            ) {
                                Text(strings.removePinAction, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), modifier = Modifier.padding(vertical = 12.dp))

                    // Real BiometricPrompt (optional)
                    SettingsSwitchRow(
                        icon = Icons.Filled.Fingerprint,
                        title = strings.upgrades.realBioTitle,
                        subtitle = if (hasRealBiometricAvailable) strings.upgrades.realBioDesc else strings.upgrades.realBioUnavailable,
                        checked = settings.realBiometricEnabled && hasRealBiometricAvailable,
                        onCheckedChange = { enable ->
                            if (hasRealBiometricAvailable) {
                                onToggleRealBiometric(enable)
                            } else {
                                Toast.makeText(context, strings.upgrades.realBioUnavailable, Toast.LENGTH_SHORT).show()
                            }
                        },
                        testTag = "switch_real_biometric"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), modifier = Modifier.padding(vertical = 12.dp))

                    // Decoy Vault PIN Management
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (settings.hasDecoyPinSet) MaterialTheme.colorScheme.primaryContainer else ObsidianContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Shield,
                                null,
                                tint = if (settings.hasDecoyPinSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.upgrades.decoyPinTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = if (settings.hasDecoyPinSet) strings.upgrades.decoyPinSubSet else strings.upgrades.decoyPinSubEmpty,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                if (!settings.hasPinSet) {
                                    Toast.makeText(context, strings.upgrades.decoyNeedMainPinFirst, Toast.LENGTH_SHORT).show()
                                } else {
                                    onOpenDecoyPinSetup()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("settings_decoy_pin_button")
                        ) {
                            Text(
                                if (settings.hasDecoyPinSet) strings.changePinAction else strings.upgrades.decoyPinSetAction,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        if (settings.hasDecoyPinSet) {
                            TextButton(
                                onClick = onRemoveDecoyPin,
                                colors = ButtonDefaults.textButtonColors(contentColor = ErrorCrimson),
                                modifier = Modifier.testTag("settings_remove_decoy_pin_button")
                            ) {
                                Text(strings.removePinAction, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), modifier = Modifier.padding(vertical = 12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (settings.hasRecoverySet) SuccessEmerald.copy(alpha = 0.14f) else ObsidianContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.QuestionAnswer, null, tint = if (settings.hasRecoverySet) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.recoverySetupTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = if (settings.hasRecoverySet) strings.recoverySetupSubSet else strings.recoverySetupSubEmpty,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onOpenRecoverySetup, shape = RoundedCornerShape(14.dp), modifier = Modifier.testTag("settings_recovery_setup_button")) {
                        Text(strings.setupRecoveryAction, style = MaterialTheme.typography.labelLarge)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), modifier = Modifier.padding(vertical = 12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Backup, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.backupSectionTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = cloudBackupStatusText ?: strings.backupSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (cloudBackupStatusText != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onOpenBackup, shape = RoundedCornerShape(14.dp), modifier = Modifier.testTag("settings_backup_button")) {
                        Text(strings.backupActionOpen, style = MaterialTheme.typography.labelLarge)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), modifier = Modifier.padding(vertical = 12.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.PhotoCameraFront,
                        title = strings.intruderSelfieTitle,
                        subtitle = strings.intruderSelfieDesc,
                        checked = settings.intruderSelfieEnabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable && !IntruderCameraHelper.hasCameraPermission(context)) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            } else {
                                onToggleIntruderSelfie(wantEnable)
                            }
                        },
                        testTag = "switch_intruder_selfie"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.HourglassTop,
                        title = strings.cooldown30sTitle,
                        subtitle = strings.cooldown30sDesc,
                        checked = settings.cooldownEnabled,
                        onCheckedChange = onToggleCooldown30s,
                        testTag = "switch_cooldown_30s"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.TouchApp,
                        title = strings.doubleTapLockTitle,
                        subtitle = strings.doubleTapLockDesc,
                        checked = settings.doubleTapToLock,
                        onCheckedChange = onToggleDoubleTapLock,
                        testTag = "switch_double_tap_lock"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.ScreenLockPortrait,
                        title = strings.wakeOverlayTitle,
                        subtitle = strings.wakeOverlayDesc,
                        checked = settings.screenWakeOverlayEnabled && hasOverlayPermission,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable) {
                                if (!Settings.canDrawOverlays(context)) {
                                    requestOverlayPermission()
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleScreenWakeOverlay(true)
                                }
                            } else {
                                onToggleScreenWakeOverlay(false)
                            }
                        },
                        testTag = "switch_wake_overlay"
                    )
                    if (!hasOverlayPermission) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.wakeOverlayPermissionHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { requestOverlayPermission() },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("grant_overlay_permission_button")
                            ) {
                                Text(strings.wakeOverlayGrantButton, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    } else if (settings.screenWakeOverlayEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.wakeOverlayActiveBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessEmerald
                        )
                    }

                    if (settings.hasPinSet) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))
                        SettingsSwitchRow(
                            icon = Icons.Filled.Security,
                            title = strings.requirePinAfter3FailsTitle,
                            subtitle = strings.requirePinAfter3FailsDesc,
                            checked = settings.requirePinAfterFails,
                            onCheckedChange = onToggleRequirePinAfterFails,
                            testTag = "switch_pin_after_fails"
                        )
                    }
                }
            }
        }

        // Section 2: Feedback Tuning & Language
        item {
            SectionHeader(icon = Icons.Filled.Vibration, title = strings.sectionFeedback)
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = ObsidianContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    SettingsSwitchRow(Icons.Filled.Vibration, strings.vibrationTitle, settings.vibrationEnabled, onToggleVibration, "switch_vibration")
                    AnimatedVisibility(visible = settings.vibrationEnabled) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.vibrationStrengthLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(strings.formatPercent(settings.vibrationStrength), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = settings.vibrationStrength,
                                onValueChange = onChangeVibrationStrength,
                                onValueChangeFinished = onPreviewTuning,
                                valueRange = 0.2f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = ObsidianContainerHigh
                                ),
                                modifier = Modifier.testTag("vibration_strength_slider")
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(strings.hapticPatternLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HapticPattern.entries.forEach { pattern ->
                                    val selected = settings.hapticPattern == pattern
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onSelectHapticPattern(pattern)
                                            isWaveformPlaying = true
                                            scope.launch {
                                                delay(850L)
                                                isWaveformPlaying = false
                                            }
                                        },
                                        label = { Text(strings.hapticPatternName(pattern), maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("haptic_pattern_${pattern.id}")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        HapticPatternWaveform(
                                            pattern = settings.hapticPattern,
                                            strength = settings.vibrationStrength,
                                            customPulses = settings.customHapticPulses,
                                            customDurationMs = settings.customHapticDurationMs,
                                            customGapMs = settings.customHapticGapMs,
                                            isPlaying = isWaveformPlaying,
                                            height = 34.dp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(
                                            onClick = { triggerWaveformPreview() },
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("preview_haptic_button")
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(strings.previewHapticButton, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = strings.hapticPatternDesc(settings.hapticPattern),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            AnimatedVisibility(visible = settings.hapticPattern == HapticPattern.CUSTOM_PULSE) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(strings.customHapticPulsesLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(strings.formatDigits(settings.customHapticPulses.toString()), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Slider(
                                        value = settings.customHapticPulses.toFloat(),
                                        onValueChange = { onChangeCustomHapticPulses(it.roundToInt().coerceIn(1, 4)) },
                                        onValueChangeFinished = { triggerWaveformPreview() },
                                        valueRange = 1f..4f,
                                        steps = 2,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary,
                                            inactiveTrackColor = ObsidianContainerHigh
                                        ),
                                        modifier = Modifier.testTag("custom_haptic_pulses_slider")
                                    )

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(strings.customHapticDurationLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(strings.formatMillis(settings.customHapticDurationMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Slider(
                                        value = settings.customHapticDurationMs.toFloat(),
                                        onValueChange = { onChangeCustomHapticDurationMs((it / 5f).roundToInt() * 5) },
                                        onValueChangeFinished = { triggerWaveformPreview() },
                                        valueRange = 20f..120f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary,
                                            inactiveTrackColor = ObsidianContainerHigh
                                        ),
                                        modifier = Modifier.testTag("custom_haptic_duration_slider")
                                    )

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(strings.customHapticGapLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(strings.formatMillis(settings.customHapticGapMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Slider(
                                        value = settings.customHapticGapMs.toFloat(),
                                        onValueChange = { onChangeCustomHapticGapMs((it / 10f).roundToInt() * 10) },
                                        onValueChangeFinished = { triggerWaveformPreview() },
                                        valueRange = 30f..180f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary,
                                            inactiveTrackColor = ObsidianContainerHigh
                                        ),
                                        modifier = Modifier.testTag("custom_haptic_gap_slider")
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))
                    SettingsSwitchRow(Icons.AutoMirrored.Filled.VolumeUp, strings.soundTitle, settings.soundEnabled, onToggleSound, "switch_sound")
                    AnimatedVisibility(visible = settings.soundEnabled) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.soundVolumeLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(strings.formatPercent(settings.soundVolume), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = settings.soundVolume,
                                onValueChange = onChangeSoundVolume,
                                onValueChangeFinished = onPreviewTuning,
                                valueRange = 0.1f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = ObsidianContainerHigh
                                ),
                                modifier = Modifier.testTag("sound_volume_slider")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(strings.soundPresetLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ScanSoundPreset.entries.forEach { preset ->
                                    val selected = settings.soundPreset == preset
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectSoundPreset(preset) },
                                        label = { Text(strings.soundPresetName(preset)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("sound_preset_${preset.id}")
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.Biotech,
                        title = strings.biometricHudToggleTitle,
                        subtitle = strings.biometricHudToggleDesc,
                        checked = settings.biometricHudEnabled,
                        onCheckedChange = onToggleBiometricHud,
                        testTag = "switch_biometric_hud"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))
                    SettingsSwitchRow(Icons.Filled.BatteryStd, strings.showDateBatteryTitle, settings.showDateBattery, onToggleShowDateBattery, "switch_date_battery")

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Language, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(strings.languageTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.language == AppLanguage.BENGALI,
                                onClick = { onSelectLanguage(AppLanguage.BENGALI) },
                                label = { Text("বাংলা") },
                                modifier = Modifier.testTag("lang_bn")
                            )
                            FilterChip(
                                selected = settings.language == AppLanguage.ENGLISH,
                                onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                                label = { Text("English") },
                                modifier = Modifier.testTag("lang_en")
                            )
                        }
                    }
                }
            }
        }

        // Section 3: Honest Virtual Scanner Disclaimer
        item {
            SectionHeader(icon = Icons.Filled.Info, title = strings.sectionAbout)
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(strings.aboutDisclaimerTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(strings.aboutDisclaimerBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f))
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(strings.upgrades.qsTileTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.upgrades.qsTileDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f))
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    subtitle: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = ObsidianContainerHigh
            )
        )
    }
}
