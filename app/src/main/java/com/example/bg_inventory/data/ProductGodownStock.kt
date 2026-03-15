package com.example.bg_inventory.data

import androidx.room.Entity

@Entity(
    tableName = "product_godown_stock",
    primaryKeys = ["productId", "godownId"]
)
data class ProductGodownStock(
    val productId: Int,

    val godownId: Int,

    val quantity: Int
)

