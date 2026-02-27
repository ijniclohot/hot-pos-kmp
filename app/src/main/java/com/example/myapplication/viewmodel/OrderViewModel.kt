package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.entities.OrderEntity
import com.example.myapplication.data.entities.OrderItemEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrderUiState(
    val orders: List<OrderEntity> = emptyList(),
    val orderItems: List<OrderItemEntity> = emptyList(),
    val selectedOrder: OrderEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val todayOrderCount: Int = 0,
    val todayTotalSales: Double = 0.0
)

class OrderViewModel(private val orderRepository: OrderRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
        loadTodayStats()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                // First sync from API
                val syncResult = orderRepository.syncOrdersFromApi()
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
                orderRepository.getAllOrders().collect { orders ->
                    _uiState.value = _uiState.value.copy(
                        orders = orders,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load orders: ${e.message}"
                )
            }
        }
    }

    fun loadTodayStats() {
        viewModelScope.launch {
            try {
                orderRepository.getTodayOrderCount().collect { count ->
                    _uiState.value = _uiState.value.copy(todayOrderCount = count)
                }
            } catch (e: Exception) {
                // Handle error silently
            }
        }

        viewModelScope.launch {
            try {
                orderRepository.getTodayTotalSales().collect { sales ->
                    _uiState.value = _uiState.value.copy(todayTotalSales = sales ?: 0.0)
                }
            } catch (e: Exception) {
                // Handle error silently
            }
        }
    }

    fun selectOrder(order: OrderEntity) {
        _uiState.value = _uiState.value.copy(selectedOrder = order)
        viewModelScope.launch {
            try {
                val items = orderRepository.getOrderItems(order.id)
                _uiState.value = _uiState.value.copy(orderItems = items)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to load order items: ${e.message}"
                )
            }
        }
    }

    fun deleteOrder(order: OrderEntity) {
        viewModelScope.launch {
            try {
                val result = orderRepository.deleteOrder(order)
                when (result) {
                    is ApiResult.Success -> {
                        loadOrders()
                        _uiState.value = _uiState.value.copy(errorMessage = "Order deleted successfully")
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Failed to delete order: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Failed to delete order: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to delete order: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
