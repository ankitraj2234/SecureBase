package com.securebase.utils.encryption

import android.content.SharedPreferences
import com.securebase.data.local.entities.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val encryptedPrefs: SharedPreferences,
    private val encryptionManager: EncryptionManager
) {

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_SESSION_TOKEN = "session_token"
        private const val KEY_SESSION_EXPIRY = "session_expiry"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val SESSION_TIMEOUT_MINUTES = 30L
        private const val MAX_CONCURRENT_SESSIONS = 3
    }

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    fun createSession(user: User, sessionToken: String, refreshToken: String) {
        try {
            val expiryTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(SESSION_TIMEOUT_MINUTES)

            // Encrypt sensitive data before storing
            val encryptedToken = encryptionManager.encryptData(sessionToken)
            val encryptedRefreshToken = encryptionManager.encryptData(refreshToken)

            encryptedPrefs.edit()
                .putString(KEY_USER_ID, user.id)
                .putString(KEY_SESSION_TOKEN, encodeEncryptedData(encryptedToken))
                .putString(KEY_REFRESH_TOKEN, encodeEncryptedData(encryptedRefreshToken))
                .putLong(KEY_SESSION_EXPIRY, expiryTime)
                .apply()

            _currentUser.value = user
            _isLoggedIn.value = true

        } catch (e: Exception) {
            throw SecurityException("Failed to create secure session", e)
        }
    }

    fun isSessionValid(): Boolean {
        return try {
            val expiryTime = encryptedPrefs.getLong(KEY_SESSION_EXPIRY, 0)
            val currentTime = System.currentTimeMillis()

            expiryTime > currentTime && encryptedPrefs.contains(KEY_SESSION_TOKEN)
        } catch (e: Exception) {
            false
        }
    }

    fun getSessionToken(): String? {
        return try {
            val encryptedTokenString = encryptedPrefs.getString(KEY_SESSION_TOKEN, null) ?: return null
            val encryptedToken = decodeEncryptedData(encryptedTokenString)
            encryptionManager.decryptData(encryptedToken)
        } catch (e: Exception) {
            null
        }
    }

    fun refreshSession(newToken: String, newRefreshToken: String) {
        try {
            val expiryTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(SESSION_TIMEOUT_MINUTES)

            val encryptedToken = encryptionManager.encryptData(newToken)
            val encryptedRefreshToken = encryptionManager.encryptData(newRefreshToken)

            encryptedPrefs.edit()
                .putString(KEY_SESSION_TOKEN, encodeEncryptedData(encryptedToken))
                .putString(KEY_REFRESH_TOKEN, encodeEncryptedData(encryptedRefreshToken))
                .putLong(KEY_SESSION_EXPIRY, expiryTime)
                .apply()

        } catch (e: Exception) {
            throw SecurityException("Failed to refresh session", e)
        }
    }

    fun clearSession() {
        try {
            encryptedPrefs.edit()
                .remove(KEY_USER_ID)
                .remove(KEY_SESSION_TOKEN)
                .remove(KEY_REFRESH_TOKEN)
                .remove(KEY_SESSION_EXPIRY)
                .apply()

            _currentUser.value = null
            _isLoggedIn.value = false

        } catch (e: Exception) {
            // Log error but don't throw - session clearing should always succeed
            android.util.Log.e("SessionManager", "Error clearing session", e)
        }
    }

    private fun encodeEncryptedData(encryptedData: EncryptedData): String {
        // Simple base64 encoding for storage - in production, use proper serialization
        val combined = encryptedData.iv + encryptedData.cipherText
        return android.util.Base64.encodeToString(combined, android.util.Base64.DEFAULT)
    }

    private fun decodeEncryptedData(encodedData: String): EncryptedData {
        val combined = android.util.Base64.decode(encodedData, android.util.Base64.DEFAULT)
        val iv = combined.sliceArray(0..11) // 12 bytes for GCM IV
        val cipherText = combined.sliceArray(12 until combined.size)
        return EncryptedData(cipherText, iv)
    }
}
