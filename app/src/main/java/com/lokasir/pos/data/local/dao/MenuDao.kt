package com.lokasir.pos.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.lokasir.pos.data.local.entity.CategoryEntity
import com.lokasir.pos.data.local.entity.ModifierGroupEntity
import com.lokasir.pos.data.local.entity.ModifierGroupWithOptions
import com.lokasir.pos.data.local.entity.ModifierOptionEntity
import com.lokasir.pos.data.local.entity.ProductEntity
import com.lokasir.pos.data.local.entity.ProductModifierGroupCrossRef
import com.lokasir.pos.data.local.entity.ProductWithModifiers
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Transaction
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun observeProductsWithModifiers(): Flow<List<ProductWithModifiers>>

    @Transaction
    @Query("SELECT * FROM modifier_groups ORDER BY sortOrder ASC, name ASC")
    fun observeModifierGroupsWithOptions(): Flow<List<ModifierGroupWithOptions>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("UPDATE products SET isAvailable = :isAvailable, updatedAt = :updatedAt WHERE id = :productId")
    suspend fun setProductAvailability(productId: String, isAvailable: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE products SET stockQty = MAX(0, stockQty - :qty), isAvailable = CASE WHEN (stockQty - :qty) <= 0 THEN 0 ELSE isAvailable END, updatedAt = :updatedAt WHERE id = :productId AND trackStock = 1")
    suspend fun decrementStock(productId: String, qty: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE products SET stockQty = stockQty + :qty, isAvailable = 1, updatedAt = :updatedAt WHERE id = :productId AND trackStock = 1")
    suspend fun incrementStock(productId: String, qty: Int, updatedAt: Long = System.currentTimeMillis())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModifierGroups(groups: List<ModifierGroupEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModifierOptions(options: List<ModifierOptionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductModifierRefs(refs: List<ProductModifierGroupCrossRef>)

    @Query("DELETE FROM product_modifier_groups WHERE productId = :productId")
    suspend fun clearProductModifierRefs(productId: String)

    @Update
    suspend fun updateProduct(product: ProductEntity)
}
