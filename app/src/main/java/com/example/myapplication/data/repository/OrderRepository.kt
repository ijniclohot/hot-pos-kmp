package com.example.myapplication.data.repository

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.example.myapplication.data.dao.OrderDao
import com.example.myapplication.data.dao.OrderItemDao
import com.example.myapplication.data.entities.OrderEntity
import com.example.myapplication.data.entities.OrderItemEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.NetworkModule
import com.example.myapplication.data.network.model.CreateOrderItemRequest
import com.example.myapplication.data.network.model.CreateOrderRequest
import com.example.myapplication.data.network.model.OrderDto
import com.example.myapplication.data.network.model.PaginatedOrderResponse
import com.example.myapplication.data.network.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class OrderRepository(
    private val orderDao: OrderDao,
    private val orderItemDao: OrderItemDao
) {

    private val orderApiService = NetworkModule.orderApiService

    suspend fun fetchOrders(
        page: Int = 0,
        size: Int = 10,
        sortBy: String = "orderTime",
        sortDir: String = "desc",
        startDate: String? = null,
        endDate: String? = null,
        date: String? = null
    ): ApiResult<PaginatedOrderResponse> {
        Log.d("OrderRepository", "fetchOrders: page=$page, size=$size, startDate=$startDate, endDate=$endDate")
        val result = safeApiCall {
            orderApiService.getOrders(
                page = page,
                size = size,
                sortBy = sortBy,
                sortDir = sortDir,
                startDate = startDate,
                endDate = endDate,
                date = date
            )
        }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                // Cache orders to local DB
                apiResponse.data.content.forEach { orderDto ->
                    val entity = orderDto.toEntity()
                    val existing = orderDao.getOrderById(entity.id)
                    if (existing != null) {
                        orderDao.update(entity)
                    } else {
                        orderDao.insert(entity)
                    }
                    orderDto.items?.forEach { itemDto ->
                        val itemEntity = itemDto.toEntity()
                        val existingItem = orderItemDao.getOrderItemById(itemEntity.id)
                        if (existingItem != null) {
                            orderItemDao.update(itemEntity)
                        } else {
                            orderItemDao.insert(itemEntity)
                        }
                    }
                }
                Log.d("OrderRepository", "fetchOrders success: ${apiResponse.data.content.size} orders, totalElements=${apiResponse.data.totalElements}, page=${apiResponse.data.page}")
                return ApiResult.Success(apiResponse.data)
            }
            Log.e("OrderRepository", "fetchOrders API error: ${apiResponse.httpStatusCode} - ${apiResponse.message}")
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Unknown error")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun downloadExportFile(
        context: Context,
        startDate: String,
        endDate: String
    ): ApiResult<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = orderApiService.exportOrders(startDate, endDate)
                if (response.isSuccessful) {
                    val body = response.body()
                        ?: return@withContext ApiResult.Error(0, "Empty response body")

                    val disposition = response.headers()["Content-Disposition"]
                    val fileName = disposition
                        ?.substringAfter("filename=", "")
                        ?.trim('"')
                        ?.takeIf { it.isNotEmpty() }
                        ?: "order_summary_${startDate}_to_${endDate}.xlsx"

                    val contentValues = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(
                            MediaStore.Downloads.MIME_TYPE,
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        )
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                        ?: return@withContext ApiResult.Error(0, "Failed to create file in Downloads")

                    resolver.openOutputStream(uri)?.use { outputStream ->
                        body.byteStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    } ?: return@withContext ApiResult.Error(0, "Failed to write file")

                    ApiResult.Success("Exported to Downloads/$fileName")
                } else {
                    ApiResult.Error(
                        response.code(),
                        response.errorBody()?.string() ?: "Export failed"
                    )
                }
            } catch (e: Exception) {
                ApiResult.Exception(e)
            }
        }
    }

    suspend fun createOrder(
        order: OrderEntity,
        items: List<OrderItemEntity> = emptyList(),
        choiceIdsList: List<List<Long>> = emptyList()
    ): ApiResult<OrderDto> {
        // Per CREATE_ORDER_BUSINESS_FLOW: only send productId, quantity, choiceIds
        // Do NOT send unitPrice, lineTotal, totalAmount, id, orderId, orderNumber
        // Server calculates everything
        val request = CreateOrderRequest(
            customerName = order.customerName,
            taxAmount = order.taxAmount,
            discountAmount = order.discountAmount,
            orderStatus = order.orderStatus,
            paymentMethod = order.paymentMethod,
            items = items.mapIndexed { index, item ->
                val choiceIds = choiceIdsList.getOrNull(index) ?: emptyList()
                CreateOrderItemRequest(
                    productId = item.productId,
                    quantity = item.quantity,
                    choiceIds = choiceIds.ifEmpty { null }
                )
            }
        )

        val result = safeApiCall { orderApiService.createOrder(request) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                // Cache to local DB
                val entity = apiResponse.data.toEntity()
                orderDao.insert(entity)

                apiResponse.data.items?.forEach { itemDto ->
                    orderItemDao.insert(itemDto.toEntity())
                }

                // Return full OrderDto so caller has server-calculated prices
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to create order")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun updateOrder(order: OrderEntity): ApiResult<OrderEntity> {
        val orderDto = OrderDto(
            id = order.id,
            orderNumber = order.orderNumber,
            customerName = order.customerName,
            totalAmount = order.totalAmount,
            taxAmount = order.taxAmount,
            discountAmount = order.discountAmount,
            orderStatus = order.orderStatus,
            paymentMethod = order.paymentMethod
        )

        val result = safeApiCall { orderApiService.updateOrder(order.id, orderDto) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                val entity = apiResponse.data.toEntity()
                orderDao.update(entity)
                return ApiResult.Success(entity)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to update order")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun deleteOrder(order: OrderEntity): ApiResult<Unit> {
        val result = safeApiCall { orderApiService.deleteOrder(order.id) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess) {
                orderItemDao.deleteOrderItems(order.id)
                orderDao.delete(order)
                return ApiResult.Success(Unit)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to delete order")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun fetchOrderDetail(orderId: Long): ApiResult<OrderDto> {
        val result = safeApiCall { orderApiService.getOrderById(orderId) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                return ApiResult.Success(apiResponse.data)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Failed to fetch order detail")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun getOrderById(id: Long): OrderEntity? {
        return orderDao.getOrderById(id)
    }

    suspend fun getOrderByNumber(orderNumber: String): OrderEntity? {
        return orderDao.getOrderByNumber(orderNumber)
    }

    fun getAllOrders(): Flow<List<OrderEntity>> {
        return orderDao.getAllOrders()
    }

    fun getOrdersByStatus(status: String): Flow<List<OrderEntity>> {
        return orderDao.getOrdersByStatus(status)
    }

    fun getOrdersByDateRange(startMillis: Long, endMillis: Long): Flow<List<OrderEntity>> {
        return orderDao.getOrdersByDateRange(startMillis, endMillis)
    }

    fun getTodayOrderCount(): Flow<Int> {
        return orderDao.getTodayOrderCount()
    }

    fun getTodayTotalSales(): Flow<Double?> {
        return orderDao.getTodayTotalSales()
    }

    suspend fun getOrderItems(orderId: Long): List<OrderItemEntity> {
        return orderItemDao.getOrderItems(orderId)
    }

    fun getOrderItemsFlow(orderId: Long): Flow<List<OrderItemEntity>> {
        return orderItemDao.getOrderItemsFlow(orderId)
    }

    suspend fun addOrderItem(orderItem: OrderItemEntity): Long {
        return orderItemDao.insert(orderItem)
    }

    suspend fun updateOrderItem(orderItem: OrderItemEntity) {
        orderItemDao.update(orderItem)
    }

    suspend fun deleteOrderItem(orderItem: OrderItemEntity) {
        orderItemDao.delete(orderItem)
    }

    suspend fun deleteOrderItems(orderId: Long) {
        orderItemDao.deleteOrderItems(orderId)
    }
}
