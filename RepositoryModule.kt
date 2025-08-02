package com.securebase.di

import android.content.Context
import android.content.SharedPreferences
import com.securebase.data.repository.*
import com.securebase.data.remote.email.EmailService
import com.securebase.data.remote.email.EmailServiceImpl
import com.securebase.utils.encryption.EncryptionManager
import com.securebase.utils.logging.SimpleSecurityLogger
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * RepositoryModule - Enterprise Security Repository Dependency Injection
 *
 * FIXED: Proper parameter handling and dependency resolution
 * Implements clean architecture with dependency inversion principle
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAdminRepository(
        adminRepositoryImpl: AdminRepositoryImpl
    ): AdminRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindOrganizationRepository(
        organizationRepositoryImpl: OrganizationRepositoryImpl
    ): OrganizationRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindAlertRepository(
        alertRepositoryImpl: AlertRepositoryImpl
    ): AlertRepository

    @Binds
    @Singleton
    abstract fun bindEmailService(
        emailServiceImpl: EmailServiceImpl
    ): EmailService

    companion object {

        @Provides
        @Singleton
        fun provideSimpleSecurityLogger(
            @ApplicationContext context: Context
        ): SimpleSecurityLogger {
            return SimpleSecurityLogger(context)
        }

        @Provides
        @Singleton
        fun provideSharedPreferences(
            @ApplicationContext context: Context
        ): SharedPreferences {
            return context.getSharedPreferences("secure_base_prefs", Context.MODE_PRIVATE)
        }

        @Provides
        @Singleton
        fun provideEncryptionManager(): EncryptionManager {
            return EncryptionManager()
        }
    }
}

/**
 * SecurityModule - Additional security utilities and services
 * FIXED: Proper parameter handling for all providers
 */
@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideDeviceInfoManager(
        @ApplicationContext context: Context // FIXED: Added missing context parameter
    ): com.securebase.utils.device.DeviceInfoManager {
        return com.securebase.utils.device.DeviceInfoManager(context)
    }

    @Provides
    @Singleton
    fun provideLocationManager(
        @ApplicationContext context: Context
    ): com.securebase.utils.location.LocationManager {
        return com.securebase.utils.location.LocationManager(context)
    }

    // FIXED: Updated SessionManager provider with correct parameters
    @Provides
    @Singleton
    fun provideSessionManager(
        @ApplicationContext context: Context,
        sharedPreferences: SharedPreferences,
        encryptionManager: EncryptionManager
    ): com.securebase.utils.encryption.SessionManager {
        return com.securebase.utils.encryption.SessionManager(
            context = context,
            sharedPreferences = sharedPreferences,
            encryptionManager = encryptionManager
        )
    }
}
