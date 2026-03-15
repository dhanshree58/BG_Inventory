package com.example.bg_inventory.data

import androidx.room.*
import androidx.lifecycle.LiveData



@Dao
interface GodownDao {

    @Insert
    suspend fun insert(godown: Godown)

    @Query("SELECT * FROM Godown ORDER BY id DESC")
    fun getAllGodowns(): LiveData<List<Godown>>

    @Query("SELECT * FROM godown")
    suspend fun getAllGodownsList(): List<Godown>




}
