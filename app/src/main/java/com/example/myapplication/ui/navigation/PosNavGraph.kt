package com.example.myapplication.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.data.database.AppDatabase
import com.example.myapplication.ui.screens.CartScreen
import com.example.myapplication.ui.screens.CashierMenuScreen
import com.example.myapplication.ui.screens.InvoiceScreen
import com.example.myapplication.ui.screens.InventoryScreen
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.screens.OrderListScreen
import com.example.myapplication.ui.screens.ProductFormScreen
import com.example.myapplication.ui.screens.ProductListScreen
import com.example.myapplication.ui.screens.ProductOptionScreen
import com.example.myapplication.util.Constants
import com.example.myapplication.viewmodel.AuthViewModel
import com.example.myapplication.viewmodel.CartViewModel
import com.example.myapplication.viewmodel.InventoryViewModel
import com.example.myapplication.viewmodel.OrderViewModel
import com.example.myapplication.viewmodel.ProductOptionViewModel
import com.example.myapplication.viewmodel.ProductViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun PosNavGraph(
    database: AppDatabase,
    authViewModel: AuthViewModel,
    productViewModel: ProductViewModel,
    cartViewModel: CartViewModel,
    orderViewModel: OrderViewModel,
    inventoryViewModel: InventoryViewModel,
    productOptionViewModel: ProductOptionViewModel,
    navController: NavHostController = rememberNavController()
) {

    val authState by authViewModel.uiState.collectAsState()
    var selectedOrderId by remember { mutableStateOf<Long?>(null) }
    var selectedProduct by remember { mutableStateOf<Long?>(null) }

    // Show loading indicator while checking session
    if (authState.isCheckingSession) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Determine start destination based on auth state
    val startDestination = if (authState.isAuthenticated) Constants.ROUTE_MAIN else Constants.ROUTE_LOGIN

    // Handle authentication state changes (for login after showing login screen)
    LaunchedEffect(authState.isAuthenticated) {
        if (authState.isAuthenticated) {
            // Only navigate if we're currently on the login screen
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute == Constants.ROUTE_LOGIN) {
                navController.navigate(Constants.ROUTE_MAIN) {
                    popUpTo(Constants.ROUTE_LOGIN) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Login Screen
        composable(Constants.ROUTE_LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    // Navigation is now handled by LaunchedEffect above
                }
            )
        }

        // Cashier Menu Screen (main screen after login)
        composable(Constants.ROUTE_MAIN) {
            CashierMenuScreen(
                productViewModel = productViewModel,
                cartViewModel = cartViewModel,
                currentUsername = authState.username ?: "User",
                onNavigateToProducts = {
                    navController.navigate(Constants.ROUTE_PRODUCTS)
                },
                onNavigateToOrders = {
                    navController.navigate(Constants.ROUTE_ORDERS)
                },
                onNavigateToInventory = {
                    navController.navigate(Constants.ROUTE_INVENTORY)
                },
                onNavigateToCheckout = {
                    navController.navigate(Constants.ROUTE_CHECKOUT)
                },
                onClearData = {
                    CoroutineScope(Dispatchers.IO).launch {
                        // Clear all local cached data
                        database.clearAllData()

                        // Switch to main thread for UI updates
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            cartViewModel.clearCart()
                            productViewModel.loadProducts()
                            orderViewModel.loadOrders()
                            authViewModel.logout()
                            navController.navigate(Constants.ROUTE_LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Constants.ROUTE_LOGIN) {
                        popUpTo(Constants.ROUTE_MAIN) { inclusive = true }
                    }
                }
            )
        }

        // Product List Screen
        composable(Constants.ROUTE_PRODUCTS) {
            ProductListScreen(
                viewModel = productViewModel,
                onAddProductClick = {
                    selectedProduct = null
                    navController.navigate(Constants.ROUTE_PRODUCTS_FORM)
                },
                onEditProductClick = { product ->
                    selectedProduct = product.id
                    navController.navigate(Constants.ROUTE_PRODUCTS_EDIT.replace("{productId}", product.id.toString()))
                },
                onEditProductOptionClick = { product ->
                    navController.navigate(Constants.ROUTE_PRODUCT_OPTIONS.replace("{productId}", product.id.toString()))
                },
                onCartClick = {
                    navController.navigate(Constants.ROUTE_CHECKOUT)
                },
                onHomeClick = {
                    navController.popBackStack(Constants.ROUTE_MAIN, inclusive = false)
                }
            )
        }

        // Product Form Screen (Create)
        composable(Constants.ROUTE_PRODUCTS_FORM) {
            ProductFormScreen(
                viewModel = productViewModel,
                product = null,
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToOptions = { productId ->
                    navController.navigate(
                        Constants.ROUTE_PRODUCT_OPTIONS.replace("{productId}", productId.toString())
                    ) {
                        // Pop the form screen so back from options goes to product list
                        popUpTo(Constants.ROUTE_PRODUCTS)
                    }
                }
            )
        }

        // Product Form Screen (Edit)
        composable(Constants.ROUTE_PRODUCTS_EDIT) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")?.toLongOrNull() ?: return@composable
            val products by productViewModel.uiState.collectAsState()
            val product = products.products.find { it.id == productId }

            ProductFormScreen(
                viewModel = productViewModel,
                product = product,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Cart/Checkout Screen
        composable(Constants.ROUTE_CHECKOUT) {
            CartScreen(
                viewModel = cartViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onCheckoutSuccess = { orderNumber ->
                    // Use the server response directly (source of truth for pricing)
                    val serverOrderDto = cartViewModel.uiState.value.lastCreatedOrderDto
                    // Product names were saved before cart was cleared
                    val productNamesMap = cartViewModel.uiState.value.lastProductNames

                    // Clear lastOrderNumber immediately to prevent re-trigger on back navigation
                    cartViewModel.clearLastOrderNumber()

                    if (serverOrderDto != null) {
                        // Use server OrderDto directly for invoice — no re-fetch needed
                        val entity = serverOrderDto.toEntity()
                        val itemDtos = serverOrderDto.items ?: emptyList()
                        selectedOrderId = entity.id
                        orderViewModel.setOrderFromServerResponse(entity, itemDtos, productNamesMap)
                        navController.navigate(Constants.ROUTE_INVOICE.replace("{orderId}", entity.id.toString())) {
                            popUpTo(Constants.ROUTE_MAIN)
                        }
                    } else {
                        // Fallback: find order in list and fetch detail
                        val orders = orderViewModel.uiState.value.orders
                        val order = orders.firstOrNull { it.orderNumber == orderNumber }
                        if (order != null) {
                            selectedOrderId = order.id
                            orderViewModel.selectOrder(order)
                            navController.navigate(Constants.ROUTE_INVOICE.replace("{orderId}", order.id.toString())) {
                                popUpTo(Constants.ROUTE_MAIN)
                            }
                        } else {
                            navController.popBackStack(Constants.ROUTE_MAIN, inclusive = false)
                        }
                    }
                }
            )
        }

        // Orders List Screen
        composable(Constants.ROUTE_ORDERS) {
            OrderListScreen(
                viewModel = orderViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onOrderClick = { order ->
                    selectedOrderId = order.id
                    orderViewModel.selectOrder(order)
                    navController.navigate(Constants.ROUTE_INVOICE.replace("{orderId}", order.id.toString()))
                }
            )
        }

        // Product Option Screen
        composable(Constants.ROUTE_PRODUCT_OPTIONS) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")?.toLongOrNull() ?: return@composable
            ProductOptionScreen(
                viewModel = productOptionViewModel,
                productId = productId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Inventory Screen
        composable(Constants.ROUTE_INVENTORY) {
            InventoryScreen(
                viewModel = inventoryViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Invoice Screen
        composable(Constants.ROUTE_INVOICE) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")?.toLongOrNull() ?: return@composable
            val orders by orderViewModel.uiState.collectAsState()
            val order = orders.orders.find { it.id == orderId }

            InvoiceScreen(
                viewModel = orderViewModel,
                order = order,
                onBackClick = {
                    navController.popBackStack()
                },
                onPrintClick = {
                    // Print functionality can be implemented here
                }
            )
        }
    }
}
