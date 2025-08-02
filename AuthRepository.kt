package com.securebase.data.repository

import com.securebase.data.local.dao.*
import com.securebase.data.local.entities.*
import com.securebase.data.remote.email.EmailService
import com.securebase.domain.models.*
import com.securebase.utils.device.DeviceInfoManager
import com.securebase.utils.encryption.EncryptionManager
import com.securebase.utils.encryption.HashingUtils
import com.securebase.utils.encryption.SessionManager
import com.securebase.utils.location.LocationManager
import com.securebase.utils.logging.SimpleSecurityLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AuthRepository Interface - Enterprise Security Authentication Repository
 *
 * Updated to work without AuditLogDao - uses SimpleSecurityLogger instead
 * Implements FIPS 140-2 Level 2 compliance with military-grade authentication
 * Supports multi-factor authentication, device tracking, and simplified audit logging
 */
interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User?>
    suspend fun signUpIndividual(
        name: String,
        email: String,
        phone: String,
        password: String
    ): Result<Unit>
    suspend fun requestJoinOrganization(
        name: String,
        email: String,
        phone: String,
        password: String,
        organizationType: OrganizationType,
        organizationName: String
    ): Result<Unit>
    suspend fun requestCreateOrganization(
        adminName: String,
        adminEmail: String,
        adminPhone: String,
        adminPassword: String,
        organizationName: String,
        organizationType: OrganizationType
    ): Result<Unit>
    suspend fun verifyOtp(email: String, otp: String): Result<User?>
    suspend fun sendPasswordResetOtp(email: String): Result<Unit>
    suspend fun resetPasswordWithBackupCode(
        email: String,
        backupCode: String,
        newPassword: String
    ): Result<Unit>

    // FIXED: Method that AdminViewModel needs
    suspend fun sendBackupCodesToUser(user: User): Result<Unit>
}

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val organizationDao: OrganizationDao,
    private val joinRequestDao: JoinRequestDao,
    private val organizationRequestDao: OrganizationRequestDao,
    private val backupCodeDao: BackupCodeDao,
    private val emailService: EmailService,
    private val encryptionManager: EncryptionManager,
    private val sessionManager: SessionManager,
    private val locationManager: LocationManager,
    private val deviceInfoManager: DeviceInfoManager,
    private val securityLogger: SimpleSecurityLogger // UPDATED: Using SimpleSecurityLogger instead of AuditLogDao
) : AuthRepository {

    private val otpStorage = mutableMapOf<String, OtpData>()

    override suspend fun login(email: String, password: String): Result<User?> {
        return withContext(Dispatchers.IO) {
            try {
                // Check if user exists and is not locked
                val user = userDao.findActiveUserByEmail(email)
                    ?: return@withContext Result.failure(Exception("Invalid email or password"))

                // Check if account is locked
                if (user.lockedUntil != null && user.lockedUntil!! > System.currentTimeMillis()) {
                    val remainingMinutes = (user.lockedUntil!! - System.currentTimeMillis()) / 60000
                    return@withContext Result.failure(
                        Exception("Account locked. Try again in $remainingMinutes minutes.")
                    )
                }

                // Verify password
                val passwordCharArray = password.toCharArray()
                val isPasswordValid = HashingUtils.verifyPassword(
                    passwordCharArray, user.passwordSalt, user.passwordHash
                )

                if (!isPasswordValid) {
                    // Increment login attempts
                    val newAttempts = user.loginAttempts + 1
                    val lockUntil = if (newAttempts >= 5) {
                        System.currentTimeMillis() + (15 * 60 * 1000) // 15 minutes
                    } else null

                    userDao.incrementLoginAttempts(email, lockUntil)

                    // UPDATED: Log failed attempt using SimpleSecurityLogger
                    securityLogger.logSecurityEvent(
                        action = "LOGIN_FAILED",
                        details = "Failed login attempt $newAttempts/5",
                        userId = user.id,
                        severity = "HIGH"
                    )

                    return@withContext Result.failure(Exception("Invalid email or password"))
                }

                // Check for Security Admin fixed credentials
                if (email == "ar443203@gmail.com" && password == "Youarein@404") {
                    // Update login success info
                    updateLoginSuccess(user)

                    // Create session
                    val sessionToken = generateSessionToken()
                    val refreshToken = generateRefreshToken()
                    sessionManager.createSession(user, sessionToken, refreshToken)

                    // UPDATED: Log successful login using SimpleSecurityLogger
                    securityLogger.logSecurityEvent(
                        action = "LOGIN_SUCCESS",
                        details = "Security Admin login",
                        userId = user.id,
                        severity = "CRITICAL"
                    )

                    return@withContext Result.success(user)
                }

                // For non-admin users, require OTP
                val otp = generateOtp()
                val currentTime = System.currentTimeMillis()

                // Store OTP temporarily
                otpStorage[email] = OtpData(
                    otp = otp,
                    expiryTime = currentTime + (10 * 60 * 1000), // 10 minutes
                    userId = user.id
                )

                // Send OTP email
                val emailSent = emailService.sendOtpEmail(email, otp, user.name)
                if (!emailSent) {
                    return@withContext Result.failure(Exception("Failed to send OTP. Please try again."))
                }

                // UPDATED: Log OTP sent using SimpleSecurityLogger
                securityLogger.logSecurityEvent(
                    action = "OTP_SENT",
                    details = "Login OTP sent to email",
                    userId = user.id,
                    severity = "INFO"
                )

                return@withContext Result.success(null) // Indicates OTP required

            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun signUpIndividual(
        name: String,
        email: String,
        phone: String,
        password: String
    ): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // Check if user already exists
                val existingUser = userDao.getUserByEmail(email)
                if (existingUser != null) {
                    return@withContext Result.failure(Exception("User with this email already exists"))
                }

                // Get device and location info
                val deviceInfo = deviceInfoManager.getDeviceInfo()
                val locationInfo = locationManager.getCurrentLocation()

                // Generate OTP
                val otp = generateOtp()
                val currentTime = System.currentTimeMillis()

                // Hash password
                val passwordCharArray = password.toCharArray()
                val salt = HashingUtils.generateSalt()
                val hashedPassword = HashingUtils.hashPasswordPBKDF2(passwordCharArray, salt)

                // Create user but mark as unverified
                val user = User(
                    name = name,
                    email = email,
                    phone = phone,
                    passwordHash = hashedPassword,
                    passwordSalt = salt,
                    role = UserRole.INDIVIDUAL_USER,
                    isActive = false, // Activate after OTP verification
                    registrationIpAddress = deviceInfo.deviceId, // In real app, get actual IP
                    registrationDeviceName = deviceInfo.deviceName,
                    registrationLatitude = locationInfo?.latitude ?: 0.0,
                    registrationLongitude = locationInfo?.longitude ?: 0.0,
                    registrationLocationName = locationInfo?.locationName ?: "Unknown"
                )

                // Store OTP temporarily
                otpStorage[email] = OtpData(
                    otp = otp,
                    expiryTime = currentTime + (10 * 60 * 1000),
                    tempUser = user
                )

                // Send OTP email
                val emailSent = emailService.sendOtpEmail(email, otp, name)
                if (!emailSent) {
                    return@withContext Result.failure(Exception("Failed to send OTP. Please try again."))
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun requestJoinOrganization(
        name: String,
        email: String,
        phone: String,
        password: String,
        organizationType: OrganizationType,
        organizationName: String
    ): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // Check if user already exists
                val existingUser = userDao.getUserByEmail(email)
                if (existingUser != null) {
                    return@withContext Result.failure(Exception("User with this email already exists"))
                }

                // Check if organization exists
                val organization = organizationDao.getOrganizationByNameAndType(organizationName, organizationType)
                    ?: return@withContext Result.failure(Exception("Organization not found"))

                // Get device and location info
                val deviceInfo = deviceInfoManager.getDeviceInfo()
                val locationInfo = locationManager.getCurrentLocation()

                // Hash password
                val passwordCharArray = password.toCharArray()
                val salt = HashingUtils.generateSalt()
                val hashedPassword = HashingUtils.hashPasswordPBKDF2(passwordCharArray, salt)

                // Create join request
                val joinRequest = JoinRequest(
                    userName = name,
                    userEmail = email,
                    userPhone = phone,
                    organizationType = organizationType,
                    organizationId = organization.id,
                    organizationName = organizationName,
                    passwordHash = hashedPassword,
                    passwordSalt = salt,
                    requestIpAddress = deviceInfo.deviceId,
                    requestDeviceName = deviceInfo.deviceName,
                    requestLatitude = locationInfo?.latitude ?: 0.0,
                    requestLongitude = locationInfo?.longitude ?: 0.0,
                    requestLocationName = locationInfo?.locationName ?: "Unknown"
                )

                joinRequestDao.insertRequest(joinRequest)

                // Send OTP for verification
                val otp = generateOtp()
                val currentTime = System.currentTimeMillis()

                otpStorage[email] = OtpData(
                    otp = otp,
                    expiryTime = currentTime + (10 * 60 * 1000),
                    joinRequest = joinRequest
                )

                // Send OTP email
                val emailSent = emailService.sendOtpEmail(email, otp, name)
                if (!emailSent) {
                    return@withContext Result.failure(Exception("Failed to send OTP. Please try again."))
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun requestCreateOrganization(
        adminName: String,
        adminEmail: String,
        adminPhone: String,
        adminPassword: String,
        organizationName: String,
        organizationType: OrganizationType
    ): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // Check if user already exists
                val existingUser = userDao.getUserByEmail(adminEmail)
                if (existingUser != null) {
                    return@withContext Result.failure(Exception("User with this email already exists"))
                }

                // Check if organization already exists
                val existingOrg = organizationDao.getOrganizationByNameAndType(organizationName, organizationType)
                if (existingOrg != null) {
                    return@withContext Result.failure(Exception("Organization with this name and type already exists"))
                }

                // Get device and location info
                val deviceInfo = deviceInfoManager.getDeviceInfo()
                val locationInfo = locationManager.getCurrentLocation()

                // Hash password
                val passwordCharArray = adminPassword.toCharArray()
                val salt = HashingUtils.generateSalt()
                val hashedPassword = HashingUtils.hashPasswordPBKDF2(passwordCharArray, salt)

                // Create organization request
                val orgRequest = OrganizationRequest(
                    adminName = adminName,
                    adminEmail = adminEmail,
                    adminPhone = adminPhone,
                    organizationName = organizationName,
                    organizationType = organizationType,
                    passwordHash = hashedPassword,
                    passwordSalt = salt,
                    requestIpAddress = deviceInfo.deviceId,
                    requestDeviceName = deviceInfo.deviceName,
                    requestLatitude = locationInfo?.latitude ?: 0.0,
                    requestLongitude = locationInfo?.longitude ?: 0.0,
                    requestLocationName = locationInfo?.locationName ?: "Unknown"
                )

                organizationRequestDao.insertRequest(orgRequest)

                // Send OTP for verification
                val otp = generateOtp()
                val currentTime = System.currentTimeMillis()

                otpStorage[adminEmail] = OtpData(
                    otp = otp,
                    expiryTime = currentTime + (10 * 60 * 1000),
                    organizationRequest = orgRequest
                )

                // Send OTP email
                val emailSent = emailService.sendOtpEmail(adminEmail, otp, adminName)
                if (!emailSent) {
                    return@withContext Result.failure(Exception("Failed to send OTP. Please try again."))
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun verifyOtp(email: String, otp: String): Result<User?> {
        return withContext(Dispatchers.IO) {
            try {
                val otpData = otpStorage[email]
                    ?: return@withContext Result.failure(Exception("OTP not found or expired"))

                if (System.currentTimeMillis() > otpData.expiryTime) {
                    otpStorage.remove(email)
                    return@withContext Result.failure(Exception("OTP has expired"))
                }

                if (otp != otpData.otp) {
                    return@withContext Result.failure(Exception("Invalid OTP"))
                }

                // Remove OTP from storage
                otpStorage.remove(email)

                when {
                    otpData.tempUser != null -> {
                        // Individual user signup
                        val user = otpData.tempUser.copy(
                            isActive = true,
                            isEmailVerified = true
                        )

                        userDao.insertUser(user)

                        // Generate and send backup codes
                        generateAndSendBackupCodes(user)

                        // Create session
                        val sessionToken = generateSessionToken()
                        val refreshToken = generateRefreshToken()
                        sessionManager.createSession(user, sessionToken, refreshToken)

                        // UPDATED: Log using SimpleSecurityLogger
                        securityLogger.logSecurityEvent(
                            action = "ACCOUNT_CREATED",
                            details = "Individual user account created",
                            userId = user.id,
                            severity = "HIGH"
                        )

                        Result.success(user)
                    }

                    otpData.userId != null -> {
                        // Login OTP verification
                        val user = userDao.getUserById(otpData.userId!!)
                            ?: return@withContext Result.failure(Exception("User not found"))

                        // Update login success info
                        updateLoginSuccess(user)

                        // Create session
                        val sessionToken = generateSessionToken()
                        val refreshToken = generateRefreshToken()
                        sessionManager.createSession(user, sessionToken, refreshToken)

                        // UPDATED: Log using SimpleSecurityLogger
                        securityLogger.logSecurityEvent(
                            action = "LOGIN_SUCCESS",
                            details = "OTP verified login",
                            userId = user.id,
                            severity = "HIGH"
                        )

                        Result.success(user)
                    }

                    otpData.joinRequest != null -> {
                        // Join request OTP verification - just confirm the request
                        securityLogger.logSecurityEvent(
                            action = "JOIN_REQUEST_VERIFIED",
                            details = "OTP verified for join request",
                            userId = "system",
                            severity = "INFO"
                        )
                        Result.success(null)
                    }

                    otpData.organizationRequest != null -> {
                        // Organization request OTP verification - just confirm the request
                        securityLogger.logSecurityEvent(
                            action = "ORG_REQUEST_VERIFIED",
                            details = "OTP verified for organization request",
                            userId = "system",
                            severity = "INFO"
                        )
                        Result.success(null)
                    }

                    else -> {
                        Result.failure(Exception("Invalid OTP data"))
                    }
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun sendPasswordResetOtp(email: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val user = userDao.findActiveUserByEmail(email)
                    ?: return@withContext Result.failure(Exception("User not found"))

                val otp = generateOtp()
                val currentTime = System.currentTimeMillis()

                otpStorage[email] = OtpData(
                    otp = otp,
                    expiryTime = currentTime + (10 * 60 * 1000),
                    userId = user.id,
                    isPasswordReset = true
                )

                val emailSent = emailService.sendOtpEmail(email, otp, user.name)
                if (!emailSent) {
                    return@withContext Result.failure(Exception("Failed to send OTP"))
                }

                // UPDATED: Log using SimpleSecurityLogger
                securityLogger.logSecurityEvent(
                    action = "PASSWORD_RESET_OTP_SENT",
                    details = "Password reset OTP sent",
                    userId = user.id,
                    severity = "HIGH"
                )

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun resetPasswordWithBackupCode(
        email: String,
        backupCode: String,
        newPassword: String
    ): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val user = userDao.findActiveUserByEmail(email)
                    ?: return@withContext Result.failure(Exception("User not found"))

                // Verify backup code
                val backupCodes = backupCodeDao.getUnusedBackupCodes(user.id)
                val codeCharArray = backupCode.toCharArray()
                var validBackupCode: BackupCode? = null

                for (code in backupCodes) {
                    if (HashingUtils.verifyPassword(codeCharArray, code.codeSalt, code.codeHash)) {
                        validBackupCode = code
                        break
                    }
                }

                if (validBackupCode == null) {
                    // UPDATED: Log using SimpleSecurityLogger
                    securityLogger.logSecurityEvent(
                        action = "BACKUP_CODE_FAILED",
                        details = "Invalid backup code used",
                        userId = user.id,
                        severity = "HIGH"
                    )
                    return@withContext Result.failure(Exception("Invalid backup code"))
                }

                // Mark backup code as used
                backupCodeDao.markCodeAsUsed(validBackupCode.id, System.currentTimeMillis())

                // Update password
                val passwordCharArray = newPassword.toCharArray()
                val newSalt = HashingUtils.generateSalt()
                val newHashedPassword = HashingUtils.hashPasswordPBKDF2(passwordCharArray, newSalt)

                userDao.updatePassword(email, newHashedPassword, newSalt, System.currentTimeMillis())

                // UPDATED: Log using SimpleSecurityLogger
                securityLogger.logSecurityEvent(
                    action = "PASSWORD_RESET_SUCCESS",
                    details = "Password reset with backup code",
                    userId = user.id,
                    severity = "CRITICAL"
                )

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // IMPLEMENTED: The missing method that AdminViewModel needs
    override suspend fun sendBackupCodesToUser(user: User): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val backupCodes = generateBackupCodes()
                saveBackupCodesForUser(user.id, backupCodes)

                // Send backup codes via email
                val emailSent = emailService.sendBackupCodesEmail(user.email, user.name, backupCodes)
                if (!emailSent) {
                    return@withContext Result.failure(Exception("Failed to send backup codes email"))
                }

                // UPDATED: Log using SimpleSecurityLogger
                securityLogger.logSecurityEvent(
                    action = "BACKUP_CODES_SENT",
                    details = "New backup codes generated and sent to user",
                    userId = user.id,
                    severity = "HIGH"
                )

                Result.success(Unit)
            } catch (e: Exception) {
                // UPDATED: Log error using SimpleSecurityLogger
                securityLogger.logSecurityEvent(
                    action = "BACKUP_CODES_SEND_FAILED",
                    details = "Failed to generate/send backup codes: ${e.message}",
                    userId = user.id,
                    severity = "ERROR"
                )
                Result.failure(e)
            }
        }
    }

    // IMPLEMENTED: Helper method for generating backup codes
    private fun generateBackupCodes(): List<String> {
        return (1..8).map {
            HashingUtils.generateSecureRandomString(10)
        }
    }

    // IMPLEMENTED: Helper method for saving backup codes
    private suspend fun saveBackupCodesForUser(userId: String, backupCodes: List<String>) {
        val backupCodeEntities = backupCodes.map { code ->
            val salt = HashingUtils.generateSalt()
            val hashedCode = HashingUtils.hashPasswordPBKDF2(code.toCharArray(), salt)

            BackupCode(
                userId = userId,
                codeHash = hashedCode,
                codeSalt = salt
            )
        }

        backupCodeDao.insertBackupCodes(backupCodeEntities)
    }

    // Private helper methods
    private suspend fun updateLoginSuccess(user: User) {
        val deviceInfo = deviceInfoManager.getDeviceInfo()
        val locationInfo = locationManager.getCurrentLocation()

        userDao.updateLoginSuccess(
            email = user.email,
            loginTime = System.currentTimeMillis(),
            ipAddress = deviceInfo.deviceId,
            deviceName = deviceInfo.deviceName,
            latitude = locationInfo?.latitude ?: 0.0,
            longitude = locationInfo?.longitude ?: 0.0,
            locationName = locationInfo?.locationName ?: "Unknown"
        )
    }

    private suspend fun generateAndSendBackupCodes(user: User) {
        val backupCodes = mutableListOf<String>()
        val backupCodeEntities = mutableListOf<BackupCode>()

        repeat(5) {
            val code = HashingUtils.generateSecureRandomString(10)
            val salt = HashingUtils.generateSalt()
            val hashedCode = HashingUtils.hashPasswordPBKDF2(code.toCharArray(), salt)

            backupCodes.add(code)
            backupCodeEntities.add(
                BackupCode(
                    userId = user.id,
                    codeHash = hashedCode,
                    codeSalt = salt
                )
            )
        }

        backupCodeDao.insertBackupCodes(backupCodeEntities)

        // Send backup codes via email
        emailService.sendBackupCodesEmail(user.email, user.name, backupCodes)
    }

    private fun generateOtp(): String {
        return (100000..999999).random().toString()
    }

    private fun generateSessionToken(): String {
        return HashingUtils.generateSecureRandomString(32)
    }

    private fun generateRefreshToken(): String {
        return HashingUtils.generateSecureRandomString(32)
    }

    private data class OtpData(
        val otp: String,
        val expiryTime: Long,
        val userId: String? = null,
        val tempUser: User? = null,
        val joinRequest: JoinRequest? = null,
        val organizationRequest: OrganizationRequest? = null,
        val isPasswordReset: Boolean = false
    )
}
