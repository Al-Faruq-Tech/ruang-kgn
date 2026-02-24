package com.ujereading.app.data.repository

import com.ujereading.app.data.local.ReadingProgressDao
import com.ujereading.app.data.local.ReadingProgressEntity
import com.ujereading.app.data.local.UserDao
import com.ujereading.app.data.local.UserEntity
import com.ujereading.app.data.model.User
import com.ujereading.app.data.model.UserUpdateRequest
import com.ujereading.app.data.network.UserService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val readingProgressDao: ReadingProgressDao,
    private val userService: UserService
) {

     suspend fun uploadAvatar(image: okhttp3.MultipartBody.Part): Result<com.ujereading.app.data.model.User> {
        return try {
            val response = userService.uploadAvatar(image)
             if (response.isSuccessful && response.body() != null) {
                val userProfile = response.body()!!.data
                // Update local DB with ID "me" for current user
                val userEntity = UserEntity(
                     id = "me",
                     name = userProfile.name,
                     email = userProfile.email,
                     avatarUrl = userProfile.avatarUrl,
                     bio = userProfile.bio,
                     isCreator = userProfile.isCreator,
                     isAdmin = userProfile.isAdmin,
                     creatorType = userProfile.creatorType,
                     certificationStatus = userProfile.certificationStatus,
                     coinBalance = userProfile.coinBalance,
                     currentStreak = userProfile.currentStreak,
                     readingTimeMinutes = userProfile.readingTimeMinutes,
                     booksRead = userProfile.booksRead,
                     weeklyReadingMinutes = userProfile.weeklyReadingMinutes,
                     weeklyBooksRead = userProfile.weeklyBooksRead,
                     longestStreak = 0,
                     rank = userProfile.rank ?: "Newbie",
                     createdAt = userProfile.createdAt ?: "",
                )

                userDao.insertUser(userEntity)
                 
                Result.success(com.ujereading.app.data.model.User(
                     id = userProfile.id,
                     name = userProfile.name,
                     email = userProfile.email,
                     avatarUrl = userProfile.avatarUrl,
                     bio = userProfile.bio,
                     isCreator = userProfile.isCreator,
                     isAdmin = userProfile.isAdmin,
                     coinBalance = userProfile.coinBalance,
                     currentStreak = userProfile.currentStreak,
                     readingTimeMinutes = userProfile.readingTimeMinutes,
                     booksRead = userProfile.booksRead,
                     weeklyReadingMinutes = userProfile.weeklyReadingMinutes,
                     weeklyChaptersRead = userProfile.weeklyBooksRead,
                     longestStreak = 0,
                     rank = userProfile.rank ?: "Newbie"
                ))

            } else {
                Result.failure(Exception("Upload failed: ${response.code()}"))
            }   
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUser(userId: String): Flow<User?> = userDao.getUser(userId).map { entity ->
        entity?.let { 
             User(
                 id = it.id,
                 name = it.name,
                 email = it.email,
                 avatarUrl = it.avatarUrl,
                 bio = it.bio,
                 isCreator = it.isCreator,
                 isAdmin = it.isAdmin,
                 coinBalance = it.coinBalance,
                 currentStreak = it.currentStreak,
                 readingTimeMinutes = it.readingTimeMinutes,
                 booksRead = it.booksRead,
                 weeklyReadingMinutes = it.weeklyReadingMinutes,
                 weeklyChaptersRead = it.weeklyBooksRead,
                 longestStreak = it.longestStreak,
                 rank = it.rank,
                 createdAt = it.createdAt
             )
        }
    }


    suspend fun refreshUser(userId: String? = null): User? {
        try {
            // For now, always fetch current user profile as we don't have getProfile(id) yet 
            // and getUserStats returns stats, not profile.
            val response = userService.getCurrentUser() 
            
            if (response.isSuccessful && response.body() != null) {
                val userProfileWrapper = response.body()!!
                val user = userProfileWrapper.data
                // Save with ID "me" for current user lookup
                // This allows ProfileViewModel to query with getUser("me")
                userDao.insertUser(
                    UserEntity(
                        id = "me",
                        name = user.name,
                        email = user.email,
                        avatarUrl = user.avatarUrl,
                        bio = user.bio,
                        isCreator = user.isCreator,
                        isAdmin = user.isAdmin,
                        creatorType = user.creatorType,
                        certificationStatus = user.certificationStatus,
                        coinBalance = user.coinBalance, 
                        currentStreak = user.currentStreak,
                        readingTimeMinutes = user.readingTimeMinutes,
                        booksRead = user.booksRead,
                        weeklyReadingMinutes = user.weeklyReadingMinutes,
                        weeklyBooksRead = user.weeklyBooksRead, // Entity uses booksRead name still, UserProfileResponse also uses booksRead
                        longestStreak = 0,
                        rank = user.rank ?: "Newbie",
                        createdAt = user.createdAt ?: ""
                    )
                )

                return User(
                    id = user.id,
                    name = user.name,
                    email = user.email,
                    avatarUrl = user.avatarUrl,
                    bio = user.bio,
                    isCreator = user.isCreator,
                    isAdmin = user.isAdmin,
                    coinBalance = user.coinBalance,
                    currentStreak = user.currentStreak,
                    readingTimeMinutes = user.readingTimeMinutes,
                    booksRead = user.booksRead,
                    weeklyReadingMinutes = user.weeklyReadingMinutes,
                    weeklyChaptersRead = user.weeklyBooksRead,
                    longestStreak = 0,
                    rank = user.rank ?: "Newbie",
                    createdAt = user.createdAt ?: ""
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    suspend fun updateReadingTime(minutes: Int): Result<com.ujereading.app.data.network.UpdateReadingTimeResponse> {
        return try {
            val response = userService.updateReadingTime(com.ujereading.app.data.network.UpdateReadingTimeRequest(minutes))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure<com.ujereading.app.data.network.UpdateReadingTimeResponse>(e)
        }
    }

    suspend fun getInventory(): Result<com.ujereading.app.data.model.InventoryResponse> {
        return try {
            val response = userService.getInventory()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure<com.ujereading.app.data.model.InventoryResponse>(e)
        }
    }
    suspend fun updateProfile(request: UserUpdateRequest): Result<User> {
        return try {
            val apiRequest = com.ujereading.app.data.network.UpdateProfileRequest(
                name = request.name,
                bio = request.bio,
                avatarUrl = null // UserUpdateRequest does not contain avatarUrl
            )
            val response = userService.updateProfile(apiRequest)
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                // Update local cache with ID "me" for current user
                userDao.insertUser(
                    UserEntity(
                        id = "me",
                        name = user.name,
                        email = user.email,
                        avatarUrl = user.avatarUrl,
                        bio = user.bio,
                        isCreator = user.isCreator,
                        isAdmin = user.isAdmin,
                        coinBalance = user.coinBalance,
                        currentStreak = user.currentStreak,
                        readingTimeMinutes = user.readingTimeMinutes,
                        booksRead = user.booksRead,
                        longestStreak = 0,
                        rank = user.rank ?: "Newbie",
                        createdAt = user.createdAt ?: ""
                    )
                )

                Result.success(User(
                    id = user.id,
                    name = user.name,
                    email = user.email,
                    avatarUrl = user.avatarUrl,
                    bio = user.bio,
                    isCreator = user.isCreator,
                    isAdmin = user.isAdmin,
                    coinBalance = user.coinBalance,
                    currentStreak = user.currentStreak,
                    readingTimeMinutes = user.readingTimeMinutes,
                    booksRead = user.booksRead,
                    longestStreak = 0,
                    rank = user.rank ?: "Newbie",
                    createdAt = user.createdAt ?: ""
                ))
            } else {
                Result.failure(Exception("Gagal memperbarui profil"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateFcmToken(token: String) {
        try {
            userService.updateFcmToken(com.ujereading.app.data.network.FcmTokenRequest(token))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    suspend fun sendHeartbeat(): Result<com.ujereading.app.data.network.HeartbeatResponse> {
        return try {
            val response = userService.heartbeat()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                // Update local DB
                if (body.totalMinutes != null) {
                    userDao.updateReadingTime("me", body.totalMinutes)
                }
                Result.success(body)
            } else {
                Result.failure(Exception("Heartbeat failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Reading Progress Methods
    fun getRecentProgress(userId: String): Flow<List<ReadingProgressEntity>> = readingProgressDao.getAllProgress(userId)
    
    // Clear local data for logout
    suspend fun clearLocalData() {
        userDao.clearAll()
        readingProgressDao.clearAll()
    }
}
