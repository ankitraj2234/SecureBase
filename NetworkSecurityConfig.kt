package com.securebase.data.remote.network

import com.securebase.BuildConfig
import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Singleton
class NetworkSecurityConfig {

    fun createSecureOkHttpClient(): OkHttpClient {
        val certificatePinner = CertificatePinner.Builder()
            .add("api.securebase.com", BuildConfig.CERTIFICATE_HASH)
            .add("api.securebase.com", "sha256/BACKUP_HASH_HERE") // Backup certificate
            .build()

        val builder = OkHttpClient.Builder()
            .certificatePinner(certificatePinner)
            .addInterceptor(RequestSigningInterceptor())
            .addInterceptor(RateLimitInterceptor())
            .addInterceptor(createLoggingInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false) // Prevent automatic retries for security

        return builder.build()
    }

    private fun createLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }

            // Redact sensitive headers
            redactHeader("Authorization")
            redactHeader("X-API-Key")
            redactHeader("X-Session-Token")
        }
    }
}

class RequestSigningInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val original = chain.request()

        // Add HMAC signature for request integrity
        val timestamp = System.currentTimeMillis().toString()
        val signature = generateHMACSignature(original, timestamp)

        val signedRequest = original.newBuilder()
            .addHeader("X-Timestamp", timestamp)
            .addHeader("X-Signature", signature)
            .addHeader("X-Client-Version", BuildConfig.VERSION_NAME)
            .build()

        return chain.proceed(signedRequest)
    }

    private fun generateHMACSignature(request: Request, timestamp: String): String {
        // Implement HMAC-SHA256 signature generation
        // This is a simplified version - implement proper HMAC in production
        return "hmac_signature_placeholder"
    }
}

class RateLimitInterceptor : Interceptor {
    private val requestTimes = mutableListOf<Long>()
    private val maxRequestsPerMinute = 60

    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        synchronized(requestTimes) {
            val currentTime = System.currentTimeMillis()

            // Remove requests older than 1 minute
            requestTimes.removeAll { it < currentTime - 60_000 }

            if (requestTimes.size >= maxRequestsPerMinute) {
                throw SecurityException("Rate limit exceeded")
            }

            requestTimes.add(currentTime)
        }

        return chain.proceed(chain.request())
    }
}
