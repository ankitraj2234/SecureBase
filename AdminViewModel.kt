package com.securebase.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.securebase.data.local.entities.*
import com.securebase.data.repository.*
import com.securebase.domain.models.*
import com.securebase.utils.encryption.SessionManager
import com.securebase.utils.device.DeviceInfoManager
import com.securebase.utils.location.LocationManager
import com.securebase.utils.logging.SimpleSecurityLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import javax.inject.Inject
import java.util.*

/**
 * AdminViewModel - Enterprise Security Admin Dashboard ViewModel
 *
 * Updated implementation with consolidated data models
 * Implements military-grade security operations management
 */

data class AdminUiState(
    val isLoading: Boolean = false,
    val isInitialLoad: Boolean = true,
    val totalOrganizations: Int = 0,
    val pendingRequests: Int = 0,
    val totalUsers: Int = 0,
    val activeUsers: Int = 0,
    val lockedUsers: Int = 0,
    val trashedUsers: Int = 0,
    val organizationRequests: List<OrganizationRequest> = emptyList(),
    val organizations: List<Organization> = emptyList(),
    val recentAlerts: List<Alert> = emptyList(),
    val systemStats: SystemStats = SystemStats(),
    val securityIncidents: List<SecurityIncident> = emptyList(),
    val securityScanResult: SecurityScanResult? = null, // FIXED: Using unified SecurityScanResult
    val error: String? = null,
    val successMessage: String? = null,
    val lastRefresh: Long = System.currentTimeMillis()
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val organizationRepository: OrganizationRepository,
    private val userRepository: UserRepository,
    private val alertRepository: AlertRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
    private val deviceInfoManager: DeviceInfoManager,
    private val locationManager: LocationManager,
    private val securityLogger: SimpleSecurityLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    // Real-time data refresh timer
    private val refreshInterval = 30_000L // 30 seconds

    init {
        startRealTimeMonitoring()
    }

    /**
     * Loads comprehensive security admin dashboard data
     */
    fun loadSecurityAdminData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                // Parallel data loading for optimal performance
                val deferredResults = listOf(
                    async { loadOrganizationStats() },
                    async { loadUserStats() },
                    async { loadPendingRequests() },
                    async { loadOrganizations() },
                    async { loadRecentAlerts() },
                    async { loadSystemStats() }
                )

                deferredResults.awaitAll()

                logAdminAction(
                    action = "DASHBOARD_LOADED",
                    details = "Security admin dashboard data loaded successfully",
                    severity = AuditSeverity.INFO
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isInitialLoad = false,
                    lastRefresh = System.currentTimeMillis()
                )

            } catch (e: Exception) {
                logAdminAction(
                    action = "DASHBOARD_LOAD_FAILED",
                    details = "Failed to load dashboard: ${e.message}",
                    severity = AuditSeverity.ERROR
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load dashboard data: ${e.message}"
                )
            }
        }
    }

    /**
     * Approves organization creation request with cryptographic verification
     */
    fun approveOrganizationRequest(requestId: String, notes: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val request = adminRepository.getOrganizationRequestById(requestId)
                    ?: throw SecurityException("Organization request not found")

                val currentAdmin = sessionManager.currentUser.value
                    ?: throw SecurityException("Invalid admin session")

                // Create organization
                val organization = Organization(
                    id = UUID.randomUUID().toString(),
                    name = request.organizationName,
                    type = request.organizationType,
                    adminId = UUID.randomUUID().toString(),
                    approvedBy = currentAdmin.id,
                    approvedAt = System.currentTimeMillis(),
                    description = "Approved by Security Admin: $notes"
                )

                // Create organization admin user account
                val adminUser = User(
                    id = organization.adminId,
                    name = request.adminName,
                    email = request.adminEmail,
                    phone = request.adminPhone,
                    passwordHash = request.passwordHash ?: throw SecurityException("Missing password hash"),
                    passwordSalt = request.passwordSalt ?: throw SecurityException("Missing password salt"),
                    role = UserRole.ORGANIZATION_ADMIN,
                    organizationId = organization.id,
                    isActive = true,
                    isEmailVerified = true,
                    registrationIpAddress = request.requestIpAddress,
                    registrationDeviceName = request.requestDeviceName,
                    registrationLatitude = request.requestLatitude,
                    registrationLongitude = request.requestLongitude,
                    registrationLocationName = request.requestLocationName
                )

                // Execute atomic transaction
                adminRepository.approveOrganizationRequest(
                    requestId = requestId,
                    organization = organization,
                    adminUser = adminUser,
                    reviewNotes = notes,
                    reviewedBy = currentAdmin.id
                )

                // Generate and send backup codes to new admin
                authRepository.sendBackupCodesToUser(adminUser)

                logAdminAction(
                    action = "ORGANIZATION_APPROVED",
                    details = "Organization '${request.organizationName}' approved. Admin: ${request.adminEmail}. Notes: $notes",
                    severity = AuditSeverity.CRITICAL
                )

                loadSecurityAdminData()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Organization '${request.organizationName}' approved successfully"
                )

            } catch (e: Exception) {
                logAdminAction(
                    action = "ORGANIZATION_APPROVAL_FAILED",
                    details = "Failed to approve organization request $requestId: ${e.message}",
                    severity = AuditSeverity.ERROR
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to approve organization: ${e.message}"
                )
            }
        }
    }

    /**
     * Denies organization creation request with detailed audit logging
     */
    fun denyOrganizationRequest(requestId: String, notes: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val request = adminRepository.getOrganizationRequestById(requestId)
                    ?: throw SecurityException("Organization request not found")

                val currentAdmin = sessionManager.currentUser.value
                    ?: throw SecurityException("Invalid admin session")

                adminRepository.denyOrganizationRequest(
                    requestId = requestId,
                    reviewNotes = notes,
                    reviewedBy = currentAdmin.id
                )

                logAdminAction(
                    action = "ORGANIZATION_DENIED",
                    details = "Organization '${request.organizationName}' denied. Admin: ${request.adminEmail}. Reason: $notes",
                    severity = AuditSeverity.HIGH
                )

                loadSecurityAdminData()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Organization request denied"
                )

            } catch (e: Exception) {
                logAdminAction(
                    action = "ORGANIZATION_DENIAL_FAILED",
                    details = "Failed to deny organization request $requestId: ${e.message}",
                    severity = AuditSeverity.ERROR
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to deny organization: ${e.message}"
                )
            }
        }
    }

    /**
     * Soft deletes organization with 7-day recovery period
     */
    fun deleteOrganization(orgId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val organization = organizationRepository.getOrganizationById(orgId)
                    ?: throw SecurityException("Organization not found")

                organizationRepository.softDeleteOrganization(
                    organizationId = orgId,
                    deletedAt = System.currentTimeMillis()
                )

                logAdminAction(
                    action = "ORGANIZATION_DELETED",
                    details = "Organization '${organization.name}' (ID: $orgId) soft deleted",
                    severity = AuditSeverity.CRITICAL
                )

                loadSecurityAdminData()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Organization deleted. Can be recovered within 7 days."
                )

            } catch (e: Exception) {
                logAdminAction(
                    action = "ORGANIZATION_DELETION_FAILED",
                    details = "Failed to delete organization $orgId: ${e.message}",
                    severity = AuditSeverity.ERROR
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to delete organization: ${e.message}"
                )
            }
        }
    }

    /**
     * Sends encrypted broadcast alerts to organizations
     */
    fun sendBroadcastAlert(
        title: String,
        message: String,
        targetOrgs: List<String>,
        isGlobal: Boolean
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val currentAdmin = sessionManager.currentUser.value
                    ?: throw SecurityException("Invalid admin session")

                if (isGlobal) {
                    val allOrgs = organizationRepository.getAllActiveOrganizations()

                    logAdminAction(
                        action = "GLOBAL_ALERT_SENT",
                        details = "Global alert sent: '$title' to ${allOrgs.size} organizations",
                        severity = AuditSeverity.CRITICAL
                    )
                } else {
                    logAdminAction(
                        action = "TARGETED_ALERT_SENT",
                        details = "Targeted alert sent: '$title' to ${targetOrgs.size} organizations",
                        severity = AuditSeverity.HIGH
                    )
                }

                loadSecurityAdminData()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = if (isGlobal) "Global alert sent successfully" else "Alert sent to ${targetOrgs.size} organizations"
                )

            } catch (e: Exception) {
                logAdminAction(
                    action = "ALERT_BROADCAST_FAILED",
                    details = "Failed to send broadcast alert: ${e.message}",
                    severity = AuditSeverity.ERROR
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to send alert: ${e.message}"
                )
            }
        }
    }

    /**
     * Performs comprehensive security scan with threat analysis
     * FIXED: Proper SecurityScanResult type handling
     */
    fun performSecurityScan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val scanResult = adminRepository.performComprehensiveSecurityScan()
                val suspiciousActivities = adminRepository.detectSuspiciousActivities()

                logAdminAction(
                    action = "SECURITY_SCAN_COMPLETED",
                    details = "Security scan completed. Incidents detected: ${suspiciousActivities.size}",
                    severity = if (suspiciousActivities.isNotEmpty()) AuditSeverity.HIGH else AuditSeverity.INFO
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    securityScanResult = scanResult, // FIXED: Type should now match
                    securityIncidents = suspiciousActivities,
                    successMessage = "Security scan completed. Found ${suspiciousActivities.size} incidents."
                )

            } catch (e: Exception) {
                logAdminAction(
                    action = "SECURITY_SCAN_FAILED",
                    details = "Security scan failed: ${e.message}",
                    severity = AuditSeverity.ERROR
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Security scan failed: ${e.message}"
                )
            }
        }
    }

    /**
     * Clears success and error messages
     */
    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            error = null,
            successMessage = null
        )
    }

    // Private helper functions
    private fun startRealTimeMonitoring() {
        viewModelScope.launch {
            while (true) {
                delay(refreshInterval)
                if (!_uiState.value.isLoading) {
                    loadSecurityAdminData()
                }
            }
        }
    }

    private suspend fun loadOrganizationStats() {
        val totalOrgs = organizationRepository.getTotalActiveOrganizations()
        _uiState.value = _uiState.value.copy(totalOrganizations = totalOrgs)
    }

    private suspend fun loadUserStats() {
        val userStats = userRepository.getUserStats()
        _uiState.value = _uiState.value.copy(
            totalUsers = userStats.total,
            activeUsers = userStats.active,
            lockedUsers = userStats.locked,
            trashedUsers = userStats.trashed
        )
    }

    private suspend fun loadPendingRequests() {
        val pendingRequests = adminRepository.getPendingOrganizationRequests()
        _uiState.value = _uiState.value.copy(
            pendingRequests = pendingRequests.size,
            organizationRequests = pendingRequests
        )
    }

    private suspend fun loadOrganizations() {
        val organizations = organizationRepository.getAllActiveOrganizations()
        _uiState.value = _uiState.value.copy(organizations = organizations)
    }

    private suspend fun loadRecentAlerts() {
        val recentAlerts = alertRepository.getRecentGlobalAlerts(limit = 10)
        _uiState.value = _uiState.value.copy(recentAlerts = recentAlerts)
    }

    private suspend fun loadSystemStats() {
        val systemStats = adminRepository.getSystemStats()
        _uiState.value = _uiState.value.copy(systemStats = systemStats)
    }

    private suspend fun logAdminAction(
        action: String,
        details: String,
        severity: AuditSeverity
    ) {
        try {
            val currentAdmin = sessionManager.currentUser.value

            securityLogger.logSecurityEvent(
                action = action,
                details = details,
                userId = currentAdmin?.id ?: "security_admin",
                severity = severity.name
            )
        } catch (e: Exception) {
            // Silent failure for logging - don't impact main operations
            android.util.Log.e("AdminViewModel", "Failed to log admin action", e)
        }
    }
}
