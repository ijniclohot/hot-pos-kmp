package com.example.myapplication.data.network.api

import com.example.myapplication.data.network.model.ApiResponse
import com.example.myapplication.data.network.model.InventoryDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface InventoryApiService {

    @GET("api/inventories")
    suspend fun getAllInventories(): Response<ApiResponse<List<InventoryDto>>>

    @GET("api/inventories/{id}")
    suspend fun getInventoryById(@Path("id") id: Long): Response<ApiResponse<InventoryDto>>

    @POST("api/inventories")
    suspend fun createInventory(@Body inventory: InventoryDto): Response<ApiResponse<InventoryDto>>

    @PUT("api/inventories/{id}")
    suspend fun updateInventory(
        @Path("id") id: Long,
        @Body inventory: InventoryDto
    ): Response<ApiResponse<InventoryDto>>

    @DELETE("api/inventories/{id}")
    suspend fun deleteInventory(@Path("id") id: Long): Response<ApiResponse<Unit>>
}
