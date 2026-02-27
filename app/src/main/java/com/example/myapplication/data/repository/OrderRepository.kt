package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.OrderDao
import com.example.myapplication.data.dao.OrderItemDao
import com.example.myapplication.data.entities.OrderEntity
import com.example.myapplication.data.entities.OrderItemEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.NetworkModule
import com.example.myapplication.data.network.model.OrderDto
import com.example.myapplication.data.network.model.OrderItemDto
import com.example.myapplication.data.network.safeApiCall
import kotlinx.coroutines.flow.Flow

class OrderRepository(
    private val orderDao: OrderDao,
    private val orderItemDao: OrderItemDao
) {

    private val orderApiService = NetworkModule.orderApiService

    suspend fun syncOrdersFromApi(): ApiResult<List<OrderEntity>> {
        val result = safeApiCall { orderApiService.getAllOrders() }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                val orders = apiResponse.data.map { orderDto ->
                    val entity = orderDto.toEntity()
                    val existing = orderDao.getOrderById(entity.id)
                    if (existing != null) {
                        orderDao.update(entity)
                    } else {
                        orderDao.insert(entity)
                    }

                    // Sync order items
                    orderDto.items?.forEach { itemDto ->
                        val itemEntity = itemDto.toEntity()
                        val existingItem = orderItemDao.getOrderItemById(itemEntity.id)
                        if (existingItem != null) {
                            orderItemDao.update(itemEntity)
                        } else {
                            orderItemDao.insert(itemEntity)
                        }
                    }

                    entity
                }
                return ApiResult.Success(orders)
            }
            return ApiResult.Error(apiResponse.httpStatusCode, apiResponse.message ?: "Unknown error")
        }
        return when (result) {
            is ApiResult.Error -> ApiResult.Error(result.code, result.message)
            is ApiResult.Exception -> ApiResult.Exception(result.throwable)
            else -> ApiResult.Error(0, "Unknown error")
        }
    }

    suspend fun createOrder(order: OrderEntity, items: List<OrderItemEntity> = emptyList()): ApiResult<OrderEntity> {
        val orderDto = OrderDto(
            customerName = order.customerName,
            totalAmount = order.totalAmount,
            taxAmount = order.taxAmount,
            discountAmount = order.discountAmount,
            orderStatus = order.orderStatus,
            paymentMethod = order.paymentMethod,
            items = items.map { item ->
                OrderItemDto(
                    productId = item.productId,
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                    lineTotal = item.lineTotal
                )
            }
        )

        val result = safeApiCall { orderApiService.createOrder(orderDto) }
        if (result is ApiResult.Success) {
            val apiResponse = result.data
            if (apiResponse.isSuccess && apiResponse.data != null) {
                val entity = apiResponse.data.toEntity()
                orderDao.insert(entity)

                apiResponse.data.items?.forEach { itemDto ->
                    orderItemDao.insert(itemDto.toEntity())
                }

                return ApiResult.Success(entity)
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
