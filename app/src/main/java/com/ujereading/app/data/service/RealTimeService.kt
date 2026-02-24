package com.ujereading.app.data.service

import com.pusher.client.Pusher
import com.pusher.client.PusherOptions
import com.pusher.client.channel.PrivateChannelEventListener
import com.pusher.client.channel.PusherEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealTimeService @Inject constructor() {

    private var pusher: Pusher? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _events = MutableSharedFlow<RealTimeEvent>()
    val events = _events.asSharedFlow()

    fun connect(userId: String, token: String) {
        if (pusher != null) return

        val options = PusherOptions().apply {
            setCluster("ap1")
            // In a real app, use an Authorizer.
            // For MVP/Testing with public channels or simplified auth, we might skip authorizer 
            // BUT backend uses PrivateChannel ('user.{id}').
            // So we NEED an authorizer.
            // For now, I'll log a warning that auth is needed, or try to implement a simple HTTP authorizer.
            // Backend route: /api/broadcasting/auth
            
            // Read dynamic API_BASE_URL from BuildConfig
            val baseUrl = com.ujereading.app.BuildConfig.API_BASE_URL
            
            setAuthorizer(com.pusher.client.util.HttpAuthorizer("${baseUrl}broadcasting/auth").apply {
                setHeaders(mapOf("Authorization" to "Bearer $token"))
            })
        }

        pusher = Pusher("283541d2ef28da86a5e7", options)
        
        pusher?.connect(object : com.pusher.client.connection.ConnectionEventListener {
            override fun onConnectionStateChange(change: com.pusher.client.connection.ConnectionStateChange?) {
                println("Pusher State: ${change?.currentState}")
            }

            override fun onError(message: String?, code: String?, e: java.lang.Exception?) {
                println("Pusher Error: $message")
            }
        })

        val channelName = "private-user.$userId"
        val channel = pusher?.subscribePrivate(channelName)

        channel?.bind("App\\Events\\StoryReviewed", object : PrivateChannelEventListener {
            override fun onEvent(event: PusherEvent?) {
                // Parse JSON event.data
                // event.data = {"status":"approved","storyTitle":"Judul","message":"..."}
                event?.data?.let {
                    scope.launch {
                        _events.emit(RealTimeEvent.StoryReviewed(it))
                    }
                }
            }
            override fun onSubscriptionSucceeded(p0: String?) {}
            override fun onAuthenticationFailure(p0: String?, p1: java.lang.Exception?) {}
        })

        channel?.bind("App\\Events\\VerificationReviewed", object : PrivateChannelEventListener {
            override fun onEvent(event: PusherEvent?) {
                event?.data?.let {
                    scope.launch {
                        _events.emit(RealTimeEvent.VerificationReviewed(it))
                    }
                }
            }
             override fun onSubscriptionSucceeded(p0: String?) {}
             override fun onAuthenticationFailure(p0: String?, p1: java.lang.Exception?) {}
        })
    }

    fun disconnect() {
        pusher?.disconnect()
        pusher = null
    }
}

sealed class RealTimeEvent {
    data class StoryReviewed(val data: String) : RealTimeEvent()
    data class VerificationReviewed(val data: String) : RealTimeEvent()
}
