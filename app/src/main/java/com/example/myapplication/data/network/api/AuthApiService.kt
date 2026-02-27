package com.example.myapplication.data.network.api

import com.example.myapplication.data.network.model.AuthMeResponse
import com.example.myapplication.data.network.model.AuthTokenResponse
import com.example.myapplication.data.network.model.CreateUserRequest
import com.example.myapplication.data.network.model.LoginRequest
import com.example.myapplication.data.network.model.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthTokenResponse>

    @GET("api/auth/me")
    suspend fun getMe(): Response<AuthMeResponse>

    @GET("api/users")
    suspend fun getAllUsers(): Response<List<UserDto>>

    @POST("api/users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<UserDto>
}
