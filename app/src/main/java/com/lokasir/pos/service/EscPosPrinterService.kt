package com.lokasir.pos.service

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import com.lokasir.pos.data.local.entity.OrderWithItems
import com.lokasir.pos.data.local.entity.PaymentMethod
import com.lokasir.pos.data.local.entity.StoreSettingsEntity
import com.lokasir.pos.util.formatDateTime
import com.lokasir.pos.util.formatRupiah
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class PairedPrinterDevice(
    val name: String,
    val address: String
)

@Singleton
class EscPosPrinterService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private fun bluetoothAdapter(): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<PairedPrinterDevice> {
        return try {
            bluetoothAdapter()?.bondedDevices?.map { device: BluetoothDevice ->
                PairedPrinterDevice(
                    name = device.name ?: "Printer Tanpa Nama",
                    address = device.address
                )
            }?.sortedBy { it.name } ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    fun buildCustomerReceiptText(orderWithItems: OrderWithItems, settings: StoreSettingsEntity): String {
        val width = if (settings.paperWidthMm >= 80) 46 else 32
        val divider = "-".repeat(width)
        val order = orderWithItems.order
        val sb = StringBuilder()

        sb.appendLine(centerText(settings.storeName.uppercase(), width))
        if (settings.storeAddress.isNotBlank()) sb.appendLine(centerText(settings.storeAddress, width))
        if (settings.storePhone.isNotBlank()) sb.appendLine(centerText(settings.storePhone, width))
        if (settings.receiptHeader.isNotBlank()) sb.appendLine(centerText(settings.receiptHeader, width))
        sb.appendLine(divider)
        sb.appendLine(twoColumn("No: ${order.orderNumber}", order.orderType.label, width))
        sb.appendLine("Tgl  : ${formatDateTime(order.createdAt)}")
        sb.appendLine("Kasir: ${order.cashierName}")
        if (order.customerName.isNotBlank()) {
            val tablePart = if (order.tableNumber.isNotBlank()) " (Meja ${order.tableNumber})" else ""
            sb.appendLine("Plgn : ${order.customerName}$tablePart")
        }
        sb.appendLine(divider)

        orderWithItems.items.forEach { itemWithMods ->
            val item = itemWithMods.item
            sb.appendLine("${item.quantity}x ${item.productName}")
            if (itemWithMods.modifiers.isNotEmpty()) {
                val modText = itemWithMods.modifiers.joinToString(", ") { it.optionName }
                sb.appendLine("   $modText")
            }
            if (item.notes.isNotBlank()) {
                sb.appendLine("   *${item.notes}")
            }
            sb.appendLine(twoColumn("   @${formatRupiah(item.unitPrice + item.modifiersExtraPrice)}", formatRupiah(item.lineTotal), width))
        }

        sb.appendLine(divider)
        sb.appendLine(twoColumn("Subtotal", formatRupiah(order.subtotal), width))
        if (order.discountAmount > 0) {
            sb.appendLine(twoColumn("Diskon", "-${formatRupiah(order.discountAmount)}", width))
        }
        if (order.taxAmount > 0) {
            sb.appendLine(twoColumn("Pajak (${order.taxRate.toInt()}%)", formatRupiah(order.taxAmount), width))
        }
        sb.appendLine(twoColumn("TOTAL", formatRupiah(order.totalAmount), width))
        sb.appendLine(divider)
        sb.appendLine(twoColumn("Bayar (${order.paymentMethod.label})", formatRupiah(order.paidAmount), width))
        if (order.paymentMethod == PaymentMethod.CASH) {
            sb.appendLine(twoColumn("Kembali", formatRupiah(order.changeAmount), width))
        } else if (order.paymentReference.isNotBlank()) {
            sb.appendLine("Ref: ${order.paymentReference}")
        }
        sb.appendLine(divider)
        if (settings.receiptFooter.isNotBlank()) {
            sb.appendLine(centerText(settings.receiptFooter, width))
        }
        return sb.toString()
    }

    fun buildBaristaTicketText(orderWithItems: OrderWithItems, settings: StoreSettingsEntity): String {
        val width = if (settings.paperWidthMm >= 80) 46 else 32
        val divider = "=".repeat(width)
        val order = orderWithItems.order
        val sb = StringBuilder()

        sb.appendLine(centerText("*** TIKET BARISTA ***", width))
        sb.appendLine(divider)
        sb.appendLine(twoColumn(order.orderNumber, order.orderType.label.uppercase(), width))
        if (order.customerName.isNotBlank()) {
            val tablePart = if (order.tableNumber.isNotBlank()) " / Meja ${order.tableNumber}" else ""
            sb.appendLine("Nama: ${order.customerName}$tablePart")
        }
        sb.appendLine("Jam : ${formatDateTime(order.createdAt)}")
        sb.appendLine(divider)

        orderWithItems.items.forEach { itemWithMods ->
            val item = itemWithMods.item
            sb.appendLine("[${item.quantity}x] ${item.productName}")
            itemWithMods.modifiers.forEach { mod ->
                sb.appendLine("  - ${mod.groupName}: ${mod.optionName}")
            }
            if (item.notes.isNotBlank()) {
                sb.appendLine("  NOTE: ${item.notes}")
            }
        }
        sb.appendLine(divider)
        return sb.toString()
    }

    @SuppressLint("MissingPermission")
    suspend fun printText(address: String, text: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (address.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Printer Bluetooth belum dipilih di Pengaturan"))
        }
        try {
            val adapter = bluetoothAdapter()
                ?: return@withContext Result.failure(IllegalStateException("Perangkat tidak mendukung Bluetooth"))
            val device = adapter.getRemoteDevice(address)
            val socket = device.createRfcommSocketToServiceRecord(sppUuid)
            adapter.cancelDiscovery()
            socket.connect()

            val payload = ByteArrayOutputStream().apply {
                write(byteArrayOf(0x1B, 0x40)) // ESC @ initialize
                write(text.toByteArray(Charsets.UTF_8))
                write("\n\n\n".toByteArray(Charsets.UTF_8))
                write(byteArrayOf(0x1D, 0x56, 0x41, 0x10)) // GS V cut
            }.toByteArray()

            socket.outputStream.use { out ->
                out.write(payload)
                out.flush()
            }
            socket.close()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareReceiptText(text: String, title: String = "Bagikan Struk Lokasir") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun centerText(text: String, width: Int): String {
        if (text.length >= width) return text
        val pad = (width - text.length) / 2
        return " ".repeat(pad) + text
    }

    private fun twoColumn(left: String, right: String, width: Int): String {
        val space = (width - left.length - right.length).coerceAtLeast(1)
        return left + " ".repeat(space) + right
    }
}
