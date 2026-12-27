package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.NoteCategory
import com.example.model.VaultFileType
import com.example.model.VaultMediaItem
import com.example.model.VaultNote
import com.example.model.VaultPassword
import com.example.model.VaultPhoto
import com.example.util.SecurityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class VaultRepository(
    private val context: Context,
    rootName: String = "private_vault"
) {

    private val vaultDir: File = File(context.filesDir, rootName).apply { mkdirs() }
    private val photosDir: File = File(vaultDir, "photos").apply { mkdirs() }
    private val mediaDir: File = File(vaultDir, "media").apply { mkdirs() }
    val intrudersDir: File = File(vaultDir, "intruders").apply { mkdirs() }
    private val notesFile: File = File(vaultDir, "notes.enc")
    private val passwordsFile: File = File(vaultDir, "passwords.enc")
    private val photosIndexFile: File = File(vaultDir, "photos.json")
    private val mediaIndexFile: File = File(vaultDir, "media.json")
    private val intrudersIndexFile: File = File(vaultDir, "intruders.json")

    suspend fun loadNotes(): List<VaultNote> = withContext(Dispatchers.IO) {
        if (!notesFile.exists()) return@withContext emptyList()
        runCatching {
            val jsonText = SecurityUtils.decryptText(notesFile.readText(Charsets.UTF_8))
            if (jsonText.isBlank()) return@withContext emptyList()
            val arr = JSONArray(jsonText)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        VaultNote(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            content = obj.optString("content"),
                            category = NoteCategory.fromId(obj.optString("category")),
                            updatedAtMillis = obj.optLong("updatedAt", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.updatedAtMillis }
        }.getOrDefault(emptyList())
    }

    suspend fun saveNotes(notes: List<VaultNote>) = withContext(Dispatchers.IO) {
        val arr = JSONArray()
        notes.forEach { note ->
            arr.put(
                JSONObject()
                    .put("id", note.id)
                    .put("title", note.title)
                    .put("content", note.content)
                    .put("category", note.category.id)
                    .put("updatedAt", note.updatedAtMillis)
            )
        }
        writeAtomic(notesFile, SecurityUtils.encryptText(arr.toString()))
    }

    suspend fun loadPasswords(): List<VaultPassword> = withContext(Dispatchers.IO) {
        if (!passwordsFile.exists()) return@withContext emptyList()
        runCatching {
            val jsonText = SecurityUtils.decryptText(passwordsFile.readText(Charsets.UTF_8))
            if (jsonText.isBlank()) return@withContext emptyList()
            val arr = JSONArray(jsonText)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        VaultPassword(
                            id = obj.optString("id"),
                            service = obj.optString("service"),
                            username = obj.optString("username"),
                            secret = obj.optString("secret"),
                            updatedAtMillis = obj.optLong("updatedAt", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.updatedAtMillis }
        }.getOrDefault(emptyList())
    }

    suspend fun savePasswords(passwords: List<VaultPassword>) = withContext(Dispatchers.IO) {
        val arr = JSONArray()
        passwords.forEach { pwd ->
            arr.put(
                JSONObject()
                    .put("id", pwd.id)
                    .put("service", pwd.service)
                    .put("username", pwd.username)
                    .put("secret", pwd.secret)
                    .put("updatedAt", pwd.updatedAtMillis)
            )
        }
        writeAtomic(passwordsFile, SecurityUtils.encryptText(arr.toString()))
    }

    suspend fun loadPhotos(): List<VaultPhoto> = loadPhotoIndex(photosIndexFile)

    suspend fun importPhoto(sourceUri: Uri): VaultPhoto? = withContext(Dispatchers.IO) {
        runCatching {
            val id = UUID.randomUUID().toString()
            val dest = File(photosDir, "vault_$id.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            } ?: return@withContext null

            val entry = VaultPhoto(id, dest.absolutePath, System.currentTimeMillis())
            val updated = listOf(entry) + loadPhotos()
            writePhotoIndex(photosIndexFile, updated)
            entry
        }.getOrNull()
    }

    suspend fun deletePhoto(photo: VaultPhoto): List<VaultPhoto> = withContext(Dispatchers.IO) {
        runCatching { File(photo.filePath).delete() }
        val updated = loadPhotos().filterNot { it.id == photo.id }
        writePhotoIndex(photosIndexFile, updated)
        updated
    }

    suspend fun loadIntruders(): List<VaultPhoto> = loadPhotoIndex(intrudersIndexFile)

    suspend fun registerIntruderFile(file: File): VaultPhoto = withContext(Dispatchers.IO) {
        val entry = VaultPhoto(
            id = UUID.randomUUID().toString(),
            filePath = file.absolutePath,
            addedAtMillis = System.currentTimeMillis()
        )
        val updated = listOf(entry) + loadIntruders()
        writePhotoIndex(intrudersIndexFile, updated.take(20))
        entry
    }

    suspend fun deleteIntruder(photo: VaultPhoto): List<VaultPhoto> = withContext(Dispatchers.IO) {
        runCatching { File(photo.filePath).delete() }
        val updated = loadIntruders().filterNot { it.id == photo.id }
        writePhotoIndex(intrudersIndexFile, updated)
        updated
    }

    suspend fun loadMediaFiles(): List<VaultMediaItem> = withContext(Dispatchers.IO) {
        if (!mediaIndexFile.exists()) return@withContext emptyList()
        runCatching {
            val arr = JSONArray(mediaIndexFile.readText(Charsets.UTF_8))
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val path = obj.optString("path")
                    val file = File(path)
                    if (file.exists()) {
                        add(
                            VaultMediaItem(
                                id = obj.optString("id"),
                                name = obj.optString("name", file.name),
                                mimeType = obj.optString("mime", "application/octet-stream"),
                                filePath = path,
                                fileType = VaultFileType.fromId(obj.optString("type")),
                                sizeBytes = obj.optLong("size", file.length()),
                                addedAtMillis = obj.optLong("addedAt", 0L)
                            )
                        )
                    }
                }
            }.sortedByDescending { it.addedAtMillis }
        }.getOrDefault(emptyList())
    }

    suspend fun importMediaFile(sourceUri: Uri, fileType: VaultFileType): VaultMediaItem? = withContext(Dispatchers.IO) {
        runCatching {
            val id = UUID.randomUUID().toString()
            val displayName = resolveDisplayName(sourceUri) ?: if (fileType == VaultFileType.VIDEO) "video_$id.mp4" else "document_$id"
            val safeExt = displayName.substringAfterLast('.', missingDelimiterValue = "").take(10).lowercase()
            val destName = if (safeExt.isNotBlank()) "file_${id}.$safeExt" else "file_$id"
            val dest = File(mediaDir, destName)
            val mimeType = context.contentResolver.getType(sourceUri)
                ?: if (fileType == VaultFileType.VIDEO) "video/*" else "application/octet-stream"

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            } ?: return@withContext null

            val entry = VaultMediaItem(
                id = id,
                name = displayName,
                mimeType = mimeType,
                filePath = dest.absolutePath,
                fileType = fileType,
                sizeBytes = dest.length(),
                addedAtMillis = System.currentTimeMillis()
            )
            val updated = listOf(entry) + loadMediaFiles()
            writeMediaIndex(updated)
            entry
        }.getOrNull()
    }

    suspend fun deleteMediaFile(item: VaultMediaItem): List<VaultMediaItem> = withContext(Dispatchers.IO) {
        runCatching { File(item.filePath).delete() }
        val updated = loadMediaFiles().filterNot { it.id == item.id }
        writeMediaIndex(updated)
        updated
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }

    private fun writeMediaIndex(items: List<VaultMediaItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("mime", item.mimeType)
                    .put("path", item.filePath)
                    .put("type", item.fileType.id)
                    .put("size", item.sizeBytes)
                    .put("addedAt", item.addedAtMillis)
            )
        }
        writeAtomic(mediaIndexFile, arr.toString())
    }

    private suspend fun loadPhotoIndex(indexFile: File): List<VaultPhoto> = withContext(Dispatchers.IO) {
        if (!indexFile.exists()) return@withContext emptyList()
        runCatching {
            val arr = JSONArray(indexFile.readText(Charsets.UTF_8))
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val path = obj.optString("path")
                    if (File(path).exists()) {
                        add(
                            VaultPhoto(
                                id = obj.optString("id"),
                                filePath = path,
                                addedAtMillis = obj.optLong("addedAt", 0L)
                            )
                        )
                    }
                }
            }.sortedByDescending { it.addedAtMillis }
        }.getOrDefault(emptyList())
    }

    private fun writePhotoIndex(indexFile: File, photos: List<VaultPhoto>) {
        val arr = JSONArray()
        photos.forEach { photo ->
            arr.put(
                JSONObject()
                    .put("id", photo.id)
                    .put("path", photo.filePath)
                    .put("addedAt", photo.addedAtMillis)
            )
        }
        writeAtomic(indexFile, arr.toString())
    }

    suspend fun exportEncryptedBackup(
        targetUri: Uri,
        notes: List<VaultNote>,
        passwords: List<VaultPassword>,
        passphrase: String
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val envelopeJson = encodeEnvelopeJson(notes, passwords)
            val encryptedPayload = SecurityUtils.encryptBackupWithPassword(envelopeJson, passphrase)
            context.contentResolver.openOutputStream(targetUri)?.use { stream ->
                stream.write(encryptedPayload.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: return@withContext false
            true
        }.getOrDefault(false)
    }

    data class RestoredVaultData(
        val notes: List<VaultNote>,
        val passwords: List<VaultPassword>
    )

    suspend fun importEncryptedBackup(
        sourceUri: Uri,
        passphrase: String
    ): RestoredVaultData? = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: return@withContext null

            val jsonText = SecurityUtils.decryptBackupWithPassword(raw, passphrase) ?: return@withContext null
            decodeEnvelopeJson(jsonText)
        }.getOrNull()
    }

    private fun writeAtomic(target: File, content: String) {
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeText(content, Charsets.UTF_8)
        tmp.renameTo(target)
    }

    companion object {
        fun encodeEnvelopeJson(notes: List<VaultNote>, passwords: List<VaultPassword>): String {
            val notesArr = JSONArray()
            notes.forEach { note ->
                notesArr.put(
                    JSONObject()
                        .put("id", note.id)
                        .put("title", note.title)
                        .put("content", note.content)
                        .put("category", note.category.id)
                        .put("updatedAt", note.updatedAtMillis)
                )
            }
            val pwdArr = JSONArray()
            passwords.forEach { pwd ->
                pwdArr.put(
                    JSONObject()
                        .put("id", pwd.id)
                        .put("service", pwd.service)
                        .put("username", pwd.username)
                        .put("secret", pwd.secret)
                        .put("updatedAt", pwd.updatedAtMillis)
                )
            }
            return JSONObject()
                .put("version", 1)
                .put("exportedAt", System.currentTimeMillis())
                .put("notes", notesArr)
                .put("passwords", pwdArr)
                .toString()
        }

        fun decodeEnvelopeJson(jsonText: String): RestoredVaultData {
            val root = JSONObject(jsonText)
            val notesArr = root.optJSONArray("notes") ?: JSONArray()
            val pwdArr = root.optJSONArray("passwords") ?: JSONArray()

            val restoredNotes = buildList(notesArr.length()) {
                for (i in 0 until notesArr.length()) {
                    val obj = notesArr.getJSONObject(i)
                    add(
                        VaultNote(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title"),
                            content = obj.optString("content"),
                            category = NoteCategory.fromId(obj.optString("category")),
                            updatedAtMillis = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
            val restoredPasswords = buildList(pwdArr.length()) {
                for (i in 0 until pwdArr.length()) {
                    val obj = pwdArr.getJSONObject(i)
                    add(
                        VaultPassword(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            service = obj.optString("service"),
                            username = obj.optString("username"),
                            secret = obj.optString("secret"),
                            updatedAtMillis = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
            return RestoredVaultData(restoredNotes, restoredPasswords)
        }
    }
}
