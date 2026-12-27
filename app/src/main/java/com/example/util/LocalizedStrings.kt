package com.example.util

import com.example.model.AppLanguage
import com.example.model.ClockStyle
import com.example.model.HapticPattern
import com.example.model.NoteCategory
import com.example.model.ScanSoundPreset
import com.example.model.ScannerShape
import com.example.model.ScannerStyle
import com.example.model.UnlockMode
import com.example.model.WallpaperOption
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class BackupCloudStrings(
    val backupSectionTitle: String,
    val backupSubtitle: String,
    val backupActionOpen: String,
    val backupExportTab: String,
    val backupRestoreTab: String,
    val backupSummary: (Int, Int) -> String,
    val backupExportHint: String,
    val backupRestoreHint: String,
    val backupPassphraseHint: String,
    val backupConfirmPassphraseHint: String,
    val backupPassphraseShortError: String,
    val backupPassphraseMismatchError: String,
    val backupExportButton: String,
    val backupRestoreButton: String,
    val backupExportSuccess: String,
    val backupExportFailed: String,
    val backupRestoreSuccess: (Int, Int) -> String,
    val backupRestoreFailed: String,
    val backupCloudTab: String,
    val cloudConnectTitle: String,
    val cloudConnectDesc: String,
    val cloudSignInButton: String,
    val cloudSignOutButton: String,
    val cloudConnectedLabel: String,
    val cloudAutoBackupTitle: String,
    val cloudAutoBackupDesc: String,
    val cloudPassphraseSavedBadge: String,
    val cloudBackupNowButton: String,
    val cloudRestoreNowButton: String,
    val cloudDeleteButton: String,
    val cloudNoBackupYet: String,
    val cloudLastBackupLabel: (String, Int, Int) -> String,
    val cloudBackupSuccess: String,
    val cloudAutoBackupSynced: String,
    val cloudBackupFailed: String,
    val cloudRestoreEmpty: String,
    val cloudDeleteSuccess: String,
    val cloudDeleteFailed: String,
    val cloudSignInCancelled: String,
    val cloudSignInFailed: (String) -> String,
    val cloudStatusAutoOn: (String) -> String,
    val cloudStatusConnected: String
)

class HapticSimStrings(
    val hapticPatternLabel: String,
    val hapticPatternName: (HapticPattern) -> String,
    val hapticPatternDesc: (HapticPattern) -> String,
    val customHapticPulsesLabel: String,
    val customHapticDurationLabel: String,
    val customHapticGapLabel: String,
    val previewHapticButton: String,
    val biometricHudToggleTitle: String,
    val biometricHudToggleDesc: String,
    val simBadgeLabel: String,
    val simStageOptical: String,
    val simStageRidge: String,
    val simStageMinutiae: String,
    val simStageMatch: String,
    val simRidgesCount: (Int) -> String
)

class WakeOverlayStrings(
    val wakeOverlayTitle: String,
    val wakeOverlayDesc: String,
    val wakeOverlayPermissionHint: String,
    val wakeOverlayGrantButton: String,
    val wakeOverlayActiveBadge: String,
    val wakeOverlayNotifTitle: String,
    val wakeOverlayNotifText: String,
    val wakeOverlayNotifStop: String
)

class UpgradeStrings(
    val realBioTitle: String,
    val realBioDesc: String,
    val realBioUnavailable: String,
    val realBioButton: String,
    val realBioPromptTitle: String,
    val realBioPromptSubtitle: String,
    val decoyPinTitle: String,
    val decoyPinSubSet: String,
    val decoyPinSubEmpty: String,
    val decoyPinSetAction: String,
    val decoyPinSameError: String,
    val decoyPinSavedToast: String,
    val decoyPinRemovedToast: String,
    val decoyNeedMainPinFirst: String,
    val vaultTabFiles: String,
    val vaultAddVideo: String,
    val vaultAddDocument: String,
    val vaultEmptyFilesTitle: String,
    val vaultEmptyFilesSubtitle: String,
    val vaultFileSavedToast: String,
    val vaultFileDeletedToast: String,
    val vaultFileOpenError: String,
    val pwdGenTitle: String,
    val pwdGenButton: String,
    val pwdGenLength: (Int) -> String,
    val pwdStrengthLabel: (Int) -> String,
    val copiedAutoClearToast: String,
    val clipboardClearedToast: String,
    val scannerShapeSection: String,
    val scannerShapeName: (ScannerShape) -> String,
    val quickMuteContentDesc: String,
    val quickMuteOnToast: String,
    val quickMuteOffToast: String,
    val quickMuteDndHint: String,
    val qsTileTitle: String,
    val qsTileDesc: String
)

class UiStrings(
    val appTitle: String,
    val appSubtitle: String,
    val tabHome: String,
    val tabVault: String,
    val tabThemes: String,
    val tabSettings: String,
    val hwNoSensor: String,
    val hwHasSensor: String,
    val heroActiveTitle: String,
    val heroPausedTitle: String,
    val heroSubtitle: String,
    val lockNowButton: String,
    val doubleTapTip: String,
    val enableLockLabel: String,
    val autoLockLabel: String,
    val modeLabel: String,
    val pinStatusLabel: String,
    val pinConfigured: String,
    val pinNotSet: String,
    val quickSetupPin: String,
    val openVaultLabel: String,
    val vaultCounts: (Int, Int, Int) -> String,
    val intruderAlertBanner: (Int) -> String,
    val recentActivityTitle: String,
    val clearLog: String,
    val noActivityTitle: String,
    val noActivitySubtitle: String,
    val logFingerprintOk: String,
    val logFingerprintFail: String,
    val logPinOk: String,
    val logPinFail: String,
    val detailEarlyRelease: String,
    val detailWrongBeat: String,
    val detailWrongCombo: String,
    val detailCooldown: String,
    val detailVerified: String,
    // Lock Screen
    val lockHintHold: String,
    val lockHintTapHold: String,
    val lockScanning: String,
    val lockSuccess: String,
    val lockFailed: String,
    val lockFailedTooEarly: String,
    val lockFailedWrongCombo: String,
    val lockPinRequired: String,
    val lockCooldownTitle: String,
    val lockCooldownSubtitle: (Int) -> String,
    val lockUsePin: String,
    val lockBackToScan: String,
    val lockCharging: String,
    val lockNoPinHint: String,
    val lockAttemptsLeft: (Int) -> String,
    val aodModeToggle: String,
    val torchContentDesc: String,
    val cameraContentDesc: String,
    val torchUnavailableToast: String,
    val lockNotifProtected: String,
    val lockNotifVaultSummary: (Int, Int) -> String,
    val lockNotifIntruderWarn: (Int) -> String,
    // PIN & Recovery
    val pinEnterTitle: String,
    val pinCreateTitle: String,
    val pinConfirmTitle: String,
    val pinWrongError: String,
    val pinMismatchError: String,
    val pinSavedToast: String,
    val pinRemovedToast: String,
    val forgotPinButton: String,
    val recoveryDialogTitle: String,
    val recoveryAnswerHint: String,
    val recoveryWrongAnswer: String,
    val recoverySavedToast: String,
    val recoveryQuestions: List<String>,
    val cancel: String,
    val save: String,
    val delete: String,
    val copy: String,
    val copiedToast: String,
    val verifyAction: String,
    // Vault
    val vaultTitle: String,
    val vaultSubtitle: String,
    val vaultTabNotes: String,
    val vaultTabPasswords: String,
    val vaultTabPhotos: String,
    val vaultTabIntruders: String,
    val vaultSearchHint: String,
    val vaultCategoryAll: String,
    val categoryName: (NoteCategory) -> String,
    val vaultAddNote: String,
    val vaultEditNote: String,
    val vaultAddPassword: String,
    val vaultEditPassword: String,
    val vaultServiceHint: String,
    val vaultUsernameHint: String,
    val vaultSecretHint: String,
    val vaultAddPhoto: String,
    val vaultNoteTitleHint: String,
    val vaultNoteContentHint: String,
    val vaultEmptyNotesTitle: String,
    val vaultEmptyNotesSubtitle: String,
    val vaultEmptyPasswordsTitle: String,
    val vaultEmptyPasswordsSubtitle: String,
    val vaultEmptyPhotosTitle: String,
    val vaultEmptyPhotosSubtitle: String,
    val vaultEmptyIntrudersTitle: String,
    val vaultEmptyIntrudersSubtitle: String,
    val vaultPhotoSavedToast: String,
    val vaultPhotoDeletedToast: String,
    val vaultIntruderDeletedToast: String,
    val vaultNoteSavedToast: String,
    val vaultNoteDeletedToast: String,
    val vaultPasswordSavedToast: String,
    val vaultPasswordDeletedToast: String,
    val vaultQuickLock: String,
    val backupCloud: BackupCloudStrings,
    // Themes
    val themesTitle: String,
    val scannerStyleSection: String,
    val scannerStyleSubtitle: String,
    val clockStyleSection: String,
    val clockStyleName: (ClockStyle) -> String,
    val customMessageSection: String,
    val customMessageHint: String,
    val aodDimTitle: String,
    val aodDimSubtitle: String,
    val particlesTitle: String,
    val particlesSubtitle: String,
    val opticalBoostTitle: String,
    val opticalBoostSubtitle: String,
    val lockNotifToggleTitle: String,
    val lockNotifToggleSubtitle: String,
    val lockShortcutsToggleTitle: String,
    val lockShortcutsToggleSubtitle: String,
    val wallpaperSection: String,
    val wallpaperSubtitle: String,
    val customPhoto: String,
    val positionSection: String,
    val scannerSizeLabel: String,
    val scannerPositionLabel: String,
    val livePreviewLabel: String,
    // Settings
    val settingsTitle: String,
    val sectionSecurity: String,
    val sectionFeedback: String,
    val sectionAbout: String,
    val unlockModeTitle: String,
    val easyHoldDesc: String,
    val secretBeatDesc: String,
    val tapAndHoldDesc: String,
    val secretBeatPickerLabel: String,
    val secretTapPickerLabel: String,
    val beatOption: (Int) -> String,
    val tapOption: (Int) -> String,
    val holdDurationLabel: String,
    val backupPinTitle: String,
    val backupPinSubtitleSet: String,
    val backupPinSubtitleEmpty: String,
    val setPinAction: String,
    val changePinAction: String,
    val removePinAction: String,
    val recoverySetupTitle: String,
    val recoverySetupSubSet: String,
    val recoverySetupSubEmpty: String,
    val setupRecoveryAction: String,
    val intruderSelfieTitle: String,
    val intruderSelfieDesc: String,
    val cameraPermissionNeeded: String,
    val requirePinAfter3FailsTitle: String,
    val requirePinAfter3FailsDesc: String,
    val cooldown30sTitle: String,
    val cooldown30sDesc: String,
    val doubleTapLockTitle: String,
    val doubleTapLockDesc: String,
    val wakeOverlay: WakeOverlayStrings,
    val upgrades: UpgradeStrings,
    val vibrationTitle: String,
    val vibrationStrengthLabel: String,
    val hapticSim: HapticSimStrings,
    val soundTitle: String,
    val soundVolumeLabel: String,
    val soundPresetLabel: String,
    val soundPresetName: (ScanSoundPreset) -> String,
    val showDateBatteryTitle: String,
    val languageTitle: String,
    val aboutDisclaimerTitle: String,
    val aboutDisclaimerBody: String,
    // Welcome
    val welcomeTitle: String,
    val welcomeBody: String,
    val welcomeFeature1: String,
    val welcomeFeature2: String,
    val welcomeFeature3: String,
    val welcomeSetPin: String,
    val welcomeStart: String,
    // Helpers
    val scannerName: (ScannerStyle) -> String,
    val scannerDesc: (ScannerStyle) -> String,
    val wallpaperName: (WallpaperOption) -> String,
    val modeName: (UnlockMode) -> String,
    val formatDigits: (String) -> String,
    val formatTime: (Long) -> String,
    val formatHour: (Long) -> String,
    val formatMinute: (Long) -> String,
    val formatDate: (Long) -> String,
    val formatLogTime: (Long) -> String,
    val formatSeconds: (Float) -> String,
    val formatPercent: (Float) -> String,
    val formatMillis: (Int) -> String
) {
    // Forwarding properties to keep call sites unchanged while staying well below the 255-parameter DEX limit
    val backupSectionTitle: String get() = backupCloud.backupSectionTitle
    val backupSubtitle: String get() = backupCloud.backupSubtitle
    val backupActionOpen: String get() = backupCloud.backupActionOpen
    val backupExportTab: String get() = backupCloud.backupExportTab
    val backupRestoreTab: String get() = backupCloud.backupRestoreTab
    val backupSummary: (Int, Int) -> String get() = backupCloud.backupSummary
    val backupExportHint: String get() = backupCloud.backupExportHint
    val backupRestoreHint: String get() = backupCloud.backupRestoreHint
    val backupPassphraseHint: String get() = backupCloud.backupPassphraseHint
    val backupConfirmPassphraseHint: String get() = backupCloud.backupConfirmPassphraseHint
    val backupPassphraseShortError: String get() = backupCloud.backupPassphraseShortError
    val backupPassphraseMismatchError: String get() = backupCloud.backupPassphraseMismatchError
    val backupExportButton: String get() = backupCloud.backupExportButton
    val backupRestoreButton: String get() = backupCloud.backupRestoreButton
    val backupExportSuccess: String get() = backupCloud.backupExportSuccess
    val backupExportFailed: String get() = backupCloud.backupExportFailed
    val backupRestoreSuccess: (Int, Int) -> String get() = backupCloud.backupRestoreSuccess
    val backupRestoreFailed: String get() = backupCloud.backupRestoreFailed
    val backupCloudTab: String get() = backupCloud.backupCloudTab
    val cloudConnectTitle: String get() = backupCloud.cloudConnectTitle
    val cloudConnectDesc: String get() = backupCloud.cloudConnectDesc
    val cloudSignInButton: String get() = backupCloud.cloudSignInButton
    val cloudSignOutButton: String get() = backupCloud.cloudSignOutButton
    val cloudConnectedLabel: String get() = backupCloud.cloudConnectedLabel
    val cloudAutoBackupTitle: String get() = backupCloud.cloudAutoBackupTitle
    val cloudAutoBackupDesc: String get() = backupCloud.cloudAutoBackupDesc
    val cloudPassphraseSavedBadge: String get() = backupCloud.cloudPassphraseSavedBadge
    val cloudBackupNowButton: String get() = backupCloud.cloudBackupNowButton
    val cloudRestoreNowButton: String get() = backupCloud.cloudRestoreNowButton
    val cloudDeleteButton: String get() = backupCloud.cloudDeleteButton
    val cloudNoBackupYet: String get() = backupCloud.cloudNoBackupYet
    val cloudLastBackupLabel: (String, Int, Int) -> String get() = backupCloud.cloudLastBackupLabel
    val cloudBackupSuccess: String get() = backupCloud.cloudBackupSuccess
    val cloudAutoBackupSynced: String get() = backupCloud.cloudAutoBackupSynced
    val cloudBackupFailed: String get() = backupCloud.cloudBackupFailed
    val cloudRestoreEmpty: String get() = backupCloud.cloudRestoreEmpty
    val cloudDeleteSuccess: String get() = backupCloud.cloudDeleteSuccess
    val cloudDeleteFailed: String get() = backupCloud.cloudDeleteFailed
    val cloudSignInCancelled: String get() = backupCloud.cloudSignInCancelled
    val cloudSignInFailed: (String) -> String get() = backupCloud.cloudSignInFailed
    val cloudStatusAutoOn: (String) -> String get() = backupCloud.cloudStatusAutoOn
    val cloudStatusConnected: String get() = backupCloud.cloudStatusConnected

    val hapticPatternLabel: String get() = hapticSim.hapticPatternLabel
    val hapticPatternName: (HapticPattern) -> String get() = hapticSim.hapticPatternName
    val hapticPatternDesc: (HapticPattern) -> String get() = hapticSim.hapticPatternDesc
    val customHapticPulsesLabel: String get() = hapticSim.customHapticPulsesLabel
    val customHapticDurationLabel: String get() = hapticSim.customHapticDurationLabel
    val customHapticGapLabel: String get() = hapticSim.customHapticGapLabel
    val previewHapticButton: String get() = hapticSim.previewHapticButton
    val biometricHudToggleTitle: String get() = hapticSim.biometricHudToggleTitle
    val biometricHudToggleDesc: String get() = hapticSim.biometricHudToggleDesc
    val simBadgeLabel: String get() = hapticSim.simBadgeLabel
    val simStageOptical: String get() = hapticSim.simStageOptical
    val simStageRidge: String get() = hapticSim.simStageRidge
    val simStageMinutiae: String get() = hapticSim.simStageMinutiae
    val simStageMatch: String get() = hapticSim.simStageMatch
    val simRidgesCount: (Int) -> String get() = hapticSim.simRidgesCount

    val wakeOverlayTitle: String get() = wakeOverlay.wakeOverlayTitle
    val wakeOverlayDesc: String get() = wakeOverlay.wakeOverlayDesc
    val wakeOverlayPermissionHint: String get() = wakeOverlay.wakeOverlayPermissionHint
    val wakeOverlayGrantButton: String get() = wakeOverlay.wakeOverlayGrantButton
    val wakeOverlayActiveBadge: String get() = wakeOverlay.wakeOverlayActiveBadge
    val wakeOverlayNotifTitle: String get() = wakeOverlay.wakeOverlayNotifTitle
    val wakeOverlayNotifText: String get() = wakeOverlay.wakeOverlayNotifText
    val wakeOverlayNotifStop: String get() = wakeOverlay.wakeOverlayNotifStop
}

private val bengaliDigitMap = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun String.toBengaliDigits(): String = buildString(length) {
    for (ch in this@toBengaliDigits) {
        if (ch in '0'..'9') append(bengaliDigitMap[ch - '0']) else append(ch)
    }
}

private val bnDays = arrayOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার")
private val bnMonths = arrayOf(
    "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
    "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
)

fun stringsFor(language: AppLanguage): UiStrings = when (language) {
    AppLanguage.BENGALI -> UiStrings(
        appTitle = "ফিঙ্গারপ্রিন্ট লক",
        appSubtitle = "ভার্চুয়াল ইন-ডিসপ্লে স্ক্যানার",
        tabHome = "হোম",
        tabVault = "ভল্ট",
        tabThemes = "থিম",
        tabSettings = "সেটিংস",
        hwNoSensor = "ফোনে স্ক্রিন সেন্সর নেই • ভার্চুয়াল লক সক্রিয়",
        hwHasSensor = "সেন্সর শনাক্ত হয়েছে • ভার্চুয়াল মোড চালু",
        heroActiveTitle = "স্ক্রিন লক সুরক্ষিত",
        heroPausedTitle = "স্ক্রিন লক বন্ধ আছে",
        heroSubtitle = "ফ্ল্যাগশিপ ইন-ডিসপ্লে ফিঙ্গারপ্রিন্ট অ্যানিমেশন ও গোপন সুরক্ষা",
        lockNowButton = "এখনই লক করুন",
        doubleTapTip = "খালি জায়গায় ডাবল-ট্যাপে দ্রুত লক",
        enableLockLabel = "লক সক্রিয়",
        autoLockLabel = "অটো-লক (ফিরে এলে)",
        modeLabel = "আনলক মোড",
        pinStatusLabel = "ব্যাকআপ PIN",
        pinConfigured = "সেট করা আছে",
        pinNotSet = "সেট হয়নি",
        quickSetupPin = "PIN সেট করুন",
        openVaultLabel = "প্রাইভেট ভল্ট",
        vaultCounts = { n, pw, ph -> "${n.toString().toBengaliDigits()} নোট • ${pw.toString().toBengaliDigits()} পাসওয়ার্ড • ${ph.toString().toBengaliDigits()} ছবি" },
        intruderAlertBanner = { c -> "${c.toString().toBengaliDigits()}টি অনুপ্রবেশকারীর ছবি শনাক্ত হয়েছে — দেখতে ট্যাপ করুন" },
        recentActivityTitle = "সাম্প্রতিক আনলক ইতিহাস",
        clearLog = "মুছুন",
        noActivityTitle = "এখনো কোনো লগ নেই",
        noActivitySubtitle = "স্ক্রিন লক টেস্ট করলে এখানে সময় ও স্ট্যাটাস দেখা যাবে",
        logFingerprintOk = "ফিঙ্গারপ্রিন্ট আনলক সফল",
        logFingerprintFail = "অসফল স্ক্যান চেষ্টা",
        logPinOk = "PIN দিয়ে আনলক সফল",
        logPinFail = "ভুল PIN চেষ্টা",
        detailEarlyRelease = "আঙুল দ্রুত তোলা হয়েছে",
        detailWrongBeat = "ভুল সময়ে ছাড়া হয়েছে",
        detailWrongCombo = "ভুল ট্যাপ কম্বিনেশন",
        detailCooldown = "কুলডাউন ও অ্যালার্ট",
        detailVerified = "যাচাইকৃত",
        lockHintHold = "আনলক করতে আঙুল চেপে ধরে রাখুন",
        lockHintTapHold = "গোপন ট্যাপ দিয়ে ধরে রাখুন",
        lockScanning = "ফিঙ্গারপ্রিন্ট স্ক্যান হচ্ছে...",
        lockSuccess = "সফল! আনলক হচ্ছে...",
        lockFailed = "আঙুল শনাক্ত হয়নি",
        lockFailedTooEarly = "আরও একটু সময় ধরে রাখুন",
        lockFailedWrongCombo = "ভুল ট্যাপ কম্বিনেশন — আবার চেষ্টা করুন",
        lockPinRequired = "একাধিক ভুল চেষ্টা • PIN ব্যবহার করুন",
        lockCooldownTitle = "সুরক্ষা কুলডাউন সক্রিয়",
        lockCooldownSubtitle = { sec -> "${sec.toString().toBengaliDigits()} সেকেন্ড পরে আবার চেষ্টা করুন" },
        lockUsePin = "PIN দিয়ে আনলক",
        lockBackToScan = "স্ক্যানারে ফিরুন",
        lockCharging = "চার্জিং",
        lockNoPinHint = "সেটিংস থেকে ব্যাকআপ PIN সেট করতে পারেন",
        lockAttemptsLeft = { left -> "বাকি চেষ্টা: ${left.toString().toBengaliDigits()}" },
        aodModeToggle = "AOD ডিম",
        torchContentDesc = "ফ্ল্যাশলাইট",
        cameraContentDesc = "ক্যামেরা",
        torchUnavailableToast = "এই ডিভাইসে ফ্ল্যাশলাইট পাওয়া যায়নি",
        lockNotifProtected = "ভার্চুয়াল ইন-ডিসপ্লে লক সুরক্ষিত",
        lockNotifVaultSummary = { n, pw -> "ভল্টে ${n.toString().toBengaliDigits()} নোট ও ${pw.toString().toBengaliDigits()} পাসওয়ার্ড এনক্রিপ্টেড" },
        lockNotifIntruderWarn = { c -> "সতর্কতা: ${c.toString().toBengaliDigits()}টি অনুপ্রবেশকারীর ছবি সংরক্ষিত" },
        pinEnterTitle = "আপনার ৪-সংখ্যার PIN দিন",
        pinCreateTitle = "নতুন ৪-সংখ্যার PIN দিন",
        pinConfirmTitle = "PIN আবার নিশ্চিত করুন",
        pinWrongError = "ভুল PIN — আবার চেষ্টা করুন",
        pinMismatchError = "PIN মিলেনি — পুনরায় শুরু করুন",
        pinSavedToast = "ব্যাকআপ PIN সংরক্ষিত হয়েছে",
        pinRemovedToast = "ব্যাকআপ PIN মুছে ফেলা হয়েছে",
        forgotPinButton = "PIN ভুলে গেছেন?",
        recoveryDialogTitle = "নিরাপত্তা প্রশ্ন যাচাই",
        recoveryAnswerHint = "আপনার গোপন উত্তর লিখুন",
        recoveryWrongAnswer = "উত্তর মিলেনি — আবার চেষ্টা করুন",
        recoverySavedToast = "নিরাপত্তা প্রশ্ন সংরক্ষিত হয়েছে",
        recoveryQuestions = listOf(
            "আপনার প্রথম স্কুলের নাম কী?",
            "আপনার প্রিয় শৈশবের ডাকনাম কী?",
            "আপনার জন্মশহরের নাম কী?"
        ),
        cancel = "বাতিল",
        save = "সংরক্ষণ",
        delete = "মুছুন",
        copy = "কপি",
        copiedToast = "ক্লিপবোর্ডে কপি হয়েছে",
        verifyAction = "যাচাই করুন",
        vaultTitle = "প্রাইভেট ভল্ট",
        vaultSubtitle = "AES-256 এনক্রিপ্টেড নোট, পাসওয়ার্ড, ছবি ও অ্যালার্ট",
        vaultTabNotes = "নোট",
        vaultTabPasswords = "পাসওয়ার্ড",
        vaultTabPhotos = "ছবি",
        vaultTabIntruders = "অ্যালার্ট",
        vaultSearchHint = "নোট খুঁজুন...",
        vaultCategoryAll = "সব",
        categoryName = { c ->
            when (c) {
                NoteCategory.PERSONAL -> "ব্যক্তিগত"
                NoteCategory.FINANCE -> "ব্যাংক/অর্থ"
                NoteCategory.WORK -> "কাজ"
                NoteCategory.OTHER -> "অন্যান্য"
            }
        },
        vaultAddNote = "নতুন নোট",
        vaultEditNote = "নোট সম্পাদনা",
        vaultAddPassword = "নতুন পাসওয়ার্ড",
        vaultEditPassword = "পাসওয়ার্ড সম্পাদনা",
        vaultServiceHint = "সার্ভিস (যেমন: Gmail / bKash)",
        vaultUsernameHint = "ইউজারনেম / ইমেইল / নম্বর",
        vaultSecretHint = "পাসওয়ার্ড / পিন",
        vaultAddPhoto = "ছবি যোগ করুন",
        vaultNoteTitleHint = "শিরোনাম (যেমন: ডায়েরি / কোড)",
        vaultNoteContentHint = "এখানে আপনার গোপন তথ্য লিখুন...",
        vaultEmptyNotesTitle = "কোনো গোপন নোট নেই",
        vaultEmptyNotesSubtitle = "নিচের বাটনে চাপ দিয়ে এনক্রিপ্টেড নোট তৈরি করুন",
        vaultEmptyPasswordsTitle = "কোনো পাসওয়ার্ড কার্ড নেই",
        vaultEmptyPasswordsSubtitle = "আপনার অ্যাকাউন্টের পাসওয়ার্ড নিরাপদে সংরক্ষণ করুন",
        vaultEmptyPhotosTitle = "কোনো গোপন ছবি নেই",
        vaultEmptyPhotosSubtitle = "গ্যালারি থেকে ব্যক্তিগত ছবি নিরাপদে লুকিয়ে রাখুন",
        vaultEmptyIntrudersTitle = "কোনো অনুপ্রবেশকারীর ছবি নেই",
        vaultEmptyIntrudersSubtitle = "সেটিংসে ইন্ট্রুডার সেলফি চালু করলে ৩ বার ভুলে ছবি উঠবে",
        vaultPhotoSavedToast = "ছবি ভল্টে সুরক্ষিত হয়েছে",
        vaultPhotoDeletedToast = "ছবি ভল্ট থেকে মুছে ফেলা হয়েছে",
        vaultIntruderDeletedToast = "অনুপ্রবেশকারীর ছবি মুছে ফেলা হয়েছে",
        vaultNoteSavedToast = "গোপন নোট সংরক্ষিত হয়েছে",
        vaultNoteDeletedToast = "গোপন নোট মুছে ফেলা হয়েছে",
        vaultPasswordSavedToast = "পাসওয়ার্ড কার্ড সংরক্ষিত হয়েছে",
        vaultPasswordDeletedToast = "পাসওয়ার্ড কার্ড মুছে ফেলা হয়েছে",
        vaultQuickLock = "লক",
        backupCloud = BackupCloudStrings(
            backupSectionTitle = "এনক্রিপ্টেড ব্যাকআপ ও রিস্টোর",
            backupSubtitle = "নোট ও পাসওয়ার্ড AES-256 পাসওয়ার্ডযুক্ত ফাইলে সংরক্ষণ ও ফেরান",
            backupActionOpen = "ব্যাকআপ / রিস্টোর",
            backupExportTab = "এক্সপোর্ট",
            backupRestoreTab = "রিস্টোর",
            backupSummary = { n, pw -> "ভল্টে রয়েছে: ${n.toString().toBengaliDigits()} নোট • ${pw.toString().toBengaliDigits()} পাসওয়ার্ড" },
            backupExportHint = "একটি শক্তিশালী ব্যাকআপ পাসওয়ার্ড দিন। রিস্টোরের সময় এই পাসওয়ার্ডটি লাগবে।",
            backupRestoreHint = "আগে এক্সপোর্ট করা .fpvault ফাইলের পাসওয়ার্ড লিখে ফাইলটি নির্বাচন করুন। বর্তমান ডেটা মুছে যাবে না, বরং মার্জ হবে।",
            backupPassphraseHint = "ব্যাকআপ পাসওয়ার্ড (কমপক্ষে ৪ অক্ষর)",
            backupConfirmPassphraseHint = "পাসওয়ার্ড নিশ্চিত করুন",
            backupPassphraseShortError = "কমপক্ষে ৪ অক্ষরের পাসওয়ার্ড দিন",
            backupPassphraseMismatchError = "পাসওয়ার্ড দুটি মিলেনি",
            backupExportButton = "ফাইলে এক্সপোর্ট করুন",
            backupRestoreButton = "ফাইল বেছে রিস্টোর করুন",
            backupExportSuccess = "এনক্রিপ্টেড ব্যাকআপ সফলভাবে সংরক্ষিত হয়েছে",
            backupExportFailed = "ব্যাকআপ এক্সপোর্ট করা যায়নি — আবার চেষ্টা করুন",
            backupRestoreSuccess = { n, pw -> "রিস্টোর সফল: ${n.toString().toBengaliDigits()} নোট ও ${pw.toString().toBengaliDigits()} পাসওয়ার্ড যোগ/আপডেট হয়েছে" },
            backupRestoreFailed = "ভুল পাসওয়ার্ড অথবা ফাইলটি সঠিক ব্যাকআপ নয়",
            backupCloudTab = "ক্লাউড",
            cloudConnectTitle = "এনক্রিপ্টেড ক্লাউড ভল্ট ব্যাকআপ",
            cloudConnectDesc = "গুগল অ্যাকাউন্ট দিয়ে সাইন-ইন করলে আপনার নোট ও পাসওয়ার্ড AES-256 পাসওয়ার্ডে এনক্রিপ্ট হয়ে নিরাপদ ক্লাউড স্টোরেজে অটো ব্যাকআপ থাকবে।",
            cloudSignInButton = "গুগল দিয়ে সাইন-ইন করুন",
            cloudSignOutButton = "সাইন-আউট",
            cloudConnectedLabel = "সংযুক্ত অ্যাকাউন্ট",
            cloudAutoBackupTitle = "অটো ক্লাউড ব্যাকআপ",
            cloudAutoBackupDesc = "নোট বা পাসওয়ার্ড পরিবর্তন হলেই এনক্রিপ্টেড ব্যাকআপ আপলোড হবে",
            cloudPassphraseSavedBadge = "পাসওয়ার্ড এই ডিভাইসে সুরক্ষিত",
            cloudBackupNowButton = "এখনই ব্যাকআপ",
            cloudRestoreNowButton = "ক্লাউড থেকে রিস্টোর",
            cloudDeleteButton = "ক্লাউড ব্যাকআপ মুছুন",
            cloudNoBackupYet = "ক্লাউডে এখনো কোনো ব্যাকআপ সংরক্ষিত নেই",
            cloudLastBackupLabel = { time, n, pw -> "সর্বশেষ: $time • ${n.toString().toBengaliDigits()} নোট, ${pw.toString().toBengaliDigits()} পাসওয়ার্ড" },
            cloudBackupSuccess = "ক্লাউডে এনক্রিপ্টেড ব্যাকআপ সম্পন্ন হয়েছে",
            cloudAutoBackupSynced = "অটো ক্লাউড ব্যাকআপ সিঙ্ক হয়েছে",
            cloudBackupFailed = "ক্লাউড ব্যাকআপ ব্যর্থ হয়েছে — ইন্টারনেট যাচাই করুন",
            cloudRestoreEmpty = "এই অ্যাকাউন্টে কোনো ক্লাউড ব্যাকআপ পাওয়া যায়নি",
            cloudDeleteSuccess = "ক্লাউড ব্যাকআপ মুছে ফেলা হয়েছে",
            cloudDeleteFailed = "ক্লাউড ব্যাকআপ মোছা যায়নি",
            cloudSignInCancelled = "গুগল সাইন-ইন বাতিল করা হয়েছে",
            cloudSignInFailed = { err -> "সাইন-ইন ব্যর্থ: $err" },
            cloudStatusAutoOn = { time -> "অটো ক্লাউড ব্যাকআপ চালু • সর্বশেষ: $time" },
            cloudStatusConnected = "গুগল অ্যাকাউন্ট সংযুক্ত • ব্যাকআপের জন্য প্রস্তুত"
        ),
        themesTitle = "থিম ও ডিজাইন স্টুডিও",
        scannerStyleSection = "ফিঙ্গারপ্রিন্ট অ্যানিমেশন",
        scannerStyleSubtitle = "পছন্দের স্টাইল বেছে নিলে পুরো অ্যাপের আলো বদলে যাবে",
        clockStyleSection = "ক্লক স্টাইল",
        clockStyleName = { cs ->
            when (cs) {
                ClockStyle.DIGITAL_BOLD -> "বোল্ড ডিজিটাল"
                ClockStyle.STACKED_OLED -> "স্ট্যাকড OLED"
                ClockStyle.ANALOG_MINIMAL -> "অ্যানালগ ক্লাসিক"
            }
        },
        customMessageSection = "লক স্ক্রিন নাম বা বার্তা",
        customMessageHint = "যেমন: স্বাগতম বা জরুরি যোগাযোগ নম্বর",
        aodDimTitle = "AOD ডিম মোড",
        aodDimSubtitle = "রাতের জন্য শান্ত ওএলইডি ডার্ক লুক",
        particlesTitle = "ভাসমান কণা ও চার্জিং ইফেক্ট",
        particlesSubtitle = "ব্যাকগ্রাউন্ডে গ্লোয়িং পার্টিকেল ও চার্জিং রিং",
        opticalBoostTitle = "অপটিক্যাল লাইট বুস্ট",
        opticalBoostSubtitle = "আঙুল ধরলে স্ক্যানারের নিচে উজ্জ্বল আলো জ্বলবে",
        lockNotifToggleTitle = "লক স্ক্রিন নোটিফিকেশন কার্ড",
        lockNotifToggleSubtitle = "লক স্ক্রিনে সংক্ষিপ্ত স্ট্যাটাস কার্ড দেখান",
        lockShortcutsToggleTitle = "ফ্ল্যাশলাইট ও ক্যামেরা শর্টকাট",
        lockShortcutsToggleSubtitle = "লক স্ক্রিনের নিচের দুই কোণে দ্রুত বাটন",
        wallpaperSection = "লক স্ক্রিন ওয়ালপেপার",
        wallpaperSubtitle = "ডার্ক ওএলইডি ওয়ালপেপার অথবা আপনার গ্যালারির ছবি",
        customPhoto = "গ্যালারি ছবি",
        positionSection = "স্ক্যানারের আকার ও অবস্থান",
        scannerSizeLabel = "স্ক্যানার সাইজ",
        scannerPositionLabel = "নিচ থেকে উচ্চতা",
        livePreviewLabel = "লাইভ প্রিভিউ",
        settingsTitle = "নিরাপত্তা ও সেটিংস",
        sectionSecurity = "নিরাপত্তা",
        sectionFeedback = "অভিজ্ঞতা, সাউন্ড ও ভাষা",
        sectionAbout = "গুরুত্বপূর্ণ তথ্য",
        unlockModeTitle = "আনলক পদ্ধতি",
        easyHoldDesc = "রিং পূর্ণ হলেই খুলবে",
        secretBeatDesc = "নির্দিষ্ট পালসে ছাড়ুন",
        tapAndHoldDesc = "গোপন ট্যাপ, তারপর হোল্ড",
        secretBeatPickerLabel = "গোপন পালস নম্বর",
        secretTapPickerLabel = "হোল্ডের আগে গোপন ট্যাপ সংখ্যা",
        beatOption = { n -> "পালস ${n.toString().toBengaliDigits()}" },
        tapOption = { n -> "${n.toString().toBengaliDigits()} ট্যাপ" },
        holdDurationLabel = "স্ক্যান সময়কাল",
        backupPinTitle = "ব্যাকআপ ৪-সংখ্যার PIN",
        backupPinSubtitleSet = "SHA-256 এনক্রিপ্টেড PIN সক্রিয় আছে",
        backupPinSubtitleEmpty = "অতিরিক্ত সুরক্ষার জন্য একটি PIN সেট করুন",
        setPinAction = "PIN সেট",
        changePinAction = "পরিবর্তন",
        removePinAction = "মুছুন",
        recoverySetupTitle = "নিরাপত্তা প্রশ্ন (PIN রিসেট)",
        recoverySetupSubSet = "ভুলে গেলে উত্তর দিয়ে PIN রিসেট করা যাবে",
        recoverySetupSubEmpty = "PIN ভুলে গেলে পুনরুদ্ধারের জন্য সেট করুন",
        setupRecoveryAction = "সেট / পরিবর্তন",
        intruderSelfieTitle = "ইন্ট্রুডার সেলফি (সামনের ক্যামেরা)",
        intruderSelfieDesc = "পরপর ৩ বার ভুল চেষ্টায় নীরবে ছবি তুলে ভল্টে রাখবে",
        cameraPermissionNeeded = "ইন্ট্রুডার সেলফির জন্য ক্যামেরা অনুমতি প্রয়োজন",
        requirePinAfter3FailsTitle = "৩ বার ভুলে PIN বাধ্যতামূলক",
        requirePinAfter3FailsDesc = "পরপর ৩ বার ব্যর্থ হলে PIN ছাড়া খুলবে না",
        cooldown30sTitle = "৩০ সেকেন্ড কুলডাউন লক",
        cooldown30sDesc = "পরপর ৩ বার ভুল চেষ্টায় ৩০ সেকেন্ড অপেক্ষা করাবে",
        doubleTapLockTitle = "ডাবল-ট্যাপে দ্রুত লক",
        doubleTapLockDesc = "অ্যাপের খালি জায়গায় ডাবল-ট্যাপ করলেই লক হবে",
        wakeOverlay = WakeOverlayStrings(
            wakeOverlayTitle = "স্ক্রিন অন হলে ভার্চুয়াল লক (ঐচ্ছিক)",
            wakeOverlayDesc = "ফোনের স্ক্রিন জাগলে ওভারলে হিসেবে এই লক স্ক্রিন দেখাবে (সিস্টেম PIN/Pattern বাইপাস করে না)",
            wakeOverlayPermissionHint = "চালু করতে 'Display over other apps' অনুমতি দিন",
            wakeOverlayGrantButton = "অনুমতি দিন",
            wakeOverlayActiveBadge = "সার্ভিস চালু আছে",
            wakeOverlayNotifTitle = "ভার্চুয়াল স্ক্রিন লক সক্রিয়",
            wakeOverlayNotifText = "স্ক্রিন অন হলে ইন-ডিসপ্লে লক প্রস্তুত থাকবে",
            wakeOverlayNotifStop = "বন্ধ করুন"
        ),
        upgrades = UpgradeStrings(
            realBioTitle = "আসল বায়োমেট্রিক আনলক (ঐচ্ছিক)",
            realBioDesc = "লক স্ক্রিন ও ভল্ট খুলতে ফোনের আসল ফিঙ্গারপ্রিন্ট/ফেস সেন্সর ব্যবহার করুন",
            realBioUnavailable = "এই ডিভাইসে সক্রিয় বায়োমেট্রিক সেন্সর পাওয়া যায়নি",
            realBioButton = "আসল ফিঙ্গারপ্রিন্ট",
            realBioPromptTitle = "ফিঙ্গারপ্রিন্ট দিয়ে আনলক",
            realBioPromptSubtitle = "ভল্ট ও অ্যাপ খুলতে আপনার আঙুল স্ক্যান করুন",
            decoyPinTitle = "ডিকয় (নকল) ভল্ট PIN",
            decoyPinSubSet = "ডিকয় PIN দিলে আলাদা একটি খালি ভল্ট খুলবে",
            decoyPinSubEmpty = "জরুরি পরিস্থিতিতে আসল ডেটা লুকিয়ে আলাদা ভল্ট খোলার PIN দিন",
            decoyPinSetAction = "ডিকয় PIN সেট",
            decoyPinSameError = "আসল PIN ও ডিকয় PIN এক হতে পারবে না",
            decoyPinSavedToast = "ডিকয় ভল্ট PIN সংরক্ষিত হয়েছে",
            decoyPinRemovedToast = "ডিকয় ভল্ট PIN মুছে ফেলা হয়েছে",
            decoyNeedMainPinFirst = "আগে আসল ব্যাকআপ PIN সেট করুন",
            vaultTabFiles = "ফাইল",
            vaultAddVideo = "ভিডিও",
            vaultAddDocument = "ডকুমেন্ট",
            vaultEmptyFilesTitle = "কোনো গোপন ভিডিও বা ডকুমেন্ট নেই",
            vaultEmptyFilesSubtitle = "সিস্টেম পিকার থেকে নিরাপদে ভিডিও বা PDF যোগ করুন",
            vaultFileSavedToast = "ফাইল ভল্টে সংরক্ষিত হয়েছে",
            vaultFileDeletedToast = "ফাইল মুছে ফেলা হয়েছে",
            vaultFileOpenError = "এই ফাইলটি খোলার অ্যাপ পাওয়া যায়নি",
            pwdGenTitle = "শক্তিশালী পাসওয়ার্ড জেনারেটর",
            pwdGenButton = "নতুন তৈরি",
            pwdGenLength = { len -> "দৈর্ঘ্য: ${len.toString().toBengaliDigits()}" },
            pwdStrengthLabel = { score ->
                when (score) {
                    0, 1 -> "দুর্বল"
                    2 -> "মাঝারি"
                    3 -> "ভালো"
                    else -> "খুব শক্তিশালী"
                }
            },
            copiedAutoClearToast = "কপি হয়েছে • ৩০ সেকেন্ড পরে ক্লিপবোর্ড মুছে যাবে",
            clipboardClearedToast = "নিরাপত্তার জন্য ক্লিপবোর্ড মুছে ফেলা হয়েছে",
            scannerShapeSection = "স্ক্যানারের নকশা",
            scannerShapeName = { shape ->
                when (shape) {
                    ScannerShape.CLASSIC_RIDGE -> "ক্লাসিক রিজ"
                    ScannerShape.HEX_GRID -> "হেক্স গ্রিড"
                    ScannerShape.IRIS_RING -> "আইরিস রিং"
                }
            },
            quickMuteContentDesc = "দ্রুত মিউট টগল",
            quickMuteOnToast = "ভাইব্রেট/মিউট মোড চালু",
            quickMuteOffToast = "রিং মোড চালু",
            quickMuteDndHint = "সাইলেন্ট মোডের জন্য DND অনুমতি প্রয়োজন",
            qsTileTitle = "কুইক সেটিংস টাইল",
            qsTileDesc = "নোটিফিকেশন প্যানেল থেকে 'Edit' চেপে ফিঙ্গারপ্রিন্ট লক টাইলটি যোগ করুন এবং যেকোনো জায়গা থেকে ১ ট্যাপে লক করুন।"
        ),
        vibrationTitle = "ভাইব্রেশন ফিডব্যাক",
        vibrationStrengthLabel = "ভাইব্রেশন তীব্রতা",
        hapticSim = HapticSimStrings(
            hapticPatternLabel = "হ্যাপটিক ভাইব্রেশন প্যাটার্ন",
            hapticPatternName = { p ->
                when (p) {
                    HapticPattern.ULTRASONIC -> "আল্ট্রাসনিক"
                    HapticPattern.HEARTBEAT -> "হার্টবিট"
                    HapticPattern.RAMP_UP -> "র‌্যাম্প-আপ"
                    HapticPattern.RIPPLE -> "রিপল"
                    HapticPattern.TACTILE_CLICK -> "ক্লিক"
                    HapticPattern.CUSTOM_PULSE -> "কাস্টম"
                }
            },
            hapticPatternDesc = { p ->
                when (p) {
                    HapticPattern.ULTRASONIC -> "ডাবল মাইক্রো-পালস স্ক্যানার অনুভূতি"
                    HapticPattern.HEARTBEAT -> "ছন্দময় জোড়া ধাক্কার স্পন্দন"
                    HapticPattern.RAMP_UP -> "হালকা থেকে তীব্র ক্রমবর্ধমান কম্পন"
                    HapticPattern.RIPPLE -> "তিন ধাপের মৃদু তরঙ্গ প্রতিধ্বনি"
                    HapticPattern.TACTILE_CLICK -> "ধারালো সিঙ্গেল মেকানিক্যাল ক্লিক"
                    HapticPattern.CUSTOM_PULSE -> "নিজের মতো পালস সংখ্যা ও সময় সাজান"
                }
            },
            customHapticPulsesLabel = "পালস সংখ্যা",
            customHapticDurationLabel = "পালস স্থায়িত্ব",
            customHapticGapLabel = "পালস বিরতি",
            previewHapticButton = "টেস্ট করুন",
            biometricHudToggleTitle = "সিমুলেটেড বায়োমেট্রিক HUD",
            biometricHudToggleDesc = "স্ক্যানের সময় ধাপ, শতাংশ ও হ্যাপটিক তরঙ্গ দেখায়",
            simBadgeLabel = "ভার্চুয়াল সিমুলেশন",
            simStageOptical = "অপটিক্যাল ইমেজ ক্যাপচার...",
            simStageRidge = "রিজ প্যাটার্ন ম্যাপিং...",
            simStageMinutiae = "মিনুটিয়া পয়েন্ট যাচাই...",
            simStageMatch = "ভার্চুয়াল ম্যাচ নিশ্চিত!",
            simRidgesCount = { count -> "রিজ ম্যাচ: ${count.toString().toBengaliDigits()}/৪৮" }
        ),
        soundTitle = "স্ক্যান সাউন্ড ইফেক্ট",
        soundVolumeLabel = "সাউন্ড ভলিউম",
        soundPresetLabel = "সাউন্ড প্রিসেট",
        soundPresetName = { p ->
            when (p) {
                ScanSoundPreset.SCIFI -> "সাই-ফাই"
                ScanSoundPreset.GLASS -> "গ্লাস"
                ScanSoundPreset.PULSE -> "পালস"
            }
        },
        showDateBatteryTitle = "তারিখ ও ব্যাটারি দেখান",
        languageTitle = "অ্যাপের ভাষা",
        aboutDisclaimerTitle = "ভার্চুয়াল ইন-ডিসপ্লে লক সম্পর্কে",
        aboutDisclaimerBody = "যেসব ফোনে ফিজিক্যাল ইন-ডিসপ্লে ফিঙ্গারপ্রিন্ট সেন্সর নেই, সেগুলোর জন্য এটি অপটিক্যাল লাইট বুস্ট, ফ্ল্যাশলাইট ও ক্যামেরা শর্টকাট, গোপন পালস ও ট্যাপ+হোল্ড কম্বিনেশন, ৩০ সেকেন্ড কুলডাউন, ইন্ট্রুডার সেলফি এবং AES-256 এনক্রিপ্টেড প্রাইভেট ভল্ট প্রদান করে।",
        welcomeTitle = "স্বাগতম! আপনার নতুন স্ক্রিন লক",
        welcomeBody = "ফিঙ্গারপ্রিন্ট সেন্সর ছাড়াই পান অপটিক্যাল ইন-ডিসপ্লে লক স্ক্রিন, সিক্রেট কম্বিনেশন ও প্রাইভেট ভল্ট।",
        welcomeFeature1 = "অপটিক্যাল লাইট বুস্ট, ৩টি ক্লক স্টাইল ও সাউন্ড প্রিসেট",
        welcomeFeature2 = "ইন্ট্রুডার সেলফি, ৩০ সেকেন্ড কুলডাউন ও PIN রিকভারি",
        welcomeFeature3 = "এনক্রিপ্টেড নোট, পাসওয়ার্ড কার্ড ও গোপন ছবির ভল্ট",
        welcomeSetPin = "PIN সেট করে শুরু করুন",
        welcomeStart = "এখনই দেখুন",
        scannerName = { style ->
            when (style) {
                ScannerStyle.CYBER_CYAN -> "সাইবার নীল"
                ScannerStyle.SOLAR_GOLD -> "সোনালী আভা"
                ScannerStyle.EMERALD_PULSE -> "সবুজ স্পন্দন"
                ScannerStyle.COSMIC_VIOLET -> "নীহারিকা বেগুনি"
            }
        },
        scannerDesc = { style ->
            when (style) {
                ScannerStyle.CYBER_CYAN -> "লেজার সুইপ ও নিয়ন রিপল"
                ScannerStyle.SOLAR_GOLD -> "ঘূর্ণায়মান সোনালী কণা"
                ScannerStyle.EMERALD_PULSE -> "সোনার ক্রসহেয়ার তরঙ্গ"
                ScannerStyle.COSMIC_VIOLET -> "অরোরা ডুয়াল-টোন ভর্টেক্স"
            }
        },
        wallpaperName = { wp ->
            when (wp) {
                WallpaperOption.AURORA -> "অরোরা"
                WallpaperOption.CYBER -> "সাইবার"
                WallpaperOption.NEBULA -> "নীহারিকা"
                WallpaperOption.EMERALD -> "এমেরাল্ড"
                WallpaperOption.CUSTOM -> "নিজস্ব"
            }
        },
        modeName = { mode ->
            when (mode) {
                UnlockMode.EASY_HOLD -> "সহজ হোল্ড"
                UnlockMode.SECRET_BEAT -> "গোপন পালস"
                UnlockMode.TAP_AND_HOLD -> "ট্যাপ + হোল্ড"
            }
        },
        formatDigits = { s -> s.toBengaliDigits() },
        formatTime = { ms -> SimpleDateFormat("hh:mm", Locale.US).format(Date(ms)).toBengaliDigits() },
        formatHour = { ms -> SimpleDateFormat("hh", Locale.US).format(Date(ms)).toBengaliDigits() },
        formatMinute = { ms -> SimpleDateFormat("mm", Locale.US).format(Date(ms)).toBengaliDigits() },
        formatDate = { ms ->
            val cal = Calendar.getInstance().apply { timeInMillis = ms }
            "${bnDays[cal.get(Calendar.DAY_OF_WEEK) - 1]}, ${cal.get(Calendar.DAY_OF_MONTH).toString().toBengaliDigits()} ${bnMonths[cal.get(Calendar.MONTH)]}"
        },
        formatLogTime = { ms -> SimpleDateFormat("hh:mm a • dd/MM", Locale.US).format(Date(ms)).toBengaliDigits() },
        formatSeconds = { s -> "${String.format(Locale.US, "%.1f", s).toBengaliDigits()} সে." },
        formatPercent = { v -> "${(v * 100).toInt().toString().toBengaliDigits()}%" },
        formatMillis = { ms -> "${ms.toString().toBengaliDigits()} মি.সে." }
    )

    AppLanguage.ENGLISH -> UiStrings(
        appTitle = "Fingerprint Lock",
        appSubtitle = "Virtual In-Display Scanner",
        tabHome = "Home",
        tabVault = "Vault",
        tabThemes = "Themes",
        tabSettings = "Settings",
        hwNoSensor = "No screen sensor • Virtual lock active",
        hwHasSensor = "Sensor detected • Virtual screen mode on",
        heroActiveTitle = "Screen Lock Active",
        heroPausedTitle = "Screen Lock Paused",
        heroSubtitle = "Flagship in-display fingerprint animations with secret hold timing",
        lockNowButton = "Lock Now",
        doubleTapTip = "Double-tap empty space to lock",
        enableLockLabel = "Lock Enabled",
        autoLockLabel = "Auto-Lock on Return",
        modeLabel = "Unlock Mode",
        pinStatusLabel = "Backup PIN",
        pinConfigured = "Configured",
        pinNotSet = "Not set",
        quickSetupPin = "Set PIN",
        openVaultLabel = "Private Vault",
        vaultCounts = { n, pw, ph -> "$n notes • $pw passwords • $ph photos" },
        intruderAlertBanner = { c -> "$c intruder capture(s) detected — tap to inspect" },
        recentActivityTitle = "Recent Unlock Activity",
        clearLog = "Clear",
        noActivityTitle = "No scan logs yet",
        noActivitySubtitle = "Test your lock screen to see timestamped unlock history here",
        logFingerprintOk = "Fingerprint unlocked",
        logFingerprintFail = "Failed scan attempt",
        logPinOk = "Unlocked with PIN",
        logPinFail = "Wrong PIN attempt",
        detailEarlyRelease = "Released too early",
        detailWrongBeat = "Wrong pulse timing",
        detailWrongCombo = "Wrong tap combo",
        detailCooldown = "Cooldown & alert",
        detailVerified = "Verified",
        lockHintHold = "Press & hold to unlock",
        lockHintTapHold = "Secret tap combo, then hold",
        lockScanning = "Scanning fingerprint...",
        lockSuccess = "Verified! Unlocking...",
        lockFailed = "Fingerprint not recognized",
        lockFailedTooEarly = "Hold a little longer",
        lockFailedWrongCombo = "Wrong tap combination — try again",
        lockPinRequired = "Too many attempts • Enter PIN",
        lockCooldownTitle = "Security Cooldown Active",
        lockCooldownSubtitle = { sec -> "Try again in $sec seconds" },
        lockUsePin = "Unlock with PIN",
        lockBackToScan = "Back to scanner",
        lockCharging = "Charging",
        lockNoPinHint = "You can set a backup PIN in Settings",
        lockAttemptsLeft = { left -> "Attempts left: $left" },
        aodModeToggle = "AOD Dim",
        torchContentDesc = "Flashlight",
        cameraContentDesc = "Camera",
        torchUnavailableToast = "Flashlight not available on this device",
        lockNotifProtected = "Virtual in-display lock armed",
        lockNotifVaultSummary = { n, pw -> "$n encrypted notes & $pw passwords in Vault" },
        lockNotifIntruderWarn = { c -> "Alert: $c intruder photo(s) captured" },
        pinEnterTitle = "Enter your 4-digit PIN",
        pinCreateTitle = "Create a 4-digit PIN",
        pinConfirmTitle = "Confirm your PIN",
        pinWrongError = "Incorrect PIN — try again",
        pinMismatchError = "PINs did not match — restart",
        pinSavedToast = "Backup PIN saved",
        pinRemovedToast = "Backup PIN removed",
        forgotPinButton = "Forgot PIN?",
        recoveryDialogTitle = "Security Recovery Check",
        recoveryAnswerHint = "Enter your secret answer",
        recoveryWrongAnswer = "Incorrect answer — try again",
        recoverySavedToast = "Security recovery question saved",
        recoveryQuestions = listOf(
            "What was the name of your first school?",
            "What was your childhood nickname?",
            "What city were you born in?"
        ),
        cancel = "Cancel",
        save = "Save",
        delete = "Delete",
        copy = "Copy",
        copiedToast = "Copied to clipboard",
        verifyAction = "Verify",
        vaultTitle = "Private Vault",
        vaultSubtitle = "AES-256 notes, passwords, photos & intruder alerts",
        vaultTabNotes = "Notes",
        vaultTabPasswords = "Passwords",
        vaultTabPhotos = "Photos",
        vaultTabIntruders = "Alerts",
        vaultSearchHint = "Search notes...",
        vaultCategoryAll = "All",
        categoryName = { c ->
            when (c) {
                NoteCategory.PERSONAL -> "Personal"
                NoteCategory.FINANCE -> "Finance"
                NoteCategory.WORK -> "Work"
                NoteCategory.OTHER -> "Other"
            }
        },
        vaultAddNote = "New Note",
        vaultEditNote = "Edit Note",
        vaultAddPassword = "New Password",
        vaultEditPassword = "Edit Password",
        vaultServiceHint = "Service (e.g., Gmail / Bank)",
        vaultUsernameHint = "Username / Email / Phone",
        vaultSecretHint = "Password / PIN",
        vaultAddPhoto = "Add Photo",
        vaultNoteTitleHint = "Title (e.g., Diary / Code)",
        vaultNoteContentHint = "Write your private content here...",
        vaultEmptyNotesTitle = "No secret notes yet",
        vaultEmptyNotesSubtitle = "Tap below to store AES-256 encrypted notes",
        vaultEmptyPasswordsTitle = "No password cards yet",
        vaultEmptyPasswordsSubtitle = "Store login credentials safely inside Vault",
        vaultEmptyPhotosTitle = "No secret photos yet",
        vaultEmptyPhotosSubtitle = "Import personal photos safely into private storage",
        vaultEmptyIntrudersTitle = "No intruder captures",
        vaultEmptyIntrudersSubtitle = "Enable Intruder Selfie in Settings to snap 3rd fail",
        vaultPhotoSavedToast = "Photo secured in vault",
        vaultPhotoDeletedToast = "Photo removed from vault",
        vaultIntruderDeletedToast = "Intruder photo deleted",
        vaultNoteSavedToast = "Secret note saved",
        vaultNoteDeletedToast = "Secret note deleted",
        vaultPasswordSavedToast = "Password card saved",
        vaultPasswordDeletedToast = "Password card deleted",
        vaultQuickLock = "Lock",
        backupCloud = BackupCloudStrings(
            backupSectionTitle = "Encrypted Backup & Restore",
            backupSubtitle = "Export & restore notes and passwords as a portable encrypted file",
            backupActionOpen = "Backup / Restore",
            backupExportTab = "Export",
            backupRestoreTab = "Restore",
            backupSummary = { n, pw -> "Current vault: $n notes • $pw passwords" },
            backupExportHint = "Choose a backup password. You will need it to restore this .fpvault file later.",
            backupRestoreHint = "Enter the backup password and select your .fpvault file. Existing items are kept and merged.",
            backupPassphraseHint = "Backup password (min 4 chars)",
            backupConfirmPassphraseHint = "Confirm password",
            backupPassphraseShortError = "Use at least 4 characters",
            backupPassphraseMismatchError = "Passwords do not match",
            backupExportButton = "Export Encrypted File",
            backupRestoreButton = "Choose File & Restore",
            backupExportSuccess = "Encrypted backup saved successfully",
            backupExportFailed = "Could not export backup — please try again",
            backupRestoreSuccess = { n, pw -> "Restored: $n notes & $pw passwords merged" },
            backupRestoreFailed = "Wrong password or invalid backup file",
            backupCloudTab = "Cloud",
            cloudConnectTitle = "Encrypted Cloud Vault Backup",
            cloudConnectDesc = "Sign in with Google to automatically back up your notes and passwords as zero-knowledge AES-256 encrypted snapshots.",
            cloudSignInButton = "Sign in with Google",
            cloudSignOutButton = "Sign out",
            cloudConnectedLabel = "Connected account",
            cloudAutoBackupTitle = "Auto Cloud Backup",
            cloudAutoBackupDesc = "Automatically sync encrypted backup whenever notes or passwords change",
            cloudPassphraseSavedBadge = "Password saved securely on device",
            cloudBackupNowButton = "Back Up Now",
            cloudRestoreNowButton = "Restore from Cloud",
            cloudDeleteButton = "Delete Cloud Backup",
            cloudNoBackupYet = "No cloud backup saved yet",
            cloudLastBackupLabel = { time, n, pw -> "Last: $time • $n notes, $pw passwords" },
            cloudBackupSuccess = "Encrypted backup uploaded to cloud",
            cloudAutoBackupSynced = "Auto cloud backup synced",
            cloudBackupFailed = "Cloud backup failed — check your connection",
            cloudRestoreEmpty = "No cloud backup found for this account",
            cloudDeleteSuccess = "Cloud backup deleted",
            cloudDeleteFailed = "Could not delete cloud backup",
            cloudSignInCancelled = "Google Sign-In was cancelled",
            cloudSignInFailed = { err -> "Sign-in failed: $err" },
            cloudStatusAutoOn = { time -> "Auto cloud backup on • Last: $time" },
            cloudStatusConnected = "Google account connected • Ready to back up"
        ),
        themesTitle = "Themes & Studio",
        scannerStyleSection = "Fingerprint Animations",
        scannerStyleSubtitle = "Accent colors update live across the entire app",
        clockStyleSection = "Clock Style",
        clockStyleName = { cs ->
            when (cs) {
                ClockStyle.DIGITAL_BOLD -> "Bold Digital"
                ClockStyle.STACKED_OLED -> "Stacked OLED"
                ClockStyle.ANALOG_MINIMAL -> "Minimal Analog"
            }
        },
        customMessageSection = "Owner Name or Message",
        customMessageHint = "e.g., Welcome or emergency contact",
        aodDimTitle = "AOD Dim Mode",
        aodDimSubtitle = "Low-glow dark mode ideal for night viewing",
        particlesTitle = "Particles & Charging Ring",
        particlesSubtitle = "Ambient floating sparks & live charging aura",
        opticalBoostTitle = "Optical Light Boost",
        opticalBoostSubtitle = "Brightens screen beneath scanner while holding",
        lockNotifToggleTitle = "Lock Screen Notification Card",
        lockNotifToggleSubtitle = "Shows subtle live security summary card",
        lockShortcutsToggleTitle = "Flashlight & Camera Shortcuts",
        lockShortcutsToggleSubtitle = "Quick action circles on bottom corners",
        wallpaperSection = "Lock Screen Wallpaper",
        wallpaperSubtitle = "Deep OLED artwork or pick any photo from your gallery",
        customPhoto = "Gallery Photo",
        positionSection = "Scanner Size & Position",
        scannerSizeLabel = "Scanner Size",
        scannerPositionLabel = "Height from Bottom",
        livePreviewLabel = "Live Preview",
        settingsTitle = "Security & Settings",
        sectionSecurity = "Security",
        sectionFeedback = "Experience, Sound & Language",
        sectionAbout = "Good to Know",
        unlockModeTitle = "Unlock Method",
        easyHoldDesc = "Hold until ring fills",
        secretBeatDesc = "Release on secret pulse",
        tapAndHoldDesc = "Secret taps before hold",
        secretBeatPickerLabel = "Secret Pulse Target",
        secretTapPickerLabel = "Secret Taps Before Hold",
        beatOption = { n -> "Pulse $n" },
        tapOption = { n -> if (n == 1) "1 Tap" else "$n Taps" },
        holdDurationLabel = "Scan Duration",
        backupPinTitle = "Backup 4-Digit PIN",
        backupPinSubtitleSet = "Protected with salted SHA-256 hash",
        backupPinSubtitleEmpty = "Add a PIN for stronger backup security",
        setPinAction = "Set PIN",
        changePinAction = "Change",
        removePinAction = "Remove",
        recoverySetupTitle = "Security Question (PIN Reset)",
        recoverySetupSubSet = "Allows resetting a forgotten PIN safely",
        recoverySetupSubEmpty = "Set a question in case you forget your PIN",
        setupRecoveryAction = "Set / Change",
        intruderSelfieTitle = "Intruder Selfie (Front Camera)",
        intruderSelfieDesc = "Captures front photo after 3 wrong unlock attempts",
        cameraPermissionNeeded = "Camera permission is required for Intruder Selfie",
        requirePinAfter3FailsTitle = "Require PIN after 3 fails",
        requirePinAfter3FailsDesc = "Locks scanner after 3 consecutive failed attempts",
        cooldown30sTitle = "30s Cooldown Lockout",
        cooldown30sDesc = "Locks screen for 30 seconds after 3 wrong tries",
        doubleTapLockTitle = "Double-tap to lock",
        doubleTapLockDesc = "Double-tap empty space anywhere to lock instantly",
        wakeOverlay = WakeOverlayStrings(
            wakeOverlayTitle = "Show on Screen Wake (Optional)",
            wakeOverlayDesc = "Displays this virtual lock overlay when the screen wakes (does not replace system PIN/Pattern)",
            wakeOverlayPermissionHint = "Grant 'Display over other apps' permission to enable",
            wakeOverlayGrantButton = "Grant Permission",
            wakeOverlayActiveBadge = "Service active",
            wakeOverlayNotifTitle = "Virtual Screen Lock Active",
            wakeOverlayNotifText = "In-display lock overlay is ready when the screen wakes",
            wakeOverlayNotifStop = "Stop"
        ),
        upgrades = UpgradeStrings(
            realBioTitle = "Real Biometric Unlock (Optional)",
            realBioDesc = "Use your device's hardware fingerprint or face prompt to unlock app & vault",
            realBioUnavailable = "No active biometric sensor enrolled on this device",
            realBioButton = "Biometric",
            realBioPromptTitle = "Biometric Unlock",
            realBioPromptSubtitle = "Verify your identity to unlock the app and vault",
            decoyPinTitle = "Decoy Vault PIN",
            decoyPinSubSet = "Entering the decoy PIN opens a separate fake vault",
            decoyPinSubEmpty = "Set a separate PIN to open an isolated decoy vault",
            decoyPinSetAction = "Set Decoy",
            decoyPinSameError = "Decoy PIN must differ from your real PIN",
            decoyPinSavedToast = "Decoy Vault PIN saved",
            decoyPinRemovedToast = "Decoy Vault PIN removed",
            decoyNeedMainPinFirst = "Set your main backup PIN first",
            vaultTabFiles = "Files",
            vaultAddVideo = "Video",
            vaultAddDocument = "Document",
            vaultEmptyFilesTitle = "No hidden videos or documents",
            vaultEmptyFilesSubtitle = "Safely import videos or PDFs using the system picker",
            vaultFileSavedToast = "File saved to vault",
            vaultFileDeletedToast = "File deleted",
            vaultFileOpenError = "No app found to open this file",
            pwdGenTitle = "Strong Password Generator",
            pwdGenButton = "Generate",
            pwdGenLength = { len -> "Length: $len" },
            pwdStrengthLabel = { score ->
                when (score) {
                    0, 1 -> "Weak"
                    2 -> "Fair"
                    3 -> "Good"
                    else -> "Strong"
                }
            },
            copiedAutoClearToast = "Copied • Clipboard clears in 30s",
            clipboardClearedToast = "Clipboard cleared for security",
            scannerShapeSection = "Scanner Geometry",
            scannerShapeName = { shape ->
                when (shape) {
                    ScannerShape.CLASSIC_RIDGE -> "Classic Ridge"
                    ScannerShape.HEX_GRID -> "Hex Grid"
                    ScannerShape.IRIS_RING -> "Iris Ring"
                }
            },
            quickMuteContentDesc = "Quick mute toggle",
            quickMuteOnToast = "Vibrate mode enabled",
            quickMuteOffToast = "Ring mode enabled",
            quickMuteDndHint = "Grant Do Not Disturb access for full silent mode",
            qsTileTitle = "Quick Settings Tile",
            qsTileDesc = "Edit your notification shade tiles to add the Fingerprint Lock tile for 1-tap locking from anywhere."
        ),
        vibrationTitle = "Haptic Vibration",
        vibrationStrengthLabel = "Vibration Intensity",
        hapticSim = HapticSimStrings(
            hapticPatternLabel = "Haptic Vibration Pattern",
            hapticPatternName = { p ->
                when (p) {
                    HapticPattern.ULTRASONIC -> "Ultrasonic"
                    HapticPattern.HEARTBEAT -> "Heartbeat"
                    HapticPattern.RAMP_UP -> "Ramp Up"
                    HapticPattern.RIPPLE -> "Ripple"
                    HapticPattern.TACTILE_CLICK -> "Click"
                    HapticPattern.CUSTOM_PULSE -> "Custom"
                }
            },
            hapticPatternDesc = { p ->
                when (p) {
                    HapticPattern.ULTRASONIC -> "Crisp dual micro-pulse ultrasonic feel"
                    HapticPattern.HEARTBEAT -> "Rhythmic lub-dub double thump"
                    HapticPattern.RAMP_UP -> "Escalating wave from soft to firm"
                    HapticPattern.RIPPLE -> "Decaying triple acoustic echo"
                    HapticPattern.TACTILE_CLICK -> "Sharp single mechanical detent"
                    HapticPattern.CUSTOM_PULSE -> "Tune pulse count, length, and gap"
                }
            },
            customHapticPulsesLabel = "Pulse Count",
            customHapticDurationLabel = "Pulse Duration",
            customHapticGapLabel = "Pulse Gap",
            previewHapticButton = "Preview",
            biometricHudToggleTitle = "Simulated Biometric HUD",
            biometricHudToggleDesc = "Shows stage readout, progress & live waveform during scan",
            simBadgeLabel = "SIMULATED",
            simStageOptical = "Optical capture...",
            simStageRidge = "Mapping ridges...",
            simStageMinutiae = "Verifying minutiae...",
            simStageMatch = "Simulated match!",
            simRidgesCount = { count -> "Ridges: $count/48" }
        ),
        soundTitle = "Scan Sound Effects",
        soundVolumeLabel = "Sound Volume",
        soundPresetLabel = "Sound Preset",
        soundPresetName = { p ->
            when (p) {
                ScanSoundPreset.SCIFI -> "Sci-Fi"
                ScanSoundPreset.GLASS -> "Glass"
                ScanSoundPreset.PULSE -> "Pulse"
            }
        },
        showDateBatteryTitle = "Show Date & Battery",
        languageTitle = "App Language",
        aboutDisclaimerTitle = "About Virtual In-Display Lock",
        aboutDisclaimerBody = "Designed for phones without hardware in-display scanners. Combines optical light boost, flashlight & camera shortcuts, secret pulse or tap+hold combos, 30s cooldown, intruder selfie capture, PIN recovery, and an AES-256 encrypted vault.",
        welcomeTitle = "Welcome to Screen Fingerprint Lock",
        welcomeBody = "Optical in-display lock screen, secret combos, and encrypted vault on any phone.",
        welcomeFeature1 = "Optical light boost, 3 clock styles & sound presets",
        welcomeFeature2 = "Intruder selfie, 30s cooldown & PIN recovery",
        welcomeFeature3 = "Encrypted notes, password cards & private photos",
        welcomeSetPin = "Set Backup PIN",
        welcomeStart = "Explore App",
        scannerName = { style ->
            when (style) {
                ScannerStyle.CYBER_CYAN -> "Cyber Cyan"
                ScannerStyle.SOLAR_GOLD -> "Solar Gold"
                ScannerStyle.EMERALD_PULSE -> "Emerald Pulse"
                ScannerStyle.COSMIC_VIOLET -> "Cosmic Violet"
            }
        },
        scannerDesc = { style ->
            when (style) {
                ScannerStyle.CYBER_CYAN -> "Laser sweep & neon ripples"
                ScannerStyle.SOLAR_GOLD -> "Orbiting amber particles"
                ScannerStyle.EMERALD_PULSE -> "Sonar crosshair waves"
                ScannerStyle.COSMIC_VIOLET -> "Aurora dual-tone vortex"
            }
        },
        wallpaperName = { wp ->
            when (wp) {
                WallpaperOption.AURORA -> "Aurora"
                WallpaperOption.CYBER -> "Cyber"
                WallpaperOption.NEBULA -> "Nebula"
                WallpaperOption.EMERALD -> "Emerald"
                WallpaperOption.CUSTOM -> "Custom"
            }
        },
        modeName = { mode ->
            when (mode) {
                UnlockMode.EASY_HOLD -> "Easy Hold"
                UnlockMode.SECRET_BEAT -> "Secret Beat"
                UnlockMode.TAP_AND_HOLD -> "Tap + Hold"
            }
        },
        formatDigits = { s -> s },
        formatTime = { ms -> SimpleDateFormat("hh:mm", Locale.US).format(Date(ms)) },
        formatHour = { ms -> SimpleDateFormat("hh", Locale.US).format(Date(ms)) },
        formatMinute = { ms -> SimpleDateFormat("mm", Locale.US).format(Date(ms)) },
        formatDate = { ms -> SimpleDateFormat("EEEE, d MMMM", Locale.US).format(Date(ms)) },
        formatLogTime = { ms -> SimpleDateFormat("hh:mm a • dd MMM", Locale.US).format(Date(ms)) },
        formatSeconds = { s -> "${String.format(Locale.US, "%.1f", s)}s" },
        formatPercent = { v -> "${(v * 100).toInt()}%" },
        formatMillis = { ms -> "$ms ms" }
    )
}
