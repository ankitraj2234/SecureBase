package com.securebase.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.securebase.data.local.converters.Converters
import com.securebase.data.local.dao.*
import com.securebase.data.local.entities.*
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [
        User::class,
        Organization::class,
        JoinRequest::class,
        OrganizationRequest::class,
        BackupCode::class,
        Alert::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SecureBaseDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun organizationDao(): OrganizationDao
    abstract fun joinRequestDao(): JoinRequestDao
    abstract fun organizationRequestDao(): OrganizationRequestDao
    abstract fun backupCodeDao(): BackupCodeDao
    abstract fun alertDao(): AlertDao

    companion object {
        @Volatile
        private var INSTANCE: SecureBaseDatabase? = null

        fun getDatabase(context: Context): SecureBaseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = buildDatabase(context)
                INSTANCE = instance
                instance
            }
        }

        private fun buildDatabase(context: Context): SecureBaseDatabase {
            // Generate database encryption key from Android Keystore
            val passphrase = getDatabasePassphrase(context)
            val factory = SupportFactory(SQLiteDatabase.getBytes(passphrase.toCharArray()))

            return Room.databaseBuilder(
                context.applicationContext,
                SecureBaseDatabase::class.java,
                "secure_base_encrypted.db"
            )
                .openHelperFactory(factory)
                .addCallback(DatabaseCallback())
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun getDatabasePassphrase(context: Context): String {
            // In production, derive this from Android Keystore
            // For now, using a secure random passphrase stored in encrypted preferences
            val prefs = androidx.security.crypto.EncryptedSharedPreferences.create(
                "db_prefs",
                androidx.security.crypto.MasterKeys.getOrCreate(androidx.security.crypto.MasterKeys.AES256_GCM_SPEC),
                context,
                androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            return prefs.getString("db_passphrase", null) ?: run {
                val newPassphrase = com.securebase.utils.encryption.HashingUtils.generateSecureRandomString(32)
                prefs.edit().putString("db_passphrase", newPassphrase).apply()
                newPassphrase
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            super.onCreate(db)

            // Enable foreign key constraints
            db.execSQL("PRAGMA foreign_keys=ON")

            // Set secure SQLite settings
            db.execSQL("PRAGMA secure_delete=ON")
            db.execSQL("PRAGMA auto_vacuum=FULL")

            // Insert fixed organization types
            val organizationTypes = listOf(
                "Educational Institute",
                "NGO",
                "Corporate",
                "Government Department",
                "Healthcare Organization",
                "Startup",
                "Sports Club",
                "IT",
                "CyberSecurity"
            )

            organizationTypes.forEach { type ->
                db.execSQL(
                    "INSERT OR IGNORE INTO organization_types (name) VALUES (?)",
                    arrayOf(type)
                )
            }
        }
    }
}
