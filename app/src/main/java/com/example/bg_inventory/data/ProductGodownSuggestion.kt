package com.example.bg_inventory.data

data class ProductGodownSuggestion(
    val productId: Int,
    val productName: String,
    val godownId: Int,
    val godownName: String,
    val quantity: Int
) {
    override fun toString(): String {
        return "$productName  —  $godownName"
    }
}
