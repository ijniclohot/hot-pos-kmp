package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.ProductDao
import com.example.myapplication.data.entities.ProductEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.NetworkModule
import com.example.myapplication.data.network.model.OptionChoiceDto
import com.example.myapplication.data.network.model.OptionGroupDto
import com.example.myapplication.data.network.model.ProductDto
import com.example.myapplication.data.network.safeApiCall
import kotlinx.coroutines.flow.Flow

class ProductRepository(private val productDao: ProductDao) {

    private val productApiService = NetworkModule.productApiService

    suspend fun syncProductsFromApi(): ApiResult<List<ProductEntity>> {
        val result = safeApiCall { productApiService.getAllProducts() }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                val entities = apiResponse.data.map { it.toEntity() }
                entities.forEach { entity ->
                    val existing = productDao.getProductById(entity.id)
                    if (existing != null) {
                        productDao.update(entity)
                    } else {
                        productDao.insert(entity)
                    }
                }
                return ApiResult.Success(entities)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Unknown error")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun addProduct(product: ProductEntity): ApiResult<ProductEntity> {
        val dto = ProductDto.fromEntity(product)
        val result = safeApiCall { productApiService.createProduct(dto) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                val entity = apiResponse.data.toEntity()
                productDao.insert(entity)
                return ApiResult.Success(entity)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to create product")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun updateProduct(product: ProductEntity): ApiResult<ProductEntity> {
        val dto = ProductDto.fromEntity(product)
        val result = safeApiCall { productApiService.updateProduct(product.id, dto) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                val entity = apiResponse.data.toEntity()
                productDao.update(entity)
                return ApiResult.Success(entity)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to update product")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun deleteProduct(product: ProductEntity): ApiResult<Unit> {
        val result = safeApiCall { productApiService.deleteProduct(product.id) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess) {
                productDao.delete(product)
                return ApiResult.Success(Unit)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to delete product")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun getProductById(id: Long): ProductEntity? {
        return productDao.getProductById(id)
    }

    suspend fun getProductBySku(sku: String): ProductEntity? {
        return productDao.getProductBySku(sku)
    }

    fun getAllActiveProducts(): Flow<List<ProductEntity>> {
        return productDao.getAllActiveProducts()
    }

    fun getAllProducts(): Flow<List<ProductEntity>> {
        return productDao.getAllProducts()
    }

    fun searchProducts(searchTerm: String): Flow<List<ProductEntity>> {
        return productDao.searchActiveProducts(searchTerm)
    }

    suspend fun decreaseStock(productId: Long, quantity: Int) {
        productDao.decreaseStock(productId, quantity)
    }

    suspend fun increaseStock(productId: Long, quantity: Int) {
        productDao.increaseStock(productId, quantity)
    }

    suspend fun getProductCount(): Int {
        return productDao.getProductCount()
    }

    suspend fun getProductOptions(productId: Long): ApiResult<List<OptionGroupDto>> {
        val result = safeApiCall { productApiService.getProductOptions(productId) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to load options")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun createOptionGroup(productId: Long, optionGroup: OptionGroupDto): ApiResult<OptionGroupDto> {
        val result = safeApiCall { productApiService.createOptionGroup(productId, optionGroup) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to create option group")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun updateOptionGroup(groupId: Long, optionGroup: OptionGroupDto): ApiResult<OptionGroupDto> {
        val result = safeApiCall { productApiService.updateOptionGroup(groupId, optionGroup) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to update option group")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun deleteOptionGroup(groupId: Long): ApiResult<Unit> {
        val result = safeApiCall { productApiService.deleteOptionGroup(groupId) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess) {
                return ApiResult.Success(Unit)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to delete option group")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun deleteOptionChoice(choiceId: Long): ApiResult<Unit> {
        val result = safeApiCall { productApiService.deleteOptionChoice(choiceId) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess) {
                return ApiResult.Success(Unit)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to delete option choice")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }
}
