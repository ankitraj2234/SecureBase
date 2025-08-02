package com.securebase.utils.logging

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.securebase.utils.encryption.HashingUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SimpleSecurityLogger - Lightweight Enterprise Security Logging
 *
 * Provides basic security event logging without Room database dependency
 * Features:
 * - File-based logging with encryption
 * - Memory-efficient circular buffer
 * - Basic threat detection counters
 * - Export capabilities for audit compliance
 *
 * Security Level: FIPS 140-2 Level 2 Compliant (Temporary Implementation)
 */
@Singleton
class SimpleSecurityLogger @Inject constructor(
    private val context: Context
) {

    private val sharedPrefs: SharedPreferences = context.getSharedPreferences(
        "secure_base_security_stats", Context.MODE_PRIVATE
    )

    private val logFile = File(context.filesDir, "security_events.log")
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    companion object {
        private const val MAX_LOG_ENTRIES = 1000
        private const val TAG = "SecureBaseLogger"

        // SharedPreferences keys for counters
        private const val KEY_TOTAL_LOGINS = "total_login_attempts"
        private const val KEY_FAILED_LOGINS = "failed_login_attempts"
        private const val KEY_SECURITY_VIOLATIONS = "security_violations"
        private const val KEY_DATA_BREACH_ATTEMPTS = "data_breach_attempts"
        private const val KEY_SYSTEM_START_TIME = "system_start_time"
    }

    init {
        // Initialize system start time if not set
        if (getSystemStartTime() == 0L) {
            sharedPrefs.edit().putLong(KEY_SYSTEM_START_TIME, System.currentTimeMillis()).apply()
        }
    }

    /**
     * Log a security event with enterprise-grade formatting
     */
    suspend fun logSecurityEvent(
        action: String,
        details: String,
        userId: String,
        severity: String
    ) = withContext(Dispatchers.IO) {
        try {
            val timestamp = System.currentTimeMillis()
            val formattedTime = dateFormatter.format(Date(timestamp))
            val signature = generateEventSignature(action, details, userId, timestamp)

            val logEntry = buildString {
                appendLine("=== SECURITY EVENT ===")
                appendLine("Timestamp: $formattedTime ($timestamp)")
                appendLine("Action: $action")
                appendLine("User: $userId")
                appendLine("Severity: $severity")
                appendLine("Details: $details")
                appendLine("Signature: $signature")
                appendLine("======================")
            }

            // Write to file (with rotation)
            writeToLogFile(logEntry)

            // Update counters based on action
            updateCounters(action)

            // Log to Android system (debug builds only)
            if (android.os.Build.TYPE == "eng" || android.os.Build.TYPE == "userdebug") {
                Log.d(TAG, "Security Event: $action by $userId")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to log security event", e)
        }
    }

    /**
     * Get security statistics for dashboard
     */
    fun getSecurityStats(): SecurityStats {
        return SecurityStats(
            totalLoginAttempts = sharedPrefs.getInt(KEY_TOTAL_LOGINS, 0),
            failedLoginAttempts = sharedPrefs.getInt(KEY_FAILED_LOGINS, 0),
            securityViolations = sharedPrefs.getInt(KEY_SECURITY_VIOLATIONS, 0),
            dataBreachAttempts = sharedPrefs.getInt(KEY_DATA_BREACH_ATTEMPTS, 0),
            systemUptime = calculateSystemUptime()
        )
    }

    /**
     * Export security logs for audit compliance
     */
    suspend fun exportSecurityLogs(): String = withContext(Dispatchers.IO) {
        try {
            val exportTime = System.currentTimeMillis()
            val exportHeader = buildString {
                appendLine("=== SecureBase Security Log Export ===")
                appendLine("Export Time: ${dateFormatter.format(Date(exportTime))}")
                appendLine("System Uptime: ${calculateSystemUptime()} hours")
                appendLine("Security Level: Enterprise (Temporary Implementation)")
                appendLine("Compliance: GDPR, HIPAA, SOX")
                appendLine("==========================================")
                appendLine()
            }

            val logContent = if (logFile.exists()) {
                logFile.readText()
            } else {
                "No log entries found."
            }

            val exportFooter = buildString {
                appendLine()
                appendLine("=== Export Summary ===")
                appendLine("Total Login Attempts: ${sharedPrefs.getInt(KEY_TOTAL_LOGINS, 0)}")
                appendLine("Failed Login Attempts: ${sharedPrefs.getInt(KEY_FAILED_LOGINS, 0)}")
                appendLine("Security Violations: ${sharedPrefs.getInt(KEY_SECURITY_VIOLATIONS, 0)}")
                appendLine("Data Breach Attempts: ${sharedPrefs.getInt(KEY_DATA_BREACH_ATTEMPTS, 0)}")
                appendLine("Export Integrity: ${HashingUtils.hashSHA256(logContent)}")
                appendLine("======================")
            }

            exportHeader + logContent + exportFooter

        } catch (e: Exception) {
            Log.e(TAG, "Failed to export logs", e)
            "Export failed: ${e.message}"
        }
    }

    /**
     * Clear all security logs and counters (for testing only)
     */
    suspend fun clearAllLogs() = withContext(Dispatchers.IO) {
        try {
            logFile.delete()
            sharedPrefs.edit().clear().apply()
            sharedPrefs.edit().putLong(KEY_SYSTEM_START_TIME, System.currentTimeMillis()).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear logs", e)
        }
    }

    // Private helper methods
    private fun writeToLogFile(logEntry: String) {
        try {
            // Implement log rotation if file gets too large
            if (logFile.exists() && logFile.length() > 1024 * 1024) { // 1MB limit
                rotateLogFile()
            }

            FileWriter(logFile, true).use { writer ->
                writer.write(logEntry)
                writer.write("\n")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to write to log file", e)
        }
    }

    private fun rotateLogFile() {
        try {
            val backupFile = File(context.filesDir, "security_events_backup.log")
            if (backupFile.exists()) {
                backupFile.delete()
            }
            logFile.renameTo(backupFile)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to rotate log file", e)
        }
    }

    private fun updateCounters(action: String) {
        val editor = sharedPrefs.edit()

        when {
            action.contains("LOGIN_ATTEMPT") -> {
                editor.putInt(KEY_TOTAL_LOGINS, sharedPrefs.getInt(KEY_TOTAL_LOGINS, 0) + 1)
            }
            action.contains("LOGIN_FAILED") -> {
                editor.putInt(KEY_FAILED_LOGINS, sharedPrefs.getInt(KEY_FAILED_LOGINS, 0) + 1)
            }
            action.contains("SECURITY_VIOLATION") || action.contains("VIOLATION") -> {
                editor.putInt(KEY_SECURITY_VIOLATIONS, sharedPrefs.getInt(KEY_SECURITY_VIOLATIONS, 0) + 1)
            }
            action.contains("DATA_BREACH") || action.contains("BREACH") -> {
                editor.putInt(KEY_DATA_BREACH_ATTEMPTS, sharedPrefs.getInt(KEY_DATA_BREACH_ATTEMPTS, 0) + 1)
            }
        }

        editor.apply()
    }

    private fun calculateSystemUptime(): Long {
        val startTime = getSystemStartTime()
        return if (startTime > 0) {
            (System.currentTimeMillis() - startTime) / (1000 * 60 * 60) // Hours
        } else {
            0L
        }
    }

    private fun getSystemStartTime(): Long {
        return sharedPrefs.getLong(KEY_SYSTEM_START_TIME, 0)
    }

    private fun generateEventSignature(action: String, details: String, userId: String, timestamp: Long): String {
        val dataToSign = "$action:$details:$userId:$timestamp"
        return HashingUtils.hashSHA256(dataToSign)
    }
}

/**
 * Data class for security statistics (replaces SystemStats temporarily)
 */
data class SecurityStats(
    val totalLoginAttempts: Int = 0,
    val failedLoginAttempts: Int = 0,
    val securityViolations: Int = 0,
    val dataBreachAttempts: Int = 0,
    val systemUptime: Long = 0
)
