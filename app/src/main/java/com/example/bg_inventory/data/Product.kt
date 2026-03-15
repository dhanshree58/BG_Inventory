package com.example.bg_inventory.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val category: String,
    var quantity: Int,

    val purchasePrice: Double?,
    val sellingPrice: Double?,

    val stockLimit: Int
)
