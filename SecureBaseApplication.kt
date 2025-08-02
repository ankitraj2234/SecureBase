package com.securebase

import android.app.Application
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import com.securebase.utils.security.RuntimeProtection
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Singleton

@HiltAndroidApp
class SecureBaseApplication : Application() {

    @Singleton
    lateinit var encryptedSharedPreferences: android.content.SharedPreferences
        private set

    @Singleton
    lateinit var aeadKeysetHandle: KeysetHandle
        private set

    override fun onCreate() {
        super.onCreate()

        // Runtime security checks
        performSecurityChecks()

        // Initialize Tink crypto library
        initializeTink()

        // Initialize encrypted storage
        initializeEncryptedStorage()
    }

    private fun performSecurityChecks() {
        val securityStatus = RuntimeProtection.performSecurityChecks(this)

        if (securityStatus.isRooted || securityStatus.isDebuggable ||
            securityStatus.isEmulator || securityStatus.isTampered) {

            // Log security violation
            android.util.Log.w("SecurityViolation", "App running in insecure environment")

            // In production, you might want to exit the app
            // System.exit(0)
        }
    }

    private fun initializeTink() {
        try {
            AeadConfig.register()

            // Generate or load keystore handle
            aeadKeysetHandle = KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))

        } catch (e: Exception) {
            throw RuntimeException("Failed to initialize Tink crypto library", e)
        }
    }

    private fun initializeEncryptedStorage() {
        try {
            val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

            encryptedSharedPreferences = EncryptedSharedPreferences.create(
                "secure_base_prefs",
                masterKeyAlias,
                this,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            throw RuntimeException("Failed to initialize encrypted storage", e)
        }
    }
}
