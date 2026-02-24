package com.ujereading.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BookEntity::class, 
        ChapterEntity::class,
        UserEntity::class,
        ReadingProgressEntity::class,
        QuestEntity::class,
        AchievementEntity::class,
        TransactionEntity::class,
        NotificationEntity::class,
        BookmarkEntity::class,
        SearchHistoryEntity::class,
        DraftEntity::class,
        DraftChapterEntity::class
    ], 
    version = 15,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    // Content DAOs
    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao
    
    // User & Progress DAOs
    abstract fun userDao(): UserDao
    abstract fun readingProgressDao(): ReadingProgressDao
    
    // Gamification DAOs
    abstract fun questDao(): QuestDao
    abstract fun achievementDao(): AchievementDao
    
    // Transaction & Notification DAOs
    abstract fun transactionDao(): TransactionDao
    abstract fun notificationDao(): NotificationDao
    
    // Bookmark & Search DAOs
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    
    // Creator DAOs
    abstract fun draftDao(): DraftDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "uje_app_database"
                )
                .addMigrations(Migrations.MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                // Add new migrations here as schema changes
                // .addMigrations(Migrations.MIGRATION_7_8)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
