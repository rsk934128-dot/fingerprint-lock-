package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.data.CloudVaultBackup
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ObsidianContainer
import com.example.ui.theme.ObsidianContainerHigh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SuccessEmerald
import com.example.util.UiStrings
import com.example.util.onGoogleSignInClicked
import com.example.util.signOutWithCleanup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultBackupDialog(
    noteCount: Int,
    passwordCount: Int,
    isBusy: Boolean,
    isCloudSyncing: Boolean,
    cloudUserEmail: String?,
    cloudUserDisplayName: String?,
    cloudBackupMeta: CloudVaultBackup?,
    autoCloudBackupEnabled: Boolean,
    hasSavedCloudPassphrase: Boolean,
    lastCloudBackupMillis: Long,
    strings: UiStrings,
    onDismiss: () -> Unit,
    onBeforeSignOut: () -> Unit,
    onShowMessage: (String) -> Unit,
    onToggleAutoCloud: (enabled: Boolean, passphrase: String?) -> Unit,
    onCloudBackupNow: (passphrase: String?) -> Unit,
    onCloudRestoreNow: (passphrase: String?) -> Unit,
    onCloudDeleteBackup: () -> Unit,
    onExport: (targetUri: Uri, passphrase: String) -> Unit,
    onRestore: (sourceUri: Uri, passphrase: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var mode by remember { mutableIntStateOf(0) } // 0 = Cloud, 1 = Export File, 2 = Restore File
    var passphrase by remember { mutableStateOf("") }
    var confirmPassphrase by remember { mutableStateOf("") }
    var showPassphrase by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val latestPassphrase by rememberUpdatedState(passphrase)
    val latestOnExport by rememberUpdatedState(onExport)
    val latestOnRestore by rememberUpdatedState(onRestore)

    val isSignedIn = !cloudUserEmail.isNullOrBlank() || !cloudUserDisplayName.isNullOrBlank()

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            latestOnExport(uri, latestPassphrase)
        }
    }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            latestOnRestore(uri, latestPassphrase)
        }
    }

    Dialog(
        onDismissRequest = { if (!isBusy && !isSigningIn) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ObsidianContainer,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (mode == 0) Icons.Filled.Cloud else Icons.Filled.EnhancedEncryption,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.backupSectionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.backupSummary(noteCount, passwordCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // 3-tab Mode Switcher: Cloud | Export | Restore
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianContainerHigh)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BackupModeTab(
                        label = strings.backupCloudTab,
                        icon = Icons.Filled.Cloud,
                        selected = mode == 0,
                        enabled = !isBusy && !isSigningIn,
                        testTag = "backup_mode_cloud",
                        modifier = Modifier.weight(1f)
                    ) {
                        mode = 0
                        errorMessage = null
                    }
                    BackupModeTab(
                        label = strings.backupExportTab,
                        icon = Icons.Filled.CloudUpload,
                        selected = mode == 1,
                        enabled = !isBusy && !isSigningIn,
                        testTag = "backup_mode_export",
                        modifier = Modifier.weight(1f)
                    ) {
                        mode = 1
                        errorMessage = null
                    }
                    BackupModeTab(
                        label = strings.backupRestoreTab,
                        icon = Icons.Filled.CloudDownload,
                        selected = mode == 2,
                        enabled = !isBusy && !isSigningIn,
                        testTag = "backup_mode_restore",
                        modifier = Modifier.weight(1f)
                    ) {
                        mode = 2
                        errorMessage = null
                    }
                }

                if (mode == 0) {
                    // --- CLOUD AUTO BACKUP & RESTORE ---
                    if (!isSignedIn) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ObsidianContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = strings.cloudConnectTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.cloudConnectDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        isSigningIn = true
                                        errorMessage = null
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                isSigningIn = false
                                            },
                                            onAuthError = { msg ->
                                                isSigningIn = false
                                                errorMessage = strings.cloudSignInFailed(msg)
                                            },
                                            scope = scope,
                                            onAuthCancelled = {
                                                isSigningIn = false
                                                onShowMessage(strings.cloudSignInCancelled)
                                            }
                                        )
                                    },
                                    enabled = !isSigningIn,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("cloud_google_signin_button")
                                ) {
                                    if (isSigningIn) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.AccountCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.cloudSignInButton)
                                    }
                                }
                            }
                        }
                    } else {
                        // Signed-in account card
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(SuccessEmerald.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDone,
                                        contentDescription = null,
                                        tint = SuccessEmerald,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cloudUserDisplayName?.takeIf { it.isNotBlank() } ?: strings.cloudConnectedLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = cloudUserEmail.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        signOutWithCleanup(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            beforeSignOut = onBeforeSignOut
                                        )
                                    },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("cloud_signout_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Logout,
                                        contentDescription = strings.cloudSignOutButton,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.cloudSignOutButton, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        // Live cloud snapshot metadata
                        val displayTime = cloudBackupMeta?.updatedAt?.toDate()?.time
                            ?: lastCloudBackupMillis.takeIf { it > 0L }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (displayTime != null) SuccessEmerald.copy(alpha = 0.08f) else ObsidianContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (displayTime != null) SuccessEmerald.copy(alpha = 0.35f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCloudSyncing) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (displayTime != null) Icons.Filled.CheckCircle else Icons.Filled.CloudOff,
                                        contentDescription = null,
                                        tint = if (displayTime != null) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (displayTime != null) {
                                        strings.cloudLastBackupLabel(
                                            strings.formatLogTime(displayTime),
                                            (cloudBackupMeta?.noteCount ?: noteCount.toLong()).toInt(),
                                            (cloudBackupMeta?.passwordCount ?: passwordCount.toLong()).toInt()
                                        )
                                    } else {
                                        strings.cloudNoBackupYet
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Auto Cloud Backup Toggle
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !isBusy) {
                                    if (!autoCloudBackupEnabled && !hasSavedCloudPassphrase && passphrase.length < 4) {
                                        errorMessage = strings.backupPassphraseShortError
                                    } else {
                                        errorMessage = null
                                        onToggleAutoCloud(!autoCloudBackupEnabled, passphrase.takeIf { it.length >= 4 })
                                    }
                                }
                                .testTag("cloud_auto_backup_switch")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = null,
                                    tint = if (autoCloudBackupEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.cloudAutoBackupTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.cloudAutoBackupDesc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = autoCloudBackupEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable && !hasSavedCloudPassphrase && passphrase.length < 4) {
                                            errorMessage = strings.backupPassphraseShortError
                                        } else {
                                            errorMessage = null
                                            onToggleAutoCloud(enable, passphrase.takeIf { it.length >= 4 })
                                        }
                                    },
                                    enabled = !isBusy,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ObsidianVoid,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }

                        if (hasSavedCloudPassphrase) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.cloudPassphraseSavedBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessEmerald
                                )
                            }
                        }

                        OutlinedTextField(
                            value = passphrase,
                            onValueChange = {
                                passphrase = it
                                errorMessage = null
                            },
                            enabled = !isBusy,
                            label = { Text(strings.backupPassphraseHint) },
                            singleLine = true,
                            visualTransformation = if (showPassphrase) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassphrase = !showPassphrase }) {
                                    Icon(
                                        imageVector = if (showPassphrase) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cloud_passphrase_input")
                        )

                        // Action buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (!hasSavedCloudPassphrase && passphrase.length < 4) {
                                        errorMessage = strings.backupPassphraseShortError
                                    } else {
                                        errorMessage = null
                                        onCloudBackupNow(passphrase.takeIf { it.length >= 4 })
                                    }
                                },
                                enabled = !isBusy && (hasSavedCloudPassphrase || passphrase.isNotEmpty()),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("cloud_backup_now_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(Icons.Filled.CloudUpload, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.cloudBackupNowButton,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!hasSavedCloudPassphrase && passphrase.isEmpty()) {
                                        errorMessage = strings.backupPassphraseShortError
                                    } else {
                                        errorMessage = null
                                        onCloudRestoreNow(passphrase.takeIf { it.isNotEmpty() })
                                    }
                                },
                                enabled = !isBusy && (hasSavedCloudPassphrase || passphrase.isNotEmpty()),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("cloud_restore_now_button")
                            ) {
                                Icon(Icons.Filled.CloudDownload, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.cloudRestoreNowButton,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (cloudBackupMeta != null) {
                            TextButton(
                                onClick = onCloudDeleteBackup,
                                enabled = !isBusy,
                                colors = ButtonDefaults.textButtonColors(contentColor = ErrorCrimson),
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .heightIn(min = 48.dp)
                                    .testTag("cloud_delete_backup_button")
                            ) {
                                Icon(Icons.Filled.DeleteOutline, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.cloudDeleteButton, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                } else {
                    // --- LOCAL FILE EXPORT / RESTORE ---
                    Text(
                        text = if (mode == 1) strings.backupExportHint else strings.backupRestoreHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = {
                            passphrase = it
                            errorMessage = null
                        },
                        enabled = !isBusy,
                        label = { Text(strings.backupPassphraseHint) },
                        singleLine = true,
                        visualTransformation = if (showPassphrase) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassphrase = !showPassphrase }) {
                                Icon(
                                    imageVector = if (showPassphrase) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("backup_passphrase_input")
                    )

                    AnimatedVisibility(visible = mode == 1) {
                        OutlinedTextField(
                            value = confirmPassphrase,
                            onValueChange = {
                                confirmPassphrase = it
                                errorMessage = null
                            },
                            enabled = !isBusy,
                            label = { Text(strings.backupConfirmPassphraseHint) },
                            singleLine = true,
                            visualTransformation = if (showPassphrase) VisualTransformation.None else PasswordVisualTransformation(),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backup_confirm_passphrase_input")
                        )
                    }
                }

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorCrimson
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isBusy && !isSigningIn,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("backup_cancel_button")
                    ) {
                        Text(strings.cancel)
                    }
                    if (mode != 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (mode == 1) {
                                    when {
                                        passphrase.length < 4 -> errorMessage = strings.backupPassphraseShortError
                                        passphrase != confirmPassphrase -> errorMessage = strings.backupPassphraseMismatchError
                                        else -> {
                                            val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                                            createDocLauncher.launch("screenlock_vault_$stamp.fpvault")
                                        }
                                    }
                                } else {
                                    if (passphrase.isEmpty()) {
                                        errorMessage = strings.backupPassphraseShortError
                                    } else {
                                        openDocLauncher.launch(arrayOf("*/*"))
                                    }
                                }
                            },
                            enabled = !isBusy && passphrase.isNotEmpty() && (mode == 2 || confirmPassphrase.isNotEmpty()),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("backup_submit_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (mode == 1) Icons.Filled.CloudUpload else Icons.Filled.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (mode == 1) strings.backupExportButton else strings.backupRestoreButton)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupModeTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else ObsidianContainerHigh,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
