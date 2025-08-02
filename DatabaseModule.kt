package com.securebase.di

import android.content.Context
import com.securebase.data.local.database.SecureBaseDatabase
import com.securebase.data.repository.*
import com.securebase.utils.logging.SimpleSecurityLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSecureBaseDatabase(@ApplicationContext context: Context): SecureBaseDatabase {
        return SecureBaseDatabase.getDatabase(context)
    }

    @Provides
    fun provideUserDao(database: SecureBaseDatabase) = database.userDao()

    @Provides
    fun provideOrganizationDao(database: SecureBaseDatabase) = database.organizationDao()

    @Provides
    fun provideOrganizationRequestDao(database: SecureBaseDatabase) = database.organizationRequestDao()

    @Provides
    fun provideJoinRequestDao(database: SecureBaseDatabase) = database.joinRequestDao()

    @Provides
    fun provideBackupCodeDao(database: SecureBaseDatabase) = database.backupCodeDao()

    @Provides
    fun provideAlertDao(database: SecureBaseDatabase) = database.alertDao()

    // ADDED: Simple Security Logger
    @Provides
    @Singleton
    fun provideSimpleSecurityLogger(@ApplicationContext context: Context): SimpleSecurityLogger {
        return SimpleSecurityLogger(context)
    }
}
