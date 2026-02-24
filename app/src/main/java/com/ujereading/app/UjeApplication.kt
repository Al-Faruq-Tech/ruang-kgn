package com.ujereading.app

import android.app.Application
import com.ujereading.app.data.local.UserPreferences
import com.ujereading.app.data.network.ApiClient
import dagger.hilt.android.HiltAndroidApp

import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

@HiltAndroidApp
class UjeApplication : Application(), ImageLoaderFactory {
    lateinit var userPreferences: UserPreferences

    override fun onCreate() {
        super.onCreate()
        
        userPreferences = UserPreferences(this)
        
        // Initialize ApiClient with preferences for token management
        // Legacy: kept for non-Hilt classes
        ApiClient.init(userPreferences)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(300L * 1024 * 1024) // 300MB
                    .build()
            }
            .crossfade(true)
            .build()
    }
}
