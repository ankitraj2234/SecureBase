package com.securebase.data.local.converters

import androidx.room.TypeConverter
import com.securebase.domain.models.OrganizationType
import com.securebase.domain.models.RequestStatus
import com.securebase.domain.models.UserRole
import com.securebase.data.local.entities.AlertPriority

class Converters {

    @TypeConverter
    fun fromUserRole(role: UserRole): String {
        return role.name
    }

    @TypeConverter
    fun toUserRole(roleString: String): UserRole {
        return UserRole.valueOf(roleString)
    }

    @TypeConverter
    fun fromOrganizationType(type: OrganizationType): String {
        return type.name
    }

    @TypeConverter
    fun toOrganizationType(typeString: String): OrganizationType {
        return OrganizationType.valueOf(typeString)
    }

    @TypeConverter
    fun fromRequestStatus(status: RequestStatus): String {
        return status.name
    }

    @TypeConverter
    fun toRequestStatus(statusString: String): RequestStatus {
        return RequestStatus.valueOf(statusString)
    }

    @TypeConverter
    fun fromAlertPriority(priority: AlertPriority): String {
        return priority.name
    }

    @TypeConverter
    fun toAlertPriority(priorityString: String): AlertPriority {
        return AlertPriority.valueOf(priorityString)
    }

    @TypeConverter
    fun fromByteArray(bytes: ByteArray?): String? {
        return bytes?.let { android.util.Base64.encodeToString(it, android.util.Base64.DEFAULT) }
    }

    @TypeConverter
    fun toByteArray(encodedString: String?): ByteArray? {
        return encodedString?.let { android.util.Base64.decode(it, android.util.Base64.DEFAULT) }
    }
}
