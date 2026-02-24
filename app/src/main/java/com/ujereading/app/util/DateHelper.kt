package com.ujereading.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateHelper {
    fun parseDate(dateString: String?): Date? {
        if (dateString.isNullOrEmpty()) return null
        
        val formats = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd"
        )
        
        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.getDefault())
                // Basic cleanup for ISO string if needed
                val cleanDate = if (format.contains("T") && dateString.length > 19) dateString.substring(0, 19) else dateString
                return sdf.parse(cleanDate)
            } catch (e: Exception) {
                continue
            }
        }
        return null
    }
}
