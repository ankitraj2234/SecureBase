package com.securebase.data.local.dao

import androidx.room.*
import com.securebase.data.local.entities.Organization
import com.securebase.domain.models.OrganizationType
import kotlinx.coroutines.flow.Flow

@Dao
interface OrganizationDao {

    @Query("SELECT * FROM organizations WHERE deletedAt IS NULL ORDER BY name")
    fun getAllOrganizations(): Flow<List<Organization>>

    @Query("SELECT * FROM organizations WHERE type = :type AND deletedAt IS NULL ORDER BY name")
    fun getOrganizationsByType(type: OrganizationType): Flow<List<Organization>>

    @Query("SELECT * FROM organizations WHERE id = :organizationId AND deletedAt IS NULL")
    suspend fun getOrganizationById(organizationId: String): Organization?

    @Query("SELECT * FROM organizations WHERE adminId = :adminId AND deletedAt IS NULL")
    suspend fun getOrganizationByAdmin(adminId: String): Organization?

    @Query("SELECT * FROM organizations WHERE name = :name AND type = :type AND deletedAt IS NULL")
    suspend fun getOrganizationByNameAndType(name: String, type: OrganizationType): Organization?

    @Query("UPDATE organizations SET memberCount = memberCount + 1, updatedAt = :updatedAt WHERE id = :organizationId")
    suspend fun incrementMemberCount(organizationId: String, updatedAt: Long)

    @Query("UPDATE organizations SET memberCount = memberCount - 1, updatedAt = :updatedAt WHERE id = :organizationId AND memberCount > 0")
    suspend fun decrementMemberCount(organizationId: String, updatedAt: Long)

    @Query("UPDATE organizations SET deletedAt = :deletedAt WHERE id = :organizationId")
    suspend fun softDeleteOrganization(organizationId: String, deletedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrganization(organization: Organization): Long

    @Update
    suspend fun updateOrganization(organization: Organization)

    @Delete
    suspend fun deleteOrganization(organization: Organization)

    @Query("SELECT COUNT(*) FROM organizations WHERE type = :type AND deletedAt IS NULL")
    suspend fun getCountByType(type: OrganizationType): Int

    @Query("SELECT DISTINCT type FROM organizations WHERE deletedAt IS NULL")
    suspend fun getActiveOrganizationTypes(): List<OrganizationType>
}
