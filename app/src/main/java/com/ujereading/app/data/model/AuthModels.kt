package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Request model for login
 */
data class LoginRequest(
    val email: String,
    val password: String
)

/**
 * Request model for registration
 */
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String
)

/**
 * Response model for authentication (login/register/refresh)
 * Handles both Laravel Sanctum format
 */
data class AuthResponse(
    val token: String? = null,
    @SerializedName("access_token") val accessToken: String? = null,
    val user: User? = null,
    val data: AuthResponseData? = null
) {
    /**
     * Get the actual token regardless of response format
     */
    val actualToken: String?
        get() = token ?: accessToken ?: data?.token ?: data?.accessToken
}

/**
 * Nested data wrapper that some API responses use
 */
data class AuthResponseData(
    val token: String? = null,
    @SerializedName("access_token") val accessToken: String? = null,
    val user: User? = null
)

/**
 * Type aliases for clarity in repository
 */
typealias LoginResponse = AuthResponse
typealias RegisterResponse = AuthResponse
