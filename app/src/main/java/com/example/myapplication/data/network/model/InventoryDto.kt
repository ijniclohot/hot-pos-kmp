package com.example.myapplication.data.network.model

import com.google.gson.annotations.SerializedName

data class InventoryDto(
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("itemName")
    val itemName: String = "",
    @SerializedName("quantity")
    val quantity: Int = 0,
    @SerializedName("unit")
    val unit: String = ""
)
