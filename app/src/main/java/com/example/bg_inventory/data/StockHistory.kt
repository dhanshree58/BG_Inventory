package com.example.bg_inventory.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_history")
data class StockHistory(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productName: String,
    val productId: Int,
    val type: String,        // "IN" or "OUT"
    val quantity: Int,
    val openingStock: Int,
    val closingStock: Int,
    val godownId: Int,
    val date: String,        // yyyy-MM-dd
    val time: String,         // HH:mm:ss

)
