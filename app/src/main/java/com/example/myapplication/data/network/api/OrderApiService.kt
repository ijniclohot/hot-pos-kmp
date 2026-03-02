package com.example.myapplication.data.network.api

import com.example.myapplication.data.network.model.ApiResponse
import com.example.myapplication.data.network.model.CreateOrderRequest
import com.example.myapplication.data.network.model.OrderDto
import com.example.myapplication.data.network.model.PaginatedOrderResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface OrderApiService {

    @GET("api/orders")
    suspend fun getOrders(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10,
        @Query("sortBy") sortBy: String = "orderTime",
        @Query("sortDir") sortDir: String = "desc",
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("date") date: String? = null
    ): Response<ApiResponse<PaginatedOrderResponse>>

    @Streaming
    @GET("api/orders/export")
    suspend fun exportOrders(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String
    ): Response<ResponseBody>

    @GET("api/orders/{id}")
    suspend fun getOrderById(@Path("id") id: Long): Response<ApiResponse<OrderDto>>

    @POST("api/orders")
    suspend fun createOrder(@Body order: CreateOrderRequest): Response<ApiResponse<OrderDto>>

    @PUT("api/orders/{id}")
    suspend fun updateOrder(
        @Path("id") id: Long,
        @Body order: OrderDto
    ): Response<ApiResponse<OrderDto>>

    @DELETE("api/orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Long): Response<ApiResponse<Unit>>
}
