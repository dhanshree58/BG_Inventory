package com.example.bg_inventory.data

data class ProductWithTotalStock(
    val productId: Int,
    val name: String,
    val lowStockLimit: Int,
    val currentStock: Int
)
