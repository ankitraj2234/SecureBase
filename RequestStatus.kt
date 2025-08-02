package com.securebase.domain.models

enum class RequestStatus {
    PENDING,
    APPROVED,
    DENIED,
    EXPIRED
}

fun RequestStatus.getDisplayName(): String {
    return when (this) {
        RequestStatus.PENDING -> "Pending"
        RequestStatus.APPROVED -> "Approved"
        RequestStatus.DENIED -> "Denied"
        RequestStatus.EXPIRED -> "Expired"
    }
}

fun RequestStatus.getColor(): androidx.compose.ui.graphics.Color {
    return when (this) {
        RequestStatus.PENDING -> androidx.compose.ui.graphics.Color(0xFFFF9500)
        RequestStatus.APPROVED -> androidx.compose.ui.graphics.Color(0xFF00CC66)
        RequestStatus.DENIED -> androidx.compose.ui.graphics.Color(0xFFFF3366)
        RequestStatus.EXPIRED -> androidx.compose.ui.graphics.Color(0xFF666666)
    }
}
