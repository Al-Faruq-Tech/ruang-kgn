package com.ujereading.app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.local.DraftDao
import com.ujereading.app.data.local.DraftEntity
import com.ujereading.app.data.local.DraftChapterEntity
import com.ujereading.app.data.network.CreatorService
import com.ujereading.app.data.network.PublishContentRequest
import com.ujereading.app.data.network.ChapterRequest
import com.ujereading.app.data.network.ContentService
import kotlinx.coroutines.flow.first
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val draftDao: DraftDao,
    private val creatorService: CreatorService,
    private val contentService: ContentService,
    private val userPreferences: com.ujereading.app.data.local.UserPreferences,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    companion object {
        private const val AUTO_SAVE_DELAY_MS = 3000L
    }
    
    private val editingDraftId: String? = savedStateHandle["draftId"]
    private val editingWorkId: String? = savedStateHandle["workId"]
    
    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState
    
    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()
    
    private val _navigationEvent = MutableSharedFlow<EditorNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()
    
    private var autoSaveJob: Job? = null
    private var currentDraftId: String? = null
    private var currentUserId: String? = null
    
    init {
        // Load current user ID
        viewModelScope.launch {
            userPreferences.userId.collect { userId ->
                currentUserId = userId
            }
        }
        
        if (editingDraftId != null) {
            loadDraft(editingDraftId)
        } else if (editingWorkId != null) {
            loadPublishedWork(editingWorkId)
        }
    }
    
    private fun loadDraft(draftId: String) {
        viewModelScope.launch {
            val draft = draftDao.getDraft(draftId)
            if (draft != null) {
                currentDraftId = draft.id
                
                // MIGRATION: Check if chapters exist
                var chapters = draftDao.getChapters(draftId)
                if (chapters.isEmpty() && draft.content.isNotBlank()) {
                    // Create Part 1 from legacy content
                    val part1 = DraftChapterEntity(
                        id = UUID.randomUUID().toString(),
                        draftId = draftId,
                        title = "", // Untitled Part
                        content = draft.content,
                        chapterNumber = 1,
                        updatedAt = draft.updatedAt
                    )
                    draftDao.insertChapter(part1)
                    chapters = listOf(part1)
                }
                
                val firstChapter = chapters.firstOrNull()
                
                _uiState.value = _uiState.value.copy(
                    title = draft.title,
                    contentType = draft.contentType,
                    genre = draft.genre ?: "",
                    coverUrl = draft.coverUrl ?: "",
                    pricingType = draft.pricingType,
                    draftStatus = DraftStatus.Saved,
                    lastSavedAt = draft.updatedAt,
                    
                    chapters = chapters,
                    currentChapterId = firstChapter?.id,
                    currentChapterTitle = firstChapter?.title ?: "",
                    content = firstChapter?.content ?: "", // Load first chapter content
                    synopsis = draft.content,
                    publishedId = draft.publishedId
                )
                
                // If content is empty/locked and we have a published ID, ensure we have content
                if (firstChapter != null && firstChapter.content.isEmpty() && draft.publishedId != null) {
                    fetchRemoteChapterContent(firstChapter, draft.publishedId)
                }
            }
        }
    }
    

    
    private fun loadPublishedWork(workId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(draftStatus = DraftStatus.Saving) // Loading indicator
            
            // Always fetch fresh data from API to ensure sync after moderation
            // Delete existing local draft if any to prevent stale data
            val existingDraft = draftDao.getDraftByPublishedId(workId)
            if (existingDraft != null) {
                // Delete old chapters first, then draft
                draftDao.deleteChapters(existingDraft.id)
                draftDao.deleteDraft(existingDraft.id)
            }
            
            // Fetch from API
            try {
                // Ensure we have User ID
                if (currentUserId == null) {
                    currentUserId = userPreferences.userId.first()
                }
                
                val userId = currentUserId
                if (userId == null) {
                     _snackbarEvent.emit("User ID not found")
                     return@launch
                }
                
                val bookResponse = contentService.getBookDetail(workId)
                if (bookResponse.isSuccessful && bookResponse.body() != null) {
                    val book = bookResponse.body()!!
                    val draftId = UUID.randomUUID().toString()
                    
                    // Create Draft with fresh data from API
                    val newDraft = DraftEntity(
                         id = draftId,
                         userId = userId,
                         title = book.title,
                         content = book.synopsis ?: "",
                         contentType = book.contentType?.lowercase() ?: "post",
                         genre = book.genre,
                         coverUrl = book.coverUrlSnake ?: book.coverUrl,
                         isPublished = true,
                         publishedId = workId,
                         updatedAt = System.currentTimeMillis()
                    )
                    draftDao.insertDraft(newDraft)
                    
                    // Fetch Chapters (List) and their content
                    Log.d("EditorVM", "Fetching chapters for book: $workId")
                    val chaptersResponse = contentService.getChapters(workId)
                    if (chaptersResponse.isSuccessful && chaptersResponse.body() != null) {
                        val apiChapters = chaptersResponse.body()!!
                        Log.d("EditorVM", "Found ${apiChapters.size} chapters")
                        
                        if (apiChapters.isEmpty()) {
                            _snackbarEvent.emit("Karya belum memiliki chapter")
                        }
                        
                        for (ch in apiChapters) {
                            val chapterId = UUID.randomUUID().toString()
                            Log.d("EditorVM", "Loading chapter ${ch.sequenceNumber}: ${ch.title} (API ID: ${ch.id})")
                            
                            // Fetch chapter content directly from API
                            var chapterContent = ""
                            try {
                                val contentResponse = contentService.getChapterContent(ch.id)
                                if (contentResponse.isSuccessful && contentResponse.body() != null) {
                                    chapterContent = contentResponse.body()!!.content ?: ""
                                    Log.d("EditorVM", "Chapter ${ch.sequenceNumber} content length: ${chapterContent.length}")
                                } else {
                                    Log.w("EditorVM", "Failed to fetch chapter ${ch.sequenceNumber} content: ${contentResponse.code()}")
                                }
                            } catch (e: Exception) {
                                Log.e("EditorVM", "Error fetching chapter content: ${e.message}")
                            }
                            
                            val draftChapter = DraftChapterEntity(
                                id = chapterId,
                                draftId = draftId,
                                title = ch.title,
                                content = chapterContent, // Load content directly
                                chapterNumber = ch.sequenceNumber,
                                updatedAt = System.currentTimeMillis()
                            )
                            draftDao.insertChapter(draftChapter)
                        }
                    } else {
                        Log.e("EditorVM", "Failed to fetch chapters: ${chaptersResponse.code()}")
                        _snackbarEvent.emit("Gagal memuat chapter: ${chaptersResponse.code()}")
                    }
                    
                    // Load the newly created draft
                    loadDraft(draftId)
                    
                } else {
                    _snackbarEvent.emit("Gagal memuat karya: ${bookResponse.code()}")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error network: ${e.message}")
            }
        }
    }
    
    // Helper to fetch content for a specific chapter
    private fun fetchRemoteChapterContent(chapter: DraftChapterEntity, publishedBookId: String) {
        viewModelScope.launch {
             try {
                // We need the API Chapter ID. We can get it by listing chapters again or we assume we stored it?
                // Minimal overhead to just list chapters again for safety, or we can trust order?
                // Let's list chapters to match by sequence_number
                val chResponse = contentService.getChapters(publishedBookId)
                if (chResponse.isSuccessful && chResponse.body() != null) {
                    val targetApiChapter = chResponse.body()!!.find { it.sequenceNumber == chapter.chapterNumber }
                    
                    if (targetApiChapter != null) {
                        val contentResponse = contentService.getChapterContent(targetApiChapter.id)
                        if (contentResponse.isSuccessful && contentResponse.body() != null) {
                            val content = contentResponse.body()!!.content ?: ""
                            
                            // Update Local DB
                            // We need to use updateDraft or updateChapter
                            // We don't have updateChapter method in DAO for content only, but updateChapter in VM updates state?
                            
                            // Direct DAO Update
                            // We need to create a new object or use a query
                            // DraftDao doesn't have partial update for chapter content easily, let's use replace
                            val updatedChapter = chapter.copy(content = content)
                            draftDao.insertChapter(updatedChapter)
                            
                            // Update UI if it's the current chapter
                            if (_uiState.value.currentChapterId == chapter.id) {
                                _uiState.value = _uiState.value.copy(content = content)
                            }
                        }
                    }
                }
             } catch (e: Exception) {
                 // Silent fail or retry?
             }
        }
    }
    
    private fun loadMostRecentDraft() {
        viewModelScope.launch {
            val userId = currentUserId ?: return@launch
            val draft = draftDao.getMostRecentDraft(userId)
            if (draft != null && !draft.isPublished) {
                currentDraftId = draft.id
                _uiState.value = _uiState.value.copy(
                    title = draft.title,
                    content = draft.content,
                    contentType = draft.contentType,
                    genre = draft.genre ?: "",
                    coverUrl = draft.coverUrl ?: "",
                    pricingType = draft.pricingType,
                    draftStatus = DraftStatus.Saved,
                    lastSavedAt = draft.updatedAt
                )
            }
        }
    }
    
    // --- Chapter Management ---

    fun createNewChapter() {
        viewModelScope.launch {
            val draftId = currentDraftId ?: return@launch
            val newChapterId = UUID.randomUUID().toString()
            val chapterNumber = (_uiState.value.chapters.maxOfOrNull { it.chapterNumber } ?: 0) + 1
            
            val newChapter = DraftChapterEntity(
                id = newChapterId,
                draftId = draftId,
                title = "",
                content = "",
                chapterNumber = chapterNumber
            )
            
            draftDao.insertChapter(newChapter)
            
            // Refresh chapters and switch to new one
            val chapters = draftDao.getChapters(draftId)
            _uiState.value = _uiState.value.copy(
                chapters = chapters,
                currentChapterId = newChapterId,
                currentChapterTitle = "",
                content = "", // Clear editor for new chapter
                draftStatus = DraftStatus.Saved
            )
        }
    }

    fun selectChapter(chapterId: String) {
        val chapter = _uiState.value.chapters.find { it.id == chapterId }
        if (chapter != null) {
            // Save current before switching?? ideally yes, but simple switch for now
            // In real app, check if unsaved changes exist
            _uiState.value = _uiState.value.copy(
                currentChapterId = chapter.id,
                currentChapterTitle = chapter.title,
                content = chapter.content,
                draftStatus = DraftStatus.Saved
            )
            
            // Check if we need to fetch remote content
            if (chapter.content.isEmpty() && _uiState.value.publishedId != null) {
                fetchRemoteChapterContent(chapter, _uiState.value.publishedId!!)
            }
        }
    }

    fun updateTitle(title: String) {
        // If editing a chapter, update chapter title?
        // OR distinguish between Book Title and Chapter Title
        // For simple MVP: Top input is Book Title. Chapter Title needs UI.
        // Let's assume the main title input is ALWAYS Book Title.
        // We need a way to edit Chapter Title.
        _uiState.value = _uiState.value.copy(title = title, draftStatus = DraftStatus.Unsaved)
        scheduleAutoSave()
    }

    fun updateSynopsis(synopsis: String) {
        _uiState.value = _uiState.value.copy(synopsis = synopsis, draftStatus = DraftStatus.Unsaved)
        scheduleAutoSave()
    }
    
    fun updateChapterTitle(title: String) {
         _uiState.value = _uiState.value.copy(currentChapterTitle = title, draftStatus = DraftStatus.Unsaved)
         scheduleAutoSave()
    }

    fun updateContent(content: String) {
        // Content is always current chapter content
        _uiState.value = _uiState.value.copy(content = content, draftStatus = DraftStatus.Unsaved)
        scheduleAutoSave()
    }
    
    fun updateContentType(type: String) {
        _uiState.value = _uiState.value.copy(contentType = type)
        scheduleAutoSave()
    }
    
    fun updateGenre(genre: String) {
        _uiState.value = _uiState.value.copy(genre = genre)
        scheduleAutoSave()
    }
    
    fun updateCoverUrl(url: String) {
        _uiState.value = _uiState.value.copy(coverUrl = url)
        scheduleAutoSave()
    }
    
    fun updatePricingType(type: String) {
        _uiState.value = _uiState.value.copy(
            pricingType = type,
            price = if (type == "free") 0 else _uiState.value.price
        )
        scheduleAutoSave()
    }
    
    fun updatePrice(price: Int) {
        _uiState.value = _uiState.value.copy(price = price)
        scheduleAutoSave()
    }
    
    fun togglePreviewMode() {
        _uiState.value = _uiState.value.copy(isPreviewMode = !_uiState.value.isPreviewMode)
    }
    
    fun toggleBold() {
        _uiState.value = _uiState.value.copy(isBold = !_uiState.value.isBold)
    }
    
    fun toggleItalic() {
        _uiState.value = _uiState.value.copy(isItalic = !_uiState.value.isItalic)
    }
    
    fun toggleUnderline() {
        _uiState.value = _uiState.value.copy(isUnderline = !_uiState.value.isUnderline)
    }
    
    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(AUTO_SAVE_DELAY_MS)
            saveDraft()
        }
    }
    
    fun saveDraft() {
        viewModelScope.launch {
            performSave()
        }
    }

    fun createDraft() {
        viewModelScope.launch {
            performSave()
            currentDraftId?.let { id ->
                _navigationEvent.emit(EditorNavEvent.DraftCreated(id))
            }
        }
    }

    private suspend fun performSave() {
        val state = _uiState.value
        // Require at least a Title to save the Book
        if (state.title.isBlank() && state.content.isBlank() && state.currentChapterTitle.isBlank()) return
        
        _uiState.value = state.copy(draftStatus = DraftStatus.Saving)
        
        val draftId = currentDraftId ?: UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        
        // 1. Save Book (DraftEntity)
        val existingDraft = if (currentDraftId != null) draftDao.getDraft(currentDraftId!!) else null
        val createdAtValue = existingDraft?.createdAt ?: now
        
        val draft = DraftEntity(
            id = draftId,
            userId = currentUserId ?: "unknown",
            title = state.title,
            content = state.synopsis, // Store synopsis in content field of Book entity
            contentType = state.contentType,
            genre = state.genre.ifBlank { null },
            coverUrl = state.coverUrl.ifBlank { null },
            pricingType = state.pricingType,
            isPublished = false,
            createdAt = createdAtValue,
            updatedAt = now
        )

        val existingDraftCheck = draftDao.getDraft(draftId)
        if (existingDraftCheck != null) {
            draftDao.update(draft)
        } else {
            draftDao.insertDraft(draft)
        }
        currentDraftId = draftId
        
        // 2. Save Current Chapter
        var currentChId = state.currentChapterId
        if (currentChId == null) {
            // If no chapter exists, create Part 1
            currentChId = UUID.randomUUID().toString()
        }
        
        val chapter = DraftChapterEntity(
            id = currentChId,
            draftId = draftId,
            title = state.currentChapterTitle,
            content = state.content,
            chapterNumber = state.chapters.indexOfFirst { it.id == currentChId }.takeIf { it != -1 }?.let { state.chapters[it].chapterNumber } ?: ((state.chapters.maxOfOrNull { it.chapterNumber } ?: 0) + 1),
            updatedAt = now
        )
        draftDao.insertChapter(chapter)
        
        // Reload chapters to get updated list/order
        val chapters = draftDao.getChapters(draftId)
        
        _uiState.value = _uiState.value.copy(
            chapters = chapters,
            currentChapterId = currentChId,
            draftStatus = DraftStatus.Saved,
            lastSavedAt = now
        )
    }
    
    fun publish() {
        viewModelScope.launch {
            val state = _uiState.value
            
            if (state.title.isBlank()) {
                _snackbarEvent.emit("Judul tidak boleh kosong")
                return@launch
            }
            
            // Validate Synopsis (used as content description or actual synopsis)
            if (state.synopsis.isBlank()) {
                _snackbarEvent.emit("Sinopsis tidak boleh kosong")
                return@launch
            }
            
            _uiState.value = state.copy(isPublishing = true)
            
            try {
                // Validate cover URL - content:// URIs are local and won't work on server
                // Only http/https URLs are valid
                val validCoverUrl = if (state.coverUrl.startsWith("http://") || state.coverUrl.startsWith("https://")) {
                    state.coverUrl
                } else {
                    // Log if we're ignoring invalid cover URL
                    if (state.coverUrl.isNotBlank()) {
                        Log.w("EditorVM", "Invalid cover URL format (content:// or other local URI), ignoring: ${state.coverUrl.take(50)}")
                    }
                    null
                }
                
                // Ensure we don't send empty strings if they are blank
                val request = PublishContentRequest(
                    title = state.title,
                    content = state.synopsis.ifBlank { null }, 
                    synopsis = state.synopsis.ifBlank { null },
                    genre = state.genre.ifBlank { null },
                    contentType = state.contentType,
                    coverUrl = validCoverUrl,
                    pricingType = state.pricingType
                )
                
                val response = creatorService.publishContent(request)
                
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    val bookId = result.id

                    // 2. Upload Chapters
                    val chaptersToUpload = state.chapters
                    Log.d("EditorVM", "Uploading ${chaptersToUpload.size} chapters to book $bookId")
                    
                    var allChaptersUploaded = true
                    chaptersToUpload.forEach { chapter ->
                        Log.d("EditorVM", "Uploading chapter ${chapter.chapterNumber}: '${chapter.title}' (content length: ${chapter.content.length})")
                        val chapterReq = ChapterRequest(
                            title = chapter.title.ifBlank { "Part ${chapter.chapterNumber}" },
                            content = chapter.content,
                            chapterNumber = chapter.chapterNumber,
                            status = "published"
                        )
                        
                        try {
                            val chapterResponse = creatorService.storeChapter(bookId, chapterReq)
                            if (chapterResponse.isSuccessful) {
                                Log.d("EditorVM", "Chapter ${chapter.chapterNumber} uploaded successfully")
                            } else {
                                Log.e("EditorVM", "Failed to upload chapter ${chapter.chapterNumber}: ${chapterResponse.code()}")
                                allChaptersUploaded = false
                            }
                        } catch (e: Exception) {
                            Log.e("EditorVM", "Error uploading chapter ${chapter.chapterNumber}: ${e.message}")
                            allChaptersUploaded = false
                        }
                    }
                    
                    if (!allChaptersUploaded) {
                        Log.w("EditorVM", "Some chapters failed to upload")
                    }
                    
                    // Mark draft as published
                    currentDraftId?.let { draftId ->
                        draftDao.markPublished(draftId, result.id)
                    }
                    
                    _snackbarEvent.emit("Berhasil dipublikasikan!")
                    _navigationEvent.emit(EditorNavEvent.PublishSuccess(result.id))
                } else {
                    _snackbarEvent.emit("Gagal mempublikasikan: ${response.code()}")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isPublishing = false)
            }
        }
    }
    
    fun discardDraft() {
        viewModelScope.launch {
            currentDraftId?.let { draftId ->
                draftDao.deleteDraft(draftId)
            }
            currentDraftId = null
            _uiState.value = EditorUiState()
            _snackbarEvent.emit("Draft dihapus")
        }
    }
    
    private suspend fun uploadImageInternal(uri: android.net.Uri, context: android.content.Context): String? {
        return try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri)
            val type = contentResolver.getType(uri) ?: "image/jpeg"
            
            if (inputStream == null) return null

            val tempFile = java.io.File(context.cacheDir, "upload_temp_${System.currentTimeMillis()}.jpg")
            tempFile.outputStream().use { output ->
                inputStream.copyTo(output)
            }

            val requestFile = okhttp3.RequestBody.create(type.toMediaTypeOrNull(), tempFile)
            val body = okhttp3.MultipartBody.Part.createFormData("image", tempFile.name, requestFile)

            val response = creatorService.uploadImage(body)
            tempFile.delete()
            
            if (response.isSuccessful && response.body() != null) {
                response.body()!!.url
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("EditorVM", "Upload failed", e)
            null
        }
    }

    fun uploadCover(uri: android.net.Uri, context: android.content.Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(draftStatus = DraftStatus.Saving)
            val url = uploadImageInternal(uri, context)
            if (url != null) {
                updateCoverUrl(url)
                _snackbarEvent.emit("Cover berhasil diupload!")
            } else {
                _snackbarEvent.emit("Gagal mengupload cover")
            }
        }
    }

    fun createNewStory(title: String, synopsis: String, genre: String, coverUri: android.net.Uri?, context: android.content.Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                title = title,
                synopsis = synopsis,
                genre = genre,
                draftStatus = DraftStatus.Saving,
                // Reset other fields for new story just in case
                chapters = emptyList(),
                currentChapterId = null,
                currentChapterTitle = ""
            )
            
            if (coverUri != null) {
                val url = uploadImageInternal(coverUri, context)
                if (url != null) {
                     _uiState.value = _uiState.value.copy(coverUrl = url)
                } else {
                    _snackbarEvent.emit("Gagal mengupload cover, menyimpan tanpa cover")
                }
            }
            
            performSave()
            currentDraftId?.let { id ->
                _navigationEvent.emit(EditorNavEvent.DraftCreated(id))
            }
        }
    }

    fun deleteChapter() {
        viewModelScope.launch {
             val currentCh = _uiState.value.currentChapterId ?: return@launch
             
             // If it's the only chapter, maybe just clear it or delete draft?
             // User requested unlimited parts, so deleting one should just remove it.
             // If it's the last one, maybe revert to "empty state".
             
             draftDao.deleteChapter(currentCh)
             
             // Reload
             val draftId = currentDraftId ?: return@launch
             val chapters = draftDao.getChapters(draftId)
             
             if (chapters.isNotEmpty()) {
                 // Switch to first available
                 val first = chapters.first()
                 _uiState.value = _uiState.value.copy(
                     chapters = chapters,
                     currentChapterId = first.id,
                     currentChapterTitle = first.title,
                     content = first.content,
                     draftStatus = DraftStatus.Saved
                 )
             } else {
                 // No chapters left
                 _uiState.value = _uiState.value.copy(
                     chapters = emptyList(),
                     currentChapterId = null,
                     currentChapterTitle = "",
                     content = "",
                     draftStatus = DraftStatus.Saved
                 )
             }
             
             _snackbarEvent.emit("Part dihapus")
        }
    }
    
    fun getWordCount(): Int {
        return _uiState.value.content.split(Regex("\\s+")).filter { it.isNotBlank() }.size
    }
    
    fun getCharacterCount(): Int {
        return _uiState.value.content.length
    }
}

data class EditorUiState(
    val title: String = "",
    val content: String = "",
    val contentType: String = "post",
    val genre: String = "",
    val coverUrl: String = "",
    val pricingType: String = "free",
    val price: Int = 0,
    val isPreviewMode: Boolean = false,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val draftStatus: DraftStatus = DraftStatus.New,
    val lastSavedAt: Long? = null,
    val isPublishing: Boolean = false,
    
    // Chapter Support
    val chapters: List<DraftChapterEntity> = emptyList(),
    val currentChapterId: String? = null,
    val currentChapterTitle: String = "", // Title of the specific chapter
    val synopsis: String = "", // Manual synopsis
    val publishedId: String? = null // If this is a published work being edited
)

sealed class DraftStatus {
    object New : DraftStatus()
    object Unsaved : DraftStatus()
    object Saving : DraftStatus()
    object Saved : DraftStatus()
}

sealed class EditorNavEvent {
    data class DraftCreated(val draftId: String) : EditorNavEvent()
    data class PublishSuccess(val contentId: String) : EditorNavEvent()
    object NavigateBack : EditorNavEvent()
}
