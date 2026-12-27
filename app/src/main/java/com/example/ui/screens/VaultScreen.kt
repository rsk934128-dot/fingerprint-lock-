package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PhotoCameraFront
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.NoteCategory
import com.example.model.VaultNote
import com.example.model.VaultPassword
import com.example.model.VaultPhoto
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ObsidianContainer
import com.example.ui.theme.ObsidianContainerHigh
import com.example.ui.theme.ObsidianVoid
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.runtime.rememberCoroutineScope
import com.example.model.VaultFileType
import com.example.model.VaultMediaItem
import com.example.ui.components.PasswordGeneratorPanel
import com.example.ui.components.PasswordStrengthMeter
import com.example.ui.components.VaultMediaTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.util.UiStrings
import java.io.File

@Composable
fun VaultScreen(
    notes: List<VaultNote>,
    passwords: List<VaultPassword>,
    photos: List<VaultPhoto>,
    mediaItems: List<VaultMediaItem>,
    intruders: List<VaultPhoto>,
    isDecoyMode: Boolean = false,
    initialSegment: Int = 0,
    strings: UiStrings,
    onSaveNote: (existingId: String?, title: String, content: String, category: NoteCategory) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSavePassword: (existingId: String?, service: String, username: String, secret: String) -> Unit,
    onDeletePassword: (String) -> Unit,
    onImportPhoto: (Uri) -> Unit,
    onDeletePhoto: (VaultPhoto) -> Unit,
    onImportMedia: (Uri, VaultFileType) -> Unit,
    onDeleteMedia: (VaultMediaItem) -> Unit,
    onDeleteIntruder: (VaultPhoto) -> Unit,
    onCopiedFeedback: () -> Unit,
    onClipboardCleared: () -> Unit,
    onOpenBackup: () -> Unit,
    onQuickLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var clipboardClearJob by remember { mutableStateOf<Job?>(null) }
    val maxSeg = if (isDecoyMode) 3 else 4
    var selectedSegment by remember(initialSegment, isDecoyMode) {
        mutableIntStateOf(initialSegment.coerceIn(0, maxSeg))
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<NoteCategory?>(null) }
    var editingNote by remember { mutableStateOf<VaultNote?>(null) }
    var isNoteEditorOpen by remember { mutableStateOf(false) }
    var editingPassword by remember { mutableStateOf<VaultPassword?>(null) }
    var isPasswordEditorOpen by remember { mutableStateOf(false) }
    var viewingPhoto by remember { mutableStateOf<Pair<VaultPhoto, Boolean>?>(null) } // Boolean = isIntruder

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportPhoto(uri)
    }

    val filteredNotes = remember(notes, searchQuery, selectedCategory) {
        notes.filter { note ->
            val catOk = selectedCategory == null || note.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryOk = q.isEmpty() || note.title.lowercase().contains(q) || note.content.lowercase().contains(q)
            catOk && queryOk
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.vaultTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text(strings.vaultSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isDecoyMode) {
                        IconButton(
                            onClick = onOpenBackup,
                            modifier = Modifier.testTag("vault_backup_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Backup,
                                contentDescription = strings.backupActionOpen,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onQuickLock)
                            .testTag("vault_quick_lock_button")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, strings.vaultQuickLock, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.vaultQuickLock, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Segment bar (Notes, Passwords, Photos, Files, Intruders[real only])
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VaultSegmentChip("${strings.vaultTabNotes} (${strings.formatDigits(notes.size.toString())})", Icons.Filled.Notes, selectedSegment == 0, "vault_seg_notes") { selectedSegment = 0 }
                VaultSegmentChip("${strings.vaultTabPasswords} (${strings.formatDigits(passwords.size.toString())})", Icons.Filled.Key, selectedSegment == 1, "vault_seg_passwords") { selectedSegment = 1 }
                VaultSegmentChip("${strings.vaultTabPhotos} (${strings.formatDigits(photos.size.toString())})", Icons.Filled.PhotoLibrary, selectedSegment == 2, "vault_seg_photos") { selectedSegment = 2 }
                VaultSegmentChip("${strings.upgrades.vaultTabFiles} (${strings.formatDigits(mediaItems.size.toString())})", Icons.Filled.FolderOpen, selectedSegment == 3, "vault_seg_files") { selectedSegment = 3 }
                if (!isDecoyMode) {
                    VaultSegmentChip(
                        label = "${strings.vaultTabIntruders} (${strings.formatDigits(intruders.size.toString())})",
                        icon = Icons.Filled.Warning,
                        selected = selectedSegment == 4,
                        testTag = "vault_seg_intruders",
                        alertTint = intruders.isNotEmpty()
                    ) { selectedSegment = 4 }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = selectedSegment,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "vault_content",
                modifier = Modifier.weight(1f)
            ) { seg ->
                when (seg) {
                    // 0: Notes with Search & Categories
                    0 -> Column(modifier = Modifier.fillMaxSize()) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(strings.vaultSearchHint) },
                            leadingIcon = { Icon(Icons.Filled.Search, null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, strings.cancel)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_note_search")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text(strings.vaultCategoryAll) }
                            )
                            NoteCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                    label = { Text(strings.categoryName(cat)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (filteredNotes.isEmpty()) {
                            VaultEmptyState(Icons.Filled.NoteAdd, strings.vaultEmptyNotesTitle, strings.vaultEmptyNotesSubtitle)
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 96.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredNotes, key = { it.id }) { note ->
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = ObsidianContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(22.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(22.dp))
                                            .clickable {
                                                editingNote = note
                                                isNoteEditorOpen = true
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(15.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)) {
                                                        Text(
                                                            text = strings.categoryName(note.category),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = note.title.ifBlank { strings.vaultTabNotes },
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                                    Icon(Icons.Filled.DeleteOutline, strings.delete, tint = ErrorCrimson.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                                                }
                                            }
                                            if (note.content.isNotBlank()) {
                                                Text(note.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(strings.formatLogTime(note.updatedAtMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 1: Encrypted Password Cards
                    1 -> if (passwords.isEmpty()) {
                        VaultEmptyState(Icons.Filled.Key, strings.vaultEmptyPasswordsTitle, strings.vaultEmptyPasswordsSubtitle)
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 96.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(passwords, key = { it.id }) { pwd ->
                                PasswordCard(
                                    pwd = pwd,
                                    strings = strings,
                                    onEdit = {
                                        editingPassword = pwd
                                        isPasswordEditorOpen = true
                                    },
                                    onCopy = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText(pwd.service, pwd.secret))
                                        onCopiedFeedback()
                                        clipboardClearJob?.cancel()
                                        clipboardClearJob = scope.launch {
                                            delay(30_000L)
                                            val currentText = cm?.primaryClip?.getItemAt(0)?.text?.toString()
                                            if (currentText == pwd.secret) {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                                    cm.clearPrimaryClip()
                                                } else {
                                                    cm.setPrimaryClip(ClipData.newPlainText("", ""))
                                                }
                                                onClipboardCleared()
                                            }
                                        }
                                    },
                                    onDelete = { onDeletePassword(pwd.id) }
                                )
                            }
                        }
                    }

                    // 2: Private Photos
                    2 -> if (photos.isEmpty()) {
                        VaultEmptyState(Icons.Filled.AddPhotoAlternate, strings.vaultEmptyPhotosTitle, strings.vaultEmptyPhotosSubtitle)
                    } else {
                        VaultPhotoGrid(photos = photos, contentDesc = strings.vaultTabPhotos) { p ->
                            viewingPhoto = p to false
                        }
                    }

                    // 3: Hidden Videos & Documents
                    3 -> VaultMediaTab(
                        items = mediaItems,
                        strings = strings,
                        onImportMedia = onImportMedia,
                        onDeleteMedia = onDeleteMedia
                    )

                    // 4: Intruder Selfies (hidden in decoy mode)
                    else -> if (intruders.isEmpty()) {
                        VaultEmptyState(Icons.Filled.PhotoCameraFront, strings.vaultEmptyIntrudersTitle, strings.vaultEmptyIntrudersSubtitle)
                    } else {
                        VaultPhotoGrid(photos = intruders, contentDesc = strings.vaultTabIntruders, badgeTime = true, strings = strings) { p ->
                            viewingPhoto = p to true
                        }
                    }
                }
            }
        }

        // FAB shown on Notes / Passwords / Photos tabs
        if (selectedSegment in 0..2) {
            FloatingActionButton(
                onClick = {
                    when (selectedSegment) {
                        0 -> {
                            editingNote = null
                            isNoteEditorOpen = true
                        }
                        1 -> {
                            editingPassword = null
                            isPasswordEditorOpen = true
                        }
                        else -> photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp)
                    .testTag("vault_fab_add")
            ) {
                Icon(
                    imageVector = if (selectedSegment == 2) Icons.Filled.AddPhotoAlternate else Icons.Filled.Add,
                    contentDescription = when (selectedSegment) {
                        0 -> strings.vaultAddNote
                        1 -> strings.vaultAddPassword
                        else -> strings.vaultAddPhoto
                    }
                )
            }
        }
    }

    if (isNoteEditorOpen) {
        NoteEditorDialog(
            initialNote = editingNote,
            strings = strings,
            onDismiss = { isNoteEditorOpen = false },
            onSave = { title, content, category ->
                onSaveNote(editingNote?.id, title, content, category)
                isNoteEditorOpen = false
            }
        )
    }

    if (isPasswordEditorOpen) {
        PasswordEditorDialog(
            initial = editingPassword,
            strings = strings,
            onDismiss = { isPasswordEditorOpen = false },
            onSave = { service, username, secret ->
                onSavePassword(editingPassword?.id, service, username, secret)
                isPasswordEditorOpen = false
            }
        )
    }

    viewingPhoto?.let { (photo, isIntruder) ->
        Dialog(
            onDismissRequest = { viewingPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.96f))
            ) {
                AsyncImage(
                    model = File(photo.filePath),
                    contentDescription = if (isIntruder) strings.vaultTabIntruders else strings.vaultTabPhotos,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 80.dp, horizontal = 12.dp)
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewingPhoto = null }) {
                        Icon(Icons.Filled.Close, strings.cancel, tint = Color.White)
                    }
                    Text(
                        text = strings.formatLogTime(photo.addedAtMillis),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    IconButton(
                        onClick = {
                            if (isIntruder) onDeleteIntruder(photo) else onDeletePhoto(photo)
                            viewingPhoto = null
                        }
                    ) {
                        Icon(Icons.Filled.DeleteOutline, strings.delete, tint = ErrorCrimson)
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultSegmentChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    alertTint: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            selected && alertTint -> ErrorCrimson.copy(alpha = 0.22f)
            selected -> MaterialTheme.colorScheme.primaryContainer
            else -> ObsidianContainer
        },
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .border(
                1.dp,
                when {
                    selected && alertTint -> ErrorCrimson
                    selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                },
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    alertTint -> ErrorCrimson
                    selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    selected && alertTint -> ErrorCrimson
                    selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun PasswordCard(
    pwd: VaultPassword,
    strings: UiStrings,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f), RoundedCornerShape(22.dp))
            .clickable(onClick = onEdit)
    ) {
        Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Key, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(pwd.service, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (pwd.username.isNotBlank()) {
                        Text(pwd.username, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                IconButton(onClick = { revealed = !revealed }) {
                    Icon(
                        imageVector = if (revealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Filled.ContentCopy, strings.copy, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, strings.delete, tint = ErrorCrimson.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ObsidianContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (revealed) pwd.secret else "••••••••••",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (revealed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun VaultPhotoGrid(
    photos: List<VaultPhoto>,
    contentDesc: String,
    badgeTime: Boolean = false,
    strings: UiStrings? = null,
    onClickPhoto: (VaultPhoto) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 96.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(photos, key = { it.id }) { photo ->
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        1.dp,
                        if (badgeTime) ErrorCrimson.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onClickPhoto(photo) }
            ) {
                AsyncImage(
                    model = File(photo.filePath),
                    contentDescription = contentDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (badgeTime && strings != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(vertical = 3.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = strings.formatTime(photo.addedAtMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = ErrorCrimson,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultEmptyState(icon: ImageVector, title: String, subtitle: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 24.dp)) {
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(ObsidianContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NoteEditorDialog(
    initialNote: VaultNote?,
    strings: UiStrings,
    onDismiss: () -> Unit,
    onSave: (String, String, NoteCategory) -> Unit
) {
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    var category by remember { mutableStateOf(initialNote?.category ?: NoteCategory.PERSONAL) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ObsidianContainer,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
        ) {
            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (initialNote == null) strings.vaultAddNote else strings.vaultEditNote, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NoteCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(strings.categoryName(cat)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.vaultNoteTitleHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(strings.vaultNoteContentHint) },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(title, content, category) },
                        enabled = title.isNotBlank() || content.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(strings.save) }
                }
            }
        }
    }
}

@Composable
private fun PasswordEditorDialog(
    initial: VaultPassword?,
    strings: UiStrings,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var service by remember { mutableStateOf(initial?.service ?: "") }
    var username by remember { mutableStateOf(initial?.username ?: "") }
    var secret by remember { mutableStateOf(initial?.secret ?: "") }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ObsidianContainer,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(if (initial == null) strings.vaultAddPassword else strings.vaultEditPassword, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(value = service, onValueChange = { service = it }, label = { Text(strings.vaultServiceHint) }, singleLine = true, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text(strings.vaultUsernameHint) }, singleLine = true, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = secret, onValueChange = { secret = it }, label = { Text(strings.vaultSecretHint) }, singleLine = true, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                PasswordStrengthMeter(password = secret, strings = strings)
                PasswordGeneratorPanel(
                    strings = strings,
                    onGenerated = { generated -> secret = generated }
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(service, username, secret) },
                        enabled = service.isNotBlank() && secret.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(strings.save) }
                }
            }
        }
    }
}
