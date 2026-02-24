package com.ujereading.app.data.repository

import com.ujereading.app.data.local.BookmarkDao
import com.ujereading.app.data.local.BookmarkEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarkRepository @Inject constructor(
    private val bookmarkDao: BookmarkDao
) {
    fun getBookmarks(bookId: String): Flow<List<BookmarkEntity>> = bookmarkDao.getBookmarks(bookId)
    
    // fun getAllBookmarks(): Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks() // Not in DAO
    
    suspend fun addBookmark(bookmark: BookmarkEntity) {
        bookmarkDao.insertBookmark(bookmark)
    }

    suspend fun removeBookmark(bookId: String, chapterId: String, position: Int) {
        bookmarkDao.deleteBookmark(bookId, chapterId, position)
    }

    suspend fun isBookmarked(bookId: String, chapterId: String): Boolean {
        return bookmarkDao.isBookmarked(bookId, chapterId) != null
    }

    suspend fun getBookmark(bookId: String, chapterId: String): BookmarkEntity? {
        return bookmarkDao.isBookmarked(bookId, chapterId)
    }

}
