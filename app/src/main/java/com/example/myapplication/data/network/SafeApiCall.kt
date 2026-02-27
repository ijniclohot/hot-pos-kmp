package com.example.myapplication.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): ApiResult<T> {
    return withContext(Dispatchers.IO) {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error(response.code(), "Response body is null")
                }
            } else {
                ApiResult.Error(
                    response.code(),
                    response.errorBody()?.string() ?: "Unknown error"
                )
            }
        } catch (e: java.io.IOException) {
            ApiResult.Exception(e)
        } catch (e: kotlin.Exception) {
            ApiResult.Exception(e)
        }
    }
}
