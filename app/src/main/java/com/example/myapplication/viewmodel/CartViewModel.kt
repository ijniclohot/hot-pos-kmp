package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.entities.OrderEntity
import com.example.myapplication.data.entities.OrderItemEntity
import com.example.myapplication.data.entities.ProductEntity
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.network.model.OptionChoiceDto
import com.example.myapplication.data.network.model.OptionGroupDto
import com.example.myapplication.data.network.model.OrderDto
import com.example.myapplication.data.network.model.OrderItemDto
import com.example.myapplication.data.repository.OrderRepository
import com.example.myapplication.data.repository.ProductRepository
import com.example.myapplication.util.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SelectedChoice(
    val groupId: Long,
    val groupName: String,
    val choiceId: Long,
    val choiceName: String,
    val extraPrice: Double
)

data class CartItem(
    val product: ProductEntity,
    val quantity: Int,
    val lineTotal: Double,
    val selectedChoices: List<SelectedChoice> = emptyList()
) {
    val unitPrice: Double
        get() = product.price + selectedChoices.sumOf { it.extraPrice }

    val optionsSummary: String
        get() = if (selectedChoices.isEmpty()) "" else selectedChoices.joinToString(", ") { it.choiceName }
}

data class CartUiState(
    val cartItems: List<CartItem> = emptyList(),
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lastOrderNumber: String? = null,
    val orderSuccessMessage: String? = null,
    val paymentMethod: String = Constants.PAYMENT_CASH,
    val customerName: String = "",
    // Option selection state
    val showOptionDialog: Boolean = false,
    val optionDialogProduct: ProductEntity? = null,
    val optionGroups: List<OptionGroupDto> = emptyList(),
    val isLoadingOptions: Boolean = false,
    // Server response after checkout — used for invoice with server-calculated prices
    val lastCreatedOrderDto: OrderDto? = null,
    val lastProductNames: Map<Long, String> = emptyMap()
)

class CartViewModel(
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    fun requestAddToCart(product: ProductEntity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoadingOptions = true,
                showOptionDialog = false,
                optionDialogProduct = product,
                optionGroups = emptyList()
            )
            val result = productRepository.getProductOptions(product.id)
            when (result) {
                is ApiResult.Success -> {
                    val groups = result.data
                    if (groups.isNotEmpty()) {
                        _uiState.value = _uiState.value.copy(
                            isLoadingOptions = false,
                            showOptionDialog = true,
                            optionGroups = groups
                        )
                    } else {
                        // No options, add directly
                        _uiState.value = _uiState.value.copy(
                            isLoadingOptions = false,
                            optionDialogProduct = null
                        )
                        addItemToCart(product, 1, emptyList())
                    }
                }
                is ApiResult.Error, is ApiResult.Exception -> {
                    // On error fetching options, add without options
                    _uiState.value = _uiState.value.copy(
                        isLoadingOptions = false,
                        optionDialogProduct = null
                    )
                    addItemToCart(product, 1, emptyList())
                }
            }
        }
    }

    fun dismissOptionDialog() {
        _uiState.value = _uiState.value.copy(
            showOptionDialog = false,
            optionDialogProduct = null,
            optionGroups = emptyList()
        )
    }

    fun confirmOptionsAndAdd(product: ProductEntity, selectedChoices: List<SelectedChoice>) {
        _uiState.value = _uiState.value.copy(
            showOptionDialog = false,
            optionDialogProduct = null,
            optionGroups = emptyList()
        )
        addItemToCart(product, 1, selectedChoices)
    }

    fun addItemToCart(product: ProductEntity, quantity: Int = 1, selectedChoices: List<SelectedChoice> = emptyList()) {
        val currentItems = _uiState.value.cartItems.toMutableList()
        val choiceIds = selectedChoices.map { it.choiceId }.sorted()

        // Find existing item with same product AND same options
        val existingItem = currentItems.find { item ->
            item.product.id == product.id &&
                item.selectedChoices.map { it.choiceId }.sorted() == choiceIds
        }

        if (existingItem != null) {
            currentItems.remove(existingItem)
            val newQty = existingItem.quantity + quantity
            val unitPrice = product.price + selectedChoices.sumOf { it.extraPrice }
            currentItems.add(
                existingItem.copy(
                    quantity = newQty,
                    lineTotal = newQty * unitPrice
                )
            )
        } else {
            val unitPrice = product.price + selectedChoices.sumOf { it.extraPrice }
            currentItems.add(
                CartItem(
                    product = product,
                    quantity = quantity,
                    lineTotal = quantity * unitPrice,
                    selectedChoices = selectedChoices
                )
            )
        }

        updateCartState(currentItems)
    }

    fun updateCartItemQuantity(productId: Long, choiceIds: List<Long>, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(productId, choiceIds)
            return
        }

        val currentItems = _uiState.value.cartItems.toMutableList()
        val sortedIds = choiceIds.sorted()
        val item = currentItems.find { cartItem ->
            cartItem.product.id == productId &&
                cartItem.selectedChoices.map { it.choiceId }.sorted() == sortedIds
        }

        if (item != null) {
            currentItems.remove(item)
            currentItems.add(
                item.copy(
                    quantity = quantity,
                    lineTotal = quantity * item.unitPrice
                )
            )
            updateCartState(currentItems)
        }
    }

    fun removeFromCart(productId: Long, choiceIds: List<Long> = emptyList()) {
        val sortedIds = choiceIds.sorted()
        val currentItems = _uiState.value.cartItems.filter { cartItem ->
            !(cartItem.product.id == productId &&
                cartItem.selectedChoices.map { it.choiceId }.sorted() == sortedIds)
        }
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
                // Per CREATE_ORDER_BUSINESS_FLOW: don't send totalAmount—server calculates it
                val order = OrderEntity(
                    orderNumber = "",
                    customerName = customerNameForOrder,
                    totalAmount = 0.0,
                    taxAmount = _uiState.value.taxAmount,
                    discountAmount = _uiState.value.discountAmount,
                    orderStatus = Constants.ORDER_STATUS_COMPLETED,
                    paymentMethod = _uiState.value.paymentMethod
                )

                // Only productId and quantity needed; unitPrice/lineTotal are NOT sent
                val orderItems = _uiState.value.cartItems.map { cartItem ->
                    OrderItemEntity(
                        orderId = 0,
                        productId = cartItem.product.id,
                        quantity = cartItem.quantity,
                        unitPrice = 0.0,
                        lineTotal = 0.0
                    )
                }

                val choiceIdsMap = _uiState.value.cartItems.map { cartItem ->
                    cartItem.selectedChoices.map { it.choiceId }
                }

                val result = orderRepository.createOrder(order, orderItems, choiceIdsMap)
                when (result) {
                    is ApiResult.Success -> {
                        // Server response is the source of truth for pricing
                        val serverOrder = result.data
                        // Save product names before clearing cart
                        val productNames = _uiState.value.cartItems.associate {
                            it.product.id to it.product.name
                        }
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            lastOrderNumber = serverOrder.orderNumber,
                            lastCreatedOrderDto = serverOrder,
                            lastProductNames = productNames,
                            orderSuccessMessage = "Order successful",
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
        _uiState.value = _uiState.value.copy(
            lastOrderNumber = null,
            lastCreatedOrderDto = null,
            lastProductNames = emptyMap()
        )
    }

    fun clearOrderSuccessMessage() {
        _uiState.value = _uiState.value.copy(orderSuccessMessage = null)
    }
}
