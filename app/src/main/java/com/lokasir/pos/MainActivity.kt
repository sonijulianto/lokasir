package com.lokasir.pos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lokasir.pos.data.local.entity.UserRole
import com.lokasir.pos.ui.MainViewModel
import com.lokasir.pos.ui.NavTab
import com.lokasir.pos.ui.components.OpenShiftDialog
import com.lokasir.pos.ui.components.ReceiptPreviewDialog
import com.lokasir.pos.ui.screen.HeldOrdersScreen
import com.lokasir.pos.ui.screen.HistoryScreen
import com.lokasir.pos.ui.screen.LoginPinScreen
import com.lokasir.pos.ui.screen.MenuManagementScreen
import com.lokasir.pos.ui.screen.PosScreen
import com.lokasir.pos.ui.screen.ReportsScreen
import com.lokasir.pos.ui.screen.SettingsScreen
import com.lokasir.pos.ui.screen.ShiftScreen
import com.lokasir.pos.ui.theme.LokasirTheme
import com.lokasir.pos.ui.theme.SkyBackground
import com.lokasir.pos.ui.theme.SkyContainer
import com.lokasir.pos.ui.theme.SkyContainerStrong
import com.lokasir.pos.ui.theme.SkyNavy
import com.lokasir.pos.ui.theme.SkyPrimary
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LokasirTheme {
                LokasirRoot()
            }
        }
    }
}

@Composable
fun LokasirRoot(viewModel: MainViewModel = hiltViewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    if (currentUser == null) {
        LoginPinScreen(
            storeName = settings.storeName,
            errorMessage = loginError,
            onPinSubmitted = viewModel::loginWithPin
        )
        return
    }

    val user = currentUser!!
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeShift by viewModel.activeShift.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val modifierGroups by viewModel.modifierGroups.collectAsStateWithLifecycle()
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val cartTotals by viewModel.cartTotals.collectAsStateWithLifecycle()
    val heldOrders by viewModel.heldOrders.collectAsStateWithLifecycle()
    val completedOrders by viewModel.completedOrders.collectAsStateWithLifecycle()
    val shiftMovements by viewModel.activeShiftMovements.collectAsStateWithLifecycle()
    val shiftOrders by viewModel.activeShiftOrders.collectAsStateWithLifecycle()
    val allShifts by viewModel.allShifts.collectAsStateWithLifecycle()
    val reportRange by viewModel.reportRange.collectAsStateWithLifecycle()
    val salesReport by viewModel.salesReport.collectAsStateWithLifecycle()
    val users by viewModel.users.collectAsStateWithLifecycle()
    val lastReceiptOrder by viewModel.lastReceiptOrder.collectAsStateWithLifecycle()

    val visibleTabs = remember(user.role) {
        NavTab.entries.filter { !it.ownerOnly || user.role == UserRole.OWNER }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = SkyBackground
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NavigationRail(
                containerColor = SkyContainer,
                header = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SkyPrimary,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.LocalCafe, contentDescription = null, tint = Color.White)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Lokasir", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = SkyNavy)
                    }
                },
                modifier = Modifier.fillMaxHeight()
            ) {
                visibleTabs.forEach { tab ->
                    val icon = when (tab) {
                        NavTab.POS -> Icons.Default.PointOfSale
                        NavTab.HELD -> Icons.Default.PauseCircle
                        NavTab.HISTORY -> Icons.Default.History
                        NavTab.SHIFT -> Icons.Default.AccessTime
                        NavTab.MENU -> Icons.Default.RestaurantMenu
                        NavTab.REPORTS -> Icons.Default.Assessment
                        NavTab.SETTINGS -> Icons.Default.Settings
                    }
                    NavigationRailItem(
                        selected = selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            if (tab == NavTab.HELD && heldOrders.isNotEmpty()) {
                                BadgedBox(badge = { Badge { Text("${heldOrders.size}") } }) {
                                    Icon(icon, contentDescription = tab.label)
                                }
                            } else {
                                Icon(icon, contentDescription = tab.label)
                            }
                        },
                        label = { Text(tab.label, fontSize = 11.sp) },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = SkyNavy,
                            indicatorColor = SkyPrimary,
                            unselectedIconColor = SkyNavy,
                            unselectedTextColor = SkyNavy
                        )
                    )
                }

                Spacer(Modifier.weight(1f))

                NavigationRailItem(
                    selected = false,
                    onClick = viewModel::logout,
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar") },
                    label = { Text(user.name.split(" ").first(), fontSize = 11.sp) },
                    colors = NavigationRailItemDefaults.colors(
                        unselectedIconColor = SkyNavy,
                        unselectedTextColor = SkyNavy,
                        indicatorColor = SkyContainerStrong
                    )
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(SkyBackground)
            ) {
                when (selectedTab) {
                    NavTab.POS -> PosScreen(
                        categories = categories,
                        products = products,
                        cart = cart,
                        totals = cartTotals,
                        settings = settings,
                        onSetOrderType = viewModel::setOrderType,
                        onSetCustomerInfo = viewModel::setCustomerInfo,
                        onAddToCart = { p, mods, qty, notes ->
                            viewModel.addToCart(p.product, mods, qty, notes)
                        },
                        onUpdateQty = viewModel::updateCartItemQuantity,
                        onClearCart = viewModel::clearCart,
                        onSetDiscount = viewModel::setDiscount,
                        onHoldOrder = viewModel::holdCurrentOrder,
                        onCheckout = viewModel::checkout
                    )

                    NavTab.HELD -> HeldOrdersScreen(
                        heldOrders = heldOrders,
                        onResumeOrder = viewModel::resumeHeldOrder,
                        onDeleteHeldOrder = viewModel::deleteHeldOrder
                    )

                    NavTab.HISTORY -> HistoryScreen(
                        orders = completedOrders,
                        onOpenReceipt = viewModel::openReceiptPreview,
                        onVoidOrder = viewModel::voidOrderWithOwnerPin
                    )

                    NavTab.SHIFT -> ShiftScreen(
                        activeShift = activeShift,
                        movements = shiftMovements,
                        shiftOrders = shiftOrders,
                        allShifts = allShifts,
                        onAddCashMovement = viewModel::addCashMovement,
                        onCloseShift = viewModel::closeShift
                    )

                    NavTab.MENU -> MenuManagementScreen(
                        categories = categories,
                        products = products,
                        modifierGroups = modifierGroups,
                        onSaveCategory = viewModel::saveCategory,
                        onSaveProduct = viewModel::saveProduct,
                        onToggleAvailability = viewModel::toggleProductAvailability,
                        onDeleteProduct = viewModel::deleteProduct
                    )

                    NavTab.REPORTS -> ReportsScreen(
                        selectedRange = reportRange,
                        report = salesReport,
                        onSelectRange = viewModel::setReportRange,
                        onExportCsv = viewModel::exportCurrentReportCsv
                    )

                    NavTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        users = users,
                        onSaveSettings = viewModel::saveStoreSettings,
                        onLoadPairedPrinters = viewModel::getPairedPrinters,
                        onSaveStaff = viewModel::saveStaff,
                        onDeleteStaff = viewModel::deleteStaff
                    )
                }
            }
        }
    }

    // Require an open shift before taking POS orders
    if (activeShift == null) {
        OpenShiftDialog(
            cashierName = user.name,
            onConfirm = viewModel::openShift,
            onLogout = viewModel::logout
        )
    }

    // Receipt preview / reprint dialog
    lastReceiptOrder?.let { order ->
        val receiptText = remember(order, settings) {
            viewModel.printerService.buildCustomerReceiptText(order, settings)
        }
        ReceiptPreviewDialog(
            order = order,
            receiptText = receiptText,
            onPrintCustomer = { viewModel.printReceipt(order, includeBaristaTicket = false) },
            onPrintBarista = { viewModel.printBaristaTicket(order) },
            onShareDigital = { viewModel.shareDigitalReceipt(order) },
            onDismiss = viewModel::dismissReceiptDialog
        )
    }
}
