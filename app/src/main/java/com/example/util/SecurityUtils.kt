package com.example.util

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object SecurityUtils {
    private const val ITERATIONS = 1000
    private const val BACKUP_PBKDF2_ITERATIONS = 50_000
    private const val BACKUP_MAGIC = "FPV1:"
    private const val KEY_ALIAS = "screen_fp_vault_aes_key"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val AES_GCM = "AES/GCM/NoPadding"

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        var result = "$salt:$pin".toByteArray(Charsets.UTF_8)
        repeat(ITERATIONS) {
            digest.reset()
            result = digest.digest(result)
        }
        return result.toHex()
    }

    fun verifyPin(inputPin: String, expectedHash: String, salt: String): Boolean {
        val computed = hashPin(inputPin, salt)
        return constantTimeEquals(computed, expectedHash)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }

    private fun getOrCreateAesKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    fun encryptText(plainText: String): String {
        return runCatching {
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateAesKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(1 + iv.size + encrypted.size)
            combined[0] = iv.size.toByte()
            System.arraycopy(iv, 0, combined, 1, iv.size)
            System.arraycopy(encrypted, 0, combined, 1 + iv.size, encrypted.size)
            "ENC:" + Base64.encodeToString(combined, Base64.NO_WRAP)
        }.getOrElse {
            plainText
        }
    }

    fun decryptText(payload: String): String {
        if (!payload.startsWith("ENC:")) return payload
        return runCatching {
            val combined = Base64.decode(payload.removePrefix("ENC:"), Base64.NO_WRAP)
            val ivLen = combined[0].toInt()
            val iv = combined.copyOfRange(1, 1 + ivLen)
            val cipherBytes = combined.copyOfRange(1 + ivLen, combined.size)
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateAesKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }.getOrDefault("")
    }

    private fun deriveBackupKey(passphrase: String, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, BACKUP_PBKDF2_ITERATIONS, 256)
        val encoded = factory.generateSecret(spec).encoded
        return SecretKeySpec(encoded, "AES")
    }

    fun encryptBackupWithPassword(plainJson: String, passphrase: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val key = deriveBackupKey(passphrase, salt)
        val cipher = Cipher.getInstance(AES_GCM)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainJson.toByteArray(Charsets.UTF_8))

        val combined = ByteArray(1 + salt.size + 1 + iv.size + cipherBytes.size)
        var pos = 0
        combined[pos++] = salt.size.toByte()
        System.arraycopy(salt, 0, combined, pos, salt.size)
        pos += salt.size
        combined[pos++] = iv.size.toByte()
        System.arraycopy(iv, 0, combined, pos, iv.size)
        pos += iv.size
        System.arraycopy(cipherBytes, 0, combined, pos, cipherBytes.size)
        return BACKUP_MAGIC + Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decryptBackupWithPassword(payload: String, passphrase: String): String? {
        if (!payload.startsWith(BACKUP_MAGIC)) return null
        return runCatching {
            val raw = Base64.decode(payload.removePrefix(BACKUP_MAGIC).trim(), Base64.NO_WRAP)
            var pos = 0
            val saltLen = raw[pos++].toInt() and 0xFF
            val salt = raw.copyOfRange(pos, pos + saltLen)
            pos += saltLen
            val ivLen = raw[pos++].toInt() and 0xFF
            val iv = raw.copyOfRange(pos, pos + ivLen)
            pos += ivLen
            val cipherBytes = raw.copyOfRange(pos, raw.size)

            val key = deriveBackupKey(passphrase, salt)
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }.getOrNull()
    }

    fun generateStrongPassword(
        length: Int = 16,
        useUpper: Boolean = true,
        useLower: Boolean = true,
        useDigits: Boolean = true,
        useSymbols: Boolean = true
    ): String {
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val lower = "abcdefghijkmnopqrstuvwxyz"
        val digits = "23456789"
        val symbols = "!@#$%&*?_-+="
        val pool = buildString {
            if (useUpper) append(upper)
            if (useLower) append(lower)
            if (useDigits) append(digits)
            if (useSymbols) append(symbols)
        }.ifEmpty { lower + digits }
        val rng = SecureRandom()
        val safeLen = length.coerceIn(6, 32)
        val chars = CharArray(safeLen)
        val required = buildList {
            if (useUpper) add(upper[rng.nextInt(upper.length)])
            if (useLower) add(lower[rng.nextInt(lower.length)])
            if (useDigits) add(digits[rng.nextInt(digits.length)])
            if (useSymbols) add(symbols[rng.nextInt(symbols.length)])
        }
        for (i in 0 until safeLen) {
            chars[i] = if (i < required.size) required[i] else pool[rng.nextInt(pool.length)]
        }
        for (i in chars.size - 1 downTo 1) {
            val j = rng.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }
        return String(chars)
    }

    /** Returns 0 (very weak) through 4 (very strong). */
    fun evaluatePasswordStrength(password: String): Int {
        if (password.isEmpty()) return 0
        var score = 0
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }
        val variety = listOf(hasUpper, hasLower, hasDigit, hasSymbol).count { it }
        if (variety >= 3) score++
        if (variety == 4 && password.length >= 10) score++
        return score.coerceIn(0, 4)
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
