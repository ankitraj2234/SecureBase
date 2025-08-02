package com.securebase.di

import android.content.Context
import android.content.SharedPreferences
import com.google.crypto.tink.KeysetHandle
import com.securebase.SecureBaseApplication
import com.securebase.data.remote.network.NetworkSecurityConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideEncryptedSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return (context as SecureBaseApplication).encryptedSharedPreferences
    }

    @Provides
    @Singleton
    fun provideAeadKeysetHandle(@ApplicationContext context: Context): KeysetHandle {
        return (context as SecureBaseApplication).aeadKeysetHandle
    }

    @Provides
    @Singleton
    fun provideNetworkSecurityConfig(): NetworkSecurityConfig {
        return NetworkSecurityConfig()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(networkSecurityConfig: NetworkSecurityConfig): OkHttpClient {
        return networkSecurityConfig.createSecureOkHttpClient()
    }
}
