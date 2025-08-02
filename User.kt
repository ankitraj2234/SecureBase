package com.securebase.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import com.securebase.domain.models.UserRole
import java.util.*

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["organizationId"])
    ]
)
data class User(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: ByteArray, // PBKDF2 hash
    val passwordSalt: ByteArray, // Random salt
    val role: UserRole,
    val organizationId: String? = null,
    val isActive: Boolean = true,
    val isEmailVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long? = null,
    val loginAttempts: Int = 0,
    val lockedUntil: Long? = null,
    val twoFactorEnabled: Boolean = true,
    val twoFactorSecret: String? = null,

    // Tracking information
    val registrationIpAddress: String,
    val registrationDeviceName: String,
    val registrationLatitude: Double,
    val registrationLongitude: Double,
    val registrationLocationName: String,

    val lastLoginIpAddress: String? = null,
    val lastLoginDeviceName: String? = null,
    val lastLoginLatitude: Double? = null,
    val lastLoginLongitude: Double? = null,
    val lastLoginLocationName: String? = null,

    // Soft delete
    val deletedAt: Long? = null,
    val isInTrash: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as User

        if (id != other.id) return false
        if (email != other.email) return false
        if (!passwordHash.contentEquals(other.passwordHash)) return false
        if (!passwordSalt.contentEquals(other.passwordSalt)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + email.hashCode()
        result = 31 * result + passwordHash.contentHashCode()
        result = 31 * result + passwordSalt.contentHashCode()
        return result
    }
}
