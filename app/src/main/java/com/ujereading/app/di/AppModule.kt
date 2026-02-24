package com.ujereading.app.di

import android.content.Context
import com.ujereading.app.data.local.AppDatabase
import com.ujereading.app.data.local.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideBookDao(database: AppDatabase) = database.bookDao()

    @Provides
    @Singleton
    fun provideChapterDao(database: AppDatabase) = database.chapterDao()
    
    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase) = database.userDao()
    
    @Provides
    @Singleton
    fun provideReadingProgressDao(database: AppDatabase) = database.readingProgressDao()
    
    @Provides
    @Singleton
    fun provideQuestDao(database: AppDatabase) = database.questDao()
    
    @Provides
    @Singleton
    fun provideAchievementDao(database: AppDatabase) = database.achievementDao()
    
    @Provides
    @Singleton
    fun provideTransactionDao(database: AppDatabase) = database.transactionDao()
    
    @Provides
    @Singleton
    fun provideNotificationDao(database: AppDatabase) = database.notificationDao()
    
    @Provides
    @Singleton
    fun provideBookmarkDao(database: AppDatabase) = database.bookmarkDao()
    
    @Provides
    @Singleton
    fun provideSearchHistoryDao(database: AppDatabase) = database.searchHistoryDao()
    
    @Provides
    @Singleton
    fun provideDraftDao(database: AppDatabase) = database.draftDao()
}
