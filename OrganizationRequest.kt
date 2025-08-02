package com.securebase.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import com.securebase.domain.models.OrganizationType
import com.securebase.domain.models.RequestStatus
import java.util.*

@Entity(
    tableName = "organization_requests",
    indices = [
        Index(value = ["adminEmail"]),
        Index(value = ["organizationName", "organizationType"])
    ]
)
data class OrganizationRequest(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val adminName: String,
    val adminEmail: String,
    val adminPhone: String,
    val organizationName: String,
    val organizationType: OrganizationType,
    val status: RequestStatus = RequestStatus.PENDING,

    // Tracking information
    val requestIpAddress: String,
    val requestDeviceName: String,
    val requestLatitude: Double,
    val requestLongitude: Double,
    val requestLocationName: String,

    // Timestamps
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null,
    val expiresAt: Long = System.currentTimeMillis() + (2 * 24 * 60 * 60 * 1000), // 2 days

    // Review information
    val reviewedBy: String? = null,
    val reviewNotes: String? = null,

    // Password hash for approved requests
    val passwordHash: ByteArray? = null,
    val passwordSalt: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as OrganizationRequest

        if (id != other.id) return false
        if (adminEmail != other.adminEmail) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + adminEmail.hashCode()
        return result
    }
}
