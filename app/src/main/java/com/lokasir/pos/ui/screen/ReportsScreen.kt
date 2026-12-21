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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lokasir.pos.data.local.entity.PaymentMethod
import com.lokasir.pos.domain.model.SalesReportSummary
import com.lokasir.pos.ui.ReportRange
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainer
import com.lokasir.pos.ui.theme.SkyContainerStrong
import com.lokasir.pos.ui.theme.SkyMutedText
import com.lokasir.pos.ui.theme.SkyNavy
import com.lokasir.pos.ui.theme.SkyPrimary
import com.lokasir.pos.ui.theme.SkyPrimaryDark
import com.lokasir.pos.util.formatRupiah

@Composable
fun ReportsScreen(
    selectedRange: ReportRange,
    report: SalesReportSummary,
    onSelectRange: (ReportRange) -> Unit,
    onExportCsv: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Laporan Penjualan", style = MaterialTheme.typography.headlineMedium)
                Text("Ringkasan omzet, metode pembayaran, dan menu terlaris", style = MaterialTheme.typography.bodyMedium)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReportRange.entries.forEach { range ->
                    FilterChip(
                        selected = selectedRange == range,
                        onClick = { onSelectRange(range) },
                        label = { Text(range.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SkyPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = SkyNavy
                        )
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onExportCsv,
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Ekspor CSV")
                }
            }
        }

        // KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiCard("Omzet Bersih", formatRupiah(report.netSales), Modifier.weight(1f), highlight = true)
            KpiCard("Total Transaksi", "${report.totalOrders} order", Modifier.weight(1f))
            KpiCard("Total Diskon", formatRupiah(report.totalDiscount), Modifier.weight(1f))
            KpiCard("Total Pajak", formatRupiah(report.totalTax), Modifier.weight(1f))
        }

        // Bottom 2 columns: Payment Breakdown & Top Products
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SkyContainerStrong),
                modifier = Modifier.weight(0.45f)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Per Metode Pembayaran", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider(color = SkyContainer)
                    PaymentMethod.entries.forEach { method ->
                        val amount = report.byPaymentMethod[method] ?: 0L
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(method.label, fontWeight = FontWeight.Medium)
                            Text(formatRupiah(amount), fontWeight = FontWeight.Bold, color = SkyPrimaryDark)
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SkyContainerStrong),
                modifier = Modifier.weight(0.55f)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Produk Terlaris", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider(color = SkyContainer)
                    if (report.topProducts.isEmpty()) {
                        Text("Belum ada data penjualan pada periode ini", color = SkyMutedText)
                    } else {
                        report.topProducts.forEachIndexed { idx, stat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${idx + 1}. ${stat.productName} (${stat.qtySold}x)", fontWeight = FontWeight.Medium)
                                Text(formatRupiah(stat.revenue), fontWeight = FontWeight.Bold, color = SkyPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (highlight) SkyPrimary else Color.White),
        border = if (highlight) null else BorderStroke(1.dp, SkyContainerStrong),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                title,
                fontSize = 13.sp,
                color = if (highlight) SkyContainer else SkyMutedText
            )
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) Color.White else SkyNavy
            )
        }
    }
}
