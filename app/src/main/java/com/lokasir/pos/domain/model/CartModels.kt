package com.lokasir.pos.domain.model

import com.lokasir.pos.data.local.entity.DiscountType
import com.lokasir.pos.data.local.entity.PaymentMethod
import java.util.UUID

data class SelectedModifier(
    val groupId: String,
    val groupName: String,
    val optionId: String,
    val optionName: String,
    val extraPrice: Long
)

data class CartItem(
    val cartItemId: String = UUID.randomUUID().toString(),
    val productId: String,
    val productName: String,
    val unitPrice: Long,
    val quantity: Int = 1,
    val modifiers: List<SelectedModifier> = emptyList(),
    val notes: String = ""
) {
    val modifiersExtraPrice: Long get() = modifiers.sumOf { it.extraPrice }
    val singleItemTotal: Long get() = unitPrice + modifiersExtraPrice
    val lineTotal: Long get() = singleItemTotal * quantity
}

data class CartTotals(
    val subtotal: Long,
    val discountAmount: Long,
    val taxAmount: Long,
    val totalAmount: Long
) {
    companion object {
        fun calculate(
            items: List<CartItem>,
            discountType: DiscountType,
            discountValue: Double,
            taxEnabled: Boolean,
            taxRatePercent: Double
        ): CartTotals {
            val subtotal = items.sumOf { it.lineTotal }
            val discountAmount = when (discountType) {
                DiscountType.NONE -> 0L
                DiscountType.PERCENT -> (subtotal * (discountValue.coerceIn(0.0, 100.0) / 100.0)).toLong()
                DiscountType.FIXED -> discountValue.toLong().coerceIn(0L, subtotal)
            }
            val taxable = (subtotal - discountAmount).coerceAtLeast(0L)
            val taxAmount = if (taxEnabled && taxRatePercent > 0) {
                (taxable * (taxRatePercent / 100.0)).toLong()
            } else {
                0L
            }
            val total = taxable + taxAmount
            return CartTotals(
                subtotal = subtotal,
                discountAmount = discountAmount,
                taxAmount = taxAmount,
                totalAmount = total
            )
        }
    }
}

data class TopProductStat(
    val productName: String,
    val qtySold: Int,
    val revenue: Long
)

data class SalesReportSummary(
    val totalOrders: Int = 0,
    val grossSales: Long = 0L,
    val totalDiscount: Long = 0L,
    val totalTax: Long = 0L,
    val netSales: Long = 0L,
    val byPaymentMethod: Map<PaymentMethod, Long> = emptyMap(),
    val topProducts: List<TopProductStat> = emptyList()
)
