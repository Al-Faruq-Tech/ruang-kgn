package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

data class Book(
    val id: String,
    val title: String,
    @SerializedName("author_name") val authorName: String,
    @SerializedName("author_id") val authorId: String?,
    @SerializedName("cover_url") val coverUrl: String?,
    val synopsis: String,
    val tags: List<String>,
    val status: ContentStatus,
    val type: ContentType,
    val rating: Float,
    @SerializedName("review_count") val reviewCount: Int,
    @SerializedName("total_copies") val totalCopies: Int = -1, // -1 for unlimited
    @SerializedName("available_copies") val availableCopies: Int = -1,
    // New metadata fields
    val publisher: String = "Tidak diketahui",
    val isbn: String = "-",
    val language: String = "id",
    @SerializedName("file_size") val fileSize: Long = 0,
    @SerializedName("page_count") val pageCount: Int = 0,
    @SerializedName("current_borrowers") val currentBorrowers: Int = 0,
    @SerializedName("queue_count") val queueCount: Int = 0,
    val price: Long = 0, // Price in IDR
    val createdAt: String? = null
)

enum class ContentStatus {
    ONGOING, COMPLETED, HIATUS
}

enum class ContentType {
    BOOK, SERIAL, SHORT_STORY, ARTICLE, POST
}

data class Chapter(
    val id: String,
    @SerializedName("content_id") val contentId: String?,
    val title: String,
    @SerializedName("sequence_number") val sequenceNumber: Int,
    @SerializedName("is_locked") val isLocked: Boolean,
    @SerializedName("coin_price") val coinPrice: Int,
    val content: String? = null // Null if locked or list view
)

// API Response for /api/v1/explore/feed
data class ExploreResponse(
    val featured: List<BookApiItem> = emptyList(),
    val trending: List<BookApiItem> = emptyList(),
    val serials: List<BookApiItem> = emptyList(),
    val articles: List<BookApiItem> = emptyList(),
    val posts: List<BookApiItem> = emptyList()
)

// Book item from API (different field names than internal Book model)
data class BookApiItem(
    val id: String,
    val title: String,
    val author: String? = null,
    @SerializedName("author_name") val authorNameSnake: String? = null,
    @SerializedName("authorName") val authorName: String? = null,
    @SerializedName("cover_url") val coverUrlSnake: String? = null,
    @SerializedName("coverUrl") val coverUrl: String? = null,
    val synopsis: String? = null,
    val genre: String? = null,
    val tags: List<String>? = null,
    val contentType: String? = null,
    val status: String? = null,
    val rating: Float = 0f,
    @SerializedName("review_count") val reviewCount: Int = 0,
    val totalReaders: Int = 0,
    val totalChapters: Int = 0,
    // New metadata fields
    val publisher: String? = null,
    val isbn: String? = null,
    val language: String? = null,
    @SerializedName("file_size") val fileSize: Long? = null,
    @SerializedName("page_count") val pageCount: Int? = null,
    @SerializedName("total_copies") val totalCopies: Int? = null,
    @SerializedName("available_copies") val availableCopies: Int? = null,
    @SerializedName("current_borrowers") val currentBorrowers: Int? = null,
    @SerializedName("queue_count") val queueCount: Int? = null,
    val price: Long? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun toBook(): Book {
        val authorDisplay = author ?: authorNameSnake ?: authorName ?: "Unknown"
        val coverDisplay = coverUrlSnake ?: coverUrl
        val contentTypeEnum = when (contentType?.uppercase()) {
            "SERIAL" -> ContentType.SERIAL
            "ARTICLE" -> ContentType.ARTICLE
            "SHORT_STORY", "POST" -> ContentType.SHORT_STORY
            else -> ContentType.BOOK
        }
        val statusEnum = when (status?.uppercase()) {
            "ONGOING" -> ContentStatus.ONGOING
            "HIATUS" -> ContentStatus.HIATUS
            else -> ContentStatus.COMPLETED
        }
        return Book(
            id = id,
            title = title,
            authorName = authorDisplay,
            authorId = null,
            coverUrl = coverDisplay,
            synopsis = synopsis ?: "",
            tags = tags ?: listOfNotNull(genre),
            status = statusEnum,
            type = contentTypeEnum,
            rating = rating,
            reviewCount = reviewCount.takeIf { it > 0 } ?: totalReaders,
            totalCopies = totalCopies ?: -1,
            availableCopies = availableCopies ?: -1,
            publisher = publisher ?: "Tidak diketahui",
            isbn = isbn ?: "-",
            language = language ?: "id",
            fileSize = fileSize ?: 0,
            pageCount = pageCount ?: 0,
            currentBorrowers = currentBorrowers ?: 0,
            queueCount = queueCount ?: 0,
            price = price ?: 0,
            createdAt = createdAt
        )
    }
}

data class UserLibraryItem(
    val id: String,
    @SerializedName("bookId") val bookIdCamel: String? = null,
    @SerializedName("book_id") val bookIdSnake: String? = null,
    val title: String = "",
    val author: String? = null,
    @SerializedName("author_name") val authorNameSnake: String? = null,
    @SerializedName("cover_url") val coverUrlSnake: String? = null,
    val coverUrl: String? = null,
    val progress: Float = 0f,
    @SerializedName("current_chapter") val currentChapter: Int = 1,
    val status: String = "READING",
    @SerializedName("last_read_at") val lastReadAt: String? = null,
    @SerializedName("added_at") val addedAt: String? = null,
    @SerializedName("due_date") val dueDate: String? = null,
    @SerializedName("queue_position") val queuePosition: Int? = null,
    @SerializedName("estimated_wait") val estimatedWait: String? = null
) {
    // (existing accessors)
    val bookId: String get() = bookIdCamel ?: bookIdSnake ?: id
    val authorName: String get() = author ?: authorNameSnake ?: "Unknown Author"
    val coverImageUrl: String? get() = coverUrl ?: coverUrlSnake
}

data class ReviewRequest(val rating: Float, val comment: String?)
data class BookmarkRequest(
    @SerializedName("book_id") val bookId: String,
    @SerializedName("chapter_id") val chapterId: String, 
    val position: Int,
    val text: String? = null,
    val note: String? = null
)
data class AddToLibraryRequest(
    @SerializedName("book_id") val bookId: String
)
data class BookmarkItem(
    val id: String, 
    @SerializedName("book_id") val bookId: String,
    @SerializedName("chapter_id") val chapterId: String,
    val position: Int,
    val text: String?,
    val note: String?
)

data class UserProfileResponse(
    val data: PublicUserProfile
)

data class PublicUserProfile(
    val id: String,
    val name: String,
    val avatarUrl: String?,
    val bio: String?,
    @SerializedName("is_creator") val isCreator: Boolean,
    val stats: UserPublicStats
)

data class UserPublicStats(
    @SerializedName("books_read") val booksRead: Int,
    @SerializedName("books_created") val booksCreated: Int,
    val followers: Int,
    val following: Int
)

