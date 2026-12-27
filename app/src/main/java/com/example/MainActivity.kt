package com.example

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.FragmentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.EnhancedEncryption
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.service.LockScreenTileService
import com.example.service.ScreenWakeLockService
import com.example.ui.LockViewModel
import com.example.ui.components.PinPadMode
import com.example.ui.components.PinPadPanel
import com.example.ui.components.RecoverySetupDialog
import com.example.ui.components.VaultBackupDialog
import com.example.ui.components.WelcomeDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreenOverlay
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.FingerprintLockTheme
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.util.attemptAutoSignIn
import com.example.util.stringsFor

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        val lockFromTile = intent?.getBooleanExtra(LockScreenTileService.EXTRA_LOCK_NOW, false) == true
        setContent {
            FingerprintLockApp(initialLockNow = lockFromTile)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(LockScreenTileService.EXTRA_LOCK_NOW, false)) {
            setContent {
                FingerprintLockApp(initialLockNow = true)
            }
        }
    }
}

@Composable
fun FingerprintLockApp(
    initialLockNow: Boolean = false,
    viewModel: LockViewModel = viewModel()
) {
    LaunchedEffect(initialLockNow) {
        if (initialLockNow) {
            viewModel.showLockScreen()
        }
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.settings.language) { stringsFor(state.settings.language) }
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = this
        )
    }

    LaunchedEffect(state.isLoaded, state.settings.screenWakeOverlayEnabled) {
        if (!state.isLoaded) return@LaunchedEffect
        if (state.settings.screenWakeOverlayEnabled && Settings.canDrawOverlays(context)) {
            ScreenWakeLockService.start(context)
        } else if (!state.settings.screenWakeOverlayEnabled) {
            ScreenWakeLockService.stop(context)
        }
    }

    val cloudStatusText = remember(
        state.cloudUserUid,
        state.settings.autoCloudBackupEnabled,
        state.settings.lastCloudBackupMillis,
        state.cloudBackupMeta,
        strings
    ) {
        if (state.cloudUserUid.isNullOrBlank()) null
        else {
            val lastMs = state.cloudBackupMeta?.updatedAt?.toDate()?.time
                ?: state.settings.lastCloudBackupMillis.takeIf { it > 0L }
            if (state.settings.autoCloudBackupEnabled && lastMs != null) {
                strings.cloudStatusAutoOn(strings.formatLogTime(lastMs))
            } else {
                strings.cloudStatusConnected
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.onAppPaused()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dismissStatusMessage()
    }

    BackHandler(enabled = !state.isLockScreenVisible && state.currentTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    FingerprintLockTheme(scannerStyle = state.settings.scannerStyle) {
        val accent = MaterialTheme.colorScheme.primary
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to accent.copy(alpha = 0.08f),
                        0.28f to ObsidianVoid,
                        1.0f to ObsidianVoid
                    )
                )
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 600.dp

                val navItems = listOf(
                    Triple(AppTab.HOME, strings.tabHome, Icons.Filled.Home to Icons.Outlined.Home),
                    Triple(AppTab.VAULT, strings.tabVault, Icons.Filled.EnhancedEncryption to Icons.Outlined.EnhancedEncryption),
                    Triple(AppTab.THEMES, strings.tabThemes, Icons.Filled.Palette to Icons.Outlined.Palette),
                    Triple(AppTab.SETTINGS, strings.tabSettings, Icons.Filled.Settings to Icons.Outlined.Settings)
                )

                val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
                    Box(
                        modifier = contentModifier
                            .fillMaxSize()
                            .pointerInput(state.settings.doubleTapToLock, state.settings.isLockEnabled) {
                                if (state.settings.doubleTapToLock && state.settings.isLockEnabled) {
                                    detectTapGestures(onDoubleTap = { viewModel.showLockScreen() })
                                }
                            },
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AnimatedContent(
                            targetState = state.currentTab,
                            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                            label = "tab_content"
                        ) { tab ->
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    settings = state.settings,
                                    scanLogs = state.scanLogs,
                                    vaultNoteCount = state.vaultNotes.size,
                                    vaultPasswordCount = state.vaultPasswords.size,
                                    vaultPhotoCount = state.vaultPhotos.size,
                                    intruderCount = state.intruderPhotos.size,
                                    hasHardwareFingerprint = state.hasHardwareFingerprint,
                                    strings = strings,
                                    onLockNow = viewModel::showLockScreen,
                                    onOpenVault = { seg -> viewModel.selectTab(AppTab.VAULT, vaultSegment = seg) },
                                    onToggleLockEnabled = viewModel::setLockEnabled,
                                    onToggleAutoLock = viewModel::setAutoLockOnResume,
                                    onOpenPinSetup = viewModel::openPinSetup,
                                    onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                                    onClearLogs = viewModel::clearScanLogs
                                )
                                AppTab.VAULT -> VaultScreen(
                                    notes = state.activeVaultNotes,
                                    passwords = state.activeVaultPasswords,
                                    photos = state.activeVaultPhotos,
                                    mediaItems = state.activeVaultMediaItems,
                                    intruders = state.activeIntruderPhotos,
                                    isDecoyMode = state.isDecoyMode,
                                    initialSegment = state.vaultInitialSegment,
                                    strings = strings,
                                    onSaveNote = { id, title, content, category ->
                                        viewModel.saveVaultNote(id, title, content, category, strings.vaultNoteSavedToast)
                                    },
                                    onDeleteNote = { id ->
                                        viewModel.deleteVaultNote(id, strings.vaultNoteDeletedToast)
                                    },
                                    onSavePassword = { id, service, username, secret ->
                                        viewModel.saveVaultPassword(id, service, username, secret, strings.vaultPasswordSavedToast)
                                    },
                                    onDeletePassword = { id ->
                                        viewModel.deleteVaultPassword(id, strings.vaultPasswordDeletedToast)
                                    },
                                    onImportPhoto = { uri ->
                                        viewModel.importVaultPhoto(uri, strings.vaultPhotoSavedToast)
                                    },
                                    onDeletePhoto = { photo ->
                                        viewModel.deleteVaultPhoto(photo, strings.vaultPhotoDeletedToast)
                                    },
                                    onImportMedia = { uri, type ->
                                        viewModel.importVaultMedia(uri, type, strings.upgrades.vaultFileSavedToast)
                                    },
                                    onDeleteMedia = { item ->
                                        viewModel.deleteVaultMedia(item, strings.upgrades.vaultFileDeletedToast)
                                    },
                                    onDeleteIntruder = { photo ->
                                        viewModel.deleteIntruderPhoto(photo, strings.vaultIntruderDeletedToast)
                                    },
                                    onCopiedFeedback = { viewModel.showToast(strings.upgrades.copiedAutoClearToast) },
                                    onClipboardCleared = { viewModel.showToast(strings.upgrades.clipboardClearedToast) },
                                    onOpenBackup = viewModel::openBackupDialog,
                                    onQuickLock = viewModel::showLockScreen
                                )
                                AppTab.THEMES -> ThemesScreen(
                                    settings = state.settings,
                                    strings = strings,
                                    onSelectScannerStyle = viewModel::setScannerStyle,
                                    onSelectScannerShape = viewModel::setScannerShape,
                                    onSelectClockStyle = viewModel::setClockStyle,
                                    onChangeCustomMessage = viewModel::setCustomLockMessage,
                                    onToggleAodDim = viewModel::setAodDimMode,
                                    onToggleParticles = viewModel::setParticlesEnabled,
                                    onToggleOpticalBoost = viewModel::setOpticalBoost,
                                    onToggleLockNotifications = viewModel::setShowLockNotifications,
                                    onToggleLockShortcuts = viewModel::setShowLockShortcuts,
                                    onSelectWallpaper = viewModel::setWallpaper,
                                    onUpdateScannerSize = viewModel::setScannerSize,
                                    onUpdateScannerBottomOffset = viewModel::setScannerBottomOffset
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    settings = state.settings,
                                    strings = strings,
                                    onSelectUnlockMode = viewModel::setUnlockMode,
                                    onChangeHoldDuration = viewModel::setHoldDuration,
                                    onSelectSecretBeat = viewModel::setSecretTargetBeat,
                                    onSelectSecretTapCount = viewModel::setSecretTapCount,
                                    onOpenPinSetup = viewModel::openPinSetup,
                                    onRemovePin = { viewModel.removePin(strings.pinRemovedToast) },
                                    onOpenDecoyPinSetup = viewModel::openDecoyPinSetup,
                                    onRemoveDecoyPin = { viewModel.removeDecoyPin(strings.upgrades.decoyPinRemovedToast) },
                                    hasRealBiometricAvailable = state.hasRealBiometricAvailable,
                                    onToggleRealBiometric = viewModel::setRealBiometricEnabled,
                                    onOpenRecoverySetup = viewModel::openRecoverySetup,
                                    cloudBackupStatusText = cloudStatusText,
                                    onOpenBackup = viewModel::openBackupDialog,
                                    onToggleIntruderSelfie = viewModel::setIntruderSelfie,
                                    onToggleRequirePinAfterFails = viewModel::setRequirePinAfterFails,
                                    onToggleCooldown30s = viewModel::setCooldownEnabled,
                                    onToggleDoubleTapLock = viewModel::setDoubleTapToLock,
                                    onToggleScreenWakeOverlay = viewModel::setScreenWakeOverlayEnabled,
                                    onToggleVibration = viewModel::setVibration,
                                    onChangeVibrationStrength = viewModel::setVibrationStrength,
                                    onSelectHapticPattern = viewModel::setHapticPattern,
                                    onChangeCustomHapticPulses = viewModel::setCustomHapticPulses,
                                    onChangeCustomHapticDurationMs = viewModel::setCustomHapticDurationMs,
                                    onChangeCustomHapticGapMs = viewModel::setCustomHapticGapMs,
                                    onPreviewHaptic = viewModel::previewHapticPattern,
                                    onToggleBiometricHud = viewModel::setBiometricHudEnabled,
                                    onToggleSound = viewModel::setSound,
                                    onChangeSoundVolume = viewModel::setSoundVolume,
                                    onSelectSoundPreset = viewModel::setSoundPreset,
                                    onPreviewTuning = viewModel::previewTuningFeedback,
                                    onToggleShowDateBattery = viewModel::setShowDateBattery,
                                    onSelectLanguage = viewModel::setLanguage
                                )
                            }
                        }
                    }
                }

                if (isWide) {
                    Row(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                        NavigationRail(containerColor = ObsidianSurface.copy(alpha = 0.94f), modifier = Modifier.testTag("navigation_rail")) {
                            navItems.forEach { (tab, label, icons) ->
                                val selected = state.currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(if (selected) icons.first else icons.second, label) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                        Scaffold(
                            containerColor = Color.Transparent,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            contentWindowInsets = WindowInsets.navigationBars
                        ) { innerPadding -> mainContent(Modifier.padding(innerPadding)) }
                    }
                } else {
                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(
                                containerColor = ObsidianSurface.copy(alpha = 0.96f),
                                windowInsets = WindowInsets.navigationBars,
                                modifier = Modifier.testTag("navigation_bar")
                            ) {
                                navItems.forEach { (tab, label, icons) ->
                                    val selected = state.currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = { Icon(if (selected) icons.first else icons.second, label) },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding -> mainContent(Modifier.padding(innerPadding)) }
                }
            }

            if (state.isLoaded && !state.settings.hasSeenWelcome && !state.isPinSetupVisible && !state.isLockScreenVisible && !state.isRecoverySetupVisible && !state.isBackupDialogVisible) {
                WelcomeDialog(
                    scannerStyle = state.settings.scannerStyle,
                    strings = strings,
                    onSetupPin = {
                        viewModel.markWelcomeSeen()
                        viewModel.openPinSetup()
                    },
                    onSkip = { viewModel.markWelcomeSeen() }
                )
            }

            if (state.isPinSetupVisible) {
                Dialog(onDismissRequest = viewModel::closePinSetup, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                    Box(modifier = Modifier.padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
                        PinPadPanel(
                            mode = PinPadMode.CREATE,
                            strings = strings,
                            onTapFeedback = {
                                viewModel.feedback.onTapKey(state.settings.vibrationEnabled, state.settings.soundEnabled, state.settings.vibrationStrength, state.settings.soundVolume)
                            },
                            onPinCreated = { newPin -> viewModel.saveNewPin(newPin, strings.pinSavedToast) },
                            onCancel = viewModel::closePinSetup,
                            cancelLabel = strings.cancel
                        )
                    }
                }
            }

            if (state.isDecoyPinSetupVisible) {
                Dialog(onDismissRequest = viewModel::closeDecoyPinSetup, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                    Box(modifier = Modifier.padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
                        PinPadPanel(
                            mode = PinPadMode.CREATE,
                            strings = strings,
                            onTapFeedback = {
                                viewModel.feedback.onTapKey(state.settings.vibrationEnabled, state.settings.soundEnabled, state.settings.vibrationStrength, state.settings.soundVolume)
                            },
                            onPinCreated = { newPin ->
                                viewModel.saveNewDecoyPin(
                                    pin = newPin,
                                    savedMessage = strings.upgrades.decoyPinSavedToast,
                                    samePinError = strings.upgrades.decoyPinSameError
                                )
                            },
                            onCancel = viewModel::closeDecoyPinSetup,
                            cancelLabel = strings.cancel
                        )
                    }
                }
            }

            if (state.isRecoverySetupVisible) {
                RecoverySetupDialog(
                    initialQuestionIndex = state.settings.recoveryQuestionIndex,
                    strings = strings,
                    onDismiss = viewModel::closeRecoverySetup,
                    onSave = { idx, ans -> viewModel.saveRecovery(idx, ans, strings.recoverySavedToast) }
                )
            }

            if (state.isBackupDialogVisible) {
                VaultBackupDialog(
                    noteCount = state.vaultNotes.size,
                    passwordCount = state.vaultPasswords.size,
                    isBusy = state.isBackupBusy,
                    isCloudSyncing = state.isCloudSyncing,
                    cloudUserEmail = state.cloudUserEmail,
                    cloudUserDisplayName = state.cloudUserDisplayName,
                    cloudBackupMeta = state.cloudBackupMeta,
                    autoCloudBackupEnabled = state.settings.autoCloudBackupEnabled,
                    hasSavedCloudPassphrase = state.settings.hasCloudPassphrase,
                    lastCloudBackupMillis = state.settings.lastCloudBackupMillis,
                    strings = strings,
                    onDismiss = viewModel::closeBackupDialog,
                    onBeforeSignOut = viewModel::detachCloudListeners,
                    onShowMessage = viewModel::showToast,
                    onToggleAutoCloud = { enabled, passphrase ->
                        viewModel.setAutoCloudBackup(
                            enabled = enabled,
                            passphraseInput = passphrase,
                            successMessage = strings.cloudAutoBackupSynced,
                            failMessage = strings.cloudBackupFailed
                        )
                    },
                    onCloudBackupNow = { passphrase ->
                        viewModel.backupVaultToCloudNow(
                            passphraseInput = passphrase,
                            autoFlag = false,
                            successMessage = strings.cloudBackupSuccess,
                            failMessage = strings.cloudBackupFailed
                        )
                    },
                    onCloudRestoreNow = { passphrase ->
                        viewModel.restoreVaultFromCloud(
                            passphraseInput = passphrase,
                            successMessageBuilder = strings.backupRestoreSuccess,
                            emptyMessage = strings.cloudRestoreEmpty,
                            failMessage = strings.backupRestoreFailed
                        )
                    },
                    onCloudDeleteBackup = {
                        viewModel.deleteCloudVaultBackup(
                            successMessage = strings.cloudDeleteSuccess,
                            failMessage = strings.cloudDeleteFailed
                        )
                    },
                    onExport = { uri, passphrase ->
                        viewModel.exportVaultBackup(
                            targetUri = uri,
                            passphrase = passphrase,
                            successMessage = strings.backupExportSuccess,
                            failMessage = strings.backupExportFailed
                        )
                    },
                    onRestore = { uri, passphrase ->
                        viewModel.restoreVaultBackup(
                            sourceUri = uri,
                            passphrase = passphrase,
                            successMessageBuilder = strings.backupRestoreSuccess,
                            failMessage = strings.backupRestoreFailed
                        )
                    }
                )
            }

            AnimatedVisibility(
                visible = state.isLockScreenVisible,
                enter = fadeIn(tween(240)) + scaleIn(initialScale = 1.04f, animationSpec = tween(280)),
                exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.96f, animationSpec = tween(220))
            ) {
                LockScreenOverlay(
                    settings = state.settings,
                    strings = strings,
                    feedback = viewModel.feedback,
                    consecutiveFailures = state.consecutiveFailures,
                    cooldownRemainingSeconds = state.cooldownRemainingSeconds,
                    isPinRequired = state.isPinRequiredNow,
                    vaultNoteCount = state.vaultNotes.size,
                    vaultPasswordCount = state.vaultPasswords.size,
                    intruderCount = state.intruderPhotos.size,
                    onToggleAodDim = viewModel::setAodDimMode,
                    hasRealBiometricAvailable = state.hasRealBiometricAvailable,
                    onBiometricUnlock = viewModel::onBiometricUnlockSucceeded,
                    onFingerprintResult = viewModel::recordFingerprintAttempt,
                    onVerifyPin = viewModel::verifyPin,
                    onVerifyRecovery = viewModel::verifyRecoveryAndResetPin
                )
            }
        }
    }
}
