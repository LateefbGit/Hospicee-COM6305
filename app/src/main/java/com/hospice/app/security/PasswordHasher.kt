package com.hospice.app.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Salted PBKDF2-HMAC-SHA256 password hashing. Plain-text passwords are never stored. */
object PasswordHasher {
    private const val ITERATIONS = 210_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16

    fun newSalt(): String {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hash(password: CharArray, saltB64: String): String {
        val spec = PBEKeySpec(password, Base64.decode(saltB64, Base64.NO_WRAP), ITERATIONS, KEY_BITS)
        try {
            val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return Base64.encodeToString(bytes, Base64.NO_WRAP)
        } finally {
            spec.clearPassword()
        }
    }

    /** Constant-time comparison to avoid timing side channels. */
    fun verify(password: CharArray, saltB64: String, expectedHash: String): Boolean =
        MessageDigest.isEqual(hash(password, saltB64).toByteArray(), expectedHash.toByteArray())
}
