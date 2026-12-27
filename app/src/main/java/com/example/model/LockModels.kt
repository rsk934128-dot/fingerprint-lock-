package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CosmicVioletGlow
import com.example.ui.theme.CosmicVioletPrimary
import com.example.ui.theme.CosmicVioletSecondary
import com.example.ui.theme.CyberCyanGlow
import com.example.ui.theme.CyberCyanPrimary
import com.example.ui.theme.CyberCyanSecondary
import com.example.ui.theme.EmeraldPulseGlow
import com.example.ui.theme.EmeraldPulsePrimary
import com.example.ui.theme.EmeraldPulseSecondary
import com.example.ui.theme.ScannerPalette
import com.example.ui.theme.SolarGoldGlow
import com.example.ui.theme.SolarGoldPrimary
import com.example.ui.theme.SolarGoldSecondary

enum class ScannerStyle(val id: String) {
    CYBER_CYAN("cyber_cyan"),
    SOLAR_GOLD("solar_gold"),
    EMERALD_PULSE("emerald_pulse"),
    COSMIC_VIOLET("cosmic_violet");

    fun palette(): ScannerPalette = when (this) {
        CYBER_CYAN -> ScannerPalette(
            primary = CyberCyanPrimary,
            secondary = CyberCyanSecondary,
            glow = CyberCyanGlow,
            container = Color(0xFF0A2A36),
            onPrimary = Color(0xFF001F28)
        )
        SOLAR_GOLD -> ScannerPalette(
            primary = SolarGoldPrimary,
            secondary = SolarGoldSecondary,
            glow = SolarGoldGlow,
            container = Color(0xFF33260F),
            onPrimary = Color(0xFF281900)
        )
        EMERALD_PULSE -> ScannerPalette(
            primary = EmeraldPulsePrimary,
            secondary = EmeraldPulseSecondary,
            glow = EmeraldPulseGlow,
            container = Color(0xFF082E23),
            onPrimary = Color(0xFF002116)
        )
        COSMIC_VIOLET -> ScannerPalette(
            primary = CosmicVioletPrimary,
            secondary = CosmicVioletSecondary,
            glow = CosmicVioletGlow,
            container = Color(0xFF26163B),
            onPrimary = Color(0xFF1F0036)
        )
    }

    companion object {
        fun fromId(id: String?): ScannerStyle = entries.find { it.id == id } ?: CYBER_CYAN
    }
}

enum class WallpaperOption(val id: String) {
    AURORA("aurora"),
    CYBER("cyber"),
    NEBULA("nebula"),
    EMERALD("emerald"),
    CUSTOM("custom");

    companion object {
        fun fromId(id: String?): WallpaperOption = entries.find { it.id == id } ?: AURORA
    }
}

enum class ClockStyle(val id: String) {
    DIGITAL_BOLD("digital_bold"),
    STACKED_OLED("stacked_oled"),
    ANALOG_MINIMAL("analog_minimal");

    companion object {
        fun fromId(id: String?): ClockStyle = entries.find { it.id == id } ?: DIGITAL_BOLD
    }
}

enum class ScanSoundPreset(val id: String) {
    SCIFI("scifi"),
    GLASS("glass"),
    PULSE("pulse");

    companion object {
        fun fromId(id: String?): ScanSoundPreset = entries.find { it.id == id } ?: SCIFI
    }
}

enum class HapticPattern(val id: String) {
    ULTRASONIC("ultrasonic"),
    HEARTBEAT("heartbeat"),
    RAMP_UP("ramp_up"),
    RIPPLE("ripple"),
    TACTILE_CLICK("tactile_click"),
    CUSTOM_PULSE("custom_pulse");

    companion object {
        fun fromId(id: String?): HapticPattern = entries.find { it.id == id } ?: ULTRASONIC
    }
}

enum class ScannerShape(val id: String) {
    CLASSIC_RIDGE("classic_ridge"),
    HEX_GRID("hex_grid"),
    IRIS_RING("iris_ring");

    companion object {
        fun fromId(id: String?): ScannerShape = entries.find { it.id == id } ?: CLASSIC_RIDGE
    }
}

enum class VaultFileType(val id: String) {
    VIDEO("video"),
    DOCUMENT("document");

    companion object {
        fun fromId(id: String?): VaultFileType = entries.find { it.id == id } ?: DOCUMENT
    }
}

enum class PinVerifyResult {
    WRONG,
    REAL_UNLOCK,
    DECOY_UNLOCK
}

enum class UnlockMode(val id: String) {
    EASY_HOLD("easy_hold"),
    SECRET_BEAT("secret_beat"),
    TAP_AND_HOLD("tap_and_hold");

    companion object {
        fun fromId(id: String?): UnlockMode = entries.find { it.id == id } ?: EASY_HOLD
    }
}

enum class NoteCategory(val id: String) {
    PERSONAL("personal"),
    FINANCE("finance"),
    WORK("work"),
    OTHER("other");

    companion object {
        fun fromId(id: String?): NoteCategory = entries.find { it.id == id } ?: PERSONAL
    }
}

enum class AppLanguage(val code: String) {
    BENGALI("bn"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage = entries.find { it.code == code } ?: BENGALI
    }
}

enum class ScanMethod(val id: String) {
    FINGERPRINT("fingerprint"),
    PIN("pin");

    companion object {
        fun fromId(id: String?): ScanMethod = entries.find { it.id == id } ?: FINGERPRINT
    }
}

enum class AppTab {
    HOME,
    VAULT,
    THEMES,
    SETTINGS
}

data class ScanLogEntry(
    val id: Long,
    val timestampMillis: Long,
    val method: ScanMethod,
    val success: Boolean,
    val detailCode: String
)

data class VaultNote(
    val id: String,
    val title: String,
    val content: String,
    val category: NoteCategory = NoteCategory.PERSONAL,
    val updatedAtMillis: Long
)

data class VaultPassword(
    val id: String,
    val service: String,
    val username: String,
    val secret: String,
    val updatedAtMillis: Long
)

data class VaultPhoto(
    val id: String,
    val filePath: String,
    val addedAtMillis: Long
)

data class VaultMediaItem(
    val id: String,
    val name: String,
    val mimeType: String,
    val filePath: String,
    val fileType: VaultFileType,
    val sizeBytes: Long,
    val addedAtMillis: Long
)

data class LockSettings(
    val isLockEnabled: Boolean = true,
    val autoLockOnResume: Boolean = true,
    val scannerStyle: ScannerStyle = ScannerStyle.CYBER_CYAN,
    val scannerShape: ScannerShape = ScannerShape.CLASSIC_RIDGE,
    val wallpaperOption: WallpaperOption = WallpaperOption.AURORA,
    val customWallpaperUri: String? = null,
    val clockStyle: ClockStyle = ClockStyle.DIGITAL_BOLD,
    val aodDimMode: Boolean = false,
    val particlesEnabled: Boolean = true,
    val opticalBoostEnabled: Boolean = true,
    val showLockNotifications: Boolean = true,
    val showLockShortcuts: Boolean = true,
    val customLockMessage: String = "",
    val unlockMode: UnlockMode = UnlockMode.EASY_HOLD,
    val holdDurationSeconds: Float = 1.6f,
    val secretTargetBeat: Int = 2,
    val secretTapCount: Int = 2,
    val scannerSizeDp: Float = 96f,
    val scannerBottomOffsetDp: Float = 64f,
    val vibrationEnabled: Boolean = true,
    val vibrationStrength: Float = 0.72f,
    val hapticPattern: HapticPattern = HapticPattern.ULTRASONIC,
    val customHapticPulses: Int = 3,
    val customHapticDurationMs: Int = 40,
    val customHapticGapMs: Int = 70,
    val biometricHudEnabled: Boolean = true,
    val realBiometricEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.55f,
    val soundPreset: ScanSoundPreset = ScanSoundPreset.SCIFI,
    val showDateBattery: Boolean = true,
    val doubleTapToLock: Boolean = true,
    val screenWakeOverlayEnabled: Boolean = false,
    val cooldownEnabled: Boolean = true,
    val cooldownEndMillis: Long = 0L,
    val intruderSelfieEnabled: Boolean = false,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val decoyPinHash: String? = null,
    val decoyPinSalt: String? = null,
    val recoveryQuestionIndex: Int = 0,
    val recoveryAnswerHash: String? = null,
    val recoveryAnswerSalt: String? = null,
    val requirePinAfterFails: Boolean = true,
    val autoCloudBackupEnabled: Boolean = false,
    val encryptedCloudPassphrase: String? = null,
    val lastCloudBackupMillis: Long = 0L,
    val language: AppLanguage = AppLanguage.BENGALI,
    val hasSeenWelcome: Boolean = false
) {
    val hasPinSet: Boolean get() = !pinHash.isNullOrBlank() && !pinSalt.isNullOrBlank()
    val hasDecoyPinSet: Boolean get() = !decoyPinHash.isNullOrBlank() && !decoyPinSalt.isNullOrBlank()
    val hasRecoverySet: Boolean get() = !recoveryAnswerHash.isNullOrBlank() && !recoveryAnswerSalt.isNullOrBlank()
    val hasCloudPassphrase: Boolean get() = !encryptedCloudPassphrase.isNullOrBlank()
}
