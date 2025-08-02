package com.securebase.domain.models

enum class OrganizationType {
    EDUCATIONAL_INSTITUTE,
    NGO,
    CORPORATE,
    GOVERNMENT_DEPARTMENT,
    HEALTHCARE_ORGANIZATION,
    STARTUP,
    SPORTS_CLUB,
    IT,
    CYBERSECURITY
}

fun OrganizationType.getDisplayName(): String {
    return when (this) {
        OrganizationType.EDUCATIONAL_INSTITUTE -> "Educational Institute"
        OrganizationType.NGO -> "NGO"
        OrganizationType.CORPORATE -> "Corporate"
        OrganizationType.GOVERNMENT_DEPARTMENT -> "Government Department"
        OrganizationType.HEALTHCARE_ORGANIZATION -> "Healthcare Organization"
        OrganizationType.STARTUP -> "Startup"
        OrganizationType.SPORTS_CLUB -> "Sports Club"
        OrganizationType.IT -> "IT"
        OrganizationType.CYBERSECURITY -> "CyberSecurity"
    }
}

fun getAllOrganizationTypes(): List<OrganizationType> {
    return OrganizationType.values().toList()
}
