package com.securebase.data.local.dao

import androidx.room.*
import com.securebase.data.local.entities.OrganizationRequest
import com.securebase.domain.models.RequestStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface OrganizationRequestDao {

    @Query("SELECT * FROM organization_requests WHERE status = :status ORDER BY createdAt DESC")
    fun getRequestsByStatus(status: RequestStatus): Flow<List<OrganizationRequest>>

    @Query("SELECT * FROM organization_requests WHERE adminEmail = :email")
    suspend fun getRequestByEmail(email: String): OrganizationRequest?

    @Query("SELECT * FROM organization_requests WHERE id = :requestId")
    suspend fun getRequestById(requestId: String): OrganizationRequest?

    @Query("UPDATE organization_requests SET status = :status, reviewedAt = :reviewedAt, reviewedBy = :reviewedBy, reviewNotes = :reviewNotes WHERE id = :requestId")
    suspend fun updateRequestStatus(
        requestId: String,
        status: RequestStatus,
        reviewedAt: Long,
        reviewedBy: String,
        reviewNotes: String?
    )

    @Query("DELETE FROM organization_requests WHERE expiresAt < :currentTime AND status = :status")
    suspend fun deleteExpiredRequests(currentTime: Long, status: RequestStatus = RequestStatus.DENIED)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: OrganizationRequest): Long

    @Update
    suspend fun updateRequest(request: OrganizationRequest)

    @Delete
    suspend fun deleteRequest(request: OrganizationRequest)

    @Query("SELECT * FROM organization_requests WHERE expiresAt < :currentTime AND status = 'PENDING'")
    suspend fun getExpiredPendingRequests(currentTime: Long): List<OrganizationRequest>

    @Query("UPDATE organization_requests SET status = 'EXPIRED' WHERE id IN (:requestIds)")
    suspend fun markRequestsAsExpired(requestIds: List<String>)
}
