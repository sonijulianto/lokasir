package com.lokasir.pos.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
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
import com.lokasir.pos.data.local.entity.CategoryEntity
import com.lokasir.pos.data.local.entity.ModifierGroupWithOptions
import com.lokasir.pos.data.local.entity.ProductEntity
import com.lokasir.pos.data.local.entity.ProductWithModifiers
import com.lokasir.pos.ui.theme.DangerRed
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainerStrong
import com.lokasir.pos.ui.theme.SkyMutedText
import com.lokasir.pos.ui.theme.SkyPrimary
import com.lokasir.pos.util.formatRupiah

@Composable
fun MenuManagementScreen(
    categories: List<CategoryEntity>,
    products: List<ProductWithModifiers>,
    modifierGroups: List<ModifierGroupWithOptions>,
    onSaveCategory: (String) -> Unit,
    onSaveProduct: (ProductEntity, List<String>) -> Unit,
    onToggleAvailability: (String, Boolean) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit
) {
    var editingProduct by remember { mutableStateOf<ProductWithModifiers?>(null) }
    var showAddProduct by remember { mutableStateOf(false) }
    var showAddCategory by remember { mutableStateOf(false) }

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
                Text("Kelola Menu & Stok", style = MaterialTheme.typography.headlineMedium)
                Text("Atur harga, status tersedia/habis, stok per-item, dan grup modifier", style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { showAddCategory = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Kategori")
                }
                Button(
                    onClick = { showAddProduct = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah Menu")
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(products, key = { it.product.id }) { item ->
                val p = item.product
                val catName = categories.firstOrNull { it.id == p.categoryId }?.name ?: "-"
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SkyContainerStrong)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                "$catName • ${formatRupiah(p.price)}" +
                                    if (p.trackStock) " • Stok: ${p.stockQty}" else "",
                                fontSize = 13.sp,
                                color = SkyMutedText
                            )
                            if (item.modifierGroups.isNotEmpty()) {
                                Text(
                                    "Modifier: ${item.modifierGroups.joinToString(", ") { it.group.name }}",
                                    fontSize = 12.sp,
                                    color = SkyPrimary
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (p.isAvailable) "Tersedia" else "Habis",
                                fontSize = 12.sp,
                                color = if (p.isAvailable) SkyPrimary else DangerRed
                            )
                            Spacer(Modifier.width(6.dp))
                            Switch(
                                checked = p.isAvailable,
                                onCheckedChange = { onToggleAvailability(p.id, it) }
                            )
                            IconButton(onClick = { editingProduct = item }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = SkyPrimary)
                            }
                            IconButton(onClick = { onDeleteProduct(p) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCategory) {
        var catName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCategory = false },
            containerColor = Color.White,
            title = { Text("Tambah Kategori Baru") },
            text = {
                OutlinedTextField(
                    value = catName,
                    onValueChange = { catName = it },
                    label = { Text("Nama Kategori") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (catName.isNotBlank()) {
                            onSaveCategory(catName)
                            showAddCategory = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddCategory = false }) { Text("Batal") } }
        )
    }

    if (showAddProduct || editingProduct != null) {
        ProductEditorDialog(
            initial = editingProduct,
            categories = categories,
            modifierGroups = modifierGroups,
            onDismiss = {
                showAddProduct = false
                editingProduct = null
            },
            onSave = { product, groupIds ->
                onSaveProduct(product, groupIds)
                showAddProduct = false
                editingProduct = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorDialog(
    initial: ProductWithModifiers?,
    categories: List<CategoryEntity>,
    modifierGroups: List<ModifierGroupWithOptions>,
    onDismiss: () -> Unit,
    onSave: (ProductEntity, List<String>) -> Unit
) {
    var name by remember { mutableStateOf(initial?.product?.name ?: "") }
    var desc by remember { mutableStateOf(initial?.product?.description ?: "") }
    var priceText by remember { mutableStateOf(initial?.product?.price?.toString() ?: "") }
    var selectedCatId by remember { mutableStateOf(initial?.product?.categoryId ?: categories.firstOrNull()?.id.orEmpty()) }
    var trackStock by remember { mutableStateOf(initial?.product?.trackStock ?: false) }
    var stockText by remember { mutableStateOf(initial?.product?.stockQty?.toString() ?: "10") }
    var selectedModGroups by remember {
        mutableStateOf(initial?.modifierGroups?.map { it.group.id }?.toSet() ?: emptySet())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(if (initial == null) "Tambah Menu Baru" else "Edit Menu") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Menu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Deskripsi singkat") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kategori", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text(cat.name) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = trackStock, onCheckedChange = { trackStock = it })
                    Text("Lacak stok per-item (misal Pastry / Botolan)")
                }
                if (trackStock) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { c -> c.isDigit() } },
                        label = { Text("Jumlah Stok Saat Ini") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("Grup Modifier Aktif", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    modifierGroups.forEach { mg ->
                        val checked = selectedModGroups.contains(mg.group.id)
                        FilterChip(
                            selected = checked,
                            onClick = {
                                selectedModGroups = if (checked) {
                                    selectedModGroups - mg.group.id
                                } else {
                                    selectedModGroups + mg.group.id
                                }
                            },
                            label = { Text(mg.group.name) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    if (name.isNotBlank() && selectedCatId.isNotBlank() && price > 0) {
                        val entity = (initial?.product ?: ProductEntity(
                            categoryId = selectedCatId,
                            name = name.trim(),
                            price = price
                        )).copy(
                            categoryId = selectedCatId,
                            name = name.trim(),
                            description = desc.trim(),
                            price = price,
                            trackStock = trackStock,
                            stockQty = if (trackStock) stockText.toIntOrNull() ?: 0 else 0
                        )
                        onSave(entity, selectedModGroups.toList())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
