package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.LockSettings
import com.example.model.UnlockMode
import com.example.ui.components.FingerprintScannerCanvas
import com.example.ui.components.HapticPatternWaveform
import com.example.ui.components.LockClockDisplay
import com.example.ui.components.ParticleFieldCanvas
import com.example.ui.components.PinPadMode
import com.example.ui.components.PinPadPanel
import com.example.ui.components.RecoveryVerifyDialog
import com.example.ui.components.ScannerVisualState
import com.example.ui.components.WallpaperBackdrop
import androidx.fragment.app.FragmentActivity
import com.example.ui.theme.DisplayClockFontFamily
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SuccessEmerald
import com.example.util.BiometricAuthHelper
import com.example.util.FeedbackHelper
import com.example.util.UiStrings
import com.example.util.rememberBatteryInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun LockScreenOverlay(
    settings: LockSettings,
    strings: UiStrings,
    feedback: FeedbackHelper,
    consecutiveFailures: Int,
    cooldownRemainingSeconds: Int,
    isPinRequired: Boolean,
    vaultNoteCount: Int,
    vaultPasswordCount: Int,
    intruderCount: Int,
    onToggleAodDim: (Boolean) -> Unit,
    hasRealBiometricAvailable: Boolean = false,
    onBiometricUnlock: () -> Unit = {},
    onFingerprintResult: (success: Boolean, detailCode: String, lifecycleOwner: LifecycleOwner?) -> Unit,
    onVerifyPin: (String, LifecycleOwner?) -> Boolean,
    onVerifyRecovery: (String) -> Boolean
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val battery by rememberBatteryInfo()
    val isCooldown = cooldownRemainingSeconds > 0
    var torchOn by remember { mutableStateOf(false) }
    val audioManager = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    var isMuted by remember {
        mutableStateOf(audioManager?.ringerMode != AudioManager.RINGER_MODE_NORMAL)
    }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    val activity = view.context as? Activity

    // Immersive status bar + restore torch/brightness cleanly on exit
    DisposableEffect(view) {
        val window = activity?.window
        val originalBrightness = window?.attributes?.screenBrightness ?: -1f
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.statusBars())
        onDispose {
            controller?.show(WindowInsetsCompat.Type.statusBars())
            if (window != null) {
                val lp = window.attributes
                lp.screenBrightness = originalBrightness
                window.attributes = lp
            }
            if (torchOn) {
                setTorchEnabled(context, false)
            }
            feedback.cancelVibration()
        }
    }

    var showPinPad by remember(isPinRequired) { mutableStateOf(isPinRequired) }
    BackHandler(enabled = true) {
        if (showPinPad && !isPinRequired) showPinPad = false
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val idleHint = when {
        isCooldown -> strings.lockCooldownTitle
        isPinRequired -> strings.lockPinRequired
        settings.unlockMode == UnlockMode.TAP_AND_HOLD -> strings.lockHintTapHold
        else -> strings.lockHintHold
    }

    var isHolding by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var currentBeat by remember { mutableIntStateOf(0) }
    var pendingTapCount by remember { mutableIntStateOf(0) }
    var lastTapTimestamp by remember { mutableLongStateOf(0L) }
    var comboCapturedForHold by remember { mutableIntStateOf(0) }
    var visualState by remember { mutableStateOf(ScannerVisualState.IDLE) }
    var statusText by remember(idleHint) { mutableStateOf(idleHint) }
    var unlockedTriggered by remember { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }

    // Optical Light Boost: momentarily boost display brightness while holding scanner
    LaunchedEffect(isHolding, settings.opticalBoostEnabled) {
        val window = activity?.window ?: return@LaunchedEffect
        val lp = window.attributes
        lp.screenBrightness = if (isHolding && settings.opticalBoostEnabled) 1.0f else -1f
        window.attributes = lp
    }

    val beatDurationMs = 700L
    val totalSecretMs = beatDurationMs * 3L

    LaunchedEffect(pendingTapCount, lastTapTimestamp) {
        if (pendingTapCount > 0 && !isHolding) {
            delay(1900L)
            if (!isHolding) pendingTapCount = 0
        }
    }

    LaunchedEffect(isCooldown) {
        if (isCooldown) {
            isHolding = false
            progress = 0f
            pendingTapCount = 0
            visualState = ScannerVisualState.COOLDOWN
            statusText = strings.lockCooldownTitle
        } else if (visualState == ScannerVisualState.COOLDOWN) {
            visualState = ScannerVisualState.IDLE
            statusText = idleHint
        }
    }

    fun shakeError(message: String, detailCode: String) {
        scope.launch {
            visualState = ScannerVisualState.ERROR
            statusText = message
            feedback.onScanError(settings.vibrationEnabled, settings.soundEnabled, settings.vibrationStrength, settings.soundVolume)
            shakeOffset.animateTo(16f, tween(50))
            shakeOffset.animateTo(-16f, tween(50))
            shakeOffset.animateTo(8f, tween(45))
            shakeOffset.animateTo(0f, tween(45))
            onFingerprintResult(false, detailCode, lifecycleOwner)
            progress = 0f
            currentBeat = 0
            delay(900L)
            if (!isCooldown && !isPinRequired) {
                visualState = ScannerVisualState.IDLE
                statusText = idleHint
            }
        }
    }

    LaunchedEffect(isHolding, settings.unlockMode, settings.holdDurationSeconds, settings.secretTargetBeat, isCooldown) {
        if (!isHolding || unlockedTriggered || isPinRequired || isCooldown) return@LaunchedEffect

        val startTime = System.currentTimeMillis()
        var lastPulseBeat = 0
        var lastEasyPulseStep = 0
        var lastSimStage = 0
        visualState = ScannerVisualState.SCANNING
        statusText = strings.lockScanning
        feedback.onScanPulse(
            vibration = settings.vibrationEnabled,
            sound = settings.soundEnabled,
            vibrationStrength = settings.vibrationStrength,
            soundVolume = settings.soundVolume,
            preset = settings.soundPreset,
            hapticPattern = settings.hapticPattern,
            customPulses = settings.customHapticPulses,
            customDurationMs = settings.customHapticDurationMs,
            customGapMs = settings.customHapticGapMs
        )

        if (settings.unlockMode == UnlockMode.EASY_HOLD || settings.unlockMode == UnlockMode.TAP_AND_HOLD) {
            val durationMs = (settings.holdDurationSeconds * 1000f).toLong().coerceAtLeast(900L)
            while (isHolding && !unlockedTriggered && !isCooldown) {
                val elapsed = System.currentTimeMillis() - startTime
                val p = (elapsed.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                progress = p

                val simStage = when {
                    p >= 0.90f -> 3
                    p >= 0.62f -> 2
                    p >= 0.30f -> 1
                    else -> 0
                }
                if (simStage > lastSimStage && p < 0.98f) {
                    lastSimStage = simStage
                    feedback.onSimStageTick(
                        vibration = settings.vibrationEnabled,
                        sound = settings.soundEnabled,
                        vibrationStrength = settings.vibrationStrength,
                        soundVolume = settings.soundVolume,
                        preset = settings.soundPreset,
                        stageIndex = simStage
                    )
                }

                val pulseStep = (elapsed / 480L).toInt()
                if (pulseStep > lastEasyPulseStep && p < 0.94f) {
                    lastEasyPulseStep = pulseStep
                    feedback.onScanPulse(
                        vibration = settings.vibrationEnabled,
                        sound = settings.soundEnabled,
                        vibrationStrength = settings.vibrationStrength,
                        soundVolume = settings.soundVolume,
                        preset = settings.soundPreset,
                        hapticPattern = settings.hapticPattern,
                        customPulses = settings.customHapticPulses,
                        customDurationMs = settings.customHapticDurationMs,
                        customGapMs = settings.customHapticGapMs
                    )
                }

                if (p >= 1f) {
                    if (settings.unlockMode == UnlockMode.TAP_AND_HOLD && comboCapturedForHold != settings.secretTapCount) {
                        isHolding = false
                        pendingTapCount = 0
                        comboCapturedForHold = 0
                        shakeError(strings.lockFailedWrongCombo, "wrong_combo")
                        break
                    }
                    unlockedTriggered = true
                    visualState = ScannerVisualState.SUCCESS
                    statusText = strings.lockSuccess
                    feedback.onScanSuccess(settings.vibrationEnabled, settings.soundEnabled, settings.vibrationStrength, settings.soundVolume, settings.soundPreset)
                    delay(420L)
                    onFingerprintResult(true, "verified", lifecycleOwner)
                    break
                }
                delay(16L)
            }
        } else {
            while (isHolding && !unlockedTriggered && !isCooldown) {
                val elapsed = System.currentTimeMillis() - startTime
                val beatNow = ((elapsed / beatDurationMs).toInt() + 1).coerceAtMost(4)
                currentBeat = beatNow.coerceAtMost(3)
                progress = (elapsed.toFloat() / totalSecretMs.toFloat()).coerceIn(0f, 1f)

                if (beatNow > lastPulseBeat && beatNow <= 3) {
                    lastPulseBeat = beatNow
                    feedback.onScanPulse(
                        vibration = settings.vibrationEnabled,
                        sound = settings.soundEnabled,
                        vibrationStrength = settings.vibrationStrength,
                        soundVolume = settings.soundVolume,
                        preset = settings.soundPreset,
                        hapticPattern = settings.hapticPattern,
                        customPulses = settings.customHapticPulses,
                        customDurationMs = settings.customHapticDurationMs,
                        customGapMs = settings.customHapticGapMs
                    )
                }
                visualState = ScannerVisualState.SCANNING
                if (elapsed >= totalSecretMs + 420L) {
                    isHolding = false
                    shakeError(strings.lockFailed, "wrong_beat")
                    break
                }
                delay(16L)
            }
        }
    }

    fun handleFingerReleased(pressDurationMs: Long) {
        if (!isHolding || unlockedTriggered || isCooldown) return
        val releasedBeat = currentBeat
        val releasedProgress = progress
        isHolding = false
        feedback.cancelVibration()

        if (settings.unlockMode == UnlockMode.TAP_AND_HOLD && pressDurationMs < 290L) {
            pendingTapCount = (pendingTapCount + 1).coerceAtMost(5)
            lastTapTimestamp = System.currentTimeMillis()
            progress = 0f
            visualState = ScannerVisualState.IDLE
            statusText = idleHint
            feedback.onComboTap(settings.vibrationEnabled, settings.soundEnabled, settings.vibrationStrength, settings.soundVolume, settings.soundPreset)
            return
        }

        if (settings.unlockMode == UnlockMode.EASY_HOLD || settings.unlockMode == UnlockMode.TAP_AND_HOLD) {
            if (releasedProgress < 0.98f) {
                pendingTapCount = 0
                comboCapturedForHold = 0
                shakeError(strings.lockFailedTooEarly, "early_release")
            }
        } else {
            if (releasedBeat == settings.secretTargetBeat) {
                scope.launch {
                    unlockedTriggered = true
                    visualState = ScannerVisualState.SUCCESS
                    statusText = strings.lockSuccess
                    feedback.onScanSuccess(settings.vibrationEnabled, settings.soundEnabled, settings.vibrationStrength, settings.soundVolume, settings.soundPreset)
                    delay(420L)
                    onFingerprintResult(true, "verified", lifecycleOwner)
                }
            } else {
                shakeError(strings.lockFailed, "wrong_beat")
            }
        }
    }

    val dimmed = settings.aodDimMode

    Box(modifier = Modifier.fillMaxSize().testTag("lock_screen_overlay")) {
        WallpaperBackdrop(
            option = settings.wallpaperOption,
            customUri = settings.customWallpaperUri,
            overlayTopAlpha = if (dimmed) 0.72f else 0.26f,
            overlayBottomAlpha = if (dimmed) 0.94f else 0.78f,
            modifier = Modifier.fillMaxSize()
        )

        if (settings.particlesEnabled) {
            ParticleFieldCanvas(
                primaryColor = MaterialTheme.colorScheme.primary,
                secondaryColor = MaterialTheme.colorScheme.secondary,
                isCharging = battery.isCharging,
                dimmed = dimmed
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Top row: mode badge + AOD toggle + battery
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, null, tint = if (isCooldown || isPinRequired) ErrorCrimson else MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.modeName(settings.unlockMode), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = if (dimmed) 0.65f else 0.9f))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (dimmed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .clickable { onToggleAodDim(!dimmed) }
                            .testTag("lock_aod_toggle")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (dimmed) Icons.Filled.DarkMode else Icons.Filled.WbSunny, strings.aodModeToggle, tint = if (dimmed) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.aodModeToggle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = if (dimmed) 0.9f else 0.8f))
                        }
                    }

                    if (settings.showDateBattery) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.45f),
                            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (battery.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryStd, null, tint = if (battery.isCharging) SuccessEmerald else Color.White.copy(alpha = 0.82f), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${strings.formatDigits(battery.percentage.toString())}%", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = if (dimmed) 0.72f else 0.92f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            LockClockDisplay(settings.clockStyle, nowMillis, strings, dimmed)

            if (settings.showDateBattery) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.formatDate(nowMillis), style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = if (dimmed) 0.5f else 0.78f), textAlign = TextAlign.Center)
            }

            if (settings.customLockMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.34f),
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(50))
                ) {
                    Text(
                        text = settings.customLockMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (dimmed) 0.65f else 0.95f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            // Sleek live app notification summary card preview
            if (settings.showLockNotifications && !showPinPad) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = if (dimmed) 0.55f else 0.42f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = if (intruderCount > 0) 0.25f else 0.12f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (intruderCount > 0) ErrorCrimson.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (intruderCount > 0) Icons.Filled.Warning else Icons.Filled.EnhancedEncryption,
                                contentDescription = null,
                                tint = if (intruderCount > 0) ErrorCrimson else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.lockNotifProtected,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = if (dimmed) 0.72f else 0.94f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (intruderCount > 0) strings.lockNotifIntruderWarn(intruderCount)
                                else strings.lockNotifVaultSummary(vaultNoteCount, vaultPasswordCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (intruderCount > 0) ErrorCrimson else Color.White.copy(alpha = if (dimmed) 0.5f else 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            AnimatedContent(
                targetState = showPinPad && settings.hasPinSet && !isCooldown,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "lock_mode_switch"
            ) { pinVisible ->
                if (pinVisible) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 18.dp)) {
                        PinPadPanel(
                            mode = PinPadMode.VERIFY,
                            strings = strings,
                            onTapFeedback = {
                                feedback.onTapKey(settings.vibrationEnabled, settings.soundEnabled, settings.vibrationStrength, settings.soundVolume)
                            },
                            onVerifyPin = { pin -> onVerifyPin(pin, lifecycleOwner) },
                            onCancel = { if (!isPinRequired) showPinPad = false },
                            cancelLabel = if (isPinRequired) strings.lockPinRequired else strings.lockBackToScan
                        )
                        if (settings.hasRecoverySet) {
                            TextButton(
                                onClick = { showRecoveryDialog = true },
                                modifier = Modifier.testTag("lock_forgot_pin_button")
                            ) {
                                Text(strings.forgotPinButton, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = (settings.scannerBottomOffsetDp - 24f).coerceAtLeast(18f).dp)
                    ) {
                        AnimatedVisibility(visible = isHolding && settings.biometricHudEnabled && !isCooldown) {
                            val stageLabel = when {
                                progress >= 0.90f -> strings.simStageMatch
                                progress >= 0.62f -> strings.simStageMinutiae
                                progress >= 0.30f -> strings.simStageRidge
                                else -> strings.simStageOptical
                            }
                            val matchedRidges = (progress * 48f).roundToInt().coerceIn(0, 48)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.Black.copy(alpha = 0.62f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .testTag("biometric_sim_hud")
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Biotech,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.simBadgeLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = strings.formatPercent(progress),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { progress.coerceIn(0f, 1f) },
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stageLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.9f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.simRidgesCount(matchedRidges),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.68f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    HapticPatternWaveform(
                                        pattern = settings.hapticPattern,
                                        strength = settings.vibrationStrength,
                                        customPulses = settings.customHapticPulses,
                                        customDurationMs = settings.customHapticDurationMs,
                                        customGapMs = settings.customHapticGapMs,
                                        isPlaying = isHolding,
                                        accentColor = MaterialTheme.colorScheme.primary,
                                        height = 20.dp
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = when (visualState) {
                                ScannerVisualState.SUCCESS -> SuccessEmerald.copy(alpha = 0.18f)
                                ScannerVisualState.ERROR, ScannerVisualState.COOLDOWN -> ErrorCrimson.copy(alpha = 0.24f)
                                else -> Color.Black.copy(alpha = 0.45f)
                            },
                            modifier = Modifier
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                .border(
                                    width = 1.dp,
                                    color = when (visualState) {
                                        ScannerVisualState.SUCCESS -> SuccessEmerald.copy(alpha = 0.5f)
                                        ScannerVisualState.ERROR, ScannerVisualState.COOLDOWN -> ErrorCrimson.copy(alpha = 0.55f)
                                        else -> Color.White.copy(alpha = 0.14f)
                                    },
                                    shape = RoundedCornerShape(50)
                                )
                        ) {
                            Text(
                                text = if (isCooldown) strings.lockCooldownSubtitle(cooldownRemainingSeconds) else statusText,
                                style = MaterialTheme.typography.labelLarge,
                                color = when (visualState) {
                                    ScannerVisualState.SUCCESS -> SuccessEmerald
                                    ScannerVisualState.ERROR, ScannerVisualState.COOLDOWN -> ErrorCrimson
                                    else -> Color.White.copy(alpha = if (dimmed) 0.72f else 0.92f)
                                },
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        AnimatedVisibility(visible = !isCooldown && consecutiveFailures > 0 && !isPinRequired) {
                            Text(
                                text = strings.lockAttemptsLeft((3 - consecutiveFailures).coerceAtLeast(0)),
                                style = MaterialTheme.typography.labelSmall,
                                color = ErrorCrimson.copy(alpha = 0.9f),
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Fingerprint Pad with Optical Light Boost Flare under thumb
                        val padSize = (settings.scannerSizeDp * 1.48f).dp
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                .size(padSize + 20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isHolding && settings.opticalBoostEnabled && !isCooldown) {
                                        Brush.radialGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.72f),
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                                                Color.Transparent
                                            )
                                        )
                                    } else {
                                        Brush.radialGradient(listOf(Color.Transparent, Color.Transparent))
                                    }
                                )
                                .pointerInput(unlockedTriggered, isPinRequired, isCooldown, settings.unlockMode) {
                                    if (unlockedTriggered || isPinRequired || isCooldown) return@pointerInput
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        val downTime = System.currentTimeMillis()
                                        if (settings.unlockMode == UnlockMode.TAP_AND_HOLD) {
                                            comboCapturedForHold = pendingTapCount
                                        }
                                        isHolding = true
                                        do {
                                            val event = awaitPointerEvent()
                                        } while (event.changes.any { it.pressed })
                                        handleFingerReleased(System.currentTimeMillis() - downTime)
                                    }
                                }
                                .testTag("fingerprint_scanner_pad")
                        ) {
                            FingerprintScannerCanvas(
                                style = settings.scannerStyle,
                                visualState = visualState,
                                progress = if (isCooldown) (cooldownRemainingSeconds / 30f).coerceIn(0f, 1f) else progress,
                                shape = settings.scannerShape,
                                currentBeat = currentBeat,
                                targetBeat = settings.secretTargetBeat,
                                showBeatDots = settings.unlockMode == UnlockMode.SECRET_BEAT && isHolding,
                                isCharging = battery.isCharging,
                                batteryPercent = battery.percentage,
                                dimmed = dimmed,
                                size = padSize
                            )
                            if (battery.isCharging && !isCooldown) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.66f),
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .border(1.dp, SuccessEmerald.copy(alpha = 0.55f), RoundedCornerShape(50))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.BatteryChargingFull,
                                            contentDescription = null,
                                            tint = SuccessEmerald,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${strings.formatDigits(battery.percentage.toString())}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessEmerald
                                        )
                                    }
                                }
                            }
                            if (isCooldown) {
                                Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.72f)) {
                                    Text(
                                        text = strings.formatDigits(String.format("%02d", cooldownRemainingSeconds)),
                                        fontFamily = DisplayClockFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 30.sp,
                                        color = ErrorCrimson,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Bottom action row: Flashlight shortcut + PIN button + Camera shortcut
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (settings.showLockShortcuts) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (torchOn) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .size(50.dp)
                                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val next = !torchOn
                                            val ok = setTorchEnabled(context, next)
                                            if (ok) torchOn = next
                                            else Toast.makeText(context, strings.torchUnavailableToast, Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.testTag("lock_torch_button")
                                    ) {
                                        Icon(
                                            imageVector = if (torchOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                                            contentDescription = strings.torchContentDesc,
                                            tint = if (torchOn) MaterialTheme.colorScheme.onPrimary else Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.size(50.dp))
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (settings.realBiometricEnabled && hasRealBiometricAvailable && !isCooldown) {
                                    TextButton(
                                        onClick = {
                                            val fragActivity = activity as? FragmentActivity
                                            if (fragActivity != null) {
                                                BiometricAuthHelper.authenticate(
                                                    activity = fragActivity,
                                                    title = strings.upgrades.realBioPromptTitle,
                                                    subtitle = strings.upgrades.realBioPromptSubtitle,
                                                    negativeButtonText = strings.cancel,
                                                    onSuccess = {
                                                        unlockedTriggered = true
                                                        onBiometricUnlock()
                                                    },
                                                    onError = { err ->
                                                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("lock_real_biometric_button")
                                    ) {
                                        Icon(Icons.Filled.Fingerprint, null, tint = SuccessEmerald, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.upgrades.realBioButton, style = MaterialTheme.typography.labelLarge, color = SuccessEmerald)
                                    }
                                }
                                if (settings.hasPinSet && !isCooldown) {
                                    TextButton(
                                        onClick = { showPinPad = true },
                                        modifier = Modifier.testTag("lock_use_pin_button")
                                    ) {
                                        Icon(Icons.Filled.Dialpad, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.lockUsePin, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = if (dimmed) 0.7f else 0.9f))
                                    }
                                } else if (settings.hasRecoverySet && isCooldown) {
                                    TextButton(onClick = { showRecoveryDialog = true }) {
                                        Text(strings.forgotPinButton, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                } else if (!(settings.realBiometricEnabled && hasRealBiometricAvailable)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Fingerprint, null, tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.lockNoPinHint, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }

                            if (settings.showLockShortcuts) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isMuted) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                val mgr = audioManager ?: return@IconButton
                                                val nextMuted = mgr.ringerMode == AudioManager.RINGER_MODE_NORMAL
                                                val ok = runCatching {
                                                    mgr.ringerMode = if (nextMuted) AudioManager.RINGER_MODE_VIBRATE else AudioManager.RINGER_MODE_NORMAL
                                                    true
                                                }.getOrDefault(false)
                                                if (ok) {
                                                    isMuted = nextMuted
                                                    val msg = if (nextMuted) strings.upgrades.quickMuteOnToast else strings.upgrades.quickMuteOffToast
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, strings.upgrades.quickMuteDndHint, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.testTag("lock_mute_button")
                                        ) {
                                            Icon(
                                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = strings.upgrades.quickMuteContentDesc,
                                                tint = if (isMuted) MaterialTheme.colorScheme.onPrimary else Color.White.copy(alpha = 0.9f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
                                                }
                                            },
                                            modifier = Modifier.testTag("lock_camera_button")
                                        ) {
                                            Icon(Icons.Filled.CameraAlt, strings.cameraContentDesc, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.size(50.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        RecoveryVerifyDialog(
            questionIndex = settings.recoveryQuestionIndex,
            strings = strings,
            onDismiss = { showRecoveryDialog = false },
            onVerify = onVerifyRecovery
        )
    }
}

private fun setTorchEnabled(context: Context, enable: Boolean): Boolean {
    return runCatching {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
        val cameraId = manager.cameraIdList.firstOrNull { id ->
            val chars = manager.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        } ?: manager.cameraIdList.firstOrNull { id ->
            manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return false
        manager.setTorchMode(cameraId, enable)
        true
    }.getOrDefault(false)
}
