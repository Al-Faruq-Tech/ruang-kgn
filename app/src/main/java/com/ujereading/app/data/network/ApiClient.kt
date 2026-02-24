package com.ujereading.app.data.network

import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.ujereading.app.BuildConfig
import java.util.concurrent.TimeUnit

object ApiClient {
    // Use BuildConfig for environment-specific URL
    private val BASE_URL: String
        get() = BuildConfig.API_BASE_URL
    
    private var retrofit: Retrofit? = null
    private var userPreferences: com.ujereading.app.data.local.UserPreferences? = null

    fun init(prefs: com.ujereading.app.data.local.UserPreferences) {
        if (retrofit == null) {
            userPreferences = prefs
            
            val clientBuilder = OkHttpClient.Builder()
                // Timeouts
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                // Convert network IOExceptions into HTTP-like responses to prevent crashes
                .addInterceptor(NetworkErrorInterceptor())
                // Auth interceptor
                .addInterceptor(AuthInterceptor(prefs))
                // Token refresh authenticator
                .authenticator(TokenAuthenticator(prefs))
                // Retry on connection failure
                .retryOnConnectionFailure(true)
            
            // Certificate pinning for production
            if (!BuildConfig.DEBUG) {
                val certificatePinner = CertificatePinner.Builder()
                    .add("api.ujereading.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
                    .add("api.ujereading.com", "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=")
                    .build()
                clientBuilder.certificatePinner(certificatePinner)
            }
            
            // Logging - only in debug builds
            if (com.ujereading.app.BuildConfig.DEBUG) {
                val loggingInterceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
                clientBuilder.addInterceptor(loggingInterceptor)
            }
            
            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(clientBuilder.build())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
    }

    private fun getRetrofitInstance(): Retrofit {
        return retrofit ?: throw IllegalStateException("ApiClient must be initialized in Application class")
    }

    val authService: AuthService by lazy {
        getRetrofitInstance().create(AuthService::class.java)
    }

    val contentService: ContentService by lazy {
        getRetrofitInstance().create(ContentService::class.java)
    }

    val shopService: ShopService by lazy {
        getRetrofitInstance().create(ShopService::class.java)
    }

    val queueService: QueueService by lazy {
        getRetrofitInstance().create(QueueService::class.java)
    }

    val creatorService: CreatorService by lazy {
        getRetrofitInstance().create(CreatorService::class.java)
    }
    
    val userService: UserService by lazy {
        getRetrofitInstance().create(UserService::class.java)
    }
    
    val questService: QuestService by lazy {
        getRetrofitInstance().create(QuestService::class.java)
    }

    val socialService: SocialService by lazy {
        getRetrofitInstance().create(SocialService::class.java)
    }
    
    // Get user preferences (for token management elsewhere)
    fun getUserPreferences(): com.ujereading.app.data.local.UserPreferences? = userPreferences
}
