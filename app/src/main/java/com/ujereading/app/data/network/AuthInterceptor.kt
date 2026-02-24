package com.ujereading.app.data.network

import android.util.Log
import com.ujereading.app.data.local.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Interceptor that adds Authorization header to all requests
 */
class AuthInterceptor(private val userPreferences: UserPreferences) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking {
            userPreferences.accessToken.first()
        }
        
        val requestBuilder = chain.request().newBuilder()
        
        if (!token.isNullOrEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        
        return chain.proceed(requestBuilder.build())
    }
}

/**
 * Authenticator that handles 401 responses by refreshing the token
 * and retrying the original request with the new token.
 */
class TokenAuthenticator(private val userPreferences: UserPreferences) : Authenticator {
    
    companion object {
        private const val TAG = "TokenAuthenticator"
        private const val MAX_RETRY = 2
    }
    
    override fun authenticate(route: Route?, response: Response): Request? {
        // Check if we've already tried to refresh
        val retryCount = response.request.header("Retry-Count")?.toIntOrNull() ?: 0
        if (retryCount >= MAX_RETRY) {
            Log.w(TAG, "Max retry count reached, clearing auth")
            runBlocking { userPreferences.clearAuth() }
            return null
        }
        
        // Don't try to refresh for auth endpoints
        if (response.request.url.encodedPath.contains("/auth/")) {
            return null
        }
        
        Log.d(TAG, "Got 401, attempting token refresh")
        
        synchronized(this) {
            // Get current token
            val currentToken = runBlocking { userPreferences.accessToken.first() }
            
            // Check if token was already refreshed by another thread
            val requestToken = response.request.header("Authorization")?.replace("Bearer ", "")
            if (currentToken != requestToken && !currentToken.isNullOrEmpty()) {
                // Token was refreshed, retry with new token
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .header("Retry-Count", (retryCount + 1).toString())
                    .build()
            }
            
            // Try to refresh the token
            return try {
                val refreshResponse = runBlocking {
                    ApiClient.authService.refreshToken()
                }
                
                if (refreshResponse.isSuccessful && refreshResponse.body() != null) {
                    val newToken = refreshResponse.body()!!.accessToken
                    if (!newToken.isNullOrEmpty()) {
                        // Save new token
                        runBlocking { userPreferences.saveAuthToken(newToken) }
                        Log.d(TAG, "Token refreshed successfully")
                        
                        // Retry with new token
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newToken")
                            .header("Retry-Count", (retryCount + 1).toString())
                            .build()
                    } else {
                        Log.w(TAG, "Refresh response has no token")
                        runBlocking { userPreferences.clearAuth() }
                        null
                    }
                } else {
                    Log.w(TAG, "Refresh failed: ${refreshResponse.code()}")
                    runBlocking { userPreferences.clearAuth() }
                    null
                }
            } catch (e: Exception) {
                Log.e(TAG, "Token refresh error", e)
                runBlocking { userPreferences.clearAuth() }
                null
            }
        }
    }
}
