package com.example.myapplication.data.network.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("httpStatusCode")
    val httpStatusCode: Int = 0,
    @SerializedName("data")
    val data: T? = null
) {
    val isSuccess: Boolean get() = httpStatusCode in 200..299
}
