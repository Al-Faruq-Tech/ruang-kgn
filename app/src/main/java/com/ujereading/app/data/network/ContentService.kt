package com.ujereading.app.data.network

import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.Chapter
import com.ujereading.app.data.model.UserLibraryItem
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ContentService {
    @GET("v1/explore/feed")
    suspend fun getExploreFeed(): Response<com.ujereading.app.data.model.ExploreResponse>

    @GET("v1/books/search")
    suspend fun searchBooks(@Query("q") query: String): Response<List<com.ujereading.app.data.model.BookApiItem>>

    @GET("v1/books/{id}")
    suspend fun getBookDetail(@Path("id") bookId: String): Response<com.ujereading.app.data.model.BookApiItem>

    @GET("v1/books/{id}/chapters")
    suspend fun getChapters(@Path("id") bookId: String): Response<List<Chapter>>

    @GET("v1/chapters/{chapterId}")
    suspend fun getChapterContent(
        @Path("chapterId") chapterId: String
    ): Response<Chapter>

    @GET("v1/library")
    suspend fun getUserLibrary(): Response<List<UserLibraryItem>>

    @retrofit2.http.POST("v1/library")
    suspend fun addToLibrary(@retrofit2.http.Body request: com.ujereading.app.data.model.AddToLibraryRequest): Response<UserLibraryItem>

    @retrofit2.http.PUT("v1/library/{id}")
    suspend fun updateProgress(
        @Path("id") libraryItemId: String,
        @retrofit2.http.Body progressData: com.ujereading.app.data.model.ProgressUpdateRequest
    ): Response<Unit>

    @retrofit2.http.POST("v1/books/{id}/finish")
    suspend fun finishBook(@Path("id") bookId: String): Response<Unit>
    
    @GET("v1/users/{id}")
    suspend fun getUserProfile(@Path("id") userId: String): Response<com.ujereading.app.data.model.UserProfileResponse>
    
    // Bookmarks
    @GET("v1/bookmarks")
    suspend fun getBookmarks(@Query("book_id") bookId: String? = null): Response<List<com.ujereading.app.data.model.BookmarkItem>>
    
    @retrofit2.http.POST("v1/bookmarks")
    suspend fun createBookmark(@retrofit2.http.Body request: com.ujereading.app.data.model.BookmarkRequest): Response<com.ujereading.app.data.model.BookmarkItem>
    
    @retrofit2.http.DELETE("v1/bookmarks/{id}")
    suspend fun deleteBookmark(@Path("id") id: String): Response<Unit>
    
    // Reviews
    @retrofit2.http.POST("v1/books/{id}/reviews")
    suspend fun submitReview(
        @Path("id") bookId: String, 
        @retrofit2.http.Body request: com.ujereading.app.data.model.ReviewRequest
    ): Response<Any>
    
    @GET("v1/books/{id}/reviews")
    suspend fun getReviews(@Path("id") bookId: String): Response<List<com.ujereading.app.data.model.Comment>> // Reusing Comment model for now
}
