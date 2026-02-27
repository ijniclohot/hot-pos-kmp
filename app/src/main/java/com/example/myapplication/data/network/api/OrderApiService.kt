package com.example.myapplication.data.network.api

import com.example.myapplication.data.network.model.ApiResponse
import com.example.myapplication.data.network.model.OrderDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface OrderApiService {

    @GET("api/orders")
    suspend fun getAllOrders(): Response<ApiResponse<List<OrderDto>>>

    @GET("api/orders/{id}")
    suspend fun getOrderById(@Path("id") id: Long): Response<ApiResponse<OrderDto>>

    @POST("api/orders")
    suspend fun createOrder(@Body order: OrderDto): Response<ApiResponse<OrderDto>>

    @PUT("api/orders/{id}")
    suspend fun updateOrder(
        @Path("id") id: Long,
        @Body order: OrderDto
    ): Response<ApiResponse<OrderDto>>

    @DELETE("api/orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Long): Response<ApiResponse<Unit>>
}
