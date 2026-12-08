package com.example.apprecordatorios.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ReminderDto(
    @Json(name = "id") val id: Int? = null,
    @Json(name = "userId") val userId: Int = 1,
    @Json(name = "title") val title: String,
    @Json(name = "completed") val completed: Boolean = false,
    @Json(name = "description") val description: String? = null,
    @Json(name = "category") val category: String? = null,
    @Json(name = "priority") val priority: String? = null,
    @Json(name = "updatedAt") val updatedAt: Long? = null
)