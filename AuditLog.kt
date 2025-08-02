package com.securebase.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import java.util.*

@Entity(
    tableName = "audit_logs",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["action"]),
        Index(value = ["timestamp"])
    ]
)
data class AuditLog(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val userName: String,
    val action: String,
    val details: String,
    val ipAddress: String,
    val deviceName: String,
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val cryptographicSignature: String // HMAC signature for log integrity
)
