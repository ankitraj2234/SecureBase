package com.securebase.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import com.securebase.domain.models.OrganizationType
import java.util.*

@Entity(
    tableName = "organizations",
    indices = [
        Index(value = ["name", "type"], unique = true)
    ]
)
data class Organization(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: OrganizationType,
    val adminId: String,
    val description: String? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),

    // Approval information
    val approvedBy: String, // Security Admin ID
    val approvedAt: Long,

    // Statistics
    val memberCount: Int = 0,
    val maxMembers: Int = 1000,

    // Soft delete
    val deletedAt: Long? = null
)
