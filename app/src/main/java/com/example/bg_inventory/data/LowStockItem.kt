package com.example.bg_inventory.data

data class LowStockItem(
    val productId: Int,
    val productName: String,
    val totalStock: Int,
    val stockLimit: Int
)
