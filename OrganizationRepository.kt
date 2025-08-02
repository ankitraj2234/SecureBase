package com.securebase.data.repository

import com.securebase.data.local.dao.OrganizationDao
import com.securebase.data.local.entities.Organization
import com.securebase.domain.models.OrganizationType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface OrganizationRepository {
    suspend fun getAllActiveOrganizations(): List<Organization>
    suspend fun getOrganizationById(organizationId: String): Organization?
    suspend fun getOrganizationByNameAndType(name: String, type: OrganizationType): Organization?
    suspend fun getTotalActiveOrganizations(): Int
    suspend fun softDeleteOrganization(organizationId: String, deletedAt: Long)
    suspend fun permanentlyDeleteOrganization(organizationId: String)
}

@Singleton
class OrganizationRepositoryImpl @Inject constructor(
    private val organizationDao: OrganizationDao
) : OrganizationRepository {

    override suspend fun getAllActiveOrganizations(): List<Organization> {
        return withContext(Dispatchers.IO) {
            organizationDao.getAllOrganizations().first()
        }
    }

    override suspend fun getOrganizationById(organizationId: String): Organization? {
        return withContext(Dispatchers.IO) {
            organizationDao.getOrganizationById(organizationId)
        }
    }

    override suspend fun getOrganizationByNameAndType(name: String, type: OrganizationType): Organization? {
        return withContext(Dispatchers.IO) {
            organizationDao.getOrganizationByNameAndType(name, type)
        }
    }

    override suspend fun getTotalActiveOrganizations(): Int {
        return withContext(Dispatchers.IO) {
            organizationDao.getAllOrganizations().first().size
        }
    }

    override suspend fun softDeleteOrganization(organizationId: String, deletedAt: Long) {
        withContext(Dispatchers.IO) {
            organizationDao.softDeleteOrganization(organizationId, deletedAt)
        }
    }

    override suspend fun permanentlyDeleteOrganization(organizationId: String) {
        withContext(Dispatchers.IO) {
            // Implementation for permanent deletion
        }
    }
}
