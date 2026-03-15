package com.example.bg_inventory.viewmodel

import android.app.Application
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.*
import com.example.bg_inventory.data.AppDatabase
import com.example.bg_inventory.data.Product
import com.example.bg_inventory.data.StockHistory
import com.example.bg_inventory.repository.ProductRepository
import com.example.bg_inventory.utils.LowStockNotifier
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import com.example.bg_inventory.data.ProductGodownStock
import com.example.bg_inventory.data.ProductWithTotalStock
import com.example.bg_inventory.utils.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProductRepository
    private val db = AppDatabase.getDatabase(application)

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val historyDao = db.stockHistoryDao()
    private val stockDao = db.productGodownStockDao()
    private val productDao = db.productDao()

    val liveProducts: LiveData<List<Product>> =
        AppDatabase.getDatabase(application)
            .productDao()
            .getProductsWithLiveQuantity()

    val lowStockProducts: LiveData<List<Product>> =
        productDao.getLowStockProductsLive()



    val productsWithStock: LiveData<List<ProductWithTotalStock>> =
        productDao.getProductsWithTotalStock()


    val lowerStockProducts: LiveData<List<ProductWithTotalStock>> =
        productDao.getLowStockProductsWithCurrentStock()

    init {
        repository = ProductRepository(productDao)
        loadProducts()
    }

    /* -------------------- PRODUCT CRUD (UNCHANGED) -------------------- */

    fun loadProducts() {
        viewModelScope.launch {
            _products.value = repository.getAllProducts()
        }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            repository.insert(product)
            loadProducts()
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.update(product)
            loadProducts()
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.delete(product)
            loadProducts()
        }
    }

    fun updateQuantity(product: Product, newQty: Int) {


        if (newQty <= product.stockLimit) {
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val updatedProduct = product.copy(quantity = newQty)
            productDao.update(updatedProduct)
        }
    }




    /* -------------------- STOCK IN (GODOWN-BASED) -------------------- */

    fun stockOutById(productId: Int, qty: Int, godownId: Int) {

        if (productId == -1 || godownId == -1 || qty <= 0) {
            Log.e("STOCK_ERROR", "Invalid stockOut params")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {

            val opening =
                stockDao.getQuantity(productId, godownId) ?: 0

            if (opening == 0 || qty <= 0 || qty > opening) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        getApplication(),
                        "Enter valid quantity. Available stock: $opening",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return@launch
            }

            val closing = opening - qty

            val rows = stockDao.updateQuantity(
                productId,
                godownId,
                closing
            )

            if (rows == 0)
                    return@launch








            saveHistory(
                productId = productId,
                godownId = godownId,
                type = "OUT",
                qty = qty,
                opening = opening,
                closing = closing
            )

        }


    }



    /* -------------------- STOCK OUT (GODOWN-BASED) -------------------- */

    fun stockInById(productId: Int, qty: Int, godownId: Int) {

        if (productId == -1 || godownId == -1 || qty <= 0) {
            Log.e("STOCK_ERROR", "Invalid stockIn params")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {

            val opening =
                stockDao.getQuantity(productId, godownId) ?: 0



            val closing = opening + qty
            val rows = stockDao.updateQuantity(
                productId,
                godownId,
                closing
            )


            if (rows == 0) {
                stockDao.insert(
                    ProductGodownStock(
                        productId = productId,
                        godownId = godownId,
                        quantity = closing
                    )
                )
            }

            saveHistory(
                productId = productId,
                godownId = godownId,
                type = "IN",
                qty = qty,
                opening = opening,
                closing = closing
            )
        }
    }




    /* -------------------- HISTORY HELPER -------------------- */

    private suspend fun saveHistory(
        productId: Int,
        godownId: Int,
        type: String,
        qty: Int,
        opening: Int,
        closing: Int
    ) {
        val product = productDao.getProductById(productId)

        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

        historyDao.insert(
            StockHistory(
                productName = product?.name ?: "-",
                productId = productId,
                godownId = godownId,
                type = type,
                quantity = qty,
                openingStock = opening,
                closingStock = closing,
                date = sdfDate.format(Date()),
                time = sdfTime.format(Date())
            )
        )
    }
}
