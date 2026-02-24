package com.ujereading.app.utils

object ImageHelper {
    fun fixImageUrl(url: String?): String? {
        if (url == null) return null
        
        // If running on emulator, replace localhost with 10.0.2.2
        return if (url.contains("localhost")) {
            url.replace("localhost", "10.0.2.2")
        } else if (url.contains("127.0.0.1")) {
            url.replace("127.0.0.1", "10.0.2.2")
        } else {
            url
        }
    }
}
