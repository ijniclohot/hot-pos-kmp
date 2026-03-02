package com.example.myapplication.data.network.model

import com.example.myapplication.data.entities.OrderEntity
import com.example.myapplication.data.entities.OrderItemEntity
import com.google.gson.annotations.SerializedName

data class PaginatedOrderResponse(
    @SerializedName("content")
    val content: List<OrderDto> = emptyList(),
    @SerializedName("page")
    val page: Int = 0,
    @SerializedName("size")
    val size: Int = 10,
    @SerializedName("totalElements")
    val totalElements: Long = 0,
    @SerializedName("totalPages")
    val totalPages: Int = 0,
    @SerializedName("last")
    val last: Boolean = true
)

data class OrderDto(
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("orderNumber")
    val orderNumber: String = "",
    @SerializedName("customerName")
    val customerName: String = "Walk-in Customer",
    @SerializedName("totalAmount")
    val totalAmount: Double = 0.0,
    @SerializedName("taxAmount")
    val taxAmount: Double = 0.0,
    @SerializedName("discountAmount")
    val discountAmount: Double = 0.0,
    @SerializedName("orderStatus")
    val orderStatus: String = "COMPLETED",
    @SerializedName("paymentMethod")
    val paymentMethod: String = "CASH",
    @SerializedName("orderTime")
    val orderTime: Long? = null,
    @SerializedName("items")
    val items: List<OrderItemDto>? = null
) {
    fun toEntity(): OrderEntity {
        return OrderEntity(
            id = id,
            orderNumber = orderNumber,
            customerName = customerName,
            totalAmount = totalAmount,
            taxAmount = taxAmount,
            discountAmount = discountAmount,
            orderStatus = orderStatus,
            paymentMethod = paymentMethod,
            createdAt = orderTime ?: System.currentTimeMillis()
        )
    }
}

data class OrderItemDto(
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("orderId")
    val orderId: Long = 0,
    @SerializedName("productId")
    val productId: Long,
    @SerializedName("quantity")
    val quantity: Int,
    @SerializedName("unitPrice")
    val unitPrice: Double = 0.0,
    @SerializedName("lineTotal")
    val lineTotal: Double = 0.0,
    @SerializedName("choiceIds")
    val choiceIds: List<Long>? = null,
    @SerializedName("selectedOptions")
    val selectedOptions: List<SelectedOptionDto>? = null
) {
    fun toEntity(): OrderItemEntity {
        return OrderItemEntity(
            id = id,
            orderId = orderId,
            productId = productId,
            quantity = quantity,
            unitPrice = unitPrice,
            lineTotal = lineTotal
        )
    }
}

/**
 * Request-only DTO for creating orders.
 * Only includes the fields the server expects — no id, orderNumber, totalAmount, etc.
 * Per CREATE_ORDER_BUSINESS_FLOW: server calculates all pricing.
 */
data class CreateOrderRequest(
    @SerializedName("customerName")
    val customerName: String = "Walk-in Customer",
    @SerializedName("taxAmount")
    val taxAmount: Double = 0.0,
    @SerializedName("discountAmount")
    val discountAmount: Double = 0.0,
    @SerializedName("orderStatus")
    val orderStatus: String = "COMPLETED",
    @SerializedName("paymentMethod")
    val paymentMethod: String = "CASH",
    @SerializedName("items")
    val items: List<CreateOrderItemRequest> = emptyList()
)

data class CreateOrderItemRequest(
    @SerializedName("productId")
    val productId: Long,
    @SerializedName("quantity")
    val quantity: Int,
    @SerializedName("choiceIds")
    val choiceIds: List<Long>? = null
)
