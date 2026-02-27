package com.example.myapplication.data.network.model

import com.example.myapplication.data.entities.OrderEntity
import com.example.myapplication.data.entities.OrderItemEntity
import com.google.gson.annotations.SerializedName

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
            paymentMethod = paymentMethod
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
    val lineTotal: Double = 0.0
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
