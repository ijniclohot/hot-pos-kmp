package com.example.myapplication.data.repository

import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.NetworkModule
import com.example.myapplication.data.network.model.InventoryDto
import com.example.myapplication.data.network.safeApiCall

class InventoryRepository {

    private val inventoryApiService = NetworkModule.inventoryApiService

    suspend fun getAllInventories(): ApiResult<List<InventoryDto>> {
        val result = safeApiCall { inventoryApiService.getAllInventories() }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Unknown error")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun getInventoryById(id: Long): ApiResult<InventoryDto> {
        val result = safeApiCall { inventoryApiService.getInventoryById(id) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Unknown error")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun createInventory(inventory: InventoryDto): ApiResult<InventoryDto> {
        val result = safeApiCall { inventoryApiService.createInventory(inventory) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to create inventory")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun updateInventory(id: Long, inventory: InventoryDto): ApiResult<InventoryDto> {
        val result = safeApiCall { inventoryApiService.updateInventory(id, inventory) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to update inventory")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun deleteInventory(id: Long): ApiResult<Unit> {
        val result = safeApiCall { inventoryApiService.deleteInventory(id) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess) {
                return ApiResult.Success(Unit)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to delete inventory")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }
}
