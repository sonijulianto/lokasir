package com.lokasir.pos.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lokasir.pos.data.local.entity.CategoryEntity
import com.lokasir.pos.data.local.entity.DiscountType
import com.lokasir.pos.data.local.entity.OrderType
import com.lokasir.pos.data.local.entity.PaymentMethod
import com.lokasir.pos.data.local.entity.ProductWithModifiers
import com.lokasir.pos.data.local.entity.StoreSettingsEntity
import com.lokasir.pos.domain.model.CartItem
import com.lokasir.pos.domain.model.CartTotals
import com.lokasir.pos.domain.model.SelectedModifier
import com.lokasir.pos.ui.CartState
import com.lokasir.pos.ui.components.CheckoutDialog
import com.lokasir.pos.ui.components.DiscountDialog
import com.lokasir.pos.ui.components.ModifierPickerDialog
import com.lokasir.pos.ui.theme.DangerRed
import com.lokasir.pos.ui.theme.DangerRedBg
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainer
import com.lokasir.pos.ui.theme.SkyContainerStrong
import com.lokasir.pos.ui.theme.SkyMutedText
import com.lokasir.pos.ui.theme.SkyNavy
import com.lokasir.pos.ui.theme.SkyOutline
import com.lokasir.pos.ui.theme.SkyPrimary
import com.lokasir.pos.ui.theme.SkyPrimaryDark
import com.lokasir.pos.ui.theme.SuccessGreen
import com.lokasir.pos.ui.theme.SuccessGreenBg
import com.lokasir.pos.util.formatRupiah

@Composable
fun PosScreen(
    categories: List<CategoryEntity>,
    products: List<ProductWithModifiers>,
    cart: CartState,
    totals: CartTotals,
    settings: StoreSettingsEntity,
    onSetOrderType: (OrderType) -> Unit,
    onSetCustomerInfo: (String, String) -> Unit,
    onAddToCart: (ProductWithModifiers, List<SelectedModifier>, Int, String) -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onClearCart: () -> Unit,
    onSetDiscount: (DiscountType, Double) -> Unit,
    onHoldOrder: () -> Unit,
    onCheckout: (PaymentMethod, Long, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var activeModifierProduct by remember { mutableStateOf<ProductWithModifiers?>(null) }
    var showDiscountDialog by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, selectedCategoryId, searchQuery) {
        products.filter { item ->
            val matchCat = selectedCategoryId == null || item.product.categoryId == selectedCategoryId
            val matchQuery = searchQuery.isBlank() ||
                item.product.name.contains(searchQuery, ignoreCase = true) ||
                item.product.description.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBackground)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // LEFT: Catalog (63%)
        Column(
            modifier = Modifier
                .weight(0.63f)
                .fillMaxHeight()
        ) {
            // Search & Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari kopi, non-coffee, pastry...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SkyPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = SkyPrimary,
                        unfocusedBorderColor = SkyContainerStrong
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        label = { Text("Semua (${products.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SkyPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = SkyNavy
                        )
                    )
                }
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategoryId == category.id,
                        onClick = { selectedCategoryId = category.id },
                        label = { Text(category.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SkyPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = SkyNavy
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Product Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 175.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredProducts, key = { it.product.id }) { productWithMods ->
                    ProductGridCard(
                        item = productWithMods,
                        onClick = {
                            if (!productWithMods.product.isAvailable) return@ProductGridCard
                            if (productWithMods.modifierGroups.isNotEmpty()) {
                                activeModifierProduct = productWithMods
                            } else {
                                onAddToCart(productWithMods, emptyList(), 1, "")
                            }
                        }
                    )
                }
            }
        }

        // RIGHT: Cart Panel (37%)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .weight(0.37f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header + Clear
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = SkyPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (cart.activeHeldOrderId != null) "Pesanan Parkir" else "Keranjang",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    if (cart.items.isNotEmpty()) {
                        IconButton(onClick = onClearCart) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Kosongkan", tint = DangerRed)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Order Type Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OrderType.entries.forEach { type ->
                        val selected = cart.orderType == type
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) SkyPrimary else SkyContainer,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSetOrderType(type) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type.label,
                                    color = if (selected) Color.White else SkyNavy,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Customer & Table inputs
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cart.customerName,
                        onValueChange = { onSetCustomerInfo(it, cart.tableNumber) },
                        placeholder = { Text("Nama pelanggan", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.4f)
                    )
                    if (cart.orderType == OrderType.DINE_IN) {
                        OutlinedTextField(
                            value = cart.tableNumber,
                            onValueChange = { onSetCustomerInfo(cart.customerName, it) },
                            placeholder = { Text("Meja", fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = SkyContainer)

                // Cart Items List
                if (cart.items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Belum ada pesanan", fontWeight = FontWeight.SemiBold, color = SkyMutedText)
                            Spacer(Modifier.height(4.dp))
                            Text("Pilih menu di sisi kiri untuk mulai", fontSize = 12.sp, color = SkyMutedText)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(cart.items, key = { it.cartItemId }) { item ->
                            CartItemRow(
                                item = item,
                                onDecrease = { onUpdateQty(item.cartItemId, -1) },
                                onIncrease = { onUpdateQty(item.cartItemId, 1) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = SkyContainer)
                Spacer(Modifier.height(8.dp))

                // Totals & Discount button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Subtotal", style = MaterialTheme.typography.bodyMedium)
                    Text(formatRupiah(totals.subtotal), fontWeight = FontWeight.SemiBold)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showDiscountDialog = true }
                    ) {
                        Icon(
                            Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = SkyPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (totals.discountAmount > 0) "Ubah Diskon" else "Tambah Diskon",
                            color = SkyPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = if (totals.discountAmount > 0) "-${formatRupiah(totals.discountAmount)}" else "Rp 0",
                        color = if (totals.discountAmount > 0) SuccessGreen else SkyMutedText,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (settings.taxEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Pajak (${settings.taxRatePercent.toInt()}%)", style = MaterialTheme.typography.bodyMedium)
                        Text(formatRupiah(totals.taxAmount), fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SkyContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL", fontWeight = FontWeight.Bold, color = SkyNavy, fontSize = 15.sp)
                        Text(
                            formatRupiah(totals.totalAmount),
                            fontWeight = FontWeight.ExtraBold,
                            color = SkyPrimaryDark,
                            fontSize = 20.sp
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Action buttons: Hold + Pay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onHoldOrder,
                        enabled = cart.items.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SkyPrimary),
                        modifier = Modifier
                            .weight(0.4f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Default.PauseCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Parkir", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showCheckoutDialog = true },
                        enabled = cart.items.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                        modifier = Modifier
                            .weight(0.6f)
                            .height(50.dp)
                    ) {
                        Text("Bayar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Dialogs
    activeModifierProduct?.let { productWithMods ->
        ModifierPickerDialog(
            productWithModifiers = productWithMods,
            onDismiss = { activeModifierProduct = null },
            onConfirm = { mods, qty, notes ->
                onAddToCart(productWithMods, mods, qty, notes)
                activeModifierProduct = null
            }
        )
    }

    if (showDiscountDialog) {
        DiscountDialog(
            currentType = cart.discountType,
            currentValue = cart.discountValue,
            onDismiss = { showDiscountDialog = false },
            onApply = { type, value ->
                onSetDiscount(type, value)
                showDiscountDialog = false
            }
        )
    }

    if (showCheckoutDialog) {
        CheckoutDialog(
            totalAmount = totals.totalAmount,
            onDismiss = { showCheckoutDialog = false },
            onConfirmPayment = { method, paid, ref ->
                onCheckout(method, paid, ref)
                showCheckoutDialog = false
            }
        )
    }
}

@Composable
private fun ProductGridCard(
    item: ProductWithModifiers,
    onClick: () -> Unit
) {
    val product = item.product
    val available = product.isAvailable && (!product.trackStock || product.stockQty > 0)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (available) Color.White else Color(0xFFF1F5F9)
        ),
        border = BorderStroke(1.dp, if (available) SkyContainerStrong else SkyOutline),
        elevation = CardDefaults.cardElevation(defaultElevation = if (available) 2.dp else 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = available, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (available) SkyNavy else SkyMutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            if (product.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = product.description,
                    fontSize = 12.sp,
                    color = SkyMutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatRupiah(product.price),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = if (available) SkyPrimary else SkyMutedText
                )

                when {
                    !available -> {
                        Surface(shape = RoundedCornerShape(6.dp), color = DangerRedBg) {
                            Text(
                                "Habis",
                                color = DangerRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    product.trackStock -> {
                        Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreenBg) {
                            Text(
                                "Stok ${product.stockQty}",
                                color = SuccessGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    item.modifierGroups.isNotEmpty() -> {
                        Surface(shape = RoundedCornerShape(6.dp), color = SkyContainer) {
                            Text(
                                "Custom",
                                color = SkyPrimaryDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SkyBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.productName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = SkyNavy)
                if (item.modifiers.isNotEmpty()) {
                    Text(
                        text = item.modifiers.joinToString(", ") { it.optionName },
                        fontSize = 12.sp,
                        color = SkyMutedText
                    )
                }
                if (item.notes.isNotBlank()) {
                    Text(
                        text = "Catatan: ${item.notes}",
                        fontSize = 11.sp,
                        color = SkyPrimaryDark
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatRupiah(item.lineTotal),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SkyPrimary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrease, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = "Kurangi", tint = SkyNavy)
                }
                Text(
                    text = "${item.quantity}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                IconButton(onClick = onIncrease, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = SkyPrimary)
                }
            }
        }
    }
}
