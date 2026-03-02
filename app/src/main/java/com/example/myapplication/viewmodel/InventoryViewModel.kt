package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.model.InventoryDto
import com.example.myapplication.data.repository.InventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class InventoryUiState(
    val inventories: List<InventoryDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class InventoryViewModel(private val inventoryRepository: InventoryRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    init {
        loadInventories()
    }

    fun loadInventories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val result = inventoryRepository.getAllInventories()
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            inventories = result.data,
                            isLoading = false
                        )
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Failed to load inventory: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Failed to load inventory: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load inventory: ${e.message}"
                )
            }
        }
    }

    fun createInventory(itemName: String, quantity: Int, unit: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val dto = InventoryDto(itemName = itemName, quantity = quantity, unit = unit)
                val result = inventoryRepository.createInventory(dto)
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            successMessage = "Inventory item added successfully"
                        )
                        loadInventories()
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = result.message
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = "Failed to create inventory: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "Failed to create inventory: ${e.message}"
                )
            }
        }
    }

    fun updateInventory(id: Long, itemName: String, quantity: Int, unit: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val dto = InventoryDto(id = id, itemName = itemName, quantity = quantity, unit = unit)
                val result = inventoryRepository.updateInventory(id, dto)
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            successMessage = "Inventory item updated successfully"
                        )
                        loadInventories()
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = result.message
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = "Failed to update inventory: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "Failed to update inventory: ${e.message}"
                )
            }
        }
    }

    fun deleteInventory(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, successMessage = null)
            try {
                val result = inventoryRepository.deleteInventory(id)
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            successMessage = "Inventory item deleted successfully"
                        )
                        loadInventories()
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = result.message
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = "Failed to delete inventory: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "Failed to delete inventory: ${e.message}"
                )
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
