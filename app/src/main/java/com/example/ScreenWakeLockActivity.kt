package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.fragment.app.FragmentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LockViewModel
import com.example.ui.screens.LockScreenOverlay
import com.example.ui.theme.FingerprintLockTheme
import com.example.ui.theme.ObsidianVoid
import com.example.util.stringsFor

class ScreenWakeLockActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        configureLockScreenWindow()

        setContent {
            val viewModel: LockViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val strings = remember(state.settings.language) { stringsFor(state.settings.language) }

            FingerprintLockTheme(scannerStyle = state.settings.scannerStyle) {
                Surface(
                    color = ObsidianVoid,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (state.isLoaded) {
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
                            onBiometricUnlock = {
                                viewModel.onBiometricUnlockSucceeded()
                                finish()
                            },
                            onFingerprintResult = { success, detailCode, owner ->
                                viewModel.recordFingerprintAttempt(success, detailCode, owner)
                                if (success) {
                                    finish()
                                }
                            },
                            onVerifyPin = { pin, owner ->
                                val ok = viewModel.verifyPin(pin, owner)
                                if (ok) {
                                    finish()
                                }
                                ok
                            },
                            onVerifyRecovery = { answer ->
                                val ok = viewModel.verifyRecoveryAndResetPin(answer)
                                if (ok) {
                                    finish()
                                }
                                ok
                            }
                        )
                    }
                }
            }
        }
    }

    private fun configureLockScreenWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
