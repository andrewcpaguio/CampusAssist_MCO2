package com.example.campusassist.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Utility object handling secure PBKDF2WithHmacSHA256 password hashing, random salt generation, and constant-time hash comparisons for staff PIN authentication.
 */
object StaffAuth {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_SIZE_BYTES = 16

    const val PIN_LENGTH = 6
    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MS = 5 * 60 * 1000L // 5 minutes in milliseconds

    /** Generates a cryptographically random 16-byte salt. */
    fun generateSalt(): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(SALT_SIZE_BYTES)
        random.nextBytes(salt)
        return salt
    }

    /**
     * Hashes a PIN using PBKDF2WithHmacSHA256 with 120,000 iterations.
     * Never stores or logs raw PINs or secrets.
     */
    fun hashPin(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return factory.generateSecret(spec).encoded
    }

    /** Encodes a byte array to Base64 String for secure DataStore storage. */
    fun encodeBase64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    /** Decodes a Base64 String back to byte array. */
    fun decodeBase64(str: String): ByteArray = Base64.getDecoder().decode(str)

    /**
     * Compares two byte arrays in constant time to prevent timing attacks.
     */
    fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        return MessageDigest.isEqual(a, b)
    }

    /**
     * Verifies an entered PIN against a stored Base64 salt and stored Base64 hash.
     */
    fun verifyPin(enteredPin: String, storedSaltBase64: String, storedHashBase64: String): Boolean {
        if (enteredPin.length != PIN_LENGTH) return false
        val salt = try {
            decodeBase64(storedSaltBase64)
        } catch (e: Exception) {
            return false
        }
        val storedHash = try {
            decodeBase64(storedHashBase64)
        } catch (e: Exception) {
            return false
        }
        val computedHash = hashPin(enteredPin, salt)
        return constantTimeEquals(computedHash, storedHash)
    }
}
