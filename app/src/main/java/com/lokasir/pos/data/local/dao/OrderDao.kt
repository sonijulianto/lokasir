package com.lokasir.pos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.lokasir.pos.data.local.entity.OrderEntity
import com.lokasir.pos.data.local.entity.OrderItemEntity
import com.lokasir.pos.data.local.entity.OrderItemModifierEntity
import com.lokasir.pos.data.local.entity.OrderStatus
import com.lokasir.pos.data.local.entity.OrderWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAt DESC")
    fun observeOrdersByStatus(status: OrderStatus): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE status != 'HELD' ORDER BY createdAt DESC")
    fun observeCompletedOrders(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE shiftId = :shiftId AND status = 'PAID' ORDER BY createdAt DESC")
    fun observePaidOrdersForShift(shiftId: String): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE createdAt >= :startMillis AND createdAt <= :endMillis AND status = 'PAID' ORDER BY createdAt DESC")
    fun observePaidOrdersInRange(startMillis: Long, endMillis: Long): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderWithItems(orderId: String): OrderWithItems?

    @Query("SELECT COUNT(*) FROM orders WHERE createdAt >= :dayStartMillis")
    suspend fun countOrdersSince(dayStartMillis: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItemModifiers(modifiers: List<OrderItemModifierEntity>)

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: String)

    @Query("UPDATE orders SET status = 'VOIDED', voidReason = :reason, voidedByName = :voidedBy, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun voidOrder(orderId: String, reason: String, voidedBy: String, updatedAt: Long = System.currentTimeMillis())

    @Transaction
    suspend fun saveFullOrder(
        order: OrderEntity,
        items: List<OrderItemEntity>,
        modifiers: List<OrderItemModifierEntity>
    ) {
        insertOrder(order)
        insertOrderItems(items)
        insertOrderItemModifiers(modifiers)
    }
}
