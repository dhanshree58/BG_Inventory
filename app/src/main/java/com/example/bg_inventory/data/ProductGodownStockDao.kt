package com.example.bg_inventory.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.lifecycle.LiveData

@Dao
interface ProductGodownStockDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stock: ProductGodownStock)



    @Query("""
    SELECT p.id AS productId,
           p.name AS productName,
           pgs.quantity AS quantity
    FROM product_godown_stock pgs
    JOIN products p ON p.id = pgs.productId
    WHERE pgs.godownId = :godownId
""")
    fun getProductsForGodown(godownId: Int): LiveData<List<StockItem>>

    @Query("""
    SELECT g.name
    FROM godown g
    INNER JOIN product_godown_stock pg
        ON g.id = pg.godownId
    WHERE pg.productId = :productId
""")
    suspend fun getGodownNameForProduct(productId: Int): String?

    @Query("""
SELECT 
    p.id AS productId,
    p.name AS productName,
    g.id AS godownId,
    g.name AS godownName,
    pgs.quantity AS quantity
FROM product_godown_stock pgs
JOIN products p ON p.id = pgs.productId
JOIN godown g ON g.id = pgs.godownId
ORDER BY p.name, g.name
""")
    fun getProductGodownSuggestions(): LiveData<List<ProductGodownSuggestion>>

    @Query("""
SELECT quantity FROM product_godown_stock
WHERE productId = :productId AND godownId = :godownId
""")
    suspend fun getQuantity(productId: Int, godownId: Int): Int?



    @Query("""
UPDATE product_godown_stock
SET quantity = :quantity
WHERE productId = :productId
AND godownId = :godownId
""")
    suspend fun updateQuantity(
        productId: Int,
        godownId: Int,
        quantity: Int
    ): Int

    @Query("""
SELECT 
    p.id AS productId,
    pgs.godownId AS godownId,
    p.name AS productName,
    g.name AS godownName,
    pgs.quantity AS quantity
FROM products p
JOIN product_godown_stock pgs ON p.id = pgs.productId
JOIN godown g ON pgs.godownId = g.id
""")
    fun getProductsWithGodown(): LiveData<List<ProductWithGodown>>



}
