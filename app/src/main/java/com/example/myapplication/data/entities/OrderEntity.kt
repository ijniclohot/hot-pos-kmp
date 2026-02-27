package com.example.myapplication.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val orderNumber: String,
    val customerName: String = "Walk-in Customer",
    val totalAmount: Double,
    val taxAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val orderStatus: String = "COMPLETED", // PENDING, COMPLETED, CANCELLED
    val createdAt: Long = System.currentTimeMillis(),
    val paymentMethod: String = "CASH" // CASH, CARD, ONLINE
)

