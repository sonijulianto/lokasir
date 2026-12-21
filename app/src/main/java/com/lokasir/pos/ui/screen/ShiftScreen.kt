package com.lokasir.pos.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lokasir.pos.data.local.entity.CashMovementEntity
import com.lokasir.pos.data.local.entity.CashMovementType
import com.lokasir.pos.data.local.entity.OrderWithItems
import com.lokasir.pos.data.local.entity.PaymentMethod
import com.lokasir.pos.data.local.entity.ShiftEntity
import com.lokasir.pos.data.local.entity.ShiftStatus
import com.lokasir.pos.ui.theme.DangerRed
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainer
import com.lokasir.pos.ui.theme.SkyContainerStrong
import com.lokasir.pos.ui.theme.SkyMutedText
import com.lokasir.pos.ui.theme.SkyPrimary
import com.lokasir.pos.ui.theme.SkyPrimaryDark
import com.lokasir.pos.ui.theme.SuccessGreen
import com.lokasir.pos.util.formatDateTime
import com.lokasir.pos.util.formatRupiah

@Composable
fun ShiftScreen(
    activeShift: ShiftEntity?,
    movements: List<CashMovementEntity>,
    shiftOrders: List<OrderWithItems>,
    allShifts: List<ShiftEntity>,
    onAddCashMovement: (CashMovementType, Long, String) -> Unit,
    onCloseShift: (Long, String) -> Unit
) {
    var showMovementDialog by remember { mutableStateOf(false) }
    var showCloseDialog by remember { mutableStateOf(false) }

    val cashSales = shiftOrders.filter { it.order.paymentMethod == PaymentMethod.CASH }.sumOf { it.order.totalAmount }
    val nonCashSales = shiftOrders.filter { it.order.paymentMethod != PaymentMethod.CASH }.sumOf { it.order.totalAmount }
    val cashIn = movements.filter { it.type == CashMovementType.CASH_IN }.sumOf { it.amount }
    val cashOut = movements.filter { it.type == CashMovementType.CASH_OUT }.sumOf { it.amount }
    val expectedCash = (activeShift?.openingCash ?: 0L) + cashSales + cashIn - cashOut

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBackground)
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left: Active Shift Summary & Cash Movements
        Column(
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Manajemen Shift Kasir", style = MaterialTheme.typography.headlineMedium)

            if (activeShift != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SkyContainerStrong)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Shift Aktif • ${activeShift.openedByName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Dibuka ${formatDateTime(activeShift.openedAt)}", fontSize = 12.sp, color = SkyMutedText)
                        }
                        HorizontalDivider(color = SkyContainer)
                        ShiftStatRow("Modal Awal Kas", formatRupiah(activeShift.openingCash))
                        ShiftStatRow("Penjualan Tunai (${shiftOrders.count { it.order.paymentMethod == PaymentMethod.CASH }}x)", formatRupiah(cashSales))
                        ShiftStatRow("Penjualan Non-Tunai (QRIS/Debit)", formatRupiah(nonCashSales))
                        ShiftStatRow("Kas Masuk", "+${formatRupiah(cashIn)}", SuccessGreen)
                        ShiftStatRow("Kas Keluar", "-${formatRupiah(cashOut)}", DangerRed)
                        HorizontalDivider(color = SkyContainer)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SkyContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Ekspektasi Kas di Laci", fontWeight = FontWeight.Bold)
                                Text(formatRupiah(expectedCash), fontWeight = FontWeight.ExtraBold, color = SkyPrimaryDark, fontSize = 18.sp)
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { showMovementDialog = true },
                                modifier = Modifier.weight(1f)
                            ) { Text("Catat Kas Masuk / Keluar") }

                            Button(
                                onClick = { showCloseDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                                modifier = Modifier.weight(1f)
                            ) { Text("Tutup Shift") }
                        }
                    }
                }

                Text("Mutasi Kas Shift Ini", style = MaterialTheme.typography.titleMedium)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(movements, key = { it.id }) { m ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${m.type.label} — ${m.reason}", fontWeight = FontWeight.SemiBold)
                                    Text("${formatDateTime(m.createdAt)} • ${m.createdByName}", fontSize = 12.sp, color = SkyMutedText)
                                }
                                Text(
                                    text = (if (m.type == CashMovementType.CASH_IN) "+" else "-") + formatRupiah(m.amount),
                                    fontWeight = FontWeight.Bold,
                                    color = if (m.type == CashMovementType.CASH_IN) SuccessGreen else DangerRed
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right: Closed Shifts History
        Column(
            modifier = Modifier
                .weight(0.45f)
                .fillMaxHeight()
        ) {
            Text("Riwayat Shift", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(allShifts.filter { it.status == ShiftStatus.CLOSED }, key = { it.id }) { s ->
                    val diff = s.cashDifference ?: 0L
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SkyContainerStrong)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${s.openedByName} → ${s.closedByName ?: "-"}", fontWeight = FontWeight.Bold)
                            Text("Buka: ${formatDateTime(s.openedAt)}", fontSize = 12.sp, color = SkyMutedText)
                            s.closedAt?.let { Text("Tutup: ${formatDateTime(it)}", fontSize = 12.sp, color = SkyMutedText) }
                            HorizontalDivider(color = SkyContainer, modifier = Modifier.padding(vertical = 4.dp))
                            ShiftStatRow("Ekspektasi Kas", formatRupiah(s.expectedCash))
                            ShiftStatRow("Kas Fisik", formatRupiah(s.actualCash ?: 0L))
                            ShiftStatRow(
                                "Selisih",
                                (if (diff > 0) "+" else "") + formatRupiah(diff),
                                if (diff == 0L) SuccessGreen else DangerRed
                            )
                            if (s.notes.isNotBlank()) {
                                Text("Catatan: ${s.notes}", fontSize = 12.sp, color = SkyMutedText)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMovementDialog) {
        var type by remember { mutableStateOf(CashMovementType.CASH_OUT) }
        var amountText by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showMovementDialog = false },
            containerColor = Color.White,
            title = { Text("Catat Mutasi Kas") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CashMovementType.entries.forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = { type = t },
                                label = { Text(t.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Nominal (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Keterangan") },
                        placeholder = { Text("Contoh: beli es batu / tambah uang receh") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (amt > 0) {
                            onAddCashMovement(type, amt, reason.ifBlank { type.label })
                            showMovementDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showMovementDialog = false }) { Text("Batal") } }
        )
    }

    if (showCloseDialog) {
        var actualText by remember { mutableStateOf(expectedCash.toString()) }
        var notes by remember { mutableStateOf("") }
        val actual = actualText.toLongOrNull() ?: 0L
        val diff = actual - expectedCash

        AlertDialog(
            onDismissRequest = { showCloseDialog = false },
            containerColor = Color.White,
            title = { Text("Tutup Shift & Rekonsiliasi Kas") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ekspektasi Kas Sistem: ${formatRupiah(expectedCash)}", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = actualText,
                        onValueChange = { actualText = it.filter { c -> c.isDigit() } },
                        label = { Text("Uang Fisik di Laci (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Selisih: ${(if (diff > 0) "+" else "")}${formatRupiah(diff)}",
                        fontWeight = FontWeight.Bold,
                        color = if (diff == 0L) SuccessGreen else DangerRed
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Catatan Tutup Shift (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCloseShift(actual, notes.trim())
                        showCloseDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                ) { Text("Konfirmasi Tutup Shift") }
            },
            dismissButton = { TextButton(onClick = { showCloseDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun ShiftStatRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
