package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.entities.ProductEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.repository.ProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<ProductEntity> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val selectedProduct: ProductEntity? = null,
    val searchQuery: String = "",
    val lastCreatedProductId: Long? = null
)

class ProductViewModel(private val productRepository: ProductRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    private var productsCollectionJob: Job? = null

    init {
        loadProducts()
    }

    fun loadProducts() {
        productsCollectionJob?.cancel()
        productsCollectionJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                // First sync from API
                val syncResult = productRepository.syncProductsFromApi()
                if (syncResult is ApiResult.Error) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Sync failed: ${syncResult.message}"
                    )
                } else if (syncResult is ApiResult.Exception) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Sync failed: ${syncResult.throwable.message}"
                    )
                }

                // Then observe local DB
                productRepository.getAllActiveProducts().collect { products ->
                    _uiState.value = _uiState.value.copy(
                        products = products,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load products: ${e.message}"
                )
            }
        }
    }

    fun searchProducts(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        productsCollectionJob?.cancel()
        productsCollectionJob = viewModelScope.launch {
            try {
                if (query.isEmpty()) {
                    // Re-observe all active products from local DB
                    productRepository.getAllActiveProducts().collect { products ->
                        _uiState.value = _uiState.value.copy(products = products)
                    }
                } else {
                    productRepository.searchProducts(query).collect { products ->
                        _uiState.value = _uiState.value.copy(products = products)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Search failed: ${e.message}"
                )
            }
        }
    }

    fun addProduct(product: ProductEntity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                val result = productRepository.addProduct(product)
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(isSaving = false)
                        loadProducts()
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Product added successfully",
                            lastCreatedProductId = result.data.id
                        )
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = "Failed to add product: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = "Failed to add product: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "Failed to add product: ${e.message}"
                )
            }
        }
    }

    fun updateProduct(product: ProductEntity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            try {
                val result = productRepository.updateProduct(product)
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(isSaving = false)
                        loadProducts()
                        _uiState.value = _uiState.value.copy(errorMessage = "Product updated successfully")
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = "Failed to update product: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            errorMessage = "Failed to update product: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "Failed to update product: ${e.message}"
                )
            }
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            try {
                val result = productRepository.deleteProduct(product)
                when (result) {
                    is ApiResult.Success -> {
                        loadProducts()
                        _uiState.value = _uiState.value.copy(errorMessage = "Product deleted successfully")
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Failed to delete product: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Failed to delete product: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to delete product: ${e.message}"
                )
            }
        }
    }

    fun selectProduct(product: ProductEntity) {
        _uiState.value = _uiState.value.copy(selectedProduct = product)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearLastCreatedProductId() {
        _uiState.value = _uiState.value.copy(lastCreatedProductId = null)
    }
}
