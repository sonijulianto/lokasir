package com.lokasir.pos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val orderNumber: String,
    val shiftId: String,
    val cashierName: String,
    val customerName: String = "",
    val tableNumber: String = "",
    val orderType: OrderType = OrderType.DINE_IN,
    val status: OrderStatus = OrderStatus.PAID,
    val subtotal: Long,
    val discountType: DiscountType = DiscountType.NONE,
    val discountValue: Double = 0.0,
    val discountAmount: Long = 0L,
    val taxRate: Double = 0.0,
    val taxAmount: Long = 0L,
    val totalAmount: Long,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val paidAmount: Long = 0L,
    val changeAmount: Long = 0L,
    val paymentReference: String = "",
    val voidReason: String = "",
    val voidedByName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderId")]
)
data class OrderItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val orderId: String,
    val productId: String,
    val productName: String,
    val unitPrice: Long,
    val quantity: Int,
    val modifiersExtraPrice: Long = 0L,
    val lineTotal: Long,
    val notes: String = ""
)

@Entity(
    tableName = "order_item_modifiers",
    foreignKeys = [
        ForeignKey(
            entity = OrderItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderItemId")]
)
data class OrderItemModifierEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val orderItemId: String,
    val groupName: String,
    val optionName: String,
    val extraPrice: Long = 0L
)
