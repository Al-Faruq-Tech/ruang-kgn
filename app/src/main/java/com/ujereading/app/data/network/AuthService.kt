package com.ujereading.app.data.network

import com.ujereading.app.data.model.AuthResponse
import com.ujereading.app.data.model.LoginRequest
import com.ujereading.app.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("v1/auth/refresh")
    suspend fun refreshToken(): Response<AuthResponse>
    
    @POST("v1/auth/logout")
    suspend fun logout(): Response<Unit>

    @POST("v1/auth/change-password")
    suspend fun changePassword(@Body request: com.ujereading.app.data.model.ChangePasswordRequest): Response<Unit>

    @POST("v1/auth/forgot-password")
    suspend fun forgotPassword(@Body request: com.ujereading.app.data.model.ForgotPasswordRequest): Response<Unit>
    @POST("v1/auth/social-login")
    suspend fun socialLogin(@Body request: com.ujereading.app.data.model.SocialLoginRequest): Response<AuthResponse>
}
