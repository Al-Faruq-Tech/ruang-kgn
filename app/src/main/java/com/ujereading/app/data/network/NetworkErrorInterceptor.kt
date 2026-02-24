package com.ujereading.app.data.network

import android.util.Log
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException

class NetworkErrorInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        return try {
            chain.proceed(chain.request())
        } catch (e: IOException) {
            Log.e("NetworkErrorInterceptor", "Network error", e)

            val body = "{\"message\":\"Tidak dapat terhubung ke server\"}"
                .toResponseBody("application/json".toMediaTypeOrNull())

            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(503)
                .message(e.message ?: "Service Unavailable")
                .body(body)
                .build()
        }
    }
}
