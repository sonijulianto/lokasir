package com.lokasir.pos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: String = "default",
    val storeName: String = "Lokasir Coffee",
    val storeAddress: String = "Jl. Kopi Nusantara No. 12, Jakarta",
    val storePhone: String = "0812-3456-7890",
    val receiptHeader: String = "Selamat Menikmati Kopi Hari Ini!",
    val receiptFooter: String = "Terima kasih telah berkunjung ke Lokasir Coffee",
    val taxEnabled: Boolean = true,
    val taxRatePercent: Double = 10.0,
    val printerName: String = "",
    val printerAddress: String = "",
    val paperWidthMm: Int = 58,
    val autoPrintBaristaTicket: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)
