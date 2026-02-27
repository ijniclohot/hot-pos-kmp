package com.example.myapplication.data.network.api

import com.example.myapplication.data.network.model.ApiResponse
import com.example.myapplication.data.network.model.ProductDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProductApiService {

    @GET("api/products")
    suspend fun getAllProducts(): Response<ApiResponse<List<ProductDto>>>

    @GET("api/products/{id}")
    suspend fun getProductById(@Path("id") id: Long): Response<ApiResponse<ProductDto>>

    @POST("api/products")
    suspend fun createProduct(@Body product: ProductDto): Response<ApiResponse<ProductDto>>

    @PUT("api/products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @Body product: ProductDto
    ): Response<ApiResponse<ProductDto>>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(@Path("id") id: Long): Response<ApiResponse<Unit>>
}
