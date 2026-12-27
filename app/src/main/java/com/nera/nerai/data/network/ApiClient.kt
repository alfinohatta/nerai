package com.nera.nerai.data.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.nera.nerai.BuildConfig
import java.util.concurrent.TimeUnit
import java.net.URI

object ApiClient {
    private var BASE_URL = "http://10.0.2.2:8080/" // Default local Spring Boot server URL for Android Emulator
    private var authToken: String? = null

    fun setBaseUrl(url: String) {
        val normalized = url.trim()
        val uri = runCatching { URI(normalized) }.getOrElse {
            throw IllegalArgumentException("Enter a valid server URL.")
        }
        val host = uri.host?.lowercase()
        val secureScheme = uri.scheme?.lowercase() == "https"
        val localHttpHost = uri.scheme?.lowercase() == "http" &&
            host in setOf("10.0.2.2", "127.0.0.1", "localhost")
        if (!secureScheme && !localHttpHost) {
            throw IllegalArgumentException("Use HTTPS, or a local HTTP emulator host.")
        }
        if (uri.path.isNullOrBlank().not() && uri.path != "/") {
            throw IllegalArgumentException("Server URL must not include a path.")
        }
        BASE_URL = if (normalized.endsWith("/")) normalized else "$normalized/"
        retrofit = null
    }

    fun getBaseUrl(): String = BASE_URL

    fun setAuthToken(token: String?) {
        authToken = token
    }

    fun getAuthToken(): String? = authToken

    private var retrofit: Retrofit? = null

    fun getApiService(): NeraApiService {
        if (retrofit == null) {
            val logging = HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }

            val authInterceptor = Interceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                authToken?.let { token ->
                    requestBuilder.header("Authorization", if (token.startsWith("Bearer ")) token else "Bearer $token")
                }
                requestBuilder.header("Accept-Language", java.util.Locale.getDefault().toLanguageTag())
                requestBuilder.header("X-NERA-Client-Version", "1.0.0")

                // Sentry Distributed Tracing Headers Integration
                try {
                    val traceHeader = io.sentry.Sentry.getTraceparent()
                    if (traceHeader != null) {
                        requestBuilder.header("sentry-trace", traceHeader.value)
                    }
                    val baggageHeader = io.sentry.Sentry.getBaggage()
                    if (baggageHeader != null) {
                        requestBuilder.header("baggage", baggageHeader.value)
                    }
                } catch (_: Exception) {}

                chain.proceed(requestBuilder.build())
            }

            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(NeraApiService::class.java)
    }
}
