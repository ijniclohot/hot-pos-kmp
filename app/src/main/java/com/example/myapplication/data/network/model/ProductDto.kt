package com.example.myapplication.data.network.model

import com.example.myapplication.data.entities.ProductEntity
import com.google.gson.annotations.SerializedName

data class ProductDto(
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String = "",
    @SerializedName("price")
    val price: Double,
    @SerializedName("stock")
    val stock: Int,
    @SerializedName("sku")
    val sku: String,
    @SerializedName("imageUrl")
    val imageUrl: String = "",
    @SerializedName("createdAt")
    val createdAt: Long = 0,
    @SerializedName("isActive")
    val isActive: Boolean = true
) {
    fun toEntity(): ProductEntity {
        return ProductEntity(
            id = id,
            name = name,
            description = description,
            price = price,
            stock = stock,
            sku = sku,
            imageUrl = imageUrl,
            createdAt = if (createdAt > 0) createdAt else System.currentTimeMillis(),
            isActive = isActive
        )
    }

    companion object {
        fun fromEntity(entity: ProductEntity): ProductDto {
            return ProductDto(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                price = entity.price,
                stock = entity.stock,
                sku = entity.sku,
                imageUrl = entity.imageUrl,
                createdAt = entity.createdAt,
                isActive = entity.isActive
            )
        }
    }
}
