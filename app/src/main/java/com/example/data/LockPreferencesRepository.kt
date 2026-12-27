package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.ClockStyle
import com.example.model.HapticPattern
import com.example.model.LockSettings
import com.example.model.ScanLogEntry
import com.example.model.ScanMethod
import com.example.model.ScanSoundPreset
import com.example.model.ScannerShape
import com.example.model.ScannerStyle
import com.example.model.UnlockMode
import com.example.model.WallpaperOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.lockDataStore: DataStore<Preferences> by preferencesDataStore(name = "screen_fp_lock_prefs")

class LockPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_LOCK_ENABLED = booleanPreferencesKey("is_lock_enabled")
        val AUTO_LOCK_ON_RESUME = booleanPreferencesKey("auto_lock_on_resume")
        val SCANNER_STYLE = stringPreferencesKey("scanner_style")
        val SCANNER_SHAPE = stringPreferencesKey("scanner_shape")
        val WALLPAPER_OPTION = stringPreferencesKey("wallpaper_option")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val AOD_DIM_MODE = booleanPreferencesKey("aod_dim_mode")
        val PARTICLES_ENABLED = booleanPreferencesKey("particles_enabled")
        val OPTICAL_BOOST_ENABLED = booleanPreferencesKey("optical_boost_enabled")
        val SHOW_LOCK_NOTIFICATIONS = booleanPreferencesKey("show_lock_notifications")
        val SHOW_LOCK_SHORTCUTS = booleanPreferencesKey("show_lock_shortcuts")
        val CUSTOM_LOCK_MESSAGE = stringPreferencesKey("custom_lock_message")
        val UNLOCK_MODE = stringPreferencesKey("unlock_mode")
        val HOLD_DURATION = floatPreferencesKey("hold_duration")
        val SECRET_TARGET_BEAT = intPreferencesKey("secret_target_beat")
        val SECRET_TAP_COUNT = intPreferencesKey("secret_tap_count")
        val SCANNER_SIZE_DP = floatPreferencesKey("scanner_size_dp")
        val SCANNER_BOTTOM_OFFSET_DP = floatPreferencesKey("scanner_bottom_offset_dp")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val VIBRATION_STRENGTH = floatPreferencesKey("vibration_strength")
        val HAPTIC_PATTERN = stringPreferencesKey("haptic_pattern")
        val CUSTOM_HAPTIC_PULSES = intPreferencesKey("custom_haptic_pulses")
        val CUSTOM_HAPTIC_DURATION_MS = intPreferencesKey("custom_haptic_duration_ms")
        val CUSTOM_HAPTIC_GAP_MS = intPreferencesKey("custom_haptic_gap_ms")
        val BIOMETRIC_HUD_ENABLED = booleanPreferencesKey("biometric_hud_enabled")
        val REAL_BIOMETRIC_ENABLED = booleanPreferencesKey("real_biometric_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val SOUND_PRESET = stringPreferencesKey("sound_preset")
        val SHOW_DATE_BATTERY = booleanPreferencesKey("show_date_battery")
        val DOUBLE_TAP_TO_LOCK = booleanPreferencesKey("double_tap_to_lock")
        val SCREEN_WAKE_OVERLAY_ENABLED = booleanPreferencesKey("screen_wake_overlay_enabled")
        val COOLDOWN_ENABLED = booleanPreferencesKey("cooldown_enabled")
        val COOLDOWN_END_MILLIS = longPreferencesKey("cooldown_end_millis")
        val INTRUDER_SELFIE_ENABLED = booleanPreferencesKey("intruder_selfie_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val DECOY_PIN_HASH = stringPreferencesKey("decoy_pin_hash")
        val DECOY_PIN_SALT = stringPreferencesKey("decoy_pin_salt")
        val RECOVERY_QUESTION_INDEX = intPreferencesKey("recovery_question_index")
        val RECOVERY_ANSWER_HASH = stringPreferencesKey("recovery_answer_hash")
        val RECOVERY_ANSWER_SALT = stringPreferencesKey("recovery_answer_salt")
        val REQUIRE_PIN_AFTER_FAILS = booleanPreferencesKey("require_pin_after_fails")
        val AUTO_CLOUD_BACKUP_ENABLED = booleanPreferencesKey("auto_cloud_backup_enabled")
        val ENCRYPTED_CLOUD_PASSPHRASE = stringPreferencesKey("encrypted_cloud_passphrase")
        val LAST_CLOUD_BACKUP_MILLIS = longPreferencesKey("last_cloud_backup_millis")
        val LANGUAGE = stringPreferencesKey("language")
        val HAS_SEEN_WELCOME = booleanPreferencesKey("has_seen_welcome")
        val SCAN_LOGS_JSON = stringPreferencesKey("scan_logs_json")
    }

    val settingsFlow: Flow<LockSettings> = context.lockDataStore.data.map { prefs ->
        LockSettings(
            isLockEnabled = prefs[Keys.IS_LOCK_ENABLED] ?: true,
            autoLockOnResume = prefs[Keys.AUTO_LOCK_ON_RESUME] ?: true,
            scannerStyle = ScannerStyle.fromId(prefs[Keys.SCANNER_STYLE]),
            scannerShape = ScannerShape.fromId(prefs[Keys.SCANNER_SHAPE]),
            wallpaperOption = WallpaperOption.fromId(prefs[Keys.WALLPAPER_OPTION]),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            clockStyle = ClockStyle.fromId(prefs[Keys.CLOCK_STYLE]),
            aodDimMode = prefs[Keys.AOD_DIM_MODE] ?: false,
            particlesEnabled = prefs[Keys.PARTICLES_ENABLED] ?: true,
            opticalBoostEnabled = prefs[Keys.OPTICAL_BOOST_ENABLED] ?: true,
            showLockNotifications = prefs[Keys.SHOW_LOCK_NOTIFICATIONS] ?: true,
            showLockShortcuts = prefs[Keys.SHOW_LOCK_SHORTCUTS] ?: true,
            customLockMessage = prefs[Keys.CUSTOM_LOCK_MESSAGE] ?: "",
            unlockMode = UnlockMode.fromId(prefs[Keys.UNLOCK_MODE]),
            holdDurationSeconds = (prefs[Keys.HOLD_DURATION] ?: 1.6f).coerceIn(1.0f, 3.0f),
            secretTargetBeat = (prefs[Keys.SECRET_TARGET_BEAT] ?: 2).coerceIn(1, 3),
            secretTapCount = (prefs[Keys.SECRET_TAP_COUNT] ?: 2).coerceIn(1, 3),
            scannerSizeDp = (prefs[Keys.SCANNER_SIZE_DP] ?: 96f).coerceIn(76f, 128f),
            scannerBottomOffsetDp = (prefs[Keys.SCANNER_BOTTOM_OFFSET_DP] ?: 64f).coerceIn(28f, 160f),
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            vibrationStrength = (prefs[Keys.VIBRATION_STRENGTH] ?: 0.72f).coerceIn(0.2f, 1.0f),
            hapticPattern = HapticPattern.fromId(prefs[Keys.HAPTIC_PATTERN]),
            customHapticPulses = (prefs[Keys.CUSTOM_HAPTIC_PULSES] ?: 3).coerceIn(1, 4),
            customHapticDurationMs = (prefs[Keys.CUSTOM_HAPTIC_DURATION_MS] ?: 40).coerceIn(20, 120),
            customHapticGapMs = (prefs[Keys.CUSTOM_HAPTIC_GAP_MS] ?: 70).coerceIn(30, 180),
            biometricHudEnabled = prefs[Keys.BIOMETRIC_HUD_ENABLED] ?: true,
            realBiometricEnabled = prefs[Keys.REAL_BIOMETRIC_ENABLED] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = (prefs[Keys.SOUND_VOLUME] ?: 0.55f).coerceIn(0.1f, 1.0f),
            soundPreset = ScanSoundPreset.fromId(prefs[Keys.SOUND_PRESET]),
            showDateBattery = prefs[Keys.SHOW_DATE_BATTERY] ?: true,
            doubleTapToLock = prefs[Keys.DOUBLE_TAP_TO_LOCK] ?: true,
            screenWakeOverlayEnabled = prefs[Keys.SCREEN_WAKE_OVERLAY_ENABLED] ?: false,
            cooldownEnabled = prefs[Keys.COOLDOWN_ENABLED] ?: true,
            cooldownEndMillis = prefs[Keys.COOLDOWN_END_MILLIS] ?: 0L,
            intruderSelfieEnabled = prefs[Keys.INTRUDER_SELFIE_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH],
            pinSalt = prefs[Keys.PIN_SALT],
            decoyPinHash = prefs[Keys.DECOY_PIN_HASH],
            decoyPinSalt = prefs[Keys.DECOY_PIN_SALT],
            recoveryQuestionIndex = (prefs[Keys.RECOVERY_QUESTION_INDEX] ?: 0).coerceIn(0, 2),
            recoveryAnswerHash = prefs[Keys.RECOVERY_ANSWER_HASH],
            recoveryAnswerSalt = prefs[Keys.RECOVERY_ANSWER_SALT],
            requirePinAfterFails = prefs[Keys.REQUIRE_PIN_AFTER_FAILS] ?: true,
            autoCloudBackupEnabled = prefs[Keys.AUTO_CLOUD_BACKUP_ENABLED] ?: false,
            encryptedCloudPassphrase = prefs[Keys.ENCRYPTED_CLOUD_PASSPHRASE],
            lastCloudBackupMillis = prefs[Keys.LAST_CLOUD_BACKUP_MILLIS] ?: 0L,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            hasSeenWelcome = prefs[Keys.HAS_SEEN_WELCOME] ?: false
        )
    }

    val scanLogsFlow: Flow<List<ScanLogEntry>> = context.lockDataStore.data.map { prefs ->
        decodeLogs(prefs[Keys.SCAN_LOGS_JSON])
    }

    suspend fun updateLockEnabled(enabled: Boolean) { context.lockDataStore.edit { it[Keys.IS_LOCK_ENABLED] = enabled } }
    suspend fun updateAutoLockOnResume(enabled: Boolean) { context.lockDataStore.edit { it[Keys.AUTO_LOCK_ON_RESUME] = enabled } }
    suspend fun updateScannerStyle(style: ScannerStyle) { context.lockDataStore.edit { it[Keys.SCANNER_STYLE] = style.id } }
    suspend fun updateWallpaper(option: WallpaperOption, customUri: String? = null) {
        context.lockDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_OPTION] = option.id
            if (customUri != null) prefs[Keys.CUSTOM_WALLPAPER_URI] = customUri
        }
    }
    suspend fun updateClockStyle(style: ClockStyle) { context.lockDataStore.edit { it[Keys.CLOCK_STYLE] = style.id } }
    suspend fun updateAodDimMode(enabled: Boolean) { context.lockDataStore.edit { it[Keys.AOD_DIM_MODE] = enabled } }
    suspend fun updateParticlesEnabled(enabled: Boolean) { context.lockDataStore.edit { it[Keys.PARTICLES_ENABLED] = enabled } }
    suspend fun updateOpticalBoost(enabled: Boolean) { context.lockDataStore.edit { it[Keys.OPTICAL_BOOST_ENABLED] = enabled } }
    suspend fun updateShowLockNotifications(enabled: Boolean) { context.lockDataStore.edit { it[Keys.SHOW_LOCK_NOTIFICATIONS] = enabled } }
    suspend fun updateShowLockShortcuts(enabled: Boolean) { context.lockDataStore.edit { it[Keys.SHOW_LOCK_SHORTCUTS] = enabled } }
    suspend fun updateCustomLockMessage(message: String) { context.lockDataStore.edit { it[Keys.CUSTOM_LOCK_MESSAGE] = message.take(48) } }
    suspend fun updateUnlockMode(mode: UnlockMode) { context.lockDataStore.edit { it[Keys.UNLOCK_MODE] = mode.id } }
    suspend fun updateHoldDuration(seconds: Float) { context.lockDataStore.edit { it[Keys.HOLD_DURATION] = seconds.coerceIn(1.0f, 3.0f) } }
    suspend fun updateSecretTargetBeat(beat: Int) { context.lockDataStore.edit { it[Keys.SECRET_TARGET_BEAT] = beat.coerceIn(1, 3) } }
    suspend fun updateSecretTapCount(taps: Int) { context.lockDataStore.edit { it[Keys.SECRET_TAP_COUNT] = taps.coerceIn(1, 3) } }
    suspend fun updateScannerSize(sizeDp: Float) { context.lockDataStore.edit { it[Keys.SCANNER_SIZE_DP] = sizeDp.coerceIn(76f, 128f) } }
    suspend fun updateScannerBottomOffset(offsetDp: Float) { context.lockDataStore.edit { it[Keys.SCANNER_BOTTOM_OFFSET_DP] = offsetDp.coerceIn(28f, 160f) } }
    suspend fun updateVibration(enabled: Boolean) { context.lockDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled } }
    suspend fun updateVibrationStrength(strength: Float) { context.lockDataStore.edit { it[Keys.VIBRATION_STRENGTH] = strength.coerceIn(0.2f, 1.0f) } }
    suspend fun updateHapticPattern(pattern: HapticPattern) { context.lockDataStore.edit { it[Keys.HAPTIC_PATTERN] = pattern.id } }
    suspend fun updateCustomHapticPulses(pulses: Int) { context.lockDataStore.edit { it[Keys.CUSTOM_HAPTIC_PULSES] = pulses.coerceIn(1, 4) } }
    suspend fun updateCustomHapticDurationMs(durationMs: Int) { context.lockDataStore.edit { it[Keys.CUSTOM_HAPTIC_DURATION_MS] = durationMs.coerceIn(20, 120) } }
    suspend fun updateCustomHapticGapMs(gapMs: Int) { context.lockDataStore.edit { it[Keys.CUSTOM_HAPTIC_GAP_MS] = gapMs.coerceIn(30, 180) } }
    suspend fun updateBiometricHudEnabled(enabled: Boolean) { context.lockDataStore.edit { it[Keys.BIOMETRIC_HUD_ENABLED] = enabled } }
    suspend fun updateSound(enabled: Boolean) { context.lockDataStore.edit { it[Keys.SOUND_ENABLED] = enabled } }
    suspend fun updateSoundVolume(volume: Float) { context.lockDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0.1f, 1.0f) } }
    suspend fun updateSoundPreset(preset: ScanSoundPreset) { context.lockDataStore.edit { it[Keys.SOUND_PRESET] = preset.id } }
    suspend fun updateShowDateBattery(enabled: Boolean) { context.lockDataStore.edit { it[Keys.SHOW_DATE_BATTERY] = enabled } }
    suspend fun updateDoubleTapToLock(enabled: Boolean) { context.lockDataStore.edit { it[Keys.DOUBLE_TAP_TO_LOCK] = enabled } }
    suspend fun updateScreenWakeOverlayEnabled(enabled: Boolean) { context.lockDataStore.edit { it[Keys.SCREEN_WAKE_OVERLAY_ENABLED] = enabled } }
    suspend fun updateCooldownEnabled(enabled: Boolean) { context.lockDataStore.edit { it[Keys.COOLDOWN_ENABLED] = enabled } }
    suspend fun updateCooldownEndMillis(endMillis: Long) { context.lockDataStore.edit { it[Keys.COOLDOWN_END_MILLIS] = endMillis } }
    suspend fun updateIntruderSelfie(enabled: Boolean) { context.lockDataStore.edit { it[Keys.INTRUDER_SELFIE_ENABLED] = enabled } }
    suspend fun updateRequirePinAfterFails(enabled: Boolean) { context.lockDataStore.edit { it[Keys.REQUIRE_PIN_AFTER_FAILS] = enabled } }
    suspend fun updateAutoCloudBackupEnabled(enabled: Boolean) { context.lockDataStore.edit { it[Keys.AUTO_CLOUD_BACKUP_ENABLED] = enabled } }
    suspend fun updateEncryptedCloudPassphrase(encryptedPassphrase: String?) {
        context.lockDataStore.edit { prefs ->
            if (encryptedPassphrase.isNullOrBlank()) prefs.remove(Keys.ENCRYPTED_CLOUD_PASSPHRASE)
            else prefs[Keys.ENCRYPTED_CLOUD_PASSPHRASE] = encryptedPassphrase
        }
    }
    suspend fun updateLastCloudBackupMillis(millis: Long) { context.lockDataStore.edit { it[Keys.LAST_CLOUD_BACKUP_MILLIS] = millis } }
    suspend fun updateLanguage(language: AppLanguage) { context.lockDataStore.edit { it[Keys.LANGUAGE] = language.code } }
    suspend fun markWelcomeSeen() { context.lockDataStore.edit { it[Keys.HAS_SEEN_WELCOME] = true } }

    suspend fun updateScannerShape(shape: ScannerShape) { context.lockDataStore.edit { it[Keys.SCANNER_SHAPE] = shape.id } }
    suspend fun updateRealBiometricEnabled(enabled: Boolean) { context.lockDataStore.edit { it[Keys.REAL_BIOMETRIC_ENABLED] = enabled } }

    suspend fun savePinHash(hash: String, salt: String) {
        context.lockDataStore.edit { prefs ->
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.PIN_SALT] = salt
        }
    }

    suspend fun clearPin() {
        context.lockDataStore.edit { prefs ->
            prefs.remove(Keys.PIN_HASH)
            prefs.remove(Keys.PIN_SALT)
        }
    }

    suspend fun saveDecoyPinHash(hash: String, salt: String) {
        context.lockDataStore.edit { prefs ->
            prefs[Keys.DECOY_PIN_HASH] = hash
            prefs[Keys.DECOY_PIN_SALT] = salt
        }
    }

    suspend fun clearDecoyPin() {
        context.lockDataStore.edit { prefs ->
            prefs.remove(Keys.DECOY_PIN_HASH)
            prefs.remove(Keys.DECOY_PIN_SALT)
        }
    }

    suspend fun saveRecovery(questionIndex: Int, answerHash: String, answerSalt: String) {
        context.lockDataStore.edit { prefs ->
            prefs[Keys.RECOVERY_QUESTION_INDEX] = questionIndex.coerceIn(0, 2)
            prefs[Keys.RECOVERY_ANSWER_HASH] = answerHash
            prefs[Keys.RECOVERY_ANSWER_SALT] = answerSalt
        }
    }

    suspend fun appendScanLog(entry: ScanLogEntry) {
        context.lockDataStore.edit { prefs ->
            val current = decodeLogs(prefs[Keys.SCAN_LOGS_JSON]).toMutableList()
            current.add(0, entry)
            prefs[Keys.SCAN_LOGS_JSON] = encodeLogs(current.take(25))
        }
    }

    suspend fun clearScanLogs() {
        context.lockDataStore.edit { it.remove(Keys.SCAN_LOGS_JSON) }
    }

    private fun encodeLogs(logs: List<ScanLogEntry>): String {
        val arr = JSONArray()
        for (item in logs) {
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("ts", item.timestampMillis)
                    .put("method", item.method.id)
                    .put("success", item.success)
                    .put("detail", item.detailCode)
            )
        }
        return arr.toString()
    }

    private fun decodeLogs(raw: String?): List<ScanLogEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        ScanLogEntry(
                            id = obj.optLong("id", i.toLong()),
                            timestampMillis = obj.optLong("ts", 0L),
                            method = ScanMethod.fromId(obj.optString("method")),
                            success = obj.optBoolean("success", false),
                            detailCode = obj.optString("detail", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
