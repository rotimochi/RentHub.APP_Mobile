package com.example.renthub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.renthub.data.database.AppDatabase
import com.example.renthub.data.database.ProductEntity
import com.example.renthub.data.database.UserEntity
import com.example.renthub.data.repository.RentHubRepository
import com.example.renthub.screens.*
import com.example.renthub.ui.theme.RentHubTheme
import com.example.renthub.viewmodel.RentHubViewModel
import com.example.renthub.viewmodel.RentHubViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: RentHubRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getInstance(this)
        repository = RentHubRepository(database)

        // === INSERT DATA AWAL (Admin & Sample Products) ===
        lifecycleScope.launch(Dispatchers.IO) {
            // 1. Cek dan insert akun admin jika belum ada
            val adminExists = repository.getUserByUsername("admin") != null
            if (!adminExists) {
                repository.register(
                    UserEntity(
                        username = "admin",
                        password = "admin123",
                        role = "admin"
                    )
                )
                println("✅ Akun admin berhasil dibuat - username: admin, password: admin123")
            }

            // 2. Cek dan insert sample products jika database kosong
            val products = repository.getAllProducts().firstOrNull()
            if (products.isNullOrEmpty()) {
                // Sample Game
                repository.addProduct(
                    ProductEntity(
                        name = "Quest of Code Masters",
                        description = "Game platformer edukasi belajar OOP. Kumpulkan koin konsep OOP!",
                        price = 25000,
                        type = "game"
                    )
                )
                repository.addProduct(
                    ProductEntity(
                        name = "Pixel Adventure",
                        description = "Game petualangan seru dengan teka-teki pemrograman",
                        price = 20000,
                        type = "game"
                    )
                )
                repository.addProduct(
                    ProductEntity(
                        name = "Code Runner",
                        description = "Game lari tanpa batas dengan tantangan coding",
                        price = 30000,
                        type = "game"
                    )
                )

                // Sample Android Apps
                repository.addProduct(
                    ProductEntity(
                        name = "RentHub Mobile",
                        description = "Aplikasi Android untuk mengelola penyewaan digital",
                        price = 50000,
                        type = "android"
                    )
                )
                repository.addProduct(
                    ProductEntity(
                        name = "Task Manager Pro",
                        description = "Aplikasi manajemen tugas modern dengan reminder",
                        price = 45000,
                        type = "android"
                    )
                )
                repository.addProduct(
                    ProductEntity(
                        name = "Note Taking App",
                        description = "Aplikasi catatan sederhana dengan fitur cloud sync",
                        price = 35000,
                        type = "android"
                    )
                )
                println("✅ 6 sample produk berhasil ditambahkan")
            }
        }
        // === END INSERT DATA AWAL ===

        setContent {
            RentHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: RentHubViewModel = viewModel(
                        factory = RentHubViewModelFactory(repository)
                    )
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {
                        composable("login") {
                            LoginScreen(navController, viewModel)
                        }
                        composable("register") {
                            RegisterScreen(navController, viewModel)
                        }
                        composable("admin") {
                            AdminScreen(navController, viewModel)
                        }
                        composable("buyer") {
                            BuyerScreen(navController, viewModel)
                        }
                        composable(
                            "add_edit_product?productId={productId}",
                            arguments = listOf(navArgument("productId") { defaultValue = -1 })
                        ) { backStackEntry ->
                            val productId = backStackEntry.arguments?.getInt("productId") ?: -1
                            AddEditProductScreen(navController, viewModel, productId)
                        }
                    }
                }
            }
        }
    }
}
