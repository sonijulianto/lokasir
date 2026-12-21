package com.lokasir.pos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokasir.pos.data.local.entity.CashMovementEntity
import com.lokasir.pos.data.local.entity.CashMovementType
import com.lokasir.pos.data.local.entity.CategoryEntity
import com.lokasir.pos.data.local.entity.DiscountType
import com.lokasir.pos.data.local.entity.ModifierGroupWithOptions
import com.lokasir.pos.data.local.entity.OrderType
import com.lokasir.pos.data.local.entity.OrderWithItems
import com.lokasir.pos.data.local.entity.PaymentMethod
import com.lokasir.pos.data.local.entity.ProductEntity
import com.lokasir.pos.data.local.entity.ProductWithModifiers
import com.lokasir.pos.data.local.entity.ShiftEntity
import com.lokasir.pos.data.local.entity.StoreSettingsEntity
import com.lokasir.pos.data.local.entity.UserEntity
import com.lokasir.pos.data.repository.LokasirRepository
import com.lokasir.pos.domain.model.CartItem
import com.lokasir.pos.domain.model.CartTotals
import com.lokasir.pos.domain.model.SalesReportSummary
import com.lokasir.pos.domain.model.SelectedModifier
import com.lokasir.pos.domain.model.TopProductStat
import com.lokasir.pos.service.CsvExportService
import com.lokasir.pos.service.EscPosPrinterService
import com.lokasir.pos.service.PairedPrinterDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class NavTab(val label: String, val ownerOnly: Boolean = false) {
    POS("Kasir"),
    HELD("Parkir"),
    HISTORY("Riwayat"),
    SHIFT("Shift"),
    MENU("Menu", ownerOnly = true),
    REPORTS("Laporan", ownerOnly = true),
    SETTINGS("Pengaturan", ownerOnly = true)
}

enum class ReportRange(val label: String) {
    TODAY("Hari Ini"),
    LAST_7_DAYS("7 Hari"),
    THIS_MONTH("Bulan Ini")
}

data class CartState(
    val activeHeldOrderId: String? = null,
    val orderType: OrderType = OrderType.DINE_IN,
    val customerName: String = "",
    val tableNumber: String = "",
    val items: List<CartItem> = emptyList(),
    val discountType: DiscountType = DiscountType.NONE,
    val discountValue: Double = 0.0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: LokasirRepository,
    val printerService: EscPosPrinterService,
    private val csvExportService: CsvExportService
) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _selectedTab = MutableStateFlow(NavTab.POS)
    val selectedTab: StateFlow<NavTab> = _selectedTab.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _cart = MutableStateFlow(CartState())
    val cart: StateFlow<CartState> = _cart.asStateFlow()

    private val _lastReceiptOrder = MutableStateFlow<OrderWithItems?>(null)
    val lastReceiptOrder: StateFlow<OrderWithItems?> = _lastReceiptOrder.asStateFlow()

    private val _reportRange = MutableStateFlow(ReportRange.TODAY)
    val reportRange: StateFlow<ReportRange> = _reportRange.asStateFlow()

    val settings: StateFlow<StoreSettingsEntity> = repository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StoreSettingsEntity())

    val users: StateFlow<List<UserEntity>> = repository.observeUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<CategoryEntity>> = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<ProductWithModifiers>> = repository.observeProductsWithModifiers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val modifierGroups: StateFlow<List<ModifierGroupWithOptions>> = repository.observeModifierGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeShift: StateFlow<ShiftEntity?> = repository.observeActiveShift()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allShifts: StateFlow<List<ShiftEntity>> = repository.observeAllShifts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeShiftMovements: StateFlow<List<CashMovementEntity>> = activeShift
        .flatMapLatest { shift ->
            if (shift == null) flowOf(emptyList()) else repository.observeCashMovements(shift.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeShiftOrders: StateFlow<List<OrderWithItems>> = activeShift
        .flatMapLatest { shift ->
            if (shift == null) flowOf(emptyList()) else repository.observePaidOrdersForShift(shift.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val heldOrders: StateFlow<List<OrderWithItems>> = repository.observeHeldOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedOrders: StateFlow<List<OrderWithItems>> = repository.observeCompletedOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartTotals: StateFlow<CartTotals> = combine(_cart, settings) { cartState, store ->
        CartTotals.calculate(
            items = cartState.items,
            discountType = cartState.discountType,
            discountValue = cartState.discountValue,
            taxEnabled = store.taxEnabled,
            taxRatePercent = store.taxRatePercent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartTotals(0, 0, 0, 0))

    val reportOrders: StateFlow<List<OrderWithItems>> = _reportRange
        .flatMapLatest { range ->
            val (start, end) = rangeBounds(range)
            repository.observePaidOrdersInRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val salesReport: StateFlow<SalesReportSummary> = reportOrders
        .combine(_reportRange) { orders, _ ->
            val paymentMap = orders.groupBy { it.order.paymentMethod }
                .mapValues { (_, list) -> list.sumOf { it.order.totalAmount } }

            val topProducts = orders.flatMap { it.items }
                .groupBy { it.item.productName }
                .map { (name, list) ->
                    TopProductStat(
                        productName = name,
                        qtySold = list.sumOf { it.item.quantity },
                        revenue = list.sumOf { it.item.lineTotal }
                    )
                }
                .sortedByDescending { it.qtySold }
                .take(8)

            SalesReportSummary(
                totalOrders = orders.size,
                grossSales = orders.sumOf { it.order.subtotal },
                totalDiscount = orders.sumOf { it.order.discountAmount },
                totalTax = orders.sumOf { it.order.taxAmount },
                netSales = orders.sumOf { it.order.totalAmount },
                byPaymentMethod = paymentMap,
                topProducts = topProducts
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SalesReportSummary())

    // --- Navigation & Auth ---
    fun selectTab(tab: NavTab) {
        _selectedTab.value = tab
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun loginWithPin(pin: String) {
        viewModelScope.launch {
            val user = repository.authenticateByPin(pin)
            if (user != null) {
                _currentUser.value = user
                _loginError.value = null
                _selectedTab.value = NavTab.POS
            } else {
                _loginError.value = "PIN salah atau akun tidak aktif"
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _selectedTab.value = NavTab.POS
        clearCart()
    }

    // --- Shift ---
    fun openShift(openingCash: Long) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.openShift(user, openingCash)
            showMessage("Shift dibuka dengan modal awal Rp $openingCash")
        }
    }

    fun addCashMovement(type: CashMovementType, amount: Long, reason: String) {
        val shift = activeShift.value ?: return
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.addCashMovement(shift.id, type, amount, reason, user.name)
            showMessage("${type.label} berhasil dicatat")
        }
    }

    fun computeExpectedCash(): Long {
        val shift = activeShift.value ?: return 0L
        val cashSales = activeShiftOrders.value
            .filter { it.order.paymentMethod == PaymentMethod.CASH }
            .sumOf { it.order.totalAmount }
        val cashIn = activeShiftMovements.value
            .filter { it.type == CashMovementType.CASH_IN }
            .sumOf { it.amount }
        val cashOut = activeShiftMovements.value
            .filter { it.type == CashMovementType.CASH_OUT }
            .sumOf { it.amount }
        return shift.openingCash + cashSales + cashIn - cashOut
    }

    fun closeShift(actualCash: Long, notes: String) {
        val shift = activeShift.value ?: return
        val user = _currentUser.value ?: return
        val expected = computeExpectedCash()
        viewModelScope.launch {
            repository.closeShift(shift, user.name, expected, actualCash, notes)
            showMessage("Shift berhasil ditutup")
        }
    }

    // --- Cart & POS ---
    fun setOrderType(type: OrderType) {
        _cart.update { it.copy(orderType = type) }
    }

    fun setCustomerInfo(name: String, table: String) {
        _cart.update { it.copy(customerName = name, tableNumber = table) }
    }

    fun setDiscount(type: DiscountType, value: Double) {
        _cart.update { it.copy(discountType = type, discountValue = value) }
    }

    fun addToCart(
        product: ProductEntity,
        modifiers: List<SelectedModifier>,
        quantity: Int,
        notes: String
    ) {
        _cart.update { state ->
            val modSignature = modifiers.map { it.optionId }.sorted()
            val existingIdx = state.items.indexOfFirst {
                it.productId == product.id &&
                    it.notes.trim() == notes.trim() &&
                    it.modifiers.map { m -> m.optionId }.sorted() == modSignature
            }
            val updatedItems = if (existingIdx >= 0) {
                state.items.mapIndexed { idx, item ->
                    if (idx == existingIdx) item.copy(quantity = item.quantity + quantity) else item
                }
            } else {
                state.items + CartItem(
                    productId = product.id,
                    productName = product.name,
                    unitPrice = product.price,
                    quantity = quantity,
                    modifiers = modifiers,
                    notes = notes.trim()
                )
            }
            state.copy(items = updatedItems)
        }
    }

    fun updateCartItemQuantity(cartItemId: String, delta: Int) {
        _cart.update { state ->
            val updated = state.items.mapNotNull { item ->
                if (item.cartItemId == cartItemId) {
                    val newQty = item.quantity + delta
                    if (newQty <= 0) null else item.copy(quantity = newQty)
                } else {
                    item
                }
            }
            state.copy(items = updated)
        }
    }

    fun clearCart() {
        _cart.value = CartState()
    }

    fun holdCurrentOrder() {
        val currentCart = _cart.value
        val shift = activeShift.value
        val user = _currentUser.value
        if (currentCart.items.isEmpty() || shift == null || user == null) return
        val store = settings.value
        val totals = cartTotals.value

        viewModelScope.launch {
            val saved = repository.holdOrder(
                existingHeldOrderId = currentCart.activeHeldOrderId,
                shiftId = shift.id,
                cashierName = user.name,
                customerName = currentCart.customerName.ifBlank { "Pelanggan" },
                tableNumber = currentCart.tableNumber,
                orderType = currentCart.orderType,
                items = currentCart.items,
                discountType = currentCart.discountType,
                discountValue = currentCart.discountValue,
                totals = totals,
                taxRate = if (store.taxEnabled) store.taxRatePercent else 0.0
            )
            clearCart()
            showMessage("Pesanan ${saved.order.orderNumber} berhasil diparkir")
        }
    }

    fun resumeHeldOrder(orderWithItems: OrderWithItems) {
        val o = orderWithItems.order
        val items = orderWithItems.items.map { itemWithMods ->
            CartItem(
                productId = itemWithMods.item.productId,
                productName = itemWithMods.item.productName,
                unitPrice = itemWithMods.item.unitPrice,
                quantity = itemWithMods.item.quantity,
                modifiers = itemWithMods.modifiers.map { m ->
                    SelectedModifier(
                        groupId = m.groupName,
                        groupName = m.groupName,
                        optionId = m.optionName,
                        optionName = m.optionName,
                        extraPrice = m.extraPrice
                    )
                },
                notes = itemWithMods.item.notes
            )
        }
        _cart.value = CartState(
            activeHeldOrderId = o.id,
            orderType = o.orderType,
            customerName = o.customerName,
            tableNumber = o.tableNumber,
            items = items,
            discountType = o.discountType,
            discountValue = o.discountValue
        )
        _selectedTab.value = NavTab.POS
        showMessage("Melanjutkan pesanan ${o.orderNumber}")
    }

    fun deleteHeldOrder(orderId: String) {
        viewModelScope.launch {
            repository.deleteHeldOrder(orderId)
            showMessage("Pesanan parkir dihapus")
        }
    }

    fun checkout(
        paymentMethod: PaymentMethod,
        paidAmount: Long,
        paymentReference: String
    ) {
        val currentCart = _cart.value
        val shift = activeShift.value
        val user = _currentUser.value
        if (currentCart.items.isEmpty() || shift == null || user == null) return
        val store = settings.value
        val totals = cartTotals.value

        viewModelScope.launch {
            val savedOrder = repository.completeOrder(
                existingHeldOrderId = currentCart.activeHeldOrderId,
                shiftId = shift.id,
                cashierName = user.name,
                customerName = currentCart.customerName,
                tableNumber = currentCart.tableNumber,
                orderType = currentCart.orderType,
                items = currentCart.items,
                discountType = currentCart.discountType,
                discountValue = currentCart.discountValue,
                totals = totals,
                taxRate = if (store.taxEnabled) store.taxRatePercent else 0.0,
                paymentMethod = paymentMethod,
                paidAmount = paidAmount,
                paymentReference = paymentReference
            )
            clearCart()
            _lastReceiptOrder.value = savedOrder

            // Auto-print to Bluetooth thermal printer if configured
            if (store.printerAddress.isNotBlank()) {
                val receipt = printerService.buildCustomerReceiptText(savedOrder, store)
                printerService.printText(store.printerAddress, receipt)
                if (store.autoPrintBaristaTicket) {
                    val ticket = printerService.buildBaristaTicketText(savedOrder, store)
                    printerService.printText(store.printerAddress, ticket)
                }
            }
        }
    }

    fun dismissReceiptDialog() {
        _lastReceiptOrder.value = null
    }

    fun openReceiptPreview(order: OrderWithItems) {
        _lastReceiptOrder.value = order
    }

    fun printReceipt(order: OrderWithItems, includeBaristaTicket: Boolean = false) {
        val store = settings.value
        viewModelScope.launch {
            val receiptText = printerService.buildCustomerReceiptText(order, store)
            val result = printerService.printText(store.printerAddress, receiptText)
            if (result.isSuccess) {
                if (includeBaristaTicket) {
                    val ticket = printerService.buildBaristaTicketText(order, store)
                    printerService.printText(store.printerAddress, ticket)
                }
                showMessage("Struk dikirim ke printer ${store.printerName}")
            } else {
                showMessage(result.exceptionOrNull()?.message ?: "Gagal mencetak ke printer")
            }
        }
    }

    fun printBaristaTicket(order: OrderWithItems) {
        val store = settings.value
        viewModelScope.launch {
            val ticket = printerService.buildBaristaTicketText(order, store)
            val result = printerService.printText(store.printerAddress, ticket)
            if (result.isSuccess) {
                showMessage("Tiket barista dikirim ke printer")
            } else {
                showMessage(result.exceptionOrNull()?.message ?: "Gagal mencetak tiket barista")
            }
        }
    }

    fun shareDigitalReceipt(order: OrderWithItems) {
        val text = printerService.buildCustomerReceiptText(order, settings.value)
        printerService.shareReceiptText(text)
    }

    // --- Void Order (Owner PIN required) ---
    fun voidOrderWithOwnerPin(
        order: OrderWithItems,
        ownerPin: String,
        reason: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val owner = repository.verifyOwnerPin(ownerPin)
            if (owner == null) {
                onResult(false, "PIN Owner tidak valid")
                return@launch
            }
            repository.voidOrder(order, reason.ifBlank { "Dibatalkan oleh Owner" }, owner.name)
            onResult(true, "Transaksi ${order.order.orderNumber} berhasil di-void")
            showMessage("Transaksi ${order.order.orderNumber} dibatalkan (Void)")
        }
    }

    // --- Menu CRUD ---
    fun saveCategory(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveCategory(CategoryEntity(name = name.trim(), sortOrder = categories.value.size + 1))
            showMessage("Kategori \"$name\" ditambahkan")
        }
    }

    fun saveProduct(product: ProductEntity, modifierGroupIds: List<String>) {
        viewModelScope.launch {
            repository.saveProduct(product.copy(updatedAt = System.currentTimeMillis()), modifierGroupIds)
            showMessage("Menu \"${product.name}\" disimpan")
        }
    }

    fun toggleProductAvailability(productId: String, available: Boolean) {
        viewModelScope.launch {
            repository.toggleProductAvailability(productId, available)
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            showMessage("Menu \"${product.name}\" dihapus")
        }
    }

    // --- Reports & CSV ---
    fun setReportRange(range: ReportRange) {
        _reportRange.value = range
    }

    fun exportCurrentReportCsv() {
        val orders = reportOrders.value
        if (orders.isEmpty()) {
            showMessage("Belum ada transaksi untuk diekspor")
            return
        }
        val res = csvExportService.exportOrdersToCsvAndShare(orders, _reportRange.value.name.lowercase())
        if (res.isFailure) {
            showMessage("Gagal ekspor CSV: ${res.exceptionOrNull()?.message}")
        }
    }

    // --- Settings & Staff ---
    fun saveStoreSettings(newSettings: StoreSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(newSettings)
            showMessage("Pengaturan toko disimpan")
        }
    }

    fun getPairedPrinters(): List<PairedPrinterDevice> = printerService.getPairedDevices()

    fun saveStaff(user: UserEntity) {
        viewModelScope.launch {
            repository.saveUser(user.copy(updatedAt = System.currentTimeMillis()))
            showMessage("Staff \"${user.name}\" disimpan")
        }
    }

    fun deleteStaff(user: UserEntity) {
        viewModelScope.launch {
            repository.deleteUser(user)
            showMessage("Staff \"${user.name}\" dihapus")
        }
    }

    private fun rangeBounds(range: ReportRange): Pair<Long, Long> {
        val end = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        when (range) {
            ReportRange.TODAY -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
            ReportRange.LAST_7_DAYS -> {
                cal.add(Calendar.DAY_OF_YEAR, -6)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
            ReportRange.THIS_MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
        }
        return cal.timeInMillis to end
    }
}
