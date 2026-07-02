package com.example.kolsa.data.models

import com.example.kolsa.domain.models.Video
import com.squareup.moshi.Json

data class VideoDto(
    @Json(name = "id") val id: Int,
    @Json(name = "duration") val duration: String,
    @Json(name = "link") val link: String
) {
    fun toDomain(): Video {
        val fullUrl = if (link.startsWith("/")) {
            "https://ref.test.kolsa.ru$link"
        } else {
            link
        }
        return Video(
            id = id,
            duration = duration,
            link = fullUrl
        )
    }
}