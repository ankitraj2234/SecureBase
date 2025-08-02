package com.securebase.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import java.util.*

@Entity(
    tableName = "alerts",
    indices = [
        Index(value = ["recipientId"]),
        Index(value = ["organizationId"])
    ]
)
data class Alert(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val senderId: String,
    val senderName: String,
    val recipientId: String? = null, // Null for broadcast alerts
    val organizationId: String? = null, // Null for global alerts
    val isGlobal: Boolean = false,
    val priority: AlertPriority = AlertPriority.MEDIUM,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val readAt: Long? = null
)

enum class AlertPriority {
    LOW, MEDIUM, HIGH, CRITICAL
}

fun AlertPriority.getColor(): androidx.compose.ui.graphics.Color {
    return when (this) {
        AlertPriority.LOW -> androidx.compose.ui.graphics.Color(0xFF00CC66)
        AlertPriority.MEDIUM -> androidx.compose.ui.graphics.Color(0xFFFF9500)
        AlertPriority.HIGH -> androidx.compose.ui.graphics.Color(0xFFFF3366)
        AlertPriority.CRITICAL -> androidx.compose.ui.graphics.Color(0xFFCC0000)
    }
}
