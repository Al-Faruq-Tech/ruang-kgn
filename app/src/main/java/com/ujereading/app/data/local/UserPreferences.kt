package com.ujereading.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.intPreferencesKey

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

/**
 * Unified preferences manager for authentication, user data, and app settings.
 * Consolidates TokenManager functionality.
 */
class UserPreferences(private val context: Context) {

    companion object {
        // Auth keys
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")

        // App settings keys
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val READING_FONT_SIZE = stringPreferencesKey("reading_font_size")
        val READING_THEME = stringPreferencesKey("reading_theme")
        val FCM_TOKEN = stringPreferencesKey("fcm_token")
        val SELECTED_TOPICS = androidx.datastore.preferences.core.stringSetPreferencesKey("selected_topics")

    }

    // ============ AUTH SECTION ============
    
    val accessToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ACCESS_TOKEN]
    }
    
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        !preferences[ACCESS_TOKEN].isNullOrBlank()
    }
    
    val userId: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_ID]
    }

    suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = token
        }
    }
    
    suspend fun saveRefreshToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[REFRESH_TOKEN] = token
        }
    }

    suspend fun saveUser(id: String, name: String, email: String? = null) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID] = id
            preferences[USER_NAME] = name
            email?.let { preferences[USER_EMAIL] = it }
        }
    }
    
    suspend fun saveAuthData(
        token: String,
        refreshToken: String? = null,
        userId: String? = null,
        userName: String? = null,
        userEmail: String? = null
    ) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = token
            refreshToken?.let { preferences[REFRESH_TOKEN] = it }
            userId?.let { preferences[USER_ID] = it }
            userName?.let { preferences[USER_NAME] = it }
            userEmail?.let { preferences[USER_EMAIL] = it }
        }
    }
    
    suspend fun getToken(): String? {
        return context.dataStore.data.first()[ACCESS_TOKEN]
    }
    
    suspend fun getRefreshToken(): String? {
        return context.dataStore.data.first()[REFRESH_TOKEN]
    }
    
    suspend fun getUserInfo(): UserInfo? {
        val prefs = context.dataStore.data.first()
        val userId = prefs[USER_ID]
        val userName = prefs[USER_NAME]
        val userEmail = prefs[USER_EMAIL]
        
        return if (userId != null) {
            UserInfo(userId, userName, userEmail)
        } else null
    }
    
    suspend fun hasToken(): Boolean {
        return !getToken().isNullOrBlank()
    }

    suspend fun clearAuth() {
        context.dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN)
            preferences.remove(REFRESH_TOKEN)
            preferences.remove(USER_ID)
            preferences.remove(USER_NAME)
            preferences.remove(USER_EMAIL)
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
    
    // ============ SETTINGS SECTION ============
    
    // Dark Mode
    val darkModeEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DARK_MODE_ENABLED] ?: false
    }
    
    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_ENABLED] = enabled
        }
    }
    
    suspend fun getDarkModeEnabled(): Boolean {
        return context.dataStore.data.first()[DARK_MODE_ENABLED] ?: false
    }
    
    // Notifications
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_ENABLED] ?: true
    }
    
    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = enabled
        }
    }
    
    suspend fun getNotificationsEnabled(): Boolean {
        return context.dataStore.data.first()[NOTIFICATIONS_ENABLED] ?: true
    }
    
    // Reading preferences
    val readingFontSize: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[READING_FONT_SIZE]?.toFloatOrNull() ?: 18f
    }
    
    suspend fun setReadingFontSize(size: Float) {
        context.dataStore.edit { preferences ->
            preferences[READING_FONT_SIZE] = size.toString()
        }
    }
    
    val readingTheme: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[READING_THEME] ?: "system"
    }
    
    suspend fun setReadingTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[READING_THEME] = theme
        }
    }
    
    // ============ FCM TOKEN SECTION ============
    
    suspend fun saveFcmToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[FCM_TOKEN] = token
        }
    }
    
    suspend fun getFcmToken(): String? {
        return context.dataStore.data.first()[FCM_TOKEN]
    }
    
    suspend fun saveSelectedTopics(topics: Set<String>) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_TOPICS] = topics
        }
    }
    
    val selectedTopics: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_TOPICS] ?: emptySet()
    }

}

data class UserInfo(
    val id: String,
    val name: String?,
    val email: String?
)
