package com.example.ui

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Local security, input validation, and password-hashing utilities.
 *
 * IMPORTANT: Local checks such as [hasAdminAccess] are strictly for UI display
 * conveniences on-device. Sensitive operations, payment verification, and
 * remote database writes MUST always be authorized server-side using verified
 * identity tokens (e.g., Firebase Authentication + custom claims / Security Rules).
 */
object SecurityUtils {
    const val ALGORITHM_PBKDF2_SHA256 = "PBKDF2WithHmacSHA256"
    const val ALGORITHM_LEGACY_SHA256 = "SHA-256"

    /** OWASP recommended work factor for PBKDF2-HMAC-SHA256. */
    const val DEFAULT_PBKDF2_ITERATIONS = 600_000
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256

    data class HashResult(
        val hashBase64: String,
        val saltBase64: String,
        val iterations: Int = DEFAULT_PBKDF2_ITERATIONS,
        val algorithm: String = ALGORITHM_PBKDF2_SHA256
    )

    /**
     * Local UI-only convenience check for showing admin/mentor interface sections.
     * Never treat this client-side check as authoritative for remote data access
     * or payment verification.
     */
    fun hasAdminAccess(role: String?, email: String?): Boolean {
        if (email?.equals("xabanokwazi008@gmail.com", ignoreCase = true) == true) return true
        return role?.equals("Admin", ignoreCase = true) == true ||
            role?.equals("Mentor", ignoreCase = true) == true
    }

    fun maskApiKey(key: String): String {
        if (key.isBlank()) return "••••••••"
        if (key.length <= 8) return "••••••••"
        return key.take(4) + "••••••••" + key.takeLast(4)
    }

    fun hashPassword(
        plainText: String,
        iterations: Int = DEFAULT_PBKDF2_ITERATIONS
    ): HashResult {
        require(iterations > 0) { "PBKDF2 iteration count must be positive" }
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES)
        random.nextBytes(salt)
        val derived = derivePbkdf2(plainText, salt, iterations)
        return HashResult(
            hashBase64 = Base64.encodeToString(derived, Base64.NO_WRAP),
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
            iterations = iterations,
            algorithm = ALGORITHM_PBKDF2_SHA256
        )
    }

    /**
     * Verifies a candidate password against a stored hash using constant-time byte comparison.
     * Supports modern PBKDF2-HMAC-SHA256 hashes as well as legacy salted SHA-256 hashes
     * so existing learners can log in and be transparently upgraded via [needsRehash].
     */
    fun verifyPassword(
        candidate: String,
        storedHash: String,
        storedSalt: String,
        iterations: Int = DEFAULT_PBKDF2_ITERATIONS,
        algorithm: String = ALGORITHM_PBKDF2_SHA256
    ): Boolean {
        if (storedHash.isBlank() || storedSalt.isBlank()) return false
        return try {
            val expectedBytes = Base64.decode(storedHash, Base64.NO_WRAP)
            val salt = Base64.decode(storedSalt, Base64.NO_WRAP)
            val actualBytes = when (algorithm) {
                ALGORITHM_PBKDF2_SHA256 -> {
                    if (iterations <= 0) return false
                    derivePbkdf2(candidate, salt, iterations)
                }
                ALGORITHM_LEGACY_SHA256 -> {
                    val md = MessageDigest.getInstance("SHA-256")
                    md.update(salt)
                    md.digest(candidate.toByteArray(Charsets.UTF_8))
                }
                else -> return false
            }
            MessageDigest.isEqual(actualBytes, expectedBytes)
        } catch (_: Exception) {
            false
        }
    }

    fun needsRehash(iterations: Int, algorithm: String): Boolean {
        return algorithm != ALGORITHM_PBKDF2_SHA256 || iterations < DEFAULT_PBKDF2_ITERATIONS
    }

    private fun derivePbkdf2(plainText: String, salt: ByteArray, iterations: Int): ByteArray {
        val chars = plainText.toCharArray()
        val spec = PBEKeySpec(chars, salt, iterations, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM_PBKDF2_SHA256)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }

    fun sanitizePlainText(text: String, maxLength: Int): String {
        val cleaned = text.replace(Regex("[\\r\\n\\t]"), " ").trim()
        return if (cleaned.length > maxLength) cleaned.take(maxLength) else cleaned
    }

    fun sanitizeInput(input: String, maxLength: Int): String {
        val trimmed = input.trim()
        return if (trimmed.length > maxLength) trimmed.take(maxLength) else trimmed
    }

    fun isValidPaymentReference(reference: String): Boolean {
        if (reference.length < 4 || reference.length > 40) return false
        return reference.matches(Regex("^[a-zA-Z0-9_-]+$"))
    }

    object RateLimiter {
        private val requestMap = mutableMapOf<String, MutableList<Long>>()

        fun isAllowed(action: String, maxRequests: Int, windowMillis: Long): Boolean {
            val now = System.currentTimeMillis()
            val list = requestMap.getOrPut(action) { mutableListOf() }
            list.removeAll { now - it > windowMillis }
            if (list.size >= maxRequests) return false
            list.add(now)
            return true
        }
    }
}
