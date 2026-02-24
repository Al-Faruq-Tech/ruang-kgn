package com.ujereading.app.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ujereading.app.data.model.ContentStatus
import com.ujereading.app.data.model.ContentType

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, type)
    }

    @TypeConverter
    fun fromContentStatus(value: ContentStatus): String {
        return value.name
    }

    @TypeConverter
    fun toContentStatus(value: String): ContentStatus {
        return try {
            ContentStatus.valueOf(value)
        } catch (e: Exception) {
             ContentStatus.ONGOING // Default fallback
        }
    }

    @TypeConverter
    fun fromContentType(value: ContentType): String {
        return value.name
    }

    @TypeConverter
    fun toContentType(value: String): ContentType {
        return try {
            ContentType.valueOf(value)
        } catch (e: Exception) {
            ContentType.BOOK // Default fallback
        }
    }
}
