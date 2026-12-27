package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewModelScope
import com.example.data.CloudBackupRepository
import com.example.data.CloudVaultBackup
import com.example.data.LockPreferencesRepository
import com.example.data.VaultRepository
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.ClockStyle
import com.example.model.HapticPattern
import com.example.model.LockSettings
import com.example.model.NoteCategory
import com.example.model.ScanLogEntry
import com.example.model.ScanMethod
import com.example.model.ScanSoundPreset
import com.example.model.ScannerShape
import com.example.model.ScannerStyle
import com.example.model.UnlockMode
import com.example.model.VaultFileType
import com.example.model.VaultMediaItem
import com.example.model.VaultNote
import com.example.model.VaultPassword
import com.example.model.VaultPhoto
import com.example.model.WallpaperOption
import com.example.service.ScreenWakeLockService
import com.example.util.BiometricAuthHelper
import com.example.util.DeviceInfoHelper
import com.example.util.FeedbackHelper
import com.example.util.IntruderCameraHelper
import com.example.util.SecurityUtils
import com.example.util.authStateFlow
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class LockUiState(
    val isLoaded: Boolean = false,
    val settings: LockSettings = LockSettings(),
    val scanLogs: List<ScanLogEntry> = emptyList(),
    val vaultNotes: List<VaultNote> = emptyList(),
    val vaultPasswords: List<VaultPassword> = emptyList(),
    val vaultPhotos: List<VaultPhoto> = emptyList(),
    val vaultMediaItems: List<VaultMediaItem> = emptyList(),
    val intruderPhotos: List<VaultPhoto> = emptyList(),
    val decoyNotes: List<VaultNote> = emptyList(),
    val decoyPasswords: List<VaultPassword> = emptyList(),
    val decoyPhotos: List<VaultPhoto> = emptyList(),
    val decoyMediaItems: List<VaultMediaItem> = emptyList(),
    val isDecoyMode: Boolean = false,
    val isVaultUnlockedThisSession: Boolean = false,
    val pendingOpenVaultAfterUnlock: Boolean = false,
    val vaultInitialSegment: Int = 0,
    val currentTab: AppTab = AppTab.HOME,
    val isLockScreenVisible: Boolean = false,
    val isPinSetupVisible: Boolean = false,
    val isDecoyPinSetupVisible: Boolean = false,
    val isRecoverySetupVisible: Boolean = false,
    val isBackupDialogVisible: Boolean = false,
    val isBackupBusy: Boolean = false,
    val cloudUserUid: String? = null,
    val cloudUserEmail: String? = null,
    val cloudUserDisplayName: String? = null,
    val cloudBackupMeta: CloudVaultBackup? = null,
    val isCloudSyncing: Boolean = false,
    val consecutiveFailures: Int = 0,
    val cooldownRemainingSeconds: Int = 0,
    val hasHardwareFingerprint: Boolean = false,
    val hasRealBiometricAvailable: Boolean = false,
    val statusMessage: String? = null
) {
    val isCooldownActive: Boolean get() = cooldownRemainingSeconds > 0
    val isPinRequiredNow: Boolean
        get() = settings.hasPinSet && settings.requirePinAfterFails && consecutiveFailures >= 3 && !isCooldownActive
    val activeVaultNotes: List<VaultNote> get() = if (isDecoyMode) decoyNotes else vaultNotes
    val activeVaultPasswords: List<VaultPassword> get() = if (isDecoyMode) decoyPasswords else vaultPasswords
    val activeVaultPhotos: List<VaultPhoto> get() = if (isDecoyMode) decoyPhotos else vaultPhotos
    val activeVaultMediaItems: List<VaultMediaItem> get() = if (isDecoyMode) decoyMediaItems else vaultMediaItems
    val activeIntruderPhotos: List<VaultPhoto> get() = if (isDecoyMode) emptyList() else intruderPhotos
}

class LockViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LockPreferencesRepository(application.applicationContext)
    private val vaultRepository = VaultRepository(application.applicationContext, "private_vault")
    private val decoyVaultRepository = VaultRepository(application.applicationContext, "decoy_vault")
    private val cloudBackupRepository = CloudBackupRepository(application.applicationContext)
    private val firebaseAuth = Firebase.auth
    val feedback = FeedbackHelper(application.applicationContext)

    private var cloudObserverJob: Job? = null
    private var autoBackupJob: Job? = null

    private val _uiState = MutableStateFlow(
        LockUiState(
            hasHardwareFingerprint = DeviceInfoHelper.hasHardwareFingerprintSensor(application.applicationContext),
            hasRealBiometricAvailable = BiometricAuthHelper.isAvailable(application.applicationContext)
        )
    )
    val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

    private var backgroundedAtMillis: Long = 0L

    init {
        viewModelScope.launch {
            firebaseAuth.authStateFlow().collect { user ->
                if (user != null && user.uid.isNotBlank()) {
                    _uiState.update {
                        it.copy(
                            cloudUserUid = user.uid,
                            cloudUserEmail = user.email,
                            cloudUserDisplayName = user.displayName
                        )
                    }
                    startCloudBackupObserver(user.uid)
                } else {
                    detachCloudListeners()
                    _uiState.update {
                        it.copy(
                            cloudUserUid = null,
                            cloudUserEmail = null,
                            cloudUserDisplayName = null,
                            cloudBackupMeta = null,
                            isCloudSyncing = false
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            combine(repository.settingsFlow, repository.scanLogsFlow) { settings, logs ->
                settings to logs
            }.collect { (settings, logs) ->
                val remaining = computeRemainingCooldown(settings.cooldownEndMillis)
                _uiState.update { current ->
                    current.copy(
                        isLoaded = true,
                        settings = settings,
                        scanLogs = logs,
                        cooldownRemainingSeconds = remaining
                    )
                }
            }
        }
        viewModelScope.launch {
            val notes = vaultRepository.loadNotes()
            val passwords = vaultRepository.loadPasswords()
            val photos = vaultRepository.loadPhotos()
            val media = vaultRepository.loadMediaFiles()
            val intruders = vaultRepository.loadIntruders()
            val dNotes = decoyVaultRepository.loadNotes()
            val dPasswords = decoyVaultRepository.loadPasswords()
            val dPhotos = decoyVaultRepository.loadPhotos()
            val dMedia = decoyVaultRepository.loadMediaFiles()
            _uiState.update {
                it.copy(
                    vaultNotes = notes,
                    vaultPasswords = passwords,
                    vaultPhotos = photos,
                    vaultMediaItems = media,
                    intruderPhotos = intruders,
                    decoyNotes = dNotes,
                    decoyPasswords = dPasswords,
                    decoyPhotos = dPhotos,
                    decoyMediaItems = dMedia
                )
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                if (current.settings.cooldownEndMillis > 0L) {
                    val remaining = computeRemainingCooldown(current.settings.cooldownEndMillis)
                    if (remaining != current.cooldownRemainingSeconds) {
                        _uiState.update { it.copy(cooldownRemainingSeconds = remaining) }
                    }
                    if (remaining == 0 && current.settings.cooldownEndMillis > 0L) {
                        repository.updateCooldownEndMillis(0L)
                        _uiState.update { it.copy(consecutiveFailures = 0) }
                    }
                }
            }
        }
    }

    private fun computeRemainingCooldown(endMillis: Long): Int {
        val diff = endMillis - System.currentTimeMillis()
        return if (diff > 0L) ((diff + 999L) / 1000L).toInt() else 0
    }

    fun selectTab(tab: AppTab, vaultSegment: Int = 0) {
        val state = _uiState.value
        if (tab == AppTab.VAULT && state.settings.isLockEnabled && !state.isVaultUnlockedThisSession) {
            _uiState.update {
                it.copy(
                    pendingOpenVaultAfterUnlock = true,
                    vaultInitialSegment = vaultSegment,
                    isLockScreenVisible = true
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    currentTab = tab,
                    vaultInitialSegment = if (tab == AppTab.VAULT) vaultSegment else it.vaultInitialSegment
                )
            }
        }
    }

    fun showLockScreen() {
        val s = _uiState.value.settings
        feedback.onTapKey(s.vibrationEnabled, s.soundEnabled, s.vibrationStrength, s.soundVolume)
        _uiState.update { it.copy(isLockScreenVisible = true, isVaultUnlockedThisSession = false, isDecoyMode = false) }
    }

    fun onAppPaused() {
        backgroundedAtMillis = System.currentTimeMillis()
    }

    fun onAppResumed() {
        val elapsed = System.currentTimeMillis() - backgroundedAtMillis
        val state = _uiState.value
        val bioAvailable = BiometricAuthHelper.isAvailable(getApplication())
        if (bioAvailable != state.hasRealBiometricAvailable) {
            _uiState.update { it.copy(hasRealBiometricAvailable = bioAvailable) }
        }
        if (
            backgroundedAtMillis > 0L &&
            elapsed > 800L &&
            state.isLoaded &&
            state.settings.isLockEnabled &&
            state.settings.autoLockOnResume &&
            state.settings.hasSeenWelcome &&
            !state.isPinSetupVisible &&
            !state.isDecoyPinSetupVisible &&
            !state.isRecoverySetupVisible &&
            !state.isBackupDialogVisible
        ) {
            _uiState.update { it.copy(isLockScreenVisible = true, isVaultUnlockedThisSession = false, isDecoyMode = false) }
        }
    }

    private fun handleFailure(method: ScanMethod, detailCode: String, lifecycleOwner: LifecycleOwner?) {
        val now = System.currentTimeMillis()
        val settings = _uiState.value.settings
        val newFails = _uiState.value.consecutiveFailures + 1
        val triggerThreshold = newFails >= 3
        val triggerCooldown = settings.cooldownEnabled && triggerThreshold

        if (triggerThreshold && settings.intruderSelfieEnabled && lifecycleOwner != null) {
            IntruderCameraHelper.captureSilentFrontPhoto(
                context = getApplication(),
                lifecycleOwner = lifecycleOwner,
                outputDir = vaultRepository.intrudersDir,
                onSaved = { file ->
                    viewModelScope.launch {
                        val saved = vaultRepository.registerIntruderFile(file)
                        _uiState.update { state ->
                            state.copy(intruderPhotos = listOf(saved) + state.intruderPhotos)
                        }
                    }
                }
            )
        }

        viewModelScope.launch {
            repository.appendScanLog(
                ScanLogEntry(
                    id = now,
                    timestampMillis = now,
                    method = method,
                    success = false,
                    detailCode = if (triggerCooldown) "cooldown" else detailCode
                )
            )
            if (triggerCooldown) {
                repository.updateCooldownEndMillis(now + 30_000L)
            }
        }

        _uiState.update { state ->
            state.copy(
                consecutiveFailures = if (triggerCooldown) 0 else newFails,
                cooldownRemainingSeconds = if (triggerCooldown) 30 else state.cooldownRemainingSeconds
            )
        }
    }

    private fun handleSuccess(method: ScanMethod, decoyMode: Boolean = false) {
        val now = System.currentTimeMillis()
        if (!decoyMode) {
            viewModelScope.launch {
                repository.appendScanLog(
                    ScanLogEntry(
                        id = now,
                        timestampMillis = now,
                        method = method,
                        success = true,
                        detailCode = "verified"
                    )
                )
                if (_uiState.value.settings.cooldownEndMillis > 0L) {
                    repository.updateCooldownEndMillis(0L)
                }
            }
        }
        _uiState.update { state ->
            state.copy(
                consecutiveFailures = 0,
                cooldownRemainingSeconds = 0,
                isLockScreenVisible = false,
                isVaultUnlockedThisSession = true,
                isDecoyMode = decoyMode,
                currentTab = if (state.pendingOpenVaultAfterUnlock) AppTab.VAULT else state.currentTab,
                pendingOpenVaultAfterUnlock = false
            )
        }
    }

    fun recordFingerprintAttempt(success: Boolean, detailCode: String, lifecycleOwner: LifecycleOwner?) {
        if (success) handleSuccess(ScanMethod.FINGERPRINT, decoyMode = false)
        else handleFailure(ScanMethod.FINGERPRINT, detailCode, lifecycleOwner)
    }

    fun onBiometricUnlockSucceeded() {
        val s = _uiState.value.settings
        feedback.onScanSuccess(s.vibrationEnabled, s.soundEnabled, s.vibrationStrength, s.soundVolume, s.soundPreset)
        handleSuccess(ScanMethod.FINGERPRINT, decoyMode = false)
    }

    fun verifyPin(enteredPin: String, lifecycleOwner: LifecycleOwner?): Boolean {
        val state = _uiState.value
        if (state.isCooldownActive) return false
        val settings = state.settings
        val realHash = settings.pinHash
        val realSalt = settings.pinSalt
        if (!realHash.isNullOrBlank() && !realSalt.isNullOrBlank() && SecurityUtils.verifyPin(enteredPin, realHash, realSalt)) {
            feedback.onScanSuccess(settings.vibrationEnabled, settings.soundEnabled, settings.vibrationStrength, settings.soundVolume, settings.soundPreset)
            handleSuccess(ScanMethod.PIN, decoyMode = false)
            return true
        }
        val decoyHash = settings.decoyPinHash
        val decoySalt = settings.decoyPinSalt
        if (!decoyHash.isNullOrBlank() && !decoySalt.isNullOrBlank() && SecurityUtils.verifyPin(enteredPin, decoyHash, decoySalt)) {
            feedback.onScanSuccess(settings.vibrationEnabled, settings.soundEnabled, settings.vibrationStrength, settings.soundVolume, settings.soundPreset)
            handleSuccess(ScanMethod.PIN, decoyMode = true)
            return true
        }
        feedback.onScanError(settings.vibrationEnabled, settings.soundEnabled, settings.vibrationStrength, settings.soundVolume)
        handleFailure(ScanMethod.PIN, "wrong_pin", lifecycleOwner)
        return false
    }

    fun verifyRecoveryAndResetPin(answer: String): Boolean {
        val settings = _uiState.value.settings
        val hash = settings.recoveryAnswerHash ?: return false
        val salt = settings.recoveryAnswerSalt ?: return false
        val normalized = answer.trim().lowercase()
        val ok = SecurityUtils.verifyPin(normalized, hash, salt)
        if (ok) {
            viewModelScope.launch {
                repository.updateCooldownEndMillis(0L)
            }
            _uiState.update {
                it.copy(
                    consecutiveFailures = 0,
                    cooldownRemainingSeconds = 0,
                    isLockScreenVisible = false,
                    isVaultUnlockedThisSession = true,
                    isPinSetupVisible = true
                )
            }
        }
        return ok
    }

    fun saveRecovery(questionIndex: Int, answer: String, message: String) {
        val normalized = answer.trim().lowercase()
        if (normalized.isEmpty()) return
        viewModelScope.launch {
            val salt = SecurityUtils.generateSalt()
            val hash = SecurityUtils.hashPin(normalized, salt)
            repository.saveRecovery(questionIndex, hash, salt)
            _uiState.update { it.copy(isRecoverySetupVisible = false, statusMessage = message) }
        }
    }

    // Vault Notes
    private fun activeVaultRepo(): VaultRepository =
        if (_uiState.value.isDecoyMode) decoyVaultRepository else vaultRepository

    fun saveVaultNote(existingId: String?, title: String, content: String, category: NoteCategory, message: String) {
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        if (cleanTitle.isEmpty() && cleanContent.isEmpty()) return
        val now = System.currentTimeMillis()
        val isDecoy = _uiState.value.isDecoyMode
        val current = (if (isDecoy) _uiState.value.decoyNotes else _uiState.value.vaultNotes).toMutableList()
        val updatedItem = VaultNote(
            id = existingId ?: UUID.randomUUID().toString(),
            title = cleanTitle,
            content = cleanContent,
            category = category,
            updatedAtMillis = now
        )
        val idx = existingId?.let { id -> current.indexOfFirst { it.id == id } } ?: -1
        if (idx >= 0) current[idx] = updatedItem else current.add(0, updatedItem)
        val sorted = current.sortedByDescending { it.updatedAtMillis }
        _uiState.update {
            if (isDecoy) it.copy(decoyNotes = sorted, statusMessage = message)
            else it.copy(vaultNotes = sorted, statusMessage = message)
        }
        viewModelScope.launch {
            activeVaultRepo().saveNotes(sorted)
            if (!isDecoy) scheduleAutoCloudBackup()
        }
    }

    fun deleteVaultNote(noteId: String, message: String) {
        val isDecoy = _uiState.value.isDecoyMode
        val updated = (if (isDecoy) _uiState.value.decoyNotes else _uiState.value.vaultNotes).filterNot { it.id == noteId }
        _uiState.update {
            if (isDecoy) it.copy(decoyNotes = updated, statusMessage = message)
            else it.copy(vaultNotes = updated, statusMessage = message)
        }
        viewModelScope.launch {
            activeVaultRepo().saveNotes(updated)
            if (!isDecoy) scheduleAutoCloudBackup()
        }
    }

    // Vault Passwords
    fun saveVaultPassword(existingId: String?, service: String, username: String, secret: String, message: String) {
        if (service.isBlank() || secret.isBlank()) return
        val now = System.currentTimeMillis()
        val isDecoy = _uiState.value.isDecoyMode
        val current = (if (isDecoy) _uiState.value.decoyPasswords else _uiState.value.vaultPasswords).toMutableList()
        val item = VaultPassword(
            id = existingId ?: UUID.randomUUID().toString(),
            service = service.trim(),
            username = username.trim(),
            secret = secret.trim(),
            updatedAtMillis = now
        )
        val idx = existingId?.let { id -> current.indexOfFirst { it.id == id } } ?: -1
        if (idx >= 0) current[idx] = item else current.add(0, item)
        val sorted = current.sortedByDescending { it.updatedAtMillis }
        _uiState.update {
            if (isDecoy) it.copy(decoyPasswords = sorted, statusMessage = message)
            else it.copy(vaultPasswords = sorted, statusMessage = message)
        }
        viewModelScope.launch {
            activeVaultRepo().savePasswords(sorted)
            if (!isDecoy) scheduleAutoCloudBackup()
        }
    }

    fun deleteVaultPassword(id: String, message: String) {
        val isDecoy = _uiState.value.isDecoyMode
        val updated = (if (isDecoy) _uiState.value.decoyPasswords else _uiState.value.vaultPasswords).filterNot { it.id == id }
        _uiState.update {
            if (isDecoy) it.copy(decoyPasswords = updated, statusMessage = message)
            else it.copy(vaultPasswords = updated, statusMessage = message)
        }
        viewModelScope.launch {
            activeVaultRepo().savePasswords(updated)
            if (!isDecoy) scheduleAutoCloudBackup()
        }
    }

    // Vault Photos, Hidden Media & Intruders
    fun importVaultPhoto(uri: Uri, successMessage: String) {
        val isDecoy = _uiState.value.isDecoyMode
        viewModelScope.launch {
            val added = (if (isDecoy) decoyVaultRepository else vaultRepository).importPhoto(uri)
            if (added != null) {
                _uiState.update {
                    if (isDecoy) it.copy(decoyPhotos = listOf(added) + it.decoyPhotos, statusMessage = successMessage)
                    else it.copy(vaultPhotos = listOf(added) + it.vaultPhotos, statusMessage = successMessage)
                }
            }
        }
    }

    fun deleteVaultPhoto(photo: VaultPhoto, message: String) {
        val isDecoy = _uiState.value.isDecoyMode
        viewModelScope.launch {
            val updated = (if (isDecoy) decoyVaultRepository else vaultRepository).deletePhoto(photo)
            _uiState.update {
                if (isDecoy) it.copy(decoyPhotos = updated, statusMessage = message)
                else it.copy(vaultPhotos = updated, statusMessage = message)
            }
        }
    }

    fun importVaultMedia(uri: Uri, fileType: VaultFileType, successMessage: String) {
        val isDecoy = _uiState.value.isDecoyMode
        viewModelScope.launch {
            val added = (if (isDecoy) decoyVaultRepository else vaultRepository).importMediaFile(uri, fileType)
            if (added != null) {
                _uiState.update {
                    if (isDecoy) it.copy(decoyMediaItems = listOf(added) + it.decoyMediaItems, statusMessage = successMessage)
                    else it.copy(vaultMediaItems = listOf(added) + it.vaultMediaItems, statusMessage = successMessage)
                }
            }
        }
    }

    fun deleteVaultMedia(item: VaultMediaItem, message: String) {
        val isDecoy = _uiState.value.isDecoyMode
        viewModelScope.launch {
            val updated = (if (isDecoy) decoyVaultRepository else vaultRepository).deleteMediaFile(item)
            _uiState.update {
                if (isDecoy) it.copy(decoyMediaItems = updated, statusMessage = message)
                else it.copy(vaultMediaItems = updated, statusMessage = message)
            }
        }
    }

    fun deleteIntruderPhoto(photo: VaultPhoto, message: String) {
        viewModelScope.launch {
            val updated = vaultRepository.deleteIntruder(photo)
            _uiState.update { it.copy(intruderPhotos = updated, statusMessage = message) }
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun openPinSetup() { _uiState.update { it.copy(isPinSetupVisible = true) } }
    fun closePinSetup() { _uiState.update { it.copy(isPinSetupVisible = false) } }
    fun openDecoyPinSetup() { _uiState.update { it.copy(isDecoyPinSetupVisible = true) } }
    fun closeDecoyPinSetup() { _uiState.update { it.copy(isDecoyPinSetupVisible = false) } }
    fun openRecoverySetup() { _uiState.update { it.copy(isRecoverySetupVisible = true) } }
    fun closeRecoverySetup() { _uiState.update { it.copy(isRecoverySetupVisible = false) } }
    fun openBackupDialog() {
        if (!_uiState.value.isDecoyMode) {
            _uiState.update { it.copy(isBackupDialogVisible = true) }
        }
    }
    fun closeBackupDialog() {
        if (!_uiState.value.isBackupBusy) {
            _uiState.update { it.copy(isBackupDialogVisible = false) }
        }
    }

    fun exportVaultBackup(
        targetUri: Uri,
        passphrase: String,
        successMessage: String,
        failMessage: String
    ) {
        if (_uiState.value.isBackupBusy) return
        val notes = _uiState.value.vaultNotes
        val passwords = _uiState.value.vaultPasswords
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true) }
            val ok = vaultRepository.exportEncryptedBackup(targetUri, notes, passwords, passphrase)
            _uiState.update {
                it.copy(
                    isBackupBusy = false,
                    isBackupDialogVisible = if (ok) false else it.isBackupDialogVisible,
                    statusMessage = if (ok) successMessage else failMessage
                )
            }
        }
    }

    fun restoreVaultBackup(
        sourceUri: Uri,
        passphrase: String,
        successMessageBuilder: (Int, Int) -> String,
        failMessage: String
    ) {
        if (_uiState.value.isBackupBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true) }
            val restored = vaultRepository.importEncryptedBackup(sourceUri, passphrase)
            if (restored == null) {
                _uiState.update { it.copy(isBackupBusy = false, statusMessage = failMessage) }
                return@launch
            }
            val mergedNotesMap = _uiState.value.vaultNotes.associateBy { it.id }.toMutableMap()
            restored.notes.forEach { incoming ->
                val existing = mergedNotesMap[incoming.id]
                if (existing == null || incoming.updatedAtMillis >= existing.updatedAtMillis) {
                    mergedNotesMap[incoming.id] = incoming
                }
            }
            val mergedNotes = mergedNotesMap.values.sortedByDescending { it.updatedAtMillis }

            val mergedPasswordsMap = _uiState.value.vaultPasswords.associateBy { it.id }.toMutableMap()
            restored.passwords.forEach { incoming ->
                val existing = mergedPasswordsMap[incoming.id]
                if (existing == null || incoming.updatedAtMillis >= existing.updatedAtMillis) {
                    mergedPasswordsMap[incoming.id] = incoming
                }
            }
            val mergedPasswords = mergedPasswordsMap.values.sortedByDescending { it.updatedAtMillis }

            vaultRepository.saveNotes(mergedNotes)
            vaultRepository.savePasswords(mergedPasswords)

            _uiState.update {
                it.copy(
                    vaultNotes = mergedNotes,
                    vaultPasswords = mergedPasswords,
                    isBackupBusy = false,
                    isBackupDialogVisible = false,
                    statusMessage = successMessageBuilder(restored.notes.size, restored.passwords.size)
                )
            }
            scheduleAutoCloudBackup()
        }
    }

    private fun startCloudBackupObserver(uid: String) {
        cloudObserverJob?.cancel()
        cloudObserverJob = viewModelScope.launch {
            cloudBackupRepository.observeLatestBackup(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(null)
                }
                .collect { backup ->
                    _uiState.update { it.copy(cloudBackupMeta = backup) }
                    val serverMillis = backup?.updatedAt?.toDate()?.time
                    if (serverMillis != null && serverMillis > _uiState.value.settings.lastCloudBackupMillis) {
                        repository.updateLastCloudBackupMillis(serverMillis)
                    }
                }
        }
    }

    fun detachCloudListeners() {
        cloudObserverJob?.cancel()
        cloudObserverJob = null
        autoBackupJob?.cancel()
        autoBackupJob = null
    }

    private fun decryptSavedCloudPassphrase(): String? {
        val encrypted = _uiState.value.settings.encryptedCloudPassphrase ?: return null
        return SecurityUtils.decryptText(encrypted).takeIf { it.length >= 4 }
    }

    private fun scheduleAutoCloudBackup() {
        val state = _uiState.value
        if (!state.settings.autoCloudBackupEnabled || state.cloudUserUid.isNullOrBlank()) return
        val passphrase = decryptSavedCloudPassphrase() ?: return

        autoBackupJob?.cancel()
        autoBackupJob = viewModelScope.launch {
            delay(1200L)
            val latest = _uiState.value
            if (!latest.settings.autoCloudBackupEnabled || latest.cloudUserUid.isNullOrBlank()) return@launch
            _uiState.update { it.copy(isCloudSyncing = true) }
            val result = cloudBackupRepository.uploadEncryptedBackup(
                notes = latest.vaultNotes,
                passwords = latest.vaultPasswords,
                passphrase = passphrase,
                autoBackup = true
            )
            result.onSuccess { timestamp ->
                repository.updateLastCloudBackupMillis(timestamp)
            }
            _uiState.update { it.copy(isCloudSyncing = false) }
        }
    }

    fun setAutoCloudBackup(
        enabled: Boolean,
        passphraseInput: String?,
        successMessage: String,
        failMessage: String
    ) {
        if (!enabled) {
            autoBackupJob?.cancel()
            viewModelScope.launch { repository.updateAutoCloudBackupEnabled(false) }
            return
        }
        val cleanInput = passphraseInput?.trim().orEmpty()
        val effectivePassphrase = if (cleanInput.length >= 4) cleanInput else decryptSavedCloudPassphrase()
        if (effectivePassphrase.isNullOrBlank()) return

        viewModelScope.launch {
            if (cleanInput.length >= 4) {
                repository.updateEncryptedCloudPassphrase(SecurityUtils.encryptText(cleanInput))
            }
            repository.updateAutoCloudBackupEnabled(true)
            backupVaultToCloudNow(
                passphraseInput = effectivePassphrase,
                autoFlag = true,
                successMessage = successMessage,
                failMessage = failMessage
            )
        }
    }

    fun backupVaultToCloudNow(
        passphraseInput: String?,
        autoFlag: Boolean = false,
        successMessage: String,
        failMessage: String
    ) {
        val state = _uiState.value
        if (state.isBackupBusy || state.cloudUserUid.isNullOrBlank()) return
        val cleanInput = passphraseInput?.trim().orEmpty()
        val effectivePassphrase = if (cleanInput.length >= 4) cleanInput else decryptSavedCloudPassphrase()
        if (effectivePassphrase.isNullOrBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true, isCloudSyncing = true) }
            if (cleanInput.length >= 4) {
                repository.updateEncryptedCloudPassphrase(SecurityUtils.encryptText(cleanInput))
            }
            val result = cloudBackupRepository.uploadEncryptedBackup(
                notes = state.vaultNotes,
                passwords = state.vaultPasswords,
                passphrase = effectivePassphrase,
                autoBackup = autoFlag
            )
            result.fold(
                onSuccess = { timestamp ->
                    repository.updateLastCloudBackupMillis(timestamp)
                    _uiState.update {
                        it.copy(
                            isBackupBusy = false,
                            isCloudSyncing = false,
                            statusMessage = successMessage
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isBackupBusy = false,
                            isCloudSyncing = false,
                            statusMessage = failMessage
                        )
                    }
                }
            )
        }
    }

    fun restoreVaultFromCloud(
        passphraseInput: String?,
        successMessageBuilder: (Int, Int) -> String,
        emptyMessage: String,
        failMessage: String
    ) {
        val state = _uiState.value
        if (state.isBackupBusy || state.cloudUserUid.isNullOrBlank()) return
        val cleanInput = passphraseInput?.trim().orEmpty()
        val effectivePassphrase = if (cleanInput.isNotEmpty()) cleanInput else decryptSavedCloudPassphrase()
        if (effectivePassphrase.isNullOrBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true, isCloudSyncing = true) }
            val result = cloudBackupRepository.fetchAndDecryptLatestBackup(effectivePassphrase)
            result.fold(
                onSuccess = { restored ->
                    if (restored == null) {
                        val msg = if (_uiState.value.cloudBackupMeta == null) emptyMessage else failMessage
                        _uiState.update {
                            it.copy(isBackupBusy = false, isCloudSyncing = false, statusMessage = msg)
                        }
                        return@fold
                    }
                    if (cleanInput.length >= 4) {
                        repository.updateEncryptedCloudPassphrase(SecurityUtils.encryptText(cleanInput))
                    }
                    val mergedNotesMap = _uiState.value.vaultNotes.associateBy { it.id }.toMutableMap()
                    restored.notes.forEach { incoming ->
                        val existing = mergedNotesMap[incoming.id]
                        if (existing == null || incoming.updatedAtMillis >= existing.updatedAtMillis) {
                            mergedNotesMap[incoming.id] = incoming
                        }
                    }
                    val mergedNotes = mergedNotesMap.values.sortedByDescending { it.updatedAtMillis }

                    val mergedPasswordsMap = _uiState.value.vaultPasswords.associateBy { it.id }.toMutableMap()
                    restored.passwords.forEach { incoming ->
                        val existing = mergedPasswordsMap[incoming.id]
                        if (existing == null || incoming.updatedAtMillis >= existing.updatedAtMillis) {
                            mergedPasswordsMap[incoming.id] = incoming
                        }
                    }
                    val mergedPasswords = mergedPasswordsMap.values.sortedByDescending { it.updatedAtMillis }

                    vaultRepository.saveNotes(mergedNotes)
                    vaultRepository.savePasswords(mergedPasswords)

                    _uiState.update {
                        it.copy(
                            vaultNotes = mergedNotes,
                            vaultPasswords = mergedPasswords,
                            isBackupBusy = false,
                            isCloudSyncing = false,
                            isBackupDialogVisible = false,
                            statusMessage = successMessageBuilder(restored.notes.size, restored.passwords.size)
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isBackupBusy = false,
                            isCloudSyncing = false,
                            statusMessage = failMessage
                        )
                    }
                }
            )
        }
    }

    fun deleteCloudVaultBackup(successMessage: String, failMessage: String) {
        val state = _uiState.value
        if (state.isBackupBusy || state.cloudUserUid.isNullOrBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBackupBusy = true) }
            val result = cloudBackupRepository.deleteLatestBackup()
            result.fold(
                onSuccess = {
                    repository.updateLastCloudBackupMillis(0L)
                    repository.updateAutoCloudBackupEnabled(false)
                    _uiState.update {
                        it.copy(
                            cloudBackupMeta = null,
                            isBackupBusy = false,
                            statusMessage = successMessage
                        )
                    }
                },
                onFailure = {
                    _uiState.update { it.copy(isBackupBusy = false, statusMessage = failMessage) }
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        detachCloudListeners()
    }

    fun saveNewPin(pin: String, message: String) {
        viewModelScope.launch {
            val salt = SecurityUtils.generateSalt()
            val hash = SecurityUtils.hashPin(pin, salt)
            repository.savePinHash(hash, salt)
            repository.markWelcomeSeen()
            _uiState.update { it.copy(isPinSetupVisible = false, consecutiveFailures = 0, statusMessage = message) }
        }
    }

    fun removePin(message: String) {
        viewModelScope.launch {
            repository.clearPin()
            repository.clearDecoyPin()
            _uiState.update { it.copy(consecutiveFailures = 0, statusMessage = message) }
        }
    }

    fun saveNewDecoyPin(pin: String, savedMessage: String, samePinError: String) {
        val settings = _uiState.value.settings
        val realHash = settings.pinHash
        val realSalt = settings.pinSalt
        if (!realHash.isNullOrBlank() && !realSalt.isNullOrBlank() && SecurityUtils.verifyPin(pin, realHash, realSalt)) {
            _uiState.update { it.copy(statusMessage = samePinError) }
            return
        }
        viewModelScope.launch {
            val salt = SecurityUtils.generateSalt()
            val hash = SecurityUtils.hashPin(pin, salt)
            repository.saveDecoyPinHash(hash, salt)
            _uiState.update { it.copy(isDecoyPinSetupVisible = false, statusMessage = savedMessage) }
        }
    }

    fun removeDecoyPin(message: String) {
        viewModelScope.launch {
            repository.clearDecoyPin()
            _uiState.update { it.copy(isDecoyMode = false, statusMessage = message) }
        }
    }

    fun setScannerShape(shape: ScannerShape) { viewModelScope.launch { repository.updateScannerShape(shape) } }
    fun setRealBiometricEnabled(enabled: Boolean) { viewModelScope.launch { repository.updateRealBiometricEnabled(enabled) } }

    fun dismissStatusMessage() { _uiState.update { it.copy(statusMessage = null) } }
    fun markWelcomeSeen() { viewModelScope.launch { repository.markWelcomeSeen() } }
    fun setLockEnabled(enabled: Boolean) { viewModelScope.launch { repository.updateLockEnabled(enabled) } }
    fun setAutoLockOnResume(enabled: Boolean) { viewModelScope.launch { repository.updateAutoLockOnResume(enabled) } }
    fun setScannerStyle(style: ScannerStyle) { viewModelScope.launch { repository.updateScannerStyle(style) } }
    fun setWallpaper(option: WallpaperOption, customUri: String? = null) { viewModelScope.launch { repository.updateWallpaper(option, customUri) } }
    fun setClockStyle(style: ClockStyle) { viewModelScope.launch { repository.updateClockStyle(style) } }
    fun setAodDimMode(enabled: Boolean) { viewModelScope.launch { repository.updateAodDimMode(enabled) } }
    fun setParticlesEnabled(enabled: Boolean) { viewModelScope.launch { repository.updateParticlesEnabled(enabled) } }
    fun setOpticalBoost(enabled: Boolean) { viewModelScope.launch { repository.updateOpticalBoost(enabled) } }
    fun setShowLockNotifications(enabled: Boolean) { viewModelScope.launch { repository.updateShowLockNotifications(enabled) } }
    fun setShowLockShortcuts(enabled: Boolean) { viewModelScope.launch { repository.updateShowLockShortcuts(enabled) } }
    fun setCustomLockMessage(message: String) { viewModelScope.launch { repository.updateCustomLockMessage(message) } }
    fun setUnlockMode(mode: UnlockMode) { viewModelScope.launch { repository.updateUnlockMode(mode) } }
    fun setHoldDuration(seconds: Float) { viewModelScope.launch { repository.updateHoldDuration(seconds) } }
    fun setSecretTargetBeat(beat: Int) { viewModelScope.launch { repository.updateSecretTargetBeat(beat) } }
    fun setSecretTapCount(taps: Int) { viewModelScope.launch { repository.updateSecretTapCount(taps) } }
    fun setScannerSize(sizeDp: Float) { viewModelScope.launch { repository.updateScannerSize(sizeDp) } }
    fun setScannerBottomOffset(offsetDp: Float) { viewModelScope.launch { repository.updateScannerBottomOffset(offsetDp) } }
    fun setVibration(enabled: Boolean) { viewModelScope.launch { repository.updateVibration(enabled) } }
    fun setVibrationStrength(strength: Float) { viewModelScope.launch { repository.updateVibrationStrength(strength) } }
    fun setHapticPattern(pattern: HapticPattern) {
        viewModelScope.launch {
            repository.updateHapticPattern(pattern)
            val s = _uiState.value.settings
            feedback.onPreviewTune(
                vibration = true,
                sound = s.soundEnabled,
                vibrationStrength = s.vibrationStrength,
                soundVolume = s.soundVolume,
                preset = s.soundPreset,
                hapticPattern = pattern,
                customPulses = s.customHapticPulses,
                customDurationMs = s.customHapticDurationMs,
                customGapMs = s.customHapticGapMs
            )
        }
    }
    fun setCustomHapticPulses(pulses: Int) { viewModelScope.launch { repository.updateCustomHapticPulses(pulses) } }
    fun setCustomHapticDurationMs(durationMs: Int) { viewModelScope.launch { repository.updateCustomHapticDurationMs(durationMs) } }
    fun setCustomHapticGapMs(gapMs: Int) { viewModelScope.launch { repository.updateCustomHapticGapMs(gapMs) } }
    fun setBiometricHudEnabled(enabled: Boolean) { viewModelScope.launch { repository.updateBiometricHudEnabled(enabled) } }
    fun previewHapticPattern() {
        val s = _uiState.value.settings
        feedback.onPreviewTune(
            vibration = true,
            sound = s.soundEnabled,
            vibrationStrength = s.vibrationStrength,
            soundVolume = s.soundVolume,
            preset = s.soundPreset,
            hapticPattern = s.hapticPattern,
            customPulses = s.customHapticPulses,
            customDurationMs = s.customHapticDurationMs,
            customGapMs = s.customHapticGapMs
        )
    }
    fun setSound(enabled: Boolean) { viewModelScope.launch { repository.updateSound(enabled) } }
    fun setSoundVolume(volume: Float) { viewModelScope.launch { repository.updateSoundVolume(volume) } }
    fun setSoundPreset(preset: ScanSoundPreset) {
        viewModelScope.launch {
            repository.updateSoundPreset(preset)
            val s = _uiState.value.settings
            feedback.onPreviewTune(
                vibration = s.vibrationEnabled,
                sound = true,
                vibrationStrength = s.vibrationStrength,
                soundVolume = s.soundVolume,
                preset = preset,
                hapticPattern = s.hapticPattern,
                customPulses = s.customHapticPulses,
                customDurationMs = s.customHapticDurationMs,
                customGapMs = s.customHapticGapMs
            )
        }
    }
    fun previewTuningFeedback() {
        val s = _uiState.value.settings
        feedback.onPreviewTune(
            vibration = s.vibrationEnabled,
            sound = s.soundEnabled,
            vibrationStrength = s.vibrationStrength,
            soundVolume = s.soundVolume,
            preset = s.soundPreset,
            hapticPattern = s.hapticPattern,
            customPulses = s.customHapticPulses,
            customDurationMs = s.customHapticDurationMs,
            customGapMs = s.customHapticGapMs
        )
    }
    fun setShowDateBattery(enabled: Boolean) { viewModelScope.launch { repository.updateShowDateBattery(enabled) } }
    fun setDoubleTapToLock(enabled: Boolean) { viewModelScope.launch { repository.updateDoubleTapToLock(enabled) } }
    fun setScreenWakeOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateScreenWakeOverlayEnabled(enabled)
            val app = getApplication<Application>()
            if (enabled) {
                ScreenWakeLockService.start(app)
            } else {
                ScreenWakeLockService.stop(app)
            }
        }
    }
    fun setIntruderSelfie(enabled: Boolean) { viewModelScope.launch { repository.updateIntruderSelfie(enabled) } }
    fun setCooldownEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateCooldownEnabled(enabled)
            if (!enabled) repository.updateCooldownEndMillis(0L)
        }
    }
    fun setRequirePinAfterFails(enabled: Boolean) { viewModelScope.launch { repository.updateRequirePinAfterFails(enabled) } }
    fun setLanguage(language: AppLanguage) { viewModelScope.launch { repository.updateLanguage(language) } }
    fun clearScanLogs() { viewModelScope.launch { repository.clearScanLogs() } }
}
