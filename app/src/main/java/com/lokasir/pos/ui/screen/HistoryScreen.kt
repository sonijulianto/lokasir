package com.lokasir.pos.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lokasir.pos.data.local.entity.OrderStatus
import com.lokasir.pos.data.local.entity.OrderWithItems
import com.lokasir.pos.ui.theme.DangerRed
import com.lokasir.pos.ui.theme.DangerRedBg
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainerStrong
import com.lokasir.pos.ui.theme.SkyMutedText
import com.lokasir.pos.ui.theme.SkyPrimary
import com.lokasir.pos.ui.theme.SuccessGreen
import com.lokasir.pos.ui.theme.SuccessGreenBg
import com.lokasir.pos.util.formatDateTime
import com.lokasir.pos.util.formatRupiah

@Composable
fun HistoryScreen(
    orders: List<OrderWithItems>,
    onOpenReceipt: (OrderWithItems) -> Unit,
    onVoidOrder: (OrderWithItems, String, String, (Boolean, String) -> Unit) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var voidTarget by remember { mutableStateOf<OrderWithItems?>(null) }

    val filtered = remember(orders, search) {
        if (search.isBlank()) orders
        else orders.filter {
            it.order.orderNumber.contains(search, ignoreCase = true) ||
                it.order.customerName.contains(search, ignoreCase = true) ||
                it.order.cashierName.contains(search, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBackground)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Riwayat Transaksi", style = MaterialTheme.typography.headlineMedium)
                Text("Cetak ulang struk atau batalkan (Void) dengan otorisasi PIN Owner", style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari no. order / pelanggan") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SkyPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.width(300.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada transaksi tersimpan", color = SkyMutedText)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtered, key = { it.order.id }) { orderWithItems ->
                    val o = orderWithItems.order
                    val isVoided = o.status == OrderStatus.VOIDED
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SkyContainerStrong)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(o.orderNumber, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isVoided) DangerRedBg else SuccessGreenBg
                                    ) {
                                        Text(
                                            o.status.label,
                                            color = if (isVoided) DangerRed else SuccessGreen,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "${o.orderType.label} • ${o.paymentMethod.label}",
                                        fontSize = 12.sp,
                                        color = SkyMutedText
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${formatDateTime(o.createdAt)} • Kasir: ${o.cashierName}" +
                                        if (o.customerName.isNotBlank()) " • Plgn: ${o.customerName}" else "",
                                    fontSize = 13.sp,
                                    color = SkyMutedText
                                )
                                Text(
                                    orderWithItems.items.joinToString(", ") { "${it.item.quantity}x ${it.item.productName}" },
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                                if (isVoided && o.voidReason.isNotBlank()) {
                                    Text(
                                        "Alasan Void: ${o.voidReason} (oleh ${o.voidedByName})",
                                        fontSize = 12.sp,
                                        color = DangerRed
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    formatRupiah(o.totalAmount),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = if (isVoided) SkyMutedText else SkyPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onOpenReceipt(orderWithItems) }) {
                                        Icon(Icons.Default.ReceiptLong, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Struk")
                                    }
                                    if (!isVoided) {
                                        OutlinedButton(
                                            onClick = { voidTarget = orderWithItems },
                                            border = BorderStroke(1.dp, DangerRed)
                                        ) {
                                            Icon(Icons.Default.Block, contentDescription = null, tint = DangerRed)
                                            Spacer(Modifier.width(4.dp))
                                            Text("Void", color = DangerRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    voidTarget?.let { target ->
        var ownerPin by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { voidTarget = null },
            containerColor = Color.White,
            title = { Text("Void Transaksi ${target.order.orderNumber}", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Masukkan PIN Owner untuk membatalkan transaksi ini dan mengembalikan stok item.")
                    OutlinedTextField(
                        value = ownerPin,
                        onValueChange = { ownerPin = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("PIN Owner") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Alasan Pembatalan") },
                        placeholder = { Text("Contoh: salah input pesanan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let { Text(it, color = DangerRed, fontSize = 13.sp) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onVoidOrder(target, ownerPin, reason) { ok, msg ->
                            if (ok) voidTarget = null else error = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("Konfirmasi Void") }
            },
            dismissButton = {
                TextButton(onClick = { voidTarget = null }) { Text("Batal") }
            }
        )
    }
}
