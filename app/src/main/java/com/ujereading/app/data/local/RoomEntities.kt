package com.ujereading.app.data.local

import androidx.room.*
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.Flow

/**
 * Entity for caching user profile data
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null,
    val bio: String? = null,
    val isCreator: Boolean = false,
    val isAdmin: Boolean = false,
    val creatorType: String? = null, // free, certified, or null
    val certificationStatus: String? = null, // pending, approved, rejected, or null
    val coinBalance: Int = 0,
    val currentStreak: Int = 0,
    val readingTimeMinutes: Int = 0,
    val booksRead: Int = 0,
    val weeklyReadingMinutes: Int = 0,
    val weeklyBooksRead: Int = 0,
    val longestStreak: Int = 0,
    val rank: String = "Newbie",
    val createdAt: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for caching reading progress
 */
@Entity(
    tableName = "reading_progress",
    primaryKeys = ["userId", "bookId"]
)
data class ReadingProgressEntity(
    val userId: String,
    val bookId: String,
    val currentChapter: Int = 1,
    val currentPosition: Int = 0, // Character position in chapter
    val progressPercent: Int = 0, // 0-100
    val lastReadAt: Long = System.currentTimeMillis(),
    val totalReadingTimeMinutes: Int = 0,
    val isSynced: Boolean = false // Flag for offline sync
)

/**
 * Entity for caching quests
 */
@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val type: String, // "daily" or "weekly"
    val coinReward: Int,
    val currentProgress: Int = 0,
    val targetProgress: Int,
    val isCompleted: Boolean = false,
    val expiresAt: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for caching achievements
 */
@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val category: String,
    val coinReward: Int,
    val currentProgress: Int = 0,
    val targetProgress: Int,
    val isUnlocked: Boolean = false,
    val unlockedAt: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for caching transactions
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val type: String, // TOPUP, SPEND, EARN, REDEEM
    val amount: Int,
    val currency: String, // COIN or POINT
    val referenceId: String? = null,
    val description: String,
    val createdAt: String,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for caching notifications
 */
@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey
    val id: String,
    val type: String, // streak, quest, queue, general
    val title: String,
    val message: String,
    val iconName: String? = null,
    val targetType: String? = null, // book, quest, etc
    val targetId: String? = null,
    val isRead: Boolean = false,
    val createdAt: String,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for caching bookmarks
 */
@Entity(
    tableName = "bookmarks",
    primaryKeys = ["bookId", "chapterId", "position"]
)
data class BookmarkEntity(
    val bookId: String,
    val chapterId: String,
    val position: Int, // Character position
    val text: String, // Highlighted text
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

/**
 * Entity for caching search history
 */
@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey
    val query: String,
    val timestamp: Long = System.currentTimeMillis()
)

// ============ DAOs ============

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUser(userId: String): Flow<UserEntity?>
    
    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUser(): Flow<UserEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
    
    @Query("DELETE FROM users")
    suspend fun clearAll()
    
    @Query("UPDATE users SET coinBalance = :coins WHERE id = :userId")
    suspend fun updateBalance(userId: String, coins: Int)

    @Query("UPDATE users SET readingTimeMinutes = :min WHERE id = :userId")
    suspend fun updateReadingTime(userId: String, min: Int)
}

@Dao
interface ReadingProgressDao {
    @Query("SELECT * FROM reading_progress WHERE userId = :userId AND bookId = :bookId")
    fun getProgress(userId: String, bookId: String): Flow<ReadingProgressEntity?>
    
    @Query("SELECT * FROM reading_progress WHERE userId = :userId ORDER BY lastReadAt DESC")
    fun getAllProgress(userId: String): Flow<List<ReadingProgressEntity>>
    
    @Query("SELECT * FROM reading_progress WHERE isSynced = 0")
    suspend fun getUnsyncedProgress(): List<ReadingProgressEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: ReadingProgressEntity)
    
    @Query("UPDATE reading_progress SET isSynced = 1 WHERE bookId = :bookId")
    suspend fun markSynced(bookId: String)
    
    @Query("DELETE FROM reading_progress WHERE userId = :userId")
    suspend fun clearUserProgress(userId: String)
    
    @Query("DELETE FROM reading_progress")
    suspend fun clearAll()
}

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests WHERE type = :type ORDER BY isCompleted ASC")
    fun getQuests(type: String): Flow<List<QuestEntity>>
    
    @Query("SELECT * FROM quests")
    fun getAllQuests(): Flow<List<QuestEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<QuestEntity>)
    
    @Query("UPDATE quests SET currentProgress = :progress, isCompleted = :completed WHERE id = :questId")
    suspend fun updateProgress(questId: String, progress: Int, completed: Boolean)
    
    @Query("DELETE FROM quests")
    suspend fun clearAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, category ASC")
    fun getAllAchievements(): Flow<List<AchievementEntity>>
    
    @Query("SELECT * FROM achievements WHERE isUnlocked = 1")
    fun getUnlockedAchievements(): Flow<List<AchievementEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)
    
    @Query("DELETE FROM achievements")
    suspend fun clearAll()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY createdAt DESC LIMIT :limit")
    fun getTransactions(limit: Int = 50): Flow<List<TransactionEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)
    
    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC LIMIT :limit")
    fun getNotifications(limit: Int = 50): Flow<List<NotificationEntity>>
    
    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)
    
    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markRead(notificationId: String)
    
    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()
    
    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId ORDER BY chapterId, position")
    fun getBookmarks(bookId: String): Flow<List<BookmarkEntity>>
    
    @Query("SELECT * FROM bookmarks WHERE isSynced = 0")
    suspend fun getUnsyncedBookmarks(): List<BookmarkEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)
    
    @Query("DELETE FROM bookmarks WHERE bookId = :bookId AND chapterId = :chapterId AND position = :position")
    suspend fun deleteBookmark(bookId: String, chapterId: String, position: Int)
    
    @Query("UPDATE bookmarks SET isSynced = 1 WHERE bookId = :bookId")
    suspend fun markSynced(bookId: String)

    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId AND chapterId = :chapterId LIMIT 1")
    suspend fun isBookmarked(bookId: String, chapterId: String): BookmarkEntity?
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSearches(limit: Int = 10): Flow<List<SearchHistoryEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(search: SearchHistoryEntity)
    
    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearch(query: String)
    
    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}

/**
 * Entity for storing content drafts
 */
@Entity(tableName = "drafts")
data class DraftEntity(
    @PrimaryKey
    val id: String,
    val userId: String, // User who created this draft
    val title: String,
    val content: String,
    val contentType: String = "post", // book, serial, article, post
    val genre: String? = null,
    val coverUrl: String? = null,
    val pricingType: String = "free", // free, freemium, premium
    val isPublished: Boolean = false,
    val publishedId: String? = null, // ID from server if published
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "draft_chapters",
    foreignKeys = [
        ForeignKey(
            entity = DraftEntity::class,
            parentColumns = ["id"],
            childColumns = ["draftId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["draftId"])]
)
data class DraftChapterEntity(
    @PrimaryKey
    val id: String,
    val draftId: String,
    val title: String,
    val content: String,
    val chapterNumber: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface DraftDao {
    @Query("SELECT * FROM drafts WHERE userId = :userId AND isPublished = 0 ORDER BY updatedAt DESC")
    fun getDrafts(userId: String): Flow<List<DraftEntity>>
    
    @Query("SELECT * FROM drafts WHERE id = :draftId")
    suspend fun getDraft(draftId: String): DraftEntity?

    @Query("SELECT * FROM drafts WHERE publishedId = :publishedId LIMIT 1")
    suspend fun getDraftByPublishedId(publishedId: String): DraftEntity?
    
    @Query("SELECT * FROM drafts WHERE userId = :userId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getMostRecentDraft(userId: String): DraftEntity?
    
    @Query("DELETE FROM drafts WHERE userId = :userId")
    suspend fun clearUserDrafts(userId: String)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraft(draft: DraftEntity)

    @Update
    suspend fun update(draft: DraftEntity)
    
    @Query("UPDATE drafts SET title = :title, content = :content, updatedAt = :updatedAt WHERE id = :draftId")
    suspend fun updateDraft(draftId: String, title: String, content: String, updatedAt: Long = System.currentTimeMillis())
    
    @Query("UPDATE drafts SET isPublished = 1, publishedId = :publishedId WHERE id = :draftId")
    suspend fun markPublished(draftId: String, publishedId: String)
    
    @Query("DELETE FROM drafts WHERE id = :draftId")
    suspend fun deleteDraft(draftId: String)
    
    @Query("DELETE FROM drafts WHERE isPublished = 1")
    suspend fun clearPublished()

    // --- Chapter Methods ---
    @Query("SELECT * FROM draft_chapters WHERE draftId = :draftId ORDER BY chapterNumber ASC")
    fun getChaptersFlow(draftId: String): Flow<List<DraftChapterEntity>>
    
    @Query("SELECT * FROM draft_chapters WHERE draftId = :draftId ORDER BY chapterNumber ASC")
    suspend fun getChapters(draftId: String): List<DraftChapterEntity>
    
    @Query("SELECT * FROM draft_chapters WHERE id = :chapterId")
    suspend fun getChapter(chapterId: String): DraftChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: DraftChapterEntity)
    
    @Query("DELETE FROM draft_chapters WHERE id = :chapterId")
    suspend fun deleteChapter(chapterId: String)
    
    @Query("DELETE FROM draft_chapters WHERE draftId = :draftId")
    suspend fun deleteChapters(draftId: String)
}
