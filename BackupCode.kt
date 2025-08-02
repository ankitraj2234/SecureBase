package com.securebase.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import java.util.*

@Entity(
    tableName = "backup_codes",
    indices = [Index(value = ["userId"])]
)
data class BackupCode(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val codeHash: ByteArray, // PBKDF2 hash of the backup code
    val codeSalt: ByteArray, // Random salt for hashing
    val isUsed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val usedAt: Long? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as BackupCode

        if (id != other.id) return false
        if (userId != other.userId) return false
        if (!codeHash.contentEquals(other.codeHash)) return false
        if (!codeSalt.contentEquals(other.codeSalt)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + userId.hashCode()
        result = 31 * result + codeHash.contentHashCode()
        result = 31 * result + codeSalt.contentHashCode()
        return result
    }
}
