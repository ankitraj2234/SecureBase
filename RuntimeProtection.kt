package com.securebase.utils.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Debug
import com.scottyab.rootbeer.BuildConfig
import com.scottyab.rootbeer.RootBeer
import java.io.File

data class SecurityStatus(
    val isRooted: Boolean,
    val isDebuggable: Boolean,
    val isEmulator: Boolean,
    val isTampered: Boolean
)

object RuntimeProtection {

    fun performSecurityChecks(context: Context): SecurityStatus {
        return SecurityStatus(
            isRooted = checkRoot(context),
            isDebuggable = isDebuggingDetected(context),
            isEmulator = checkEmulator(),
            isTampered = verifyAppIntegrity(context)
        )
    }

    private fun checkRoot(context: Context): Boolean {
        val rootBeer = RootBeer(context)
        return rootBeer.isRooted
    }

    private fun isDebuggingDetected(context: Context): Boolean {
        // Check if app is debuggable
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

        // Check if debugger is connected
        val isDebuggerConnected = Debug.isDebuggerConnected()

        // Check debug build
        val isDebugBuild = BuildConfig.DEBUG

        return isDebuggable || isDebuggerConnected || isDebugBuild
    }

    private fun checkEmulator(): Boolean {
        return Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.lowercase().contains("vbox") ||
                Build.FINGERPRINT.lowercase().contains("test-keys") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic") ||
                "google_sdk" == Build.PRODUCT
    }

    private fun verifyAppIntegrity(context: Context): Boolean {
        // Basic integrity check - in production, implement proper signature verification
        try {
            val packageManager = context.packageManager
            val packageInfo = packageManager.getPackageInfo(context.packageName, 0)

            // Check if app is installed from unknown sources
            val installer = packageManager.getInstallerPackageName(context.packageName)

            return installer == null ||
                    installer != "com.android.vending" && // Google Play Store
                    installer != "com.amazon.venezia"     // Amazon Appstore
        } catch (e: Exception) {
            return true // Assume tampered if can't verify
        }
    }
}
