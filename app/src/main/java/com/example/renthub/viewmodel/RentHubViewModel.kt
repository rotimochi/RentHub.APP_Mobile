package com.example.renthub.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.renthub.data.database.ProductEntity
import com.example.renthub.data.database.UserEntity
import com.example.renthub.data.repository.RentHubRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RentHubViewModel(private val repository: RentHubRepository) : ViewModel() {

    // UI state
    private val _products = MutableStateFlow<List<ProductEntity>>(emptyList())
    val products: StateFlow<List<ProductEntity>> = _products.asStateFlow()

    private val _searchResults = MutableStateFlow<List<ProductEntity>>(emptyList())
    val searchResults: StateFlow<List<ProductEntity>> = _searchResults.asStateFlow()

    val isLoading = mutableStateOf(value = false)
    val currentUser = mutableStateOf<UserEntity?>(null)

    init {
        loadAllProducts()
    }

    fun loadAllProducts() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllProducts().collect { productList ->
                _products.value = productList
                isLoading.value = false
            }
        }
    }

    fun searchProducts(query: String) {
        viewModelScope.launch {
            isLoading.value = true
            repository.searchProducts(query).collect { results ->
                _searchResults.value = results
                isLoading.value = false
            }
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
    }

    fun login(username: String, password: String, onResult: (Boolean, String, UserEntity?) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val user = repository.login(username, password)
                if (user != null) {
                    currentUser.value = user
                    onResult(true, "Login berhasil", user)
                } else {
                    onResult(false, "Username atau password salah", null)
                }
            } catch (e: Exception) {
                onResult(false, "Terjadi kesalahan: ${e.message}", null)
            }
            isLoading.value = false
        }
    }

    fun register(username: String, password: String, role: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val existingUser = repository.getUserByUsername(username)
                if (existingUser != null) {
                    onResult(false, "Username sudah digunakan")
                } else {
                    val newUser = UserEntity(
                        username = username,
                        password = password,
                        role = role,
                    )
                    repository.register(newUser)
                    onResult(true, "Registrasi berhasil")
                }
            } catch (e: Exception) {
                onResult(false, "Terjadi kesalahan: ${e.message}")
            }
            isLoading.value = false
        }
    }

    fun addProduct(name: String, description: String, price: Int, type: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val product = ProductEntity(
                    name = name,
                    description = description,
                    price = price,
                    type = type
                )
                repository.addProduct(product)
                loadAllProducts()
                onResult(true, "Produk berhasil ditambahkan")
            } catch (e: Exception) {
                onResult(false, "Gagal menambah produk: ${e.message}")
            }
            isLoading.value = false
        }
    }

    fun updateProduct(id: Int, name: String, description: String, price: Int, type: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val product = ProductEntity(
                    id = id,
                    name = name,
                    description = description,
                    price = price,
                    type = type
                )
                repository.updateProduct(product)
                loadAllProducts()
                onResult(true, "Produk berhasil diupdate")
            } catch (e: Exception) {
                onResult(false, "Gagal update produk: ${e.message}")
            }
            isLoading.value = false
        }
    }

    fun deleteProduct(product: ProductEntity, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                repository.deleteProduct(product)
                loadAllProducts()
                onResult(true, "Produk berhasil dihapus")
            } catch (e: Exception) {
                onResult(false, "Gagal hapus produk: ${e.message}")
            }
            isLoading.value = false
        }
    }

    fun getProductById(id: Int, onResult: (ProductEntity?) -> Unit) {
        viewModelScope.launch {
            val product = _products.value.find { it.id == id }
            onResult(product)
        }
    }

    fun logout() {
        currentUser.value = null
    }
}

class RentHubViewModelFactory(private val repository: RentHubRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RentHubViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RentHubViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
