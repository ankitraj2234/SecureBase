package com.securebase.utils.encryption

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.text.Charsets.UTF_8

object HashingUtils {

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA512"
    private const val PBKDF2_ITERATIONS = 120_000 // Exceeds NIST recommendation
    private const val SALT_LENGTH = 32 // 256 bits
    private const val HASH_LENGTH = 64 // 512 bits

    fun generateSalt(): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(SALT_LENGTH)
        random.nextBytes(salt)
        return salt
    }

    fun hashPasswordPBKDF2(password: CharArray, salt: ByteArray): ByteArray {
        return try {
            val spec = PBEKeySpec(password, salt, PBKDF2_ITERATIONS, HASH_LENGTH * 8)
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
            val hash = factory.generateSecret(spec).encoded

            // Clear password from memory
            password.fill('0')
            spec.clearPassword()

            hash
        } catch (e: Exception) {
            throw SecurityException("Password hashing failed", e)
        }
    }

    fun verifyPassword(password: CharArray, salt: ByteArray, expectedHash: ByteArray): Boolean {
        return try {
            val computedHash = hashPasswordPBKDF2(password, salt)
            MessageDigest.isEqual(computedHash, expectedHash)
        } catch (e: Exception) {
            false
        }
    }

    fun hashSHA256(input: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hashBytes = digest.digest(input.toByteArray(UTF_8))
            hashBytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            throw SecurityException("SHA-256 hashing failed", e)
        }
    }

    fun generateSecureRandomString(length: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"
        val random = SecureRandom()

        return (1..length)
            .map { chars[random.nextInt(chars.length)] }
            .joinToString("")
    }
}
