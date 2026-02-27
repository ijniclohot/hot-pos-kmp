package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.entities.OrderEntity
import com.example.myapplication.data.entities.OrderItemEntity
import com.example.myapplication.data.entities.ProductEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.repository.OrderRepository
import com.example.myapplication.data.repository.ProductRepository
import com.example.myapplication.util.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CartItem(
    val product: ProductEntity,
    val quantity: Int,
    val lineTotal: Double
)

data class CartUiState(
    val cartItems: List<CartItem> = emptyList(),
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lastOrderNumber: String? = null,
    val paymentMethod: String = Constants.PAYMENT_CASH,
    val customerName: String = ""
)

class CartViewModel(
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    fun addItemToCart(product: ProductEntity, quantity: Int = 1) {
        val currentItems = _uiState.value.cartItems.toMutableList()
        val existingItem = currentItems.find { it.product.id == product.id }

        if (existingItem != null) {
            currentItems.remove(existingItem)
            currentItems.add(
                existingItem.copy(
                    quantity = existingItem.quantity + quantity,
                    lineTotal = (existingItem.quantity + quantity) * product.price
                )
            )
        } else {
            currentItems.add(
                CartItem(
                    product = product,
                    quantity = quantity,
                    lineTotal = quantity * product.price
                )
            )
        }

        updateCartState(currentItems)
    }

    fun updateCartItemQuantity(productId: Long, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(productId)
            return
        }

        val currentItems = _uiState.value.cartItems.toMutableList()
        val item = currentItems.find { it.product.id == productId }

        if (item != null) {
            currentItems.remove(item)
            currentItems.add(
                item.copy(
                    quantity = quantity,
                    lineTotal = quantity * item.product.price
                )
            )
            updateCartState(currentItems)
        }
    }

    fun removeFromCart(productId: Long) {
        val currentItems = _uiState.value.cartItems.filter { it.product.id != productId }
        updateCartState(currentItems)
    }

    fun clearCart() {
        _uiState.value = _uiState.value.copy(
            cartItems = emptyList(),
            subtotal = 0.0,
            taxAmount = 0.0,
            discountAmount = 0.0,
            totalAmount = 0.0
        )
    }

    fun setPaymentMethod(method: String) {
        _uiState.value = _uiState.value.copy(paymentMethod = method)
    }

    fun setCustomerName(name: String) {
        _uiState.value = _uiState.value.copy(customerName = name)
    }

    fun applyDiscount(discount: Double) {
        val currentState = _uiState.value
        val newDiscount = minOf(discount, currentState.subtotal)
        val newTotal = (currentState.subtotal - newDiscount + currentState.taxAmount)

        _uiState.value = currentState.copy(
            discountAmount = newDiscount,
            totalAmount = newTotal
        )
    }

    fun checkout() {
        viewModelScope.launch {
            if (_uiState.value.cartItems.isEmpty()) {
                _uiState.value = _uiState.value.copy(errorMessage = "Cart is empty")
                return@launch
            }

            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val customerNameForOrder = _uiState.value.customerName.ifBlank { "Walk-in Customer" }
                val order = OrderEntity(
                    orderNumber = "",
                    customerName = customerNameForOrder,
                    totalAmount = _uiState.value.totalAmount,
                    taxAmount = _uiState.value.taxAmount,
                    discountAmount = _uiState.value.discountAmount,
                    orderStatus = Constants.ORDER_STATUS_COMPLETED,
                    paymentMethod = _uiState.value.paymentMethod
                )

                val orderItems = _uiState.value.cartItems.map { cartItem ->
                    OrderItemEntity(
                        orderId = 0,
                        productId = cartItem.product.id,
                        quantity = cartItem.quantity,
                        unitPrice = cartItem.product.price,
                        lineTotal = cartItem.lineTotal
                    )
                }

                val result = orderRepository.createOrder(order, orderItems)
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            lastOrderNumber = result.data.orderNumber,
                            cartItems = emptyList(),
                            subtotal = 0.0,
                            taxAmount = 0.0,
                            discountAmount = 0.0,
                            totalAmount = 0.0,
                            customerName = ""
                        )
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Checkout failed: ${result.message}"
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Checkout failed: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Checkout failed: ${e.message}"
                )
            }
        }
    }

    private fun updateCartState(items: List<CartItem>) {
        val subtotal = items.sumOf { it.lineTotal }
        val taxAmount = subtotal * Constants.DEFAULT_TAX_RATE
        val totalAmount = subtotal + taxAmount - _uiState.value.discountAmount

        _uiState.value = _uiState.value.copy(
            cartItems = items,
            subtotal = subtotal,
            taxAmount = taxAmount,
            totalAmount = totalAmount
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearLastOrderNumber() {
        _uiState.value = _uiState.value.copy(lastOrderNumber = null)
    }
}
