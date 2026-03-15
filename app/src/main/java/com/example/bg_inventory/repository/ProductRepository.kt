package com.example.bg_inventory.repository


import androidx.lifecycle.LiveData
import com.example.bg_inventory.data.Product
import com.example.bg_inventory.data.ProductDao
import com.example.bg_inventory.data.StockItem

class ProductRepository(private val productDao: ProductDao) {

    suspend fun insert(product: Product) {
        productDao.insert(product)
    }

    suspend fun update(product: Product) {
        productDao.update(product)
    }

    suspend fun delete(product: Product) {
        productDao.delete(product)
    }

    suspend fun getAllProducts(): List<Product> {
        return productDao.getAllProducts()
    }


     fun getProductsForGodown(godownId: Int): LiveData<List<StockItem>>
     {
         return getProductsForGodown(godownId)
     }





}
