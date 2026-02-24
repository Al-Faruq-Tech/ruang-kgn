package com.ujereading.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
             // Create users table
             db.execSQL("""
                 CREATE TABLE IF NOT EXISTS users (
                     id TEXT PRIMARY KEY NOT NULL,
                     name TEXT NOT NULL,
                     email TEXT NOT NULL,
                     avatarUrl TEXT,
                     bio TEXT,
                     isCreator INTEGER NOT NULL DEFAULT 0,
                     isAdmin INTEGER NOT NULL DEFAULT 0,
                     coinBalance INTEGER NOT NULL DEFAULT 0,
                     pointBalance INTEGER NOT NULL DEFAULT 0,
                     currentStreak INTEGER NOT NULL DEFAULT 0,
                     longestStreak INTEGER NOT NULL DEFAULT 0,
                     createdAt TEXT NOT NULL DEFAULT '',
                     updatedAt INTEGER NOT NULL DEFAULT 0
                 )
             """.trimIndent())
             
             // Create reading_progress table
             db.execSQL("""
                 CREATE TABLE IF NOT EXISTS reading_progress (
                     userId TEXT NOT NULL,
                     bookId TEXT NOT NULL,
                     currentChapter INTEGER NOT NULL DEFAULT 1,
                     currentPosition INTEGER NOT NULL DEFAULT 0,
                     progressPercent INTEGER NOT NULL DEFAULT 0,
                     lastReadAt INTEGER NOT NULL DEFAULT 0,
                     totalReadingTimeMinutes INTEGER NOT NULL DEFAULT 0,
                     isSynced INTEGER NOT NULL DEFAULT 0,
                     PRIMARY KEY (userId, bookId)
                 )
             """.trimIndent())
             
             // Create quests table
             db.execSQL("""
                 CREATE TABLE IF NOT EXISTS quests (
                     id TEXT PRIMARY KEY NOT NULL,
                     title TEXT NOT NULL,
                     description TEXT NOT NULL,
                     type TEXT NOT NULL,
                     pointReward INTEGER NOT NULL,
                     currentProgress INTEGER NOT NULL DEFAULT 0,
                     targetProgress INTEGER NOT NULL,
                     isCompleted INTEGER NOT NULL DEFAULT 0,
                     expiresAt TEXT,
                     updatedAt INTEGER NOT NULL DEFAULT 0
                 )
             """.trimIndent())
             
             // Create achievements table
             db.execSQL("""
                 CREATE TABLE IF NOT EXISTS achievements (
                     id TEXT PRIMARY KEY NOT NULL,
                     title TEXT NOT NULL,
                     description TEXT NOT NULL,
                     iconName TEXT NOT NULL,
                     category TEXT NOT NULL,
                     pointReward INTEGER NOT NULL,
                     currentProgress INTEGER NOT NULL DEFAULT 0,
                     targetProgress INTEGER NOT NULL,
                     isUnlocked INTEGER NOT NULL DEFAULT 0,
                     unlockedAt TEXT,
                     updatedAt INTEGER NOT NULL DEFAULT 0
                 )
             """.trimIndent())
             
             // Create transactions table
             db.execSQL("""
                 CREATE TABLE IF NOT EXISTS transactions (
                     id TEXT PRIMARY KEY NOT NULL,
                     userId TEXT NOT NULL,
                     type TEXT NOT NULL,
                     amount INTEGER NOT NULL,
                     currency TEXT NOT NULL,
                     referenceId TEXT,
                     description TEXT NOT NULL,
                     createdAt TEXT NOT NULL,
                     updatedAt INTEGER NOT NULL DEFAULT 0
                 )
             """.trimIndent())
             
             // Create notifications table
             db.execSQL("""
                 CREATE TABLE IF NOT EXISTS notifications (
                     id TEXT PRIMARY KEY NOT NULL,
                     type TEXT NOT NULL,
                     title TEXT NOT NULL,
                     message TEXT NOT NULL,
                     iconName TEXT,
                     targetType TEXT,
                     targetId TEXT,
                     isRead INTEGER NOT NULL DEFAULT 0,
                     createdAt TEXT NOT NULL,
                     updatedAt INTEGER NOT NULL DEFAULT 0
                 )
             """.trimIndent())
             
             // Create bookmarks table
             db.execSQL("""
                 CREATE TABLE IF NOT EXISTS bookmarks (
                     bookId TEXT NOT NULL,
                     chapterId TEXT NOT NULL,
                     position INTEGER NOT NULL,
                     text TEXT NOT NULL,
                     note TEXT,
                     createdAt INTEGER NOT NULL DEFAULT 0,
                     isSynced INTEGER NOT NULL DEFAULT 0,
                     PRIMARY KEY (bookId, chapterId, position)
                 )
             """.trimIndent())
        }
    }
}
