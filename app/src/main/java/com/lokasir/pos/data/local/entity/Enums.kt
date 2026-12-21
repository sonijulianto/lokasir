package com.lokasir.pos.data.local.entity

enum class UserRole(val label: String) {
    OWNER("Owner"),
    CASHIER("Kasir")
}

enum class OrderType(val label: String) {
    DINE_IN("Dine-in"),
    TAKEAWAY("Takeaway")
}

enum class OrderStatus(val label: String) {
    HELD("Diparkir"),
    PAID("Lunas"),
    VOIDED("Dibatalkan")
}

enum class PaymentMethod(val label: String) {
    CASH("Tunai"),
    QRIS("QRIS"),
    DEBIT_TRANSFER("Debit / Transfer")
}

enum class DiscountType(val label: String) {
    NONE("Tanpa Diskon"),
    PERCENT("Persen (%)"),
    FIXED("Nominal (Rp)")
}

enum class ShiftStatus(val label: String) {
    OPEN("Aktif"),
    CLOSED("Selesai")
}

enum class CashMovementType(val label: String) {
    CASH_IN("Kas Masuk"),
    CASH_OUT("Kas Keluar")
}

enum class SyncStatus {
    PENDING,
    SYNCED
}
