package com.example.renthub.data.repository

import com.example.renthub.data.database.AppDatabase
import com.example.renthub.data.database.ProductEntity
import com.example.renthub.data.database.UserEntity
import kotlinx.coroutines.flow.Flow

class RentHubRepository(private val database: AppDatabase) {
    private val userDao = database.userDao()
    private val productDao = database.productDao()

    suspend fun login(username: String, password: String): UserEntity? {
        val user = userDao.getUserByUsername(username)
        return if (user != null && user.password == password) user else null
    }

    suspend fun register(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun getUserByUsername(username: String): UserEntity? {
        return userDao.getUserByUsername(username)
    }

    fun getAllProducts(): Flow<List<ProductEntity>> {
        return productDao.getAllProducts()
    }

    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        return productDao.searchProducts(query)
    }

    suspend fun addProduct(product: ProductEntity) {
        productDao.insertProduct(product)
    }

    suspend fun updateProduct(product: ProductEntity) {
        productDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: ProductEntity) {
        productDao.deleteProduct(product)
    }
}
