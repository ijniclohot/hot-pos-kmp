package com.example.myapplication.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val price: Double,
    val stock: Int,
    val sku: String,
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

