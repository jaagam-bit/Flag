package com.example.data

import kotlinx.coroutines.flow.Flow

class ProductRepository(private val productDao: ProductDao) {
    val allProducts: Flow<List<ProductEntity>> = productDao.observeAllProducts()

    suspend fun ensureSeeded() {
        if (productDao.countProducts() == 0) {
            productDao.insertAll(SeedCatalog.initialProducts())
        }
    }

    suspend fun addProduct(product: ProductEntity): Long = productDao.insertProduct(product)

    suspend fun updateProduct(product: ProductEntity) = productDao.updateProduct(product)

    suspend fun deleteProduct(id: Long) = productDao.deleteProductById(id)
}
