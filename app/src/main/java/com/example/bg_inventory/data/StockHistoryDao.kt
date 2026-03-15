package com.example.bg_inventory.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bg_inventory.data.StockHistory

@Dao
interface StockHistoryDao {

    @Insert
    suspend fun insert(history: StockHistory)


    @Query("SELECT * FROM stock_history ORDER BY id DESC")
    suspend fun getAllHistory(): List<StockHistory>

    @Query("""
    SELECT 
        productName AS productName,
        SUM(quantity) AS totalSold
    FROM stock_history
    WHERE type = 'OUT'
    GROUP BY productName
    ORDER BY totalSold DESC
""")
    suspend fun getTopSellingProducts(): List<ProductSales>

    @Query("""
    SELECT *
    FROM stock_history
    WHERE godownId = :godownId
    ORDER BY id DESC
""")
    suspend fun getHistoryByGodown(godownId: Int): List<StockHistory>

    @Query("SELECT DISTINCT godownId FROM stock_history")
    suspend fun getDistinctGodowns(): List<Int>

    @Query("SELECT * FROM stock_history WHERE godownId = :godownId ORDER BY date DESC, time DESC")
    fun getHistoryByGodownLive(godownId: Int): LiveData<List<StockHistory>>

    @Query("""
SELECT * FROM stock_history
WHERE godownId = :godownId
AND substr(date, 1, 7) = :yearMonth
ORDER BY date DESC, time DESC
""")
    suspend fun getMonthlyHistory(
        godownId: Int,
        yearMonth: String
    ): List<StockHistory>




}
