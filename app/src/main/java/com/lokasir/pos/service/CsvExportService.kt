package com.lokasir.pos.service

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.lokasir.pos.data.local.entity.OrderWithItems
import com.lokasir.pos.util.formatDateTime
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CsvExportService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun exportOrdersToCsvAndShare(orders: List<OrderWithItems>, label: String): Result<File> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val file = File(exportDir, "lokasir_laporan_${label}_$timestamp.csv")

            val sb = StringBuilder()
            sb.appendLine("No Order,Tanggal,Kasir,Tipe,Pelanggan,Status,Subtotal,Diskon,Pajak,Total,Metode Bayar,Item")
            orders.forEach { orderWithItems ->
                val o = orderWithItems.order
                val itemsSummary = orderWithItems.items.joinToString(" | ") {
                    "${it.item.quantity}x ${it.item.productName}"
                }.replace(",", ";")
                sb.appendLine(
                    listOf(
                        o.orderNumber,
                        formatDateTime(o.createdAt),
                        o.cashierName,
                        o.orderType.label,
                        o.customerName.ifBlank { "-" },
                        o.status.label,
                        o.subtotal,
                        o.discountAmount,
                        o.taxAmount,
                        o.totalAmount,
                        o.paymentMethod.label,
                        itemsSummary
                    ).joinToString(",") { "\"${it.toString().replace("\"", "\"\"")}\"" }
                )
            }
            file.writeText(sb.toString())

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Ekspor Laporan CSV Lokasir").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
