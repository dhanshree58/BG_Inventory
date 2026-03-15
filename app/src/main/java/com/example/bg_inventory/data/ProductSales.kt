package com.example.bg_inventory.data

import androidx.room.ColumnInfo

data class ProductSales(

    @ColumnInfo(name = "productName")
    val productName: String,

    @ColumnInfo(name = "totalSold")
    val totalSold: Int
)
