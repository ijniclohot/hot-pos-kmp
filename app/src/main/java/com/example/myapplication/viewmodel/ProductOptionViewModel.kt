package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.model.OptionChoiceDto
import com.example.myapplication.data.network.model.OptionGroupDto
import com.example.myapplication.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductOptionUiState(
    val productId: Long = 0,
    val productName: String = "",
    val optionGroups: List<OptionGroupDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProductOptionViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductOptionUiState())
    val uiState: StateFlow<ProductOptionUiState> = _uiState.asStateFlow()

    fun loadProductOptions(productId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                productId = productId,
                isLoading = true,
                errorMessage = null
            )

            // Load product name
            try {
                val product = productRepository.getProductById(productId)
                if (product != null) {
                    _uiState.value = _uiState.value.copy(productName = product.name)
                }
            } catch (_: Exception) { }

            // Load option groups
            val result = productRepository.getProductOptions(productId)
            when (result) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        optionGroups = result.data,
                        isLoading = false
                    )
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load options: ${result.message}"
                    )
                }
                is ApiResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load options: ${result.throwable.message}"
                    )
                }
            }
        }
    }

    fun createOptionGroup(
        name: String,
        isRequired: Boolean,
        allowMultiple: Boolean,
        choices: List<OptionChoiceDto>
    ) {
        val productId = _uiState.value.productId
        if (productId == 0L) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            val group = OptionGroupDto(
                name = name,
                isRequired = isRequired,
                allowMultiple = allowMultiple,
                choices = choices
            )
            val result = productRepository.createOptionGroup(productId, group)
            when (result) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Option group created"
                    )
                    loadProductOptions(productId)
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "Failed: ${result.message}"
                    )
                }
                is ApiResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "Failed: ${result.throwable.message}"
                    )
                }
            }
        }
    }

    fun updateOptionGroup(
        groupId: Long,
        name: String,
        isRequired: Boolean,
        allowMultiple: Boolean,
        choices: List<OptionChoiceDto>
    ) {
        val productId = _uiState.value.productId
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            val group = OptionGroupDto(
                name = name,
                isRequired = isRequired,
                allowMultiple = allowMultiple,
                choices = choices
            )
            val result = productRepository.updateOptionGroup(groupId, group)
            when (result) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Option group updated"
                    )
                    loadProductOptions(productId)
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "Failed: ${result.message}"
                    )
                }
                is ApiResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "Failed: ${result.throwable.message}"
                    )
                }
            }
        }
    }

    fun deleteOptionGroup(groupId: Long) {
        val productId = _uiState.value.productId
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            val result = productRepository.deleteOptionGroup(groupId)
            when (result) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Option group deleted"
                    )
                    loadProductOptions(productId)
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "Failed: ${result.message}"
                    )
                }
                is ApiResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "Failed: ${result.throwable.message}"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}
