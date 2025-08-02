package com.securebase.data.local.dao

import androidx.room.*
import com.securebase.data.local.entities.Alert
import com.securebase.data.local.entities.AlertPriority
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertDao {

    @Query("SELECT * FROM alerts WHERE recipientId = :userId OR isGlobal = 1 OR (organizationId IN (SELECT organizationId FROM users WHERE id = :userId)) ORDER BY createdAt DESC")
    fun getAlertsForUser(userId: String): Flow<List<Alert>>

    @Query("SELECT * FROM alerts WHERE (recipientId = :userId OR isGlobal = 1 OR (organizationId IN (SELECT organizationId FROM users WHERE id = :userId))) AND isRead = 0 ORDER BY createdAt DESC")
    fun getUnreadAlertsForUser(userId: String): Flow<List<Alert>>

    @Query("SELECT * FROM alerts WHERE organizationId = :organizationId ORDER BY createdAt DESC")
    fun getAlertsByOrganization(organizationId: String): Flow<List<Alert>>

    @Query("SELECT * FROM alerts WHERE senderId = :senderId ORDER BY createdAt DESC")
    fun getAlertsBySender(senderId: String): Flow<List<Alert>>

    @Query("UPDATE alerts SET isRead = 1, readAt = :readAt WHERE id = :alertId")
    suspend fun markAlertAsRead(alertId: String, readAt: Long)

    @Query("UPDATE alerts SET isRead = 1, readAt = :readAt WHERE recipientId = :userId")
    suspend fun markAllAlertsAsRead(userId: String, readAt: Long)

    @Query("SELECT COUNT(*) FROM alerts WHERE (recipientId = :userId OR isGlobal = 1) AND isRead = 0")
    suspend fun getUnreadAlertCount(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: Alert): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<Alert>)

    @Update
    suspend fun updateAlert(alert: Alert)

    @Delete
    suspend fun deleteAlert(alert: Alert)

    @Query("DELETE FROM alerts WHERE createdAt < :before")
    suspend fun deleteOldAlerts(before: Long)

    @Query("SELECT * FROM alerts WHERE priority = :priority ORDER BY createdAt DESC")
    fun getAlertsByPriority(priority: AlertPriority): Flow<List<Alert>>
}
