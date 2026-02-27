package com.example.myapplication.data.network.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String
)

data class AuthTokenResponse(
    @SerializedName("token")
    val token: String
)

data class AuthMeResponse(
    @SerializedName("username")
    val username: String
)

data class CreateUserRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("password")
    val password: String,
    @SerializedName("role")
    val role: String
)

data class UserDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("password")
    val password: String? = null,
    @SerializedName("role")
    val role: String
)
