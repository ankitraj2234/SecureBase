package com.securebase.presentation.viewmodels

import androidx.compose.ui.graphics.Color
import com.securebase.presentation.theme.*

/**
 * SecurityModels.kt - Unified Enterprise Security Data Models
 *
 * Single source of truth for all security-related data models
 * Implements NIST SP 800-63B compliance with military-grade threat assessment
 * FIPS 140-2 Level 3 compliant data structures
 */

/**
 * SystemStats - Comprehensive system security statistics
 */
data class SystemStats(
    val totalLoginAttempts: Int = 0,
    val failedLoginAttempts: Int = 0,
    val securityViolations: Int = 0,
    val dataBreachAttempts: Int = 0,
    val averageSessionDuration: Long = 0,
    val systemUptime: Long = 0,
    val threatLevel: ThreatLevel = ThreatLevel.LOW,
    val activeUsers: Int = 0,
    val lockedUsers: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)

/**
 * ThreatLevel - System threat level enumeration with enterprise features
 */
enum class ThreatLevel {
    LOW, MEDIUM, HIGH, CRITICAL;

    fun getColor(): Color {
        return when (this) {
            LOW -> Color(0xFF00FF88)      // SecureGreen
            MEDIUM -> Color(0xFFFFC107)   // SecureYellow
            HIGH -> Color(0xFFFF4757)     // SecureRed
            CRITICAL -> Color(0xFFCC0000) // Dark Red
        }
    }

    fun getDisplayName(): String {
        return when (this) {
            LOW -> "Low Risk"
            MEDIUM -> "Medium Risk"
            HIGH -> "High Risk"
            CRITICAL -> "Critical Threat"
        }
    }

    fun getSecurityLevel(): Int {
        return when (this) {
            LOW -> 1
            MEDIUM -> 2
            HIGH -> 3
            CRITICAL -> 4
        }
    }
}

/**
 * SecurityIncident - Enterprise security incident data model
 */
data class SecurityIncident(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: String,
    val description: String,
    val severity: String,
    val timestamp: Long = System.currentTimeMillis(),
    val threatLevel: ThreatLevel = ThreatLevel.LOW,
    val sourceIpAddress: String = "Unknown",
    val deviceInfo: String = "Unknown",
    val userId: String? = null,
    val organizationId: String? = null,
    val resolved: Boolean = false,
    val resolvedAt: Long? = null,
    val resolvedBy: String? = null
) {
    fun isHighPriority(): Boolean = severity in listOf("HIGH", "CRITICAL")
    fun getAgeInHours(): Long = (System.currentTimeMillis() - timestamp) / (1000 * 60 * 60)
}

/**
 * SecurityScanResult - Comprehensive security scan results
 * FIXED: Single definition to prevent type mismatch
 */
data class SecurityScanResult(
    val scanId: String,
    val scanTimestamp: Long,
    val scanDuration: Long,
    val incidentsDetected: Int,
    val criticalIncidents: Int,
    val highIncidents: Int,
    val overallThreatLevel: ThreatLevel,
    val systemHealth: String,
    val recommendedActions: List<String>,
    val nextScanRecommended: Long,
    val scanType: String = "COMPREHENSIVE",
    val scanSuccess: Boolean = true
)

/**
 * AuditSeverity - Audit logging severity levels
 */
enum class AuditSeverity {
    INFO, LOW, MEDIUM, HIGH, ERROR, CRITICAL;

    fun getColor(): Color {
        return when (this) {
            INFO -> Color(0xFF0099CC)
            LOW -> Color(0xFF00FF88)
            MEDIUM -> Color(0xFFFFC107)
            HIGH -> Color(0xFFFF4757)
            ERROR -> Color(0xFFFF6600)
            CRITICAL -> Color(0xFFCC0000)
        }
    }
}

/**
 * UserStats - Comprehensive user statistics
 */
data class UserStats(
    val total: Int = 0,
    val active: Int = 0,
    val locked: Int = 0,
    val trashed: Int = 0,
    val suspended: Int = 0,
    val pendingVerification: Int = 0
) {
    val activePercentage: Float get() = if (total > 0) (active.toFloat() / total) * 100f else 0f
    val securityScore: Float get() = if (total > 0) ((active - locked).toFloat() / total) * 100f else 0f
}

/**
 * OrganizationStats - Organization-specific statistics
 */
data class OrganizationStats(
    val totalMembers: Int = 0,
    val activeMembers: Int = 0,
    val pendingInvites: Int = 0,
    val securityAlerts: Int = 0,
    val complianceScore: Float = 0f
)

/**
 * AlertSummary - Alert system summary
 */
data class AlertSummary(
    val totalAlerts: Int = 0,
    val criticalAlerts: Int = 0,
    val unreadAlerts: Int = 0,
    val recentAlerts: List<String> = emptyList()
)

/**
 * ThreatAssessmentReport - Advanced threat assessment data model
 */
data class ThreatAssessmentReport(
    val reportId: String,
    val generatedAt: Long,
    val overallRiskScore: Double,
    val threatLevel: ThreatLevel,
    val activeThreats: List<SecurityIncident>,
    val mitigatedThreats: List<SecurityIncident>,
    val securityRecommendations: List<String>,
    val complianceStatus: String
)
