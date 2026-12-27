package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.model.VaultNote
import com.example.model.VaultPassword
import com.example.util.OperationType
import com.example.util.SecurityUtils
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val MAX_ENCRYPTED_PAYLOAD_CHARS = 900_000
private const val LATEST_BACKUP_DOC_ID = "latest"
private const val BACKUP_SCHEMA_VERSION = 1L

@Keep
@IgnoreExtraProperties
data class CloudVaultBackup(
    @DocumentId val id: String = "",
    val userId: String = "",
    val encryptedPayload: String = "",
    val noteCount: Long = 0L,
    val passwordCount: Long = 0L,
    val schemaVersion: Long = BACKUP_SCHEMA_VERSION,
    val autoBackup: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class CloudBackupRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing cloud backup.")
    }

    private fun latestBackupRef(uid: String) = db
        .collection("users")
        .document(uid)
        .collection("vault_backups")
        .document(LATEST_BACKUP_DOC_ID)

    fun observeLatestBackup(userId: String): Flow<CloudVaultBackup?> = flow {
        val docPath = "users/$userId/vault_backups/$LATEST_BACKUP_DOC_ID"
        emitAll(
            latestBackupRef(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        CloudVaultBackup::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
                    }
                    throw error
                }
        )
    }

    suspend fun uploadEncryptedBackup(
        notes: List<VaultNote>,
        passwords: List<VaultPassword>,
        passphrase: String,
        autoBackup: Boolean
    ): Result<Long> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vault_backups/$LATEST_BACKUP_DOC_ID"
        return try {
            val uid = requireUserId()
            require(passphrase.length >= 4) { "Passphrase must be at least 4 characters." }
            require(notes.size <= 5000) { "Too many notes for a single cloud backup." }
            require(passwords.size <= 5000) { "Too many passwords for a single cloud backup." }

            val encryptedPayload = withContext(Dispatchers.Default) {
                val json = VaultRepository.encodeEnvelopeJson(notes, passwords)
                SecurityUtils.encryptBackupWithPassword(json, passphrase)
            }
            require(encryptedPayload.length in 10..MAX_ENCRYPTED_PAYLOAD_CHARS) {
                "Encrypted backup payload exceeds Firestore 1MB document limit."
            }

            val docRef = latestBackupRef(uid)
            docPath = docRef.path
            val exists = docRef.get().await().exists()

            if (!exists) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "encryptedPayload" to encryptedPayload,
                    "noteCount" to notes.size.toLong(),
                    "passwordCount" to passwords.size.toLong(),
                    "schemaVersion" to BACKUP_SCHEMA_VERSION,
                    "autoBackup" to autoBackup,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "encryptedPayload" to encryptedPayload,
                    "noteCount" to notes.size.toLong(),
                    "passwordCount" to passwords.size.toLong(),
                    "schemaVersion" to BACKUP_SCHEMA_VERSION,
                    "autoBackup" to autoBackup,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }

            Result.success(System.currentTimeMillis())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchAndDecryptLatestBackup(
        passphrase: String
    ): Result<VaultRepository.RestoredVaultData?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vault_backups/$LATEST_BACKUP_DOC_ID"
        return try {
            val uid = requireUserId()
            val docRef = latestBackupRef(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) return Result.success(null)

            val backup = snapshot.toObject(
                CloudVaultBackup::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.success(null)

            val decrypted = withContext(Dispatchers.Default) {
                val jsonText = SecurityUtils.decryptBackupWithPassword(backup.encryptedPayload, passphrase)
                    ?: return@withContext null
                VaultRepository.decodeEnvelopeJson(jsonText)
            }
            Result.success(decrypted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteLatestBackup(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vault_backups/$LATEST_BACKUP_DOC_ID"
        return try {
            val uid = requireUserId()
            val docRef = latestBackupRef(uid)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
