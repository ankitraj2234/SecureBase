package com.securebase.data.local.dao

import androidx.room.*
import com.securebase.data.local.entities.JoinRequest
import com.securebase.domain.models.RequestStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface JoinRequestDao {

    @Query("SELECT * FROM join_requests WHERE organizationId = :organizationId AND status = :status ORDER BY createdAt DESC")
    fun getRequestsByOrganizationAndStatus(organizationId: String, status: RequestStatus): Flow<List<JoinRequest>>

    @Query("SELECT * FROM join_requests WHERE status = :status ORDER BY createdAt DESC")
    fun getRequestsByStatus(status: RequestStatus): Flow<List<JoinRequest>>

    @Query("SELECT * FROM join_requests WHERE userEmail = :email")
    suspend fun getRequestByEmail(email: String): JoinRequest?

    @Query("SELECT * FROM join_requests WHERE id = :requestId")
    suspend fun getRequestById(requestId: String): JoinRequest?

    @Query("UPDATE join_requests SET status = :status, reviewedAt = :reviewedAt, reviewedBy = :reviewedBy, reviewNotes = :reviewNotes WHERE id = :requestId")
    suspend fun updateRequestStatus(
        requestId: String,
        status: RequestStatus,
        reviewedAt: Long,
        reviewedBy: String,
        reviewNotes: String?
    )

    @Query("DELETE FROM join_requests WHERE expiresAt < :currentTime AND status = :status")
    suspend fun deleteExpiredRequests(currentTime: Long, status: RequestStatus = RequestStatus.DENIED)

    @Query("SELECT COUNT(*) FROM join_requests WHERE organizationId = :organizationId AND status = :status")
    suspend fun getRequestCountByOrganizationAndStatus(organizationId: String, status: RequestStatus): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: JoinRequest): Long

    @Update
    suspend fun updateRequest(request: JoinRequest)

    @Delete
    suspend fun deleteRequest(request: JoinRequest)

    @Query("SELECT * FROM join_requests WHERE expiresAt < :currentTime AND status = 'PENDING'")
    suspend fun getExpiredPendingRequests(currentTime: Long): List<JoinRequest>

    @Query("UPDATE join_requests SET status = 'EXPIRED' WHERE id IN (:requestIds)")
    suspend fun markRequestsAsExpired(requestIds: List<String>)
}
