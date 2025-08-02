package com.securebase.domain.models

enum class UserRole {
    SECURITY_ADMIN,
    ORGANIZATION_ADMIN,
    NORMAL_USER,
    INDIVIDUAL_USER
}

fun UserRole.getDisplayName(): String {
    return when (this) {
        UserRole.SECURITY_ADMIN -> "Security Admin"
        UserRole.ORGANIZATION_ADMIN -> "Organization Admin"
        UserRole.NORMAL_USER -> "Organization Member"
        UserRole.INDIVIDUAL_USER -> "Individual User"
    }
}

fun UserRole.hasAdminPrivileges(): Boolean {
    return this == UserRole.SECURITY_ADMIN || this == UserRole.ORGANIZATION_ADMIN
}
