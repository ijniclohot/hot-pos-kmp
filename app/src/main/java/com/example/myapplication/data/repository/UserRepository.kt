package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.UserDao
import com.example.myapplication.data.entities.UserEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.NetworkModule
import com.example.myapplication.data.network.TokenManager
import com.example.myapplication.data.network.model.AuthTokenResponse
import com.example.myapplication.data.network.model.LoginRequest
import com.example.myapplication.data.network.safeApiCall
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao, private val tokenManager: TokenManager) {

    private val authApiService = NetworkModule.authApiService

    suspend fun login(username: String, password: String): ApiResult<AuthTokenResponse> {
        val result = safeApiCall {
            authApiService.login(LoginRequest(username, password))
        }
        if (result is ApiResult.Success) {
            val token = result.data.token
            // Store token in the interceptor for subsequent requests
            NetworkModule.authInterceptor.setToken(token)

            // Persist token and username for session restore
            tokenManager.saveToken(token)
            tokenManager.saveUsername(username)

            // Cache user locally
            val existingUser = userDao.getUserByUsername(username)
            if (existingUser == null) {
                userDao.insert(UserEntity(username = username, password = "", email = ""))
            }
        }
        return result
    }

    /**
     * Try to restore a previous session from persisted token.
     * Returns true if a saved token exists and is still valid (or network is unreachable).
     */
    suspend fun tryRestoreSession(): Boolean {
        val savedToken = tokenManager.getToken() ?: return false
        val savedUsername = tokenManager.getUsername() ?: return false

        // Set the token in the interceptor so the /me call is authenticated
        NetworkModule.authInterceptor.setToken(savedToken)

        // Validate the token by calling /api/auth/me
        val result = safeApiCall { authApiService.getMe() }
        return when (result) {
            is ApiResult.Success -> {
                // Token is still valid
                true
            }
            is ApiResult.Error -> {
                if (result.code == 401) {
                    // Token expired or invalid — clear persisted data
                    NetworkModule.authInterceptor.clearToken()
                    tokenManager.clear()
                    false
                } else {
                    // Server error but token might still be valid — keep session
                    true
                }
            }
            is ApiResult.Exception -> {
                // Network error (no internet, timeout, etc.) — keep session alive
                true
            }
        }
    }

    fun getSavedToken(): String? = tokenManager.getToken()

    fun getSavedUsername(): String? = tokenManager.getUsername()

    fun logout() {
        NetworkModule.authInterceptor.clearToken()
        tokenManager.clear()
    }

    suspend fun getCurrentUsername(): ApiResult<String> {
        val result = safeApiCall {
            authApiService.getMe()
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.username)
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
        }
    }

    suspend fun getUserById(id: Long): UserEntity? {
        return userDao.getUserById(id)
    }

    fun getAllUsers(): Flow<List<UserEntity>> {
        return userDao.getAllUsers()
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.update(user)
    }

    suspend fun deleteUser(user: UserEntity) {
        userDao.delete(user)
    }
}
