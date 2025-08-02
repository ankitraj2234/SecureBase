package com.securebase.data.local.dao

import androidx.room.*
import com.securebase.data.local.entities.User
import com.securebase.domain.models.UserRole
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE email = :email AND deletedAt IS NULL")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :userId AND deletedAt IS NULL")
    suspend fun getUserById(userId: String): User?

    @Query("SELECT * FROM users WHERE organizationId = :organizationId AND deletedAt IS NULL")
    fun getUsersByOrganization(organizationId: String): Flow<List<User>>

    @Query("SELECT * FROM users WHERE role = :role AND deletedAt IS NULL")
    fun getUsersByRole(role: UserRole): Flow<List<User>>

    @Query("SELECT * FROM users WHERE isInTrash = 1 AND deletedAt > :since")
    fun getTrashedUsers(since: Long): Flow<List<User>>

    @Query("SELECT COUNT(*) FROM users WHERE organizationId = :organizationId AND deletedAt IS NULL")
    suspend fun getOrganizationMemberCount(organizationId: String): Int

    @Query("UPDATE users SET loginAttempts = loginAttempts + 1, lockedUntil = :lockedUntil WHERE email = :email")
    suspend fun incrementLoginAttempts(email: String, lockedUntil: Long?)

    @Query("UPDATE users SET loginAttempts = 0, lockedUntil = NULL, lastLoginAt = :loginTime, lastLoginIpAddress = :ipAddress, lastLoginDeviceName = :deviceName, lastLoginLatitude = :latitude, lastLoginLongitude = :longitude, lastLoginLocationName = :locationName WHERE email = :email")
    suspend fun updateLoginSuccess(
        email: String,
        loginTime: Long,
        ipAddress: String,
        deviceName: String,
        latitude: Double,
        longitude: Double,
        locationName: String
    )

    @Query("UPDATE users SET passwordHash = :passwordHash, passwordSalt = :passwordSalt, updatedAt = :updatedAt WHERE email = :email")
    suspend fun updatePassword(email: String, passwordHash: ByteArray, passwordSalt: ByteArray, updatedAt: Long)

    @Query("UPDATE users SET isEmailVerified = 1, updatedAt = :updatedAt WHERE email = :email")
    suspend fun markEmailVerified(email: String, updatedAt: Long)

    @Query("UPDATE users SET isInTrash = 1, deletedAt = :deletedAt WHERE id = :userId")
    suspend fun moveToTrash(userId: String, deletedAt: Long)

    @Query("UPDATE users SET isInTrash = 0, deletedAt = NULL, updatedAt = :updatedAt WHERE id = :userId")
    suspend fun restoreFromTrash(userId: String, updatedAt: Long)

    @Query("DELETE FROM users WHERE deletedAt IS NOT NULL AND deletedAt < :before")
    suspend fun permanentlyDeleteExpiredUsers(before: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users WHERE email = :email AND isInTrash = 0")
    suspend fun findActiveUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE lockedUntil IS NOT NULL AND lockedUntil < :currentTime")
    suspend fun getExpiredLockedUsers(currentTime: Long): List<User>

    @Query("UPDATE users SET lockedUntil = NULL, loginAttempts = 0 WHERE id IN (:userIds)")
    suspend fun unlockUsers(userIds: List<String>)
}
