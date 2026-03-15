package com.example.bg_inventory.data

import androidx.room.*
import  androidx.lifecycle.LiveData


@Dao
interface ProductDao {

    @Insert
    suspend fun insert(product: Product)

    @Update
    suspend fun update(product: Product)

    @Delete
    suspend fun delete(product: Product)

    @Query("SELECT * FROM products")
    suspend fun getAllProducts(): List<Product>




    @Insert
    suspend fun insertAndGetId(product: Product): Long


    @Query("""
SELECT 
    p.id AS productId,
    pgs.godownId AS godownId,
    p.name AS productName,
    g.name AS godownName,
    pgs.quantity AS quantity
FROM products p
JOIN product_godown_stock pgs ON p.id = pgs.productId
JOIN Godown g ON pgs.godownId = g.id
""")
    fun getProductsWithGodown(): LiveData<List<ProductWithGodown>>



    @Query("SELECT * FROM products WHERE id = :id")
    fun getProductById(id: Int): Product?


    @Query("""
SELECT
    p.id AS productId,
    p.name AS name,
    IFNULL(SUM(pgs.quantity), 0) AS currentStock,
    p.stockLimit AS lowStockLimit
FROM products p
LEFT JOIN product_godown_stock pgs
    ON p.id = pgs.productId
GROUP BY p.id
""")
    fun getProductsWithTotalStock(): LiveData<List<ProductWithTotalStock>>

    @Query("""
SELECT 
    p.id AS id,
    p.name AS name,
    p.category AS category,
    IFNULL(SUM(pgs.quantity), 0) AS quantity,
    p.purchasePrice AS purchasePrice,
    p.sellingPrice AS sellingPrice,
    p.stockLimit AS stockLimit
FROM products p
LEFT JOIN product_godown_stock pgs
    ON p.id = pgs.productId
GROUP BY p.id
""")
    fun getProductsWithLiveQuantity(): LiveData<List<Product>>

    @Query("""
SELECT 
    p.id AS productId,
    p.name AS productName,
    IFNULL(SUM(pgs.quantity),0) AS totalStock,
    p.stockLimit AS stockLimit
FROM products p
LEFT JOIN product_godown_stock pgs
    ON p.id = pgs.productId
GROUP BY p.id
HAVING totalStock <= p.stockLimit
""")
    suspend fun getLowStockProducts(): List<LowStockItem>


    @Query("""
SELECT p.* FROM products p
JOIN product_godown_stock s
ON p.id = s.productId
GROUP BY p.id
HAVING SUM(s.quantity) <= p.stockLimit
""")
    fun getLowStockProductsLive(): LiveData<List<Product>>

    @Query("""
SELECT 
    p.id AS productId,
    p.name AS name,
    p.stockLimit AS lowStockLimit,
    SUM(s.quantity) AS currentStock
FROM products p
JOIN product_godown_stock s 
    ON p.id = s.productId
GROUP BY p.id
HAVING currentStock <= p.stockLimit
""")
    fun getLowStockProductsWithCurrentStock(): LiveData<List<ProductWithTotalStock>>





}
