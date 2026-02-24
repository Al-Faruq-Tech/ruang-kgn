package com.ujereading.app.data.repository

import com.ujereading.app.data.model.ChangePasswordRequest
import com.ujereading.app.data.model.ForgotPasswordRequest
import com.ujereading.app.data.model.LoginRequest
import com.ujereading.app.data.model.LoginResponse
import com.ujereading.app.data.model.RegisterRequest
import com.ujereading.app.data.model.RegisterResponse
import com.ujereading.app.data.network.AuthService
import com.ujereading.app.data.network.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authService: AuthService
) {
    suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return safeApiCall { authService.login(request) }
    }

    suspend fun register(request: RegisterRequest): Result<RegisterResponse> {
        return safeApiCall { authService.register(request) }
    }

    suspend fun socialLogin(provider: String, token: String): Result<LoginResponse> {
        return safeApiCall { 
            authService.socialLogin(com.ujereading.app.data.model.SocialLoginRequest(provider, token)) 
        }
    }
    
    suspend fun changePassword(request: ChangePasswordRequest): Result<Unit> {
        // ChangePassword usually returns a meta response, assuming generic response or Unit
        // Checking AuthService signature... it returns Response<...>. 
        // safeApiCall expects Response<T>. If AuthService returns Response<ResponseBody> or similar.
        // Let's assume generic for now or check AuthService.
        // Actually safeApiCall returns Result<T>. 
        // We can map response to Unit if body is ignored.
        return try {
            val result = safeApiCall { authService.changePassword(request) }
            if (result.isSuccess) Result.success(Unit) else Result.failure(result.exceptionOrNull()!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun forgotPassword(request: ForgotPasswordRequest): Result<Unit> {
        return try {
            val result = safeApiCall { authService.forgotPassword(request) }
            if (result.isSuccess) Result.success(Unit) else Result.failure(result.exceptionOrNull()!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        try {
            authService.logout()
        } catch (e: Exception) {
            // Ignore
        }
    }
}
