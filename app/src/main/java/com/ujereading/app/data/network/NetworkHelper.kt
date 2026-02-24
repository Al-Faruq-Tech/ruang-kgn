package com.ujereading.app.data.network

import org.json.JSONObject
import retrofit2.Response

suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): Result<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null || response.code() == 204) {
                 @Suppress("UNCHECKED_CAST")
                 Result.success(body as T)
            } else {
                Result.failure(Exception("Response body is null"))
            }
        } else {
            val errorBody = response.errorBody()?.string()
            val message = try {
                if (errorBody != null) {
                    val json = JSONObject(errorBody)
                    json.optString("message", "Error ${response.code()}")
                } else {
                    "Error ${response.code()}"
                }
            } catch (e: Exception) {
                "Error ${response.code()}"
            }
            Result.failure(Exception(message))
        }
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Unknown error"))
    }
}
