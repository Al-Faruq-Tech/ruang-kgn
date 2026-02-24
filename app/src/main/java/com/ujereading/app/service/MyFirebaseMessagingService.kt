package com.ujereading.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ujereading.app.MainActivity
import com.ujereading.app.R
import com.ujereading.app.data.local.UserPreferences
import com.ujereading.app.data.network.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@dagger.hilt.android.AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {
    
    @javax.inject.Inject
    lateinit var userService: com.ujereading.app.data.network.UserService

    companion object {
        private const val TAG = "FCMService"
        private const val CHANNEL_ID_DEFAULT = "uje_default"
        private const val CHANNEL_ID_QUEUE = "uje_queue"
        private const val CHANNEL_ID_QUEST = "uje_quest"
    }
    
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        Log.d(TAG, "Message from: ${remoteMessage.from}")
        
        // Handle data payload
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Data payload: ${remoteMessage.data}")
            handleDataPayload(remoteMessage.data)
        }

        // Handle notification payload
        remoteMessage.notification?.let {
            val type = remoteMessage.data["type"] ?: "default"
            sendNotification(it.title, it.body, type)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM token: $token")
        
        // Send token to server
        sendTokenToServer(token)
    }
    
    private fun sendTokenToServer(token: String) {
        serviceScope.launch {
            try {
                // Check if user is logged in
                val userPreferences = UserPreferences(applicationContext)
                val accessToken = userPreferences.getToken()
                
                if (!accessToken.isNullOrEmpty()) {
                    // User is logged in, send FCM token to server
                    Log.d(TAG, "User logged in, sending FCM token to server")
                    
                    try {
                        val response = userService.updateFcmToken(com.ujereading.app.data.network.FcmTokenRequest(token))
                        if (response.isSuccessful) {
                            Log.d(TAG, "FCM token sent successfully")
                        } else {
                            Log.e(TAG, "Failed to send FCM token: ${response.code()}")
                        }
                    } catch (e: Exception) {
                        // Might fail if not injected properly or network, but safe to ignore for background sync
                         Log.e(TAG, "Failed call to updateFcmToken", e)
                    }
                    
                    // Save locally
                    userPreferences.saveFcmToken(token)
                } else {
                    // User not logged in, just save locally
                    Log.d(TAG, "User not logged in, saving FCM token locally")
                    userPreferences.saveFcmToken(token)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending FCM token", e)
            }
        }
    }
    
    private fun handleDataPayload(data: Map<String, String>) {
        when (data["type"]) {
            "queue_ready" -> {
                // User's turn to read a book
                val bookId = data["book_id"]
                val bookTitle = data["book_title"]
                sendNotification(
                    title = "Giliran Membaca! 📚",
                    body = "Buku '$bookTitle' sudah tersedia untuk dibaca.",
                    type = "queue",
                    extras = mapOf("book_id" to (bookId ?: ""))
                )
            }
            "quest_complete" -> {
                val questTitle = data["quest_title"]
                val points = data["points"]
                sendNotification(
                    title = "Quest Selesai! 🎯",
                    body = "Kamu mendapatkan +$points Poin dari '$questTitle'",
                    type = "quest"
                )
            }
            "streak_milestone" -> {
                val streak = data["streak"]
                sendNotification(
                    title = "Streak Luar Biasa! 🔥",
                    body = "Kamu sudah membaca $streak hari berturut-turut!",
                    type = "default"
                )
            }
            "new_chapter" -> {
                val bookTitle = data["book_title"]
                sendNotification(
                    title = "Chapter Baru! 📖",
                    body = "Chapter baru dari '$bookTitle' sudah tersedia.",
                    type = "default"
                )
            }
            "application_status" -> {
                val status = data["status"]
                val title = if (status == "approved") "Aplikasi Diterima! 🎉" else "Update Status Aplikasi"
                val body = "Status aplikasi creator kamu: $status"
                sendNotification(
                    title = title,
                    body = body,
                    type = "default",
                    extras = mapOf("action" to "profile")
                )
            }
            "content_approved" -> {
                val contentId = data["content_id"]
                sendNotification(
                    title = "Karyamu Disetujui! 🌟",
                    body = "Karyamu telah disetujui dan diterbitkan.",
                    type = "default",
                    extras = mapOf("content_id" to (contentId ?: ""))
                )
            }
            "creator_application" -> {
                sendNotification(
                    title = "Aplikasi Creator Baru 📝",
                    body = "Ada pengajuan creator baru yang perlu ditinjau.",
                    type = "default"
                )
            }
            "content_submitted" -> {
                sendNotification(
                    title = "Konten Baru Diajukan 📚",
                    body = "Ada konten baru yang perlu ditinjau.",
                    type = "default"
                )
            }
        }
    }

    private fun sendNotification(
        title: String?, 
        body: String?,
        type: String = "default",
        extras: Map<String, String> = emptyMap()
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            extras.forEach { (key, value) -> putExtra(key, value) }
            putExtra("notification_type", type)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 
            System.currentTimeMillis().toInt(), // Unique request code
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = when (type) {
            "queue" -> CHANNEL_ID_QUEUE
            "quest" -> CHANNEL_ID_QUEST
            else -> CHANNEL_ID_DEFAULT
        }
        
        val defaultSoundUri = android.media.RingtoneManager.getDefaultUri(
            android.media.RingtoneManager.TYPE_NOTIFICATION
        )
        
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channels for Android O+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannels(notificationManager)
        }

        notificationManager.notify(
            System.currentTimeMillis().toInt(), // Unique notification ID
            notificationBuilder.build()
        )
    }
    
    private fun createNotificationChannels(notificationManager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_ID_DEFAULT,
                    "Umum",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notifikasi umum dan promosi"
                },
                NotificationChannel(
                    CHANNEL_ID_QUEUE,
                    "Antrean Buku",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Pemberitahuan giliran membaca"
                },
                NotificationChannel(
                    CHANNEL_ID_QUEST,
                    "Quest & Achievement",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Pemberitahuan quest dan pencapaian"
                }
            )
            channels.forEach { notificationManager.createNotificationChannel(it) }
        }
    }
}
