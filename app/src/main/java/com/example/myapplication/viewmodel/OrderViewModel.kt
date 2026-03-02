package com.example.myapplication.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.entities.OrderEntity
import com.example.myapplication.data.entities.OrderItemEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.model.OrderItemDto
import com.example.myapplication.data.repository.OrderRepository
import com.example.myapplication.data.repository.ProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class DateRangeOption(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    CUSTOM("Custom Range")
}

data class OrderUiState(
    val orders: List<OrderEntity> = emptyList(),
    val orderItems: List<OrderItemEntity> = emptyList(),
    val orderItemDtos: List<OrderItemDto> = emptyList(),
    val productNames: Map<Long, String> = emptyMap(),
    val selectedOrder: OrderEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val todayOrderCount: Int = 0,
    val todayTotalSales: Double = 0.0,
    val selectedDateRange: DateRangeOption = DateRangeOption.THIS_WEEK,
    val customStartDate: Long? = null,
    val customEndDate: Long? = null,
    val isRefreshing: Boolean = false,
    val isExporting: Boolean = false,
    val exportSuccess: String? = null,
    // Pagination state
    val currentPage: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val isLastPage: Boolean = true,
    val isLoadingMore: Boolean = false
)

class OrderViewModel(
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    companion object {
        private const val PAGE_SIZE = 10
        private val ISO_DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    }

    init {
        loadOrders()
        loadTodayStats()
    }

    fun loadOrders() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                currentPage = 0,
                orders = emptyList()
            )
            try {
                val (startDate, endDate) = getCurrentDateStrings()
                Log.d("OrderViewModel", "loadOrders: filter=${_uiState.value.selectedDateRange}, startDate=$startDate, endDate=$endDate")
                val result = orderRepository.fetchOrders(
                    page = 0,
                    size = PAGE_SIZE,
                    startDate = startDate,
                    endDate = endDate
                )
                when (result) {
                    is ApiResult.Success -> {
                        val page = result.data
                        _uiState.value = _uiState.value.copy(
                            orders = page.content.map { it.toEntity() },
                            isLoading = false,
                            isRefreshing = false,
                            currentPage = page.page,
                            totalElements = page.totalElements,
                            totalPages = page.totalPages,
                            isLastPage = page.last
                        )
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = "Failed to load orders: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = "Failed to load orders: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    errorMessage = "Failed to load orders: ${e.message}"
                )
            }
        }
    }

    fun loadMoreOrders() {
        if (_uiState.value.isLoadingMore || _uiState.value.isLastPage) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            try {
                val nextPage = _uiState.value.currentPage + 1
                val (startDate, endDate) = getCurrentDateStrings()
                val result = orderRepository.fetchOrders(
                    page = nextPage,
                    size = PAGE_SIZE,
                    startDate = startDate,
                    endDate = endDate
                )
                when (result) {
                    is ApiResult.Success -> {
                        val page = result.data
                        _uiState.value = _uiState.value.copy(
                            orders = _uiState.value.orders + page.content.map { it.toEntity() },
                            isLoadingMore = false,
                            currentPage = page.page,
                            totalElements = page.totalElements,
                            totalPages = page.totalPages,
                            isLastPage = page.last
                        )
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoadingMore = false,
                            errorMessage = "Failed to load more orders: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isLoadingMore = false,
                            errorMessage = "Failed to load more: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingMore = false,
                    errorMessage = "Failed to load more: ${e.message}"
                )
            }
        }
    }

    fun refreshOrders() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        loadOrders()
    }

    fun setDateRange(option: DateRangeOption) {
        Log.d("OrderViewModel", "setDateRange: $option")
        if (option == DateRangeOption.CUSTOM) {
            _uiState.value = _uiState.value.copy(selectedDateRange = option)
            return
        }
        _uiState.value = _uiState.value.copy(
            selectedDateRange = option,
            customStartDate = null,
            customEndDate = null
        )
        loadOrders()
    }

    fun setCustomDateRange(startDate: Long, endDate: Long) {
        Log.d("OrderViewModel", "setCustomDateRange: start=${ISO_DATE_FORMAT.format(Date(startDate))}, end=${ISO_DATE_FORMAT.format(Date(endDate))}")
        _uiState.value = _uiState.value.copy(
            selectedDateRange = DateRangeOption.CUSTOM,
            customStartDate = startDate,
            customEndDate = endDate
        )
        loadOrders()
    }

    private fun getCurrentDateStrings(): Pair<String?, String?> {
        return when (_uiState.value.selectedDateRange) {
            DateRangeOption.TODAY -> {
                val today = ISO_DATE_FORMAT.format(Date())
                today to today
            }
            DateRangeOption.THIS_WEEK -> {
                val (start, end) = getThisWeekRange()
                ISO_DATE_FORMAT.format(Date(start)) to ISO_DATE_FORMAT.format(Date(end))
            }
            DateRangeOption.THIS_MONTH -> {
                val (start, end) = getThisMonthRange()
                ISO_DATE_FORMAT.format(Date(start)) to ISO_DATE_FORMAT.format(Date(end))
            }
            DateRangeOption.CUSTOM -> {
                val start = _uiState.value.customStartDate
                val end = _uiState.value.customEndDate
                if (start != null && end != null) {
                    ISO_DATE_FORMAT.format(Date(start)) to ISO_DATE_FORMAT.format(Date(end))
                } else {
                    val (weekStart, weekEnd) = getThisWeekRange()
                    ISO_DATE_FORMAT.format(Date(weekStart)) to ISO_DATE_FORMAT.format(Date(weekEnd))
                }
            }
        }
    }

    private fun getThisWeekRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_WEEK, 6)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val end = cal.timeInMillis
        return start to end
    }

    private fun getThisMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val end = cal.timeInMillis
        return start to end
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

    /**
     * Set order data directly from server response (used after checkout).
     * Avoids re-fetching — server is the source of truth for pricing.
     */
    fun setOrderFromServerResponse(
        order: OrderEntity,
        itemDtos: List<OrderItemDto>,
        productNames: Map<Long, String> = emptyMap()
    ) {
        _uiState.value = _uiState.value.copy(
            selectedOrder = order,
            orderItems = itemDtos.map { it.toEntity() },
            orderItemDtos = itemDtos,
            productNames = productNames
        )
        // Also prepend to orders list so invoice screen can find it
        val currentOrders = _uiState.value.orders.toMutableList()
        if (currentOrders.none { it.id == order.id }) {
            currentOrders.add(0, order)
            _uiState.value = _uiState.value.copy(orders = currentOrders)
        }
        // If product names not provided, resolve them
        if (productNames.isEmpty()) {
            resolveProductNames(itemDtos.map { it.productId }.distinct())
        }
    }

    fun selectOrder(order: OrderEntity) {
        _uiState.value = _uiState.value.copy(
            selectedOrder = order,
            orderItemDtos = emptyList(),
            productNames = emptyMap()
        )
        viewModelScope.launch {
            try {
                // Fetch from API to get selectedOptions
                val result = orderRepository.fetchOrderDetail(order.id)
                when (result) {
                    is ApiResult.Success -> {
                        val dto = result.data
                        val itemDtos = dto.items ?: emptyList()
                        _uiState.value = _uiState.value.copy(
                            orderItems = itemDtos.map { it.toEntity() },
                            orderItemDtos = itemDtos
                        )
                        // Resolve product names
                        resolveProductNames(itemDtos.map { it.productId }.distinct())
                    }
                    else -> {
                        // Fallback to local DB
                        val items = orderRepository.getOrderItems(order.id)
                        _uiState.value = _uiState.value.copy(orderItems = items)
                        resolveProductNames(items.map { it.productId }.distinct())
                    }
                }
            } catch (e: Exception) {
                // Fallback to local DB
                try {
                    val items = orderRepository.getOrderItems(order.id)
                    _uiState.value = _uiState.value.copy(orderItems = items)
                    resolveProductNames(items.map { it.productId }.distinct())
                } catch (e2: Exception) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to load order items: ${e2.message}"
                    )
                }
            }
        }
    }

    private fun resolveProductNames(productIds: List<Long>) {
        if (productRepository == null) return
        viewModelScope.launch {
            val names = mutableMapOf<Long, String>()
            productIds.forEach { id ->
                try {
                    val product = productRepository.getProductById(id)
                    if (product != null) {
                        names[id] = product.name
                    } else {
                        names[id] = "Product #$id"
                    }
                } catch (e: Exception) {
                    names[id] = "Product #$id"
                }
            }
            _uiState.value = _uiState.value.copy(
                productNames = _uiState.value.productNames + names
            )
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

    fun exportOrders(context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isExporting = true, exportSuccess = null)
            try {
                val (startDate, endDate) = getCurrentDateStrings()
                val safeStart = startDate ?: ISO_DATE_FORMAT.format(Date())
                val safeEnd = endDate ?: ISO_DATE_FORMAT.format(Date())
                val result = orderRepository.downloadExportFile(context, safeStart, safeEnd)
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isExporting = false,
                            exportSuccess = result.data
                        )
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isExporting = false,
                            errorMessage = "Export failed: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isExporting = false,
                            errorMessage = "Export failed: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isExporting = false,
                    errorMessage = "Export failed: ${e.message}"
                )
            }
        }
    }

    fun clearExportSuccess() {
        _uiState.value = _uiState.value.copy(exportSuccess = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
