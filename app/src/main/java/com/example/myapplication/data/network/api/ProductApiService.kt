package com.example.myapplication.data.network.api

import com.example.myapplication.data.network.model.ApiResponse
import com.example.myapplication.data.network.model.OptionChoiceDto
import com.example.myapplication.data.network.model.OptionGroupDto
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

    @GET("api/products/{productId}/options")
    suspend fun getProductOptions(@Path("productId") productId: Long): Response<ApiResponse<List<OptionGroupDto>>>

    @POST("api/products/{productId}/options")
    suspend fun createOptionGroup(
        @Path("productId") productId: Long,
        @Body optionGroup: OptionGroupDto
    ): Response<ApiResponse<OptionGroupDto>>

    @PUT("api/products/options/groups/{groupId}")
    suspend fun updateOptionGroup(
        @Path("groupId") groupId: Long,
        @Body optionGroup: OptionGroupDto
    ): Response<ApiResponse<OptionGroupDto>>

    @DELETE("api/products/options/groups/{groupId}")
    suspend fun deleteOptionGroup(@Path("groupId") groupId: Long): Response<ApiResponse<Unit>>

    @POST("api/products/options/groups/{groupId}/choices")
    suspend fun createOptionChoice(
        @Path("groupId") groupId: Long,
        @Body choice: OptionChoiceDto
    ): Response<ApiResponse<OptionChoiceDto>>

    @PUT("api/products/options/choices/{choiceId}")
    suspend fun updateOptionChoice(
        @Path("choiceId") choiceId: Long,
        @Body choice: OptionChoiceDto
    ): Response<ApiResponse<OptionChoiceDto>>

    @DELETE("api/products/options/choices/{choiceId}")
    suspend fun deleteOptionChoice(@Path("choiceId") choiceId: Long): Response<ApiResponse<Unit>>
}
