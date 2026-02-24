package com.ujereading.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val contentId: String?,
    val title: String,
    val sequenceNumber: Int,
    val isLocked: Boolean,
    val isPurchased: Boolean = false,
    val coinPrice: Int,
    val content: String?,
    val lastUpdated: Long = System.currentTimeMillis()
)
