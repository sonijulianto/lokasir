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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lokasir.pos.data.local.entity.OrderWithItems
import com.lokasir.pos.ui.theme.DangerRed
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainer
import com.lokasir.pos.ui.theme.SkyContainerStrong
import com.lokasir.pos.ui.theme.SkyMutedText
import com.lokasir.pos.ui.theme.SkyPrimary
import com.lokasir.pos.ui.theme.WarningAmber
import com.lokasir.pos.ui.theme.WarningAmberBg
import com.lokasir.pos.util.formatDateTime
import com.lokasir.pos.util.formatRupiah

@Composable
fun HeldOrdersScreen(
    heldOrders: List<OrderWithItems>,
    onResumeOrder: (OrderWithItems) -> Unit,
    onDeleteHeldOrder: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBackground)
            .padding(20.dp)
    ) {
        Text("Pesanan Diparkir (Hold)", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Lanjutkan pesanan yang sempat ditunda pembayarannya",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(16.dp))

        if (heldOrders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Tidak ada pesanan yang sedang diparkir", color = SkyMutedText)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(heldOrders, key = { it.order.id }) { orderWithItems ->
                    val o = orderWithItems.order
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SkyContainerStrong)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(o.orderNumber, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Surface(shape = RoundedCornerShape(8.dp), color = WarningAmberBg) {
                                    Text(
                                        o.orderType.label,
                                        color = WarningAmber,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = buildString {
                                    append(o.customerName.ifBlank { "Pelanggan" })
                                    if (o.tableNumber.isNotBlank()) append(" • Meja ${o.tableNumber}")
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(formatDateTime(o.createdAt), fontSize = 12.sp, color = SkyMutedText)
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = SkyContainer)
                            Spacer(Modifier.height(8.dp))

                            orderWithItems.items.take(4).forEach { item ->
                                Text(
                                    text = "${item.item.quantity}x ${item.item.productName}",
                                    fontSize = 13.sp
                                )
                            }
                            if (orderWithItems.items.size > 4) {
                                Text(
                                    "+${orderWithItems.items.size - 4} item lainnya",
                                    fontSize = 12.sp,
                                    color = SkyMutedText
                                )
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    formatRupiah(o.totalAmount),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SkyPrimary,
                                    fontSize = 17.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onDeleteHeldOrder(o.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = DangerRed)
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    Button(
                                        onClick = { onResumeOrder(orderWithItems) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Lanjutkan")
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
