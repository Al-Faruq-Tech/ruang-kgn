package com.ujereading.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.ContentStatus
import com.ujereading.app.data.model.ContentType

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val authorName: String,
    val authorId: String?,
    val coverUrl: String?,
    val synopsis: String,
    val tags: List<String>,
    val status: ContentStatus,
    val type: ContentType,
    val rating: Float,
    val reviewCount: Int,
    val totalCopies: Int,
    val availableCopies: Int,
    val isCached: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    fun toBook(): Book {
        return Book(
            id = id,
            title = title,
            authorName = authorName,
            authorId = authorId,
            coverUrl = coverUrl,
            synopsis = synopsis,
            tags = tags,
            status = status,
            type = type,
            rating = rating,
            reviewCount = reviewCount,
            totalCopies = totalCopies,
            availableCopies = availableCopies
        )
    }

    companion object {
        fun fromBook(book: Book, isCached: Boolean = false): BookEntity {
            return BookEntity(
                id = book.id,
                title = book.title,
                authorName = book.authorName,
                authorId = book.authorId,
                coverUrl = book.coverUrl,
                synopsis = book.synopsis,
                tags = book.tags,
                status = book.status,
                type = book.type,
                rating = book.rating,
                reviewCount = book.reviewCount,
                totalCopies = book.totalCopies,
                availableCopies = book.availableCopies,
                isCached = isCached
            )
        }
    }
}
