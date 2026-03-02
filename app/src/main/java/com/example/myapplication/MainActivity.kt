package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.myapplication.data.database.AppDatabase
import com.example.myapplication.data.network.TokenManager
import com.example.myapplication.data.repository.InventoryRepository
import com.example.myapplication.data.repository.OrderRepository
import com.example.myapplication.data.repository.ProductRepository
import com.example.myapplication.data.repository.UserRepository
import com.example.myapplication.ui.navigation.PosNavGraph
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.AuthViewModel
import com.example.myapplication.viewmodel.CartViewModel
import com.example.myapplication.viewmodel.InventoryViewModel
import com.example.myapplication.viewmodel.OrderViewModel
import com.example.myapplication.viewmodel.ProductOptionViewModel
import com.example.myapplication.viewmodel.ProductViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    PosSystemApp(context = this@MainActivity)
                }
            }
        }
    }
}

@Composable
fun PosSystemApp(context: ComponentActivity) {
    val database = AppDatabase.getInstance(context)
    val tokenManager = remember { TokenManager(context.applicationContext) }
    val isAppReady = remember { mutableStateOf(false) }

    // Initialize app - users are managed via API, no local seeding needed
    LaunchedEffect(Unit) {
        isAppReady.value = true
    }

    if (isAppReady.value) {
        // Initialize repositories once
        val userRepository = remember { UserRepository(database.userDao(), tokenManager) }
        val productRepository = remember { ProductRepository(database.productDao()) }
        val orderRepository = remember { OrderRepository(database.orderDao(), database.orderItemDao()) }
        val inventoryRepository = remember { InventoryRepository() }

        // Initialize ViewModels once - they persist across recompositions
        val authViewModel = remember { AuthViewModel(userRepository) }
        val productViewModel = remember { ProductViewModel(productRepository) }
        val cartViewModel = remember { CartViewModel(orderRepository, productRepository) }
        val orderViewModel = remember { OrderViewModel(orderRepository, productRepository) }
        val inventoryViewModel = remember { InventoryViewModel(inventoryRepository) }
        val productOptionViewModel = remember { ProductOptionViewModel(productRepository) }

        PosNavGraph(
            database = database,
            authViewModel = authViewModel,
            productViewModel = productViewModel,
            cartViewModel = cartViewModel,
            orderViewModel = orderViewModel,
            inventoryViewModel = inventoryViewModel,
            productOptionViewModel = productOptionViewModel
        )
    }
}
