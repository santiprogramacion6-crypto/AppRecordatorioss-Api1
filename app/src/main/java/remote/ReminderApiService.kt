package com.example.apprecordatorios.data.remote

import retrofit2.Response
import retrofit2.http.*

interface ReminderApiService {

    @GET("todos?_limit=10")
    suspend fun getReminders(): Response<List<ReminderDto>>

    @POST("todos")
    suspend fun createReminder(
        @Body reminder: ReminderDto
    ): Response<ReminderDto>

    @PUT("todos/{id}")
    suspend fun updateReminder(
        @Path("id") id: Int,
        @Body reminder: ReminderDto
    ): Response<ReminderDto>

    @DELETE("todos/{id}")
    suspend fun deleteReminder(
        @Path("id") id: Int
    ): Response<Unit>
}