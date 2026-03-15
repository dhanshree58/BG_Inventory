

package com.example.bg_inventory.data

data class ProductWithGodown(
    val productId: Int,
    val godownId: Int,
    val productName: String,
    val godownName: String,
    val quantity: Int
)
