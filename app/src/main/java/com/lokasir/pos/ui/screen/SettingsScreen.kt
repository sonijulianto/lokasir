package com.lokasir.pos.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.lokasir.pos.data.local.entity.StoreSettingsEntity
import com.lokasir.pos.data.local.entity.UserEntity
import com.lokasir.pos.data.local.entity.UserRole
import com.lokasir.pos.service.PairedPrinterDevice
import com.lokasir.pos.ui.theme.DangerRed
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainer
import com.lokasir.pos.ui.theme.SkyContainerStrong
import com.lokasir.pos.ui.theme.SkyMutedText
import com.lokasir.pos.ui.theme.SkyPrimary

@Composable
fun SettingsScreen(
    settings: StoreSettingsEntity,
    users: List<UserEntity>,
    onSaveSettings: (StoreSettingsEntity) -> Unit,
    onLoadPairedPrinters: () -> List<PairedPrinterDevice>,
    onSaveStaff: (UserEntity) -> Unit,
    onDeleteStaff: (UserEntity) -> Unit
) {
    var storeName by remember(settings) { mutableStateOf(settings.storeName) }
    var storeAddress by remember(settings) { mutableStateOf(settings.storeAddress) }
    var storePhone by remember(settings) { mutableStateOf(settings.storePhone) }
    var receiptFooter by remember(settings) { mutableStateOf(settings.receiptFooter) }
    var taxEnabled by remember(settings) { mutableStateOf(settings.taxEnabled) }
    var taxRateText by remember(settings) { mutableStateOf(settings.taxRatePercent.toInt().toString()) }
    var printerName by remember(settings) { mutableStateOf(settings.printerName) }
    var printerAddress by remember(settings) { mutableStateOf(settings.printerAddress) }
    var paperWidth by remember(settings) { mutableIntStateOf(settings.paperWidthMm) }
    var autoBarista by remember(settings) { mutableStateOf(settings.autoPrintBaristaTicket) }

    var showPrinterPicker by remember { mutableStateOf(false) }
    var pairedPrinters by remember { mutableStateOf<List<PairedPrinterDevice>>(emptyList()) }
    var showAddStaff by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBackground)
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left: Store, Tax & Printer settings
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, SkyContainerStrong),
            modifier = Modifier.weight(0.58f)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Pengaturan Toko, Pajak & Printer", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Nama Coffee Shop") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = storeAddress,
                    onValueChange = { storeAddress = it },
                    label = { Text("Alamat") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = storePhone,
                    onValueChange = { storePhone = it },
                    label = { Text("No. Telepon / WhatsApp") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = receiptFooter,
                    onValueChange = { receiptFooter = it },
                    label = { Text("Pesan Footer Struk") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = SkyContainer)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Aktifkan Pajak (PB1 / PPN)", fontWeight = FontWeight.SemiBold)
                    Switch(checked = taxEnabled, onCheckedChange = { taxEnabled = it })
                }
                if (taxEnabled) {
                    OutlinedTextField(
                        value = taxRateText,
                        onValueChange = { taxRateText = it.filter { c -> c.isDigit() } },
                        label = { Text("Tarif Pajak (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(180.dp)
                    )
                }

                HorizontalDivider(color = SkyContainer)

                Text("Printer Thermal Bluetooth (ESC/POS)", fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(printerName.ifBlank { "Belum ada printer dipilih" }, fontWeight = FontWeight.SemiBold)
                        if (printerAddress.isNotBlank()) {
                            Text(printerAddress, fontSize = 12.sp, color = SkyMutedText)
                        }
                    }
                    OutlinedButton(onClick = {
                        pairedPrinters = onLoadPairedPrinters()
                        showPrinterPicker = true
                    }) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Pilih Printer")
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ukuran Kertas:", fontSize = 13.sp)
                    listOf(58, 80).forEach { mm ->
                        FilterChip(
                            selected = paperWidth == mm,
                            onClick = { paperWidth = mm },
                            label = { Text("${mm}mm") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cetak otomatis Tiket Barista setelah bayar")
                    Switch(checked = autoBarista, onCheckedChange = { autoBarista = it })
                }

                Button(
                    onClick = {
                        onSaveSettings(
                            settings.copy(
                                storeName = storeName.trim(),
                                storeAddress = storeAddress.trim(),
                                storePhone = storePhone.trim(),
                                receiptFooter = receiptFooter.trim(),
                                taxEnabled = taxEnabled,
                                taxRatePercent = taxRateText.toDoubleOrNull() ?: 10.0,
                                printerName = printerName,
                                printerAddress = printerAddress,
                                paperWidthMm = paperWidth,
                                autoPrintBaristaTicket = autoBarista
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Simpan Pengaturan", fontWeight = FontWeight.Bold) }
            }
        }

        // Right: Staff & PIN Management
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, SkyContainerStrong),
            modifier = Modifier.weight(0.42f)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Akun Staff & PIN", style = MaterialTheme.typography.titleLarge)
                    Button(
                        onClick = { showAddStaff = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah")
                    }
                }
                HorizontalDivider(color = SkyContainer)

                users.forEach { user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SkyBackground, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(user.name, fontWeight = FontWeight.Bold)
                            Text("${user.role.label} • PIN: ${user.pin}", fontSize = 12.sp, color = SkyMutedText)
                        }
                        if (users.size > 1) {
                            IconButton(onClick = { onDeleteStaff(user) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPrinterPicker) {
        AlertDialog(
            onDismissRequest = { showPrinterPicker = false },
            containerColor = Color.White,
            title = { Text("Pilih Printer Bluetooth Terpasang") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pairedPrinters.isEmpty()) {
                        Text(
                            "Tidak ditemukan perangkat Bluetooth terpasang. Pastikan izin Bluetooth aktif dan printer sudah di-pair di Pengaturan Android.",
                            color = SkyMutedText
                        )
                    } else {
                        pairedPrinters.forEach { dev ->
                            OutlinedButton(
                                onClick = {
                                    printerName = dev.name
                                    printerAddress = dev.address
                                    showPrinterPicker = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${dev.name} (${dev.address})")
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPrinterPicker = false }) { Text("Tutup") } }
        )
    }

    if (showAddStaff) {
        var name by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(UserRole.CASHIER) }

        AlertDialog(
            onDismissRequest = { showAddStaff = false },
            containerColor = Color.White,
            title = { Text("Tambah Staff Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Staff") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("PIN (4 digit)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserRole.entries.forEach { r ->
                            FilterChip(
                                selected = role == r,
                                onClick = { role = r },
                                label = { Text(r.label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && pin.length == 4) {
                            onSaveStaff(UserEntity(name = name.trim(), pin = pin, role = role))
                            showAddStaff = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddStaff = false }) { Text("Batal") } }
        )
    }
}
