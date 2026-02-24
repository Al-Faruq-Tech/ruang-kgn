package com.ujereading.app.data.repository

import com.ujereading.app.data.local.NotificationDao
import com.ujereading.app.data.local.NotificationEntity
import com.ujereading.app.data.network.NotificationService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val notificationDao: NotificationDao,
    private val notificationService: NotificationService
) {
    fun getNotifications(): Flow<List<NotificationEntity>> = notificationDao.getNotifications()
    
    fun getUnreadCount(): Flow<Int> = notificationDao.getUnreadCount()
    
    suspend fun refreshNotifications() {
        try {
            val response = notificationService.getNotifications()
            if (response.isSuccessful && response.body() != null) {
                val notifications = response.body()!!
                notificationDao.insertNotifications(notifications.map {
                    NotificationEntity(
                        id = it.id,
                        type = it.type,
                        title = it.title,
                        message = it.message,
                        iconName = it.iconName,
                        targetType = it.targetType,
                        targetId = it.targetId,
                        isRead = it.isRead,
                        createdAt = it.createdAt
                    )
                })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    suspend fun markAsRead(notificationId: String) {
        // Optimistic update
        notificationDao.markRead(notificationId)
        try {
            notificationService.markAsRead(notificationId)
        } catch (e: Exception) {
            // If fails, maybe revert? For read status it's usually fine to retry cleanly later
        }
    }
    
    suspend fun markAllAsRead() {
        notificationDao.markAllRead()
        try {
            notificationService.markAllAsRead()
        } catch (e: Exception) {
            // Ignore
        }
    }
}
