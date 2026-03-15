package com.example.bg_inventory.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "godown")
data class Godown(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val address: String
)
