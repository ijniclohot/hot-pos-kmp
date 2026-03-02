package com.example.myapplication.data.network.model

import com.google.gson.annotations.SerializedName

data class OptionGroupDto(
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("productId")
    val productId: Long = 0,
    @SerializedName("name")
    val name: String = "",
    @SerializedName("isRequired")
    val isRequired: Boolean = false,
    @SerializedName("allowMultiple")
    val allowMultiple: Boolean = false,
    @SerializedName("choices")
    val choices: List<OptionChoiceDto> = emptyList()
)

data class OptionChoiceDto(
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("name")
    val name: String = "",
    @SerializedName("extraPrice")
    val extraPrice: Double = 0.0,
    @SerializedName("isDefault")
    val isDefault: Boolean = false
)

data class SelectedOptionDto(
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("optionGroupName")
    val optionGroupName: String = "",
    @SerializedName("optionChoiceName")
    val optionChoiceName: String = "",
    @SerializedName("extraPrice")
    val extraPrice: Double = 0.0
)
