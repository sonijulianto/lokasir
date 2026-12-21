package com.lokasir.pos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lokasir.pos.data.local.entity.DiscountType
import com.lokasir.pos.data.local.entity.OrderWithItems
import com.lokasir.pos.data.local.entity.PaymentMethod
import com.lokasir.pos.data.local.entity.ProductWithModifiers
import com.lokasir.pos.domain.model.SelectedModifier
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainer
import com.lokasir.pos.ui.theme.SkyMutedText
import com.lokasir.pos.ui.theme.SkyNavy
import com.lokasir.pos.ui.theme.SkyPrimary
import com.lokasir.pos.ui.theme.SkyPrimaryDark
import com.lokasir.pos.ui.theme.SuccessGreen
import com.lokasir.pos.util.formatRupiah

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModifierPickerDialog(
    productWithModifiers: ProductWithModifiers,
    onDismiss: () -> Unit,
    onConfirm: (List<SelectedModifier>, Int, String) -> Unit
) {
    val sortedGroups = remember(productWithModifiers) {
        productWithModifiers.modifierGroups.sortedBy { it.group.sortOrder }
    }

    val selectedMap = remember(productWithModifiers) {
        mutableStateMapOf<String, List<SelectedModifier>>().apply {
            sortedGroups.forEach { g ->
                val defaults = g.options.filter { it.isDefault }.ifEmpty {
                    if (g.group.isRequired) g.options.take(1) else emptyList()
                }
                put(
                    g.group.id,
                    defaults.map { opt ->
                        SelectedModifier(g.group.id, g.group.name, opt.id, opt.name, opt.extraPrice)
                    }
                )
            }
        }
    }

    var quantity by remember { mutableIntStateOf(1) }
    var notes by remember { mutableStateOf("") }

    val allSelected = selectedMap.values.flatten()
    val unitTotal = productWithModifiers.product.price + allSelected.sumOf { it.extraPrice }
    val grandTotal = unitTotal * quantity

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column {
                Text(productWithModifiers.product.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    "Harga dasar ${formatRupiah(productWithModifiers.product.price)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                sortedGroups.forEach { groupWithOptions ->
                    val group = groupWithOptions.group
                    val current = selectedMap[group.id].orEmpty()
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(group.name, fontWeight = FontWeight.Bold, color = SkyNavy)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (group.isRequired) "Wajib pilih 1" else if (group.maxSelection > 1) "Opsional (bisa >1)" else "Opsional",
                                fontSize = 12.sp,
                                color = SkyMutedText
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            groupWithOptions.options.sortedBy { it.sortOrder }.forEach { opt ->
                                val isSelected = current.any { it.optionId == opt.id }
                                val label = if (opt.extraPrice > 0) {
                                    "${opt.name} (+${formatRupiah(opt.extraPrice)})"
                                } else {
                                    opt.name
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val mod = SelectedModifier(group.id, group.name, opt.id, opt.name, opt.extraPrice)
                                        if (group.maxSelection == 1) {
                                            if (isSelected && !group.isRequired) {
                                                selectedMap[group.id] = emptyList()
                                            } else {
                                                selectedMap[group.id] = listOf(mod)
                                            }
                                        } else {
                                            selectedMap[group.id] = if (isSelected) {
                                                current.filterNot { it.optionId == opt.id }
                                            } else {
                                                current + mod
                                            }
                                        }
                                    },
                                    label = { Text(label, fontSize = 13.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SkyPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = SkyBackground,
                                        labelColor = SkyNavy
                                    )
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan untuk barista (opsional)") },
                    placeholder = { Text("Contoh: pisah es, extra panas") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Jumlah", fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "Kurangi")
                        }
                        Text("$quantity", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        IconButton(onClick = { quantity++ }) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah", tint = SkyPrimary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(allSelected, quantity, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
            ) {
                Text("Tambah • ${formatRupiah(grandTotal)}", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun DiscountDialog(
    currentType: DiscountType,
    currentValue: Double,
    onDismiss: () -> Unit,
    onApply: (DiscountType, Double) -> Unit
) {
    var selectedType by remember { mutableStateOf(if (currentType == DiscountType.NONE) DiscountType.PERCENT else currentType) }
    var valueText by remember { mutableStateOf(if (currentValue > 0) currentValue.toLong().toString() else "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Atur Diskon Transaksi", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(DiscountType.PERCENT, DiscountType.FIXED).forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it.filter { c -> c.isDigit() } },
                    label = { Text(if (selectedType == DiscountType.PERCENT) "Persen (%)" else "Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = valueText.toDoubleOrNull() ?: 0.0
                    if (v <= 0.0) onApply(DiscountType.NONE, 0.0) else onApply(selectedType, v)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
            ) { Text("Terapkan") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onApply(DiscountType.NONE, 0.0) }) { Text("Hapus Diskon") }
                TextButton(onClick = onDismiss) { Text("Batal") }
            }
        }
    )
}

@Composable
fun CheckoutDialog(
    totalAmount: Long,
    onDismiss: () -> Unit,
    onConfirmPayment: (PaymentMethod, Long, String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var paidText by remember { mutableStateOf(totalAmount.toString()) }
    var referenceText by remember { mutableStateOf("") }

    val paidAmount = paidText.toLongOrNull() ?: 0L
    val change = (paidAmount - totalAmount).coerceAtLeast(0L)
    val canConfirm = selectedMethod != PaymentMethod.CASH || paidAmount >= totalAmount

    val quickAmounts = remember(totalAmount) {
        listOf(totalAmount, 20_000L, 50_000L, 100_000L, 200_000L)
            .filter { it >= totalAmount }
            .distinct()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column {
                Text("Pembayaran", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Total Tagihan: ${formatRupiah(totalAmount)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyPrimaryDark
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        val selected = selectedMethod == method
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) SkyPrimary else SkyContainer,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedMethod = method }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = method.label,
                                    color = if (selected) Color.White else SkyNavy,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                if (selectedMethod == PaymentMethod.CASH) {
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it.filter { c -> c.isDigit() } },
                        label = { Text("Uang Diterima (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        quickAmounts.take(4).forEach { nominal ->
                            OutlinedButton(
                                onClick = { paidText = nominal.toString() },
                                border = BorderStroke(1.dp, SkyPrimary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    if (nominal == totalAmount) "Uang Pas" else formatRupiah(nominal),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SkyBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kembalian", fontWeight = FontWeight.SemiBold)
                            Text(
                                formatRupiah(change),
                                fontWeight = FontWeight.ExtraBold,
                                color = SuccessGreen,
                                fontSize = 18.sp
                            )
                        }
                    }
                } else {
                    Text(
                        text = if (selectedMethod == PaymentMethod.QRIS) {
                            "Pastikan pembayaran QRIS sudah masuk ke rekening/notifikasi sebelum konfirmasi."
                        } else {
                            "Pastikan pembayaran Debit / Transfer berhasil di mesin EDC atau mutasi."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = referenceText,
                        onValueChange = { referenceText = it },
                        label = { Text("No. Referensi / Catatan (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalPaid = if (selectedMethod == PaymentMethod.CASH) paidAmount else totalAmount
                    onConfirmPayment(selectedMethod, finalPaid, referenceText.trim())
                },
                enabled = canConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
            ) {
                Text("Konfirmasi Lunas", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun ReceiptPreviewDialog(
    order: OrderWithItems,
    receiptText: String,
    onPrintCustomer: () -> Unit,
    onPrintBarista: () -> Unit,
    onShareDigital: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text("Struk ${order.order.orderNumber}", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .background(SkyBackground, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = receiptText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = SkyNavy
                    )
                }
                HorizontalDivider(color = SkyContainer)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPrintCustomer,
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Struk", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onPrintBarista,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Tiket Barista", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onShareDigital,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Selesai", fontWeight = FontWeight.Bold) }
        }
    )
}

@Composable
fun OpenShiftDialog(
    cashierName: String,
    onConfirm: (Long) -> Unit,
    onLogout: () -> Unit
) {
    var openingCashText by remember { mutableStateOf("200000") }

    AlertDialog(
        onDismissRequest = {},
        containerColor = Color.White,
        title = { Text("Buka Shift Kasir", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Halo $cashierName, masukkan jumlah uang modal awal di laci kasir untuk memulai shift.")
                OutlinedTextField(
                    value = openingCashText,
                    onValueChange = { openingCashText = it.filter { c -> c.isDigit() } },
                    label = { Text("Modal Awal Kas (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(openingCashText.toLongOrNull() ?: 0L) },
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
            ) {
                Text("Mulai Shift", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onLogout) { Text("Ganti Akun") }
        }
    )
}
