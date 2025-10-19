// app/src/main/java/com/example/parentapp/data/Models.kt
package com.example.parentapp.data

import com.squareup.moshi.JsonClass

// Models.kt
@JsonClass(generateAdapter = true)
data class ListResponse(val total: Int, val items: List<VideoRow>)

@JsonClass(generateAdapter = true)
data class VideoRow(
    val name: String,
    val bytes: Long,
    val lastWriteUtc: String? = null,
    val url: String? = null,
    val app: String? = null,
    val note: String? = null,
    val ts: String? = null,
    val durationSeconds: Int? = null
)
