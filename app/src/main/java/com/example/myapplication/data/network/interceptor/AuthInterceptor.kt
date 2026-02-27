package com.example.myapplication.data.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    @Volatile
    private var token: String? = null

    fun setToken(token: String?) {
        this.token = token
    }

    fun clearToken() {
        this.token = null
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Skip auth header for login and health check endpoints
        val path = originalRequest.url.encodedPath
        if (path.contains("auth/login") || path.contains("actuator/health")) {
            return chain.proceed(originalRequest)
        }

        val token = this.token ?: return chain.proceed(originalRequest)

        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .header("Cookie", "token=$token")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
