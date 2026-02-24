package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

data class ProgressUpdateRequest(
    val progress: Float,
    @SerializedName("currentChapter") val currentChapter: Int
)

data class ReadingTimeRequest(
    @SerializedName("minutes") val minutes: Int
)
