package com.ujereading.app.data.repository

import com.ujereading.app.data.local.BookDao
import com.ujereading.app.data.local.BookEntity
import com.ujereading.app.data.local.ChapterDao
import com.ujereading.app.data.local.ChapterEntity
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.Chapter
import com.ujereading.app.data.network.ContentService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao, 
    private val chapterDao: ChapterDao,
    private val contentService: ContentService
) {

    val allBooks: Flow<List<Book>> = bookDao.getAllBooks().map { entities ->
        entities.map { it.toBook() }
    }

    suspend fun searchBooks(query: String): Result<List<Book>> {
        return try {
            val response = contentService.searchBooks(query)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.map { it.toBook() })
            } else {
                Result.success(emptyList()) // Return empty on error/empty
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getChapters(bookId: String): Flow<List<Chapter>> = flow {
        // Try to emit from DB cache first
        val cachedChapters = chapterDao.getChaptersForBook(bookId)
        if (cachedChapters.isNotEmpty()) {
             emit(cachedChapters.map { 
                 Chapter(
                     id = it.id, 
                     contentId = it.contentId, 
                     title = it.title, 
                     sequenceNumber = it.sequenceNumber, 
                     isLocked = it.isLocked, 
                     coinPrice = it.coinPrice, 
                     content = it.content
                 ) 
             })
        }
        
        // Always try to fetch from network
        try {
            val response = contentService.getChapters(bookId)
            if (response.isSuccessful && response.body() != null) {
                val chapters = response.body()!!
                
                // Cache chapters
                if (chapters.isNotEmpty()) {
                    chapterDao.insertChapters(chapters.map { chapter ->
                        ChapterEntity(
                            id = chapter.id,
                            contentId = chapter.contentId,
                            title = chapter.title,
                            sequenceNumber = chapter.sequenceNumber,
                            isLocked = chapter.isLocked,
                            isPurchased = !chapter.isLocked,
                            coinPrice = chapter.coinPrice,
                            content = chapter.content
                        )
                    })
                }
                
                // Emit fresh data from API
                emit(chapters)
            } else if (cachedChapters.isEmpty()) {
                // No cache and API failed/empty - emit empty list to prevent infinite loading
                emit(emptyList())
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // If offline and no cache, emit empty list
            if (cachedChapters.isEmpty()) {
                emit(emptyList())
            }
        }
    }

    suspend fun getChapterContent(bookId: String, chapterId: String): Flow<Chapter?> = flow {
        // Emit from DB first
        var cached: ChapterEntity? = chapterDao.getChapter(chapterId)
        
        if (cached != null && !cached!!.content.isNullOrBlank()) {
             emit(Chapter(
                 id = cached!!.id, 
                 contentId = cached!!.contentId, 
                 title = cached!!.title, 
                 sequenceNumber = cached!!.sequenceNumber, 
                 isLocked = cached!!.isLocked, 
                 coinPrice = cached!!.coinPrice, 
                 content = cached!!.content
             ))
        }

        try {
            // Only fetch if not cached or content is missing
            if (cached == null || cached?.content.isNullOrBlank()) {
                val response = contentService.getChapterContent(chapterId)
                if (response.isSuccessful && response.body() != null) {
                    val chapter = response.body()!!
                    
                    // Update cache
                    chapterDao.insertChapters(listOf(ChapterEntity(
                        id = chapter.id,
                        contentId = chapter.contentId,
                        title = chapter.title,
                        sequenceNumber = chapter.sequenceNumber,
                        isLocked = chapter.isLocked,
                        isPurchased = !chapter.isLocked,
                        coinPrice = chapter.coinPrice,
                        content = chapter.content
                    )))
                    
                    emit(chapter)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateProgress(libraryItemId: String, chapterNumber: Int, progress: Float) {
        try {
           contentService.updateProgress(
               libraryItemId,
               com.ujereading.app.data.model.ProgressUpdateRequest(progress, chapterNumber)
           )
           contentService.updateProgress(
               libraryItemId,
               com.ujereading.app.data.model.ProgressUpdateRequest(progress, chapterNumber)
           )
           // TODO: Update local DB (UserLibraryEntity) for offline support
           // Currently relying on network for progress sync
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun addToLibrary(bookId: String): Result<com.ujereading.app.data.model.UserLibraryItem> {
        return try {
            val response = contentService.addToLibrary(com.ujereading.app.data.model.AddToLibraryRequest(bookId))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal menambahkan ke pustaka"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun getHomeFeed(forceRefresh: Boolean = false): Result<com.ujereading.app.data.model.ExploreResponse> {
        return try {
            val response = contentService.getExploreFeed()
             if (response.isSuccessful && response.body() != null) {
                val exploreResponse = response.body()!!
                
                // Cache the books for offline reading capability
                val allBooks = (exploreResponse.featured + 
                               exploreResponse.trending + 
                               exploreResponse.serials + 
                               exploreResponse.articles +
                               exploreResponse.posts)
                    .distinctBy { it.id }
                    .map { it.toBook() }
                
                val entities = allBooks.map { BookEntity.fromBook(it, isCached = true) }
                bookDao.insertBooks(entities)
                
                Result.success(exploreResponse)
            } else {
                Result.failure(Exception("Gagal memuat feed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun downloadBook(bookId: String): Flow<DownloadStatus> = flow {
         emit(DownloadStatus.Started)
         try {
             // 1. Fetch Book Details
             val bookResponse = contentService.getBookDetail(bookId)
             if (bookResponse.isSuccessful && bookResponse.body() != null) {
                 val book = bookResponse.body()!!.toBook()
                 bookDao.insertBooks(listOf(BookEntity.fromBook(book, isCached = true)))
             }

             // 2. Fetch Chapter List
             val chaptersResponse = contentService.getChapters(bookId)
             if (chaptersResponse.isSuccessful && chaptersResponse.body() != null) {
                 val chapters = chaptersResponse.body()!!
                 
                 // Save basic chapter info
                 chapterDao.insertChapters(chapters.map { 
                     ChapterEntity(
                        id = it.id,
                        contentId = it.contentId,
                        title = it.title,
                        sequenceNumber = it.sequenceNumber,
                        isLocked = it.isLocked,
                        isPurchased = !it.isLocked,
                        coinPrice = it.coinPrice,
                        content = null // Content fetched separately
                    )
                 })
                 
                 val totalChapters = chapters.size
                 var downloaded = 0

                 // 3. Fetch Content for Unlocked Chapters
                 chapters.forEach { chapter ->
                     if (!chapter.isLocked) {
                         try {
                             val contentResponse = contentService.getChapterContent(chapter.id)
                             if (contentResponse.isSuccessful && contentResponse.body() != null) {
                                 val fullChapter = contentResponse.body()!!
                                 chapterDao.insertChapters(listOf(ChapterEntity(
                                     id = fullChapter.id,
                                     contentId = fullChapter.contentId,
                                     title = fullChapter.title,
                                     sequenceNumber = fullChapter.sequenceNumber,
                                     isLocked = fullChapter.isLocked,
                                     isPurchased = true,
                                     coinPrice = fullChapter.coinPrice,
                                     content = fullChapter.content
                                 )))
                             }
                         } catch (e: Exception) {
                             // Ignore individual chapter failures but log?
                         }
                     }
                     downloaded++
                     emit(DownloadStatus.Progress(downloaded.toFloat() / totalChapters.toFloat()))
                 }
                 emit(DownloadStatus.Completed)
             } else {
                 emit(DownloadStatus.Error("Gagal mengambil daftar bab"))
             }
         } catch (e: Exception) {
             emit(DownloadStatus.Error(e.message ?: "Download gagal"))
         }
    }
}

sealed class DownloadStatus {
    object Started : DownloadStatus()
    data class Progress(val progress: Float) : DownloadStatus()
    object Completed : DownloadStatus()
    data class Error(val message: String) : DownloadStatus()
}
