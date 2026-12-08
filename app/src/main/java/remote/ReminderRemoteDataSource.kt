package com.example.apprecordatorios.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.example.apprecordatorios.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

class ReminderRemoteDataSource(
    private val apiService: ReminderApiService = createDefaultApiService()
) {
    suspend fun fetchReminders(): RemoteResult<List<ReminderDto>> =
        safeApiCall { apiService.getReminders() }

    suspend fun createReminder(dto: ReminderDto): RemoteResult<ReminderDto> =
        safeApiCall { apiService.createReminder(dto) }

    suspend fun updateReminder(id: Int, dto: ReminderDto): RemoteResult<ReminderDto> =
        safeApiCall { apiService.updateReminder(id, dto) }

    suspend fun deleteReminder(id: Int): RemoteResult<Unit> =
        safeApiCall { apiService.deleteReminder(id) }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<T>): RemoteResult<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    RemoteResult.Success(body)
                } else {
                    @Suppress("UNCHECKED_CAST")
                    RemoteResult.Success(Unit as T)
                }
            } else {
                val code = response.code()
                if (code in 400..499) {
                    RemoteResult.ClientError(code, "Solicitud inválida ($code)")
                } else {
                    RemoteResult.ServerError(code, "Error temporal del servidor ($code)")
                }
            }
        } catch (_: SocketTimeoutException) {
            RemoteResult.TimeoutError
        } catch (_: IOException) {
            RemoteResult.NetworkError
        } catch (e: Exception) {
            RemoteResult.ServerError(500, e.message ?: "Error inesperado de red")
        }
    }

    companion object {
        fun createDefaultApiService(): ReminderApiService {
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(ReminderApiService::class.java)
        }
    }
}