package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Long? = null,
    val uuid: String,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("profile_image_url") val profileImageUrl: String? = null,
    @SerializedName("account_status") val accountStatus: String = "active",
    @SerializedName("email_verified") val emailVerified: Boolean = true
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val tokenType: String = "Bearer",
    val user: User
)
