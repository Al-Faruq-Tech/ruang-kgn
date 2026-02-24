package com.ujereading.app.di

import com.ujereading.app.data.local.UserPreferences
import com.ujereading.app.data.network.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.ujereading.app.BuildConfig
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = BuildConfig.API_BASE_URL

    @Provides
    @Singleton
    fun provideAuthInterceptor(userPreferences: UserPreferences): Interceptor {
        return AuthInterceptor(userPreferences)
    }

    @Provides
    @Singleton
    fun provideTokenAuthenticator(userPreferences: UserPreferences): Authenticator {
        return TokenAuthenticator(userPreferences)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: Interceptor,
        tokenAuthenticator: Authenticator
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(NetworkErrorInterceptor())
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .retryOnConnectionFailure(true)

        if (com.ujereading.app.BuildConfig.DEBUG) {
            builder.addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
        }

        // Certificate pinning disabled for development
        // TODO: Enable certificate pinning with proper pins for production
        // val certificatePinner = okhttp3.CertificatePinner.Builder()
        //     .add("api.ujereading.com", "sha256/YOUR_REAL_PIN_HERE")
        //     .build()

        return builder
            // .certificatePinner(certificatePinner) // Enable for production
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthService(retrofit: Retrofit): AuthService = retrofit.create(AuthService::class.java)

    @Provides
    @Singleton
    fun provideContentService(retrofit: Retrofit): ContentService = retrofit.create(ContentService::class.java)

    @Provides
    @Singleton
    fun provideShopService(retrofit: Retrofit): ShopService = retrofit.create(ShopService::class.java)

    @Provides
    @Singleton
    fun provideQueueService(retrofit: Retrofit): QueueService = retrofit.create(QueueService::class.java)

    @Provides
    @Singleton
    fun provideCreatorService(retrofit: Retrofit): CreatorService = retrofit.create(CreatorService::class.java)

    @Provides
    @Singleton
    fun provideUserService(retrofit: Retrofit): UserService = retrofit.create(UserService::class.java)

    @Provides
    @Singleton
    fun provideQuestService(retrofit: Retrofit): QuestService = retrofit.create(QuestService::class.java)

    @Provides
    @Singleton
    fun provideSocialService(retrofit: Retrofit): SocialService = retrofit.create(SocialService::class.java)

    @Provides
    @Singleton
    fun provideNotificationService(retrofit: Retrofit): NotificationService = retrofit.create(NotificationService::class.java)

    @Provides
    @Singleton
    fun providePowerUpService(retrofit: Retrofit): PowerUpService = retrofit.create(PowerUpService::class.java)

    @Provides
    @Singleton
    fun provideReportService(retrofit: Retrofit): ReportService = retrofit.create(ReportService::class.java)

    @Provides
    @Singleton
    fun provideContestService(retrofit: Retrofit): ContestService = retrofit.create(ContestService::class.java)

    @Provides
    @Singleton
    fun provideDiscussionService(retrofit: Retrofit): DiscussionService = retrofit.create(DiscussionService::class.java)

    @Provides
    @Singleton
    fun provideBedahKaryaService(retrofit: Retrofit): BedahKaryaService = retrofit.create(BedahKaryaService::class.java)
}
