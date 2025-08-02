package com.securebase.data.local.dao

import androidx.room.*
import com.securebase.data.local.entities.BackupCode
import kotlinx.coroutines.flow.Flow

@Dao
interface BackupCodeDao {

    @Query("SELECT * FROM backup_codes WHERE userId = :userId AND isUsed = 0")
    suspend fun getUnusedBackupCodes(userId: String): List<BackupCode>

    @Query("SELECT * FROM backup_codes WHERE userId = :userId")
    fun getBackupCodesByUser(userId: String): Flow<List<BackupCode>>

    @Query("UPDATE backup_codes SET isUsed = 1, usedAt = :usedAt WHERE id = :codeId")
    suspend fun markCodeAsUsed(codeId: String, usedAt: Long)

    @Query("DELETE FROM backup_codes WHERE userId = :userId")
    suspend fun deleteBackupCodesByUser(userId: String)

    @Query("SELECT COUNT(*) FROM backup_codes WHERE userId = :userId AND isUsed = 0")
    suspend fun getUnusedBackupCodeCount(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackupCodes(backupCodes: List<BackupCode>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackupCode(backupCode: BackupCode): Long

    @Delete
    suspend fun deleteBackupCode(backupCode: BackupCode)

    @Query("SELECT * FROM backup_codes WHERE userId = :userId AND codeHash = :codeHash AND isUsed = 0")
    suspend fun findUnusedBackupCodeByHash(userId: String, codeHash: ByteArray): BackupCode?
}
