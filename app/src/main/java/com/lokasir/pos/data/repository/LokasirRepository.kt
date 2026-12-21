package com.lokasir.pos.data.repository

import com.lokasir.pos.data.local.dao.MenuDao
import com.lokasir.pos.data.local.dao.OrderDao
import com.lokasir.pos.data.local.dao.ShiftDao
import com.lokasir.pos.data.local.dao.StoreSettingsDao
import com.lokasir.pos.data.local.dao.UserDao
import com.lokasir.pos.data.local.entity.CashMovementEntity
import com.lokasir.pos.data.local.entity.CashMovementType
import com.lokasir.pos.data.local.entity.CategoryEntity
import com.lokasir.pos.data.local.entity.DiscountType
import com.lokasir.pos.data.local.entity.ModifierGroupWithOptions
import com.lokasir.pos.data.local.entity.OrderEntity
import com.lokasir.pos.data.local.entity.OrderItemEntity
import com.lokasir.pos.data.local.entity.OrderItemModifierEntity
import com.lokasir.pos.data.local.entity.OrderStatus
import com.lokasir.pos.data.local.entity.OrderType
import com.lokasir.pos.data.local.entity.OrderWithItems
import com.lokasir.pos.data.local.entity.PaymentMethod
import com.lokasir.pos.data.local.entity.ProductEntity
import com.lokasir.pos.data.local.entity.ProductModifierGroupCrossRef
import com.lokasir.pos.data.local.entity.ProductWithModifiers
import com.lokasir.pos.data.local.entity.ShiftEntity
import com.lokasir.pos.data.local.entity.ShiftStatus
import com.lokasir.pos.data.local.entity.StoreSettingsEntity
import com.lokasir.pos.data.local.entity.UserEntity
import com.lokasir.pos.data.local.entity.UserRole
import com.lokasir.pos.domain.model.CartItem
import com.lokasir.pos.domain.model.CartTotals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LokasirRepository @Inject constructor(
    private val userDao: UserDao,
    private val menuDao: MenuDao,
    private val orderDao: OrderDao,
    private val shiftDao: ShiftDao,
    private val settingsDao: StoreSettingsDao
) {
    // --- Users & Auth ---
    fun observeUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()

    suspend fun authenticateByPin(pin: String): UserEntity? = userDao.findByPin(pin)

    suspend fun verifyOwnerPin(pin: String): UserEntity? =
        userDao.findByRoleAndPin(UserRole.OWNER, pin)

    suspend fun saveUser(user: UserEntity) = userDao.upsert(user)

    suspend fun deleteUser(user: UserEntity) = userDao.delete(user)

    // --- Menu ---
    fun observeCategories(): Flow<List<CategoryEntity>> = menuDao.observeCategories()

    fun observeProductsWithModifiers(): Flow<List<ProductWithModifiers>> =
        menuDao.observeProductsWithModifiers()

    fun observeModifierGroups(): Flow<List<ModifierGroupWithOptions>> =
        menuDao.observeModifierGroupsWithOptions()

    suspend fun saveCategory(category: CategoryEntity) = menuDao.upsertCategory(category)

    suspend fun saveProduct(product: ProductEntity, modifierGroupIds: List<String>) {
        menuDao.upsertProduct(product)
        menuDao.clearProductModifierRefs(product.id)
        if (modifierGroupIds.isNotEmpty()) {
            menuDao.insertProductModifierRefs(
                modifierGroupIds.map { ProductModifierGroupCrossRef(product.id, it) }
            )
        }
    }

    suspend fun toggleProductAvailability(productId: String, available: Boolean) {
        menuDao.setProductAvailability(productId, available)
    }

    suspend fun deleteProduct(product: ProductEntity) = menuDao.deleteProduct(product)

    // --- Settings ---
    fun observeSettings(): Flow<StoreSettingsEntity> =
        settingsDao.observeSettings().map { it ?: StoreSettingsEntity() }

    suspend fun getSettings(): StoreSettingsEntity =
        settingsDao.getSettings() ?: StoreSettingsEntity()

    suspend fun saveSettings(settings: StoreSettingsEntity) =
        settingsDao.upsertSettings(settings.copy(updatedAt = System.currentTimeMillis()))

    // --- Shifts ---
    fun observeActiveShift(): Flow<ShiftEntity?> = shiftDao.observeActiveShift()

    fun observeAllShifts(): Flow<List<ShiftEntity>> = shiftDao.observeAllShifts()

    fun observeCashMovements(shiftId: String): Flow<List<CashMovementEntity>> =
        shiftDao.observeCashMovements(shiftId)

    suspend fun openShift(user: UserEntity, openingCash: Long): ShiftEntity {
        val shift = ShiftEntity(
            openedByUserId = user.id,
            openedByName = user.name,
            openingCash = openingCash,
            expectedCash = openingCash,
            status = ShiftStatus.OPEN
        )
        shiftDao.insertShift(shift)
        return shift
    }

    suspend fun addCashMovement(
        shiftId: String,
        type: CashMovementType,
        amount: Long,
        reason: String,
        userName: String
    ) {
        shiftDao.insertCashMovement(
            CashMovementEntity(
                shiftId = shiftId,
                type = type,
                amount = amount,
                reason = reason,
                createdByName = userName
            )
        )
    }

    suspend fun closeShift(
        shift: ShiftEntity,
        closedByName: String,
        expectedCash: Long,
        actualCash: Long,
        notes: String
    ): ShiftEntity {
        val closed = shift.copy(
            closedAt = System.currentTimeMillis(),
            closedByName = closedByName,
            expectedCash = expectedCash,
            actualCash = actualCash,
            cashDifference = actualCash - expectedCash,
            notes = notes,
            status = ShiftStatus.CLOSED,
            updatedAt = System.currentTimeMillis()
        )
        shiftDao.updateShift(closed)
        return closed
    }

    // --- Orders ---
    fun observeHeldOrders(): Flow<List<OrderWithItems>> =
        orderDao.observeOrdersByStatus(OrderStatus.HELD)

    fun observeCompletedOrders(): Flow<List<OrderWithItems>> =
        orderDao.observeCompletedOrders()

    fun observePaidOrdersForShift(shiftId: String): Flow<List<OrderWithItems>> =
        orderDao.observePaidOrdersForShift(shiftId)

    fun observePaidOrdersInRange(startMillis: Long, endMillis: Long): Flow<List<OrderWithItems>> =
        orderDao.observePaidOrdersInRange(startMillis, endMillis)

    private suspend fun generateOrderNumber(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val countToday = orderDao.countOrdersSince(cal.timeInMillis) + 1
        val datePart = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
        return "LK-$datePart-${countToday.toString().padStart(3, '0')}"
    }

    suspend fun holdOrder(
        existingHeldOrderId: String?,
        shiftId: String,
        cashierName: String,
        customerName: String,
        tableNumber: String,
        orderType: OrderType,
        items: List<CartItem>,
        discountType: DiscountType,
        discountValue: Double,
        totals: CartTotals,
        taxRate: Double
    ): OrderWithItems {
        val orderId = existingHeldOrderId ?: UUID.randomUUID().toString()
        val existing = existingHeldOrderId?.let { orderDao.getOrderWithItems(it) }
        val orderNumber = existing?.order?.orderNumber ?: generateOrderNumber()
        if (existingHeldOrderId != null) {
            orderDao.deleteOrderById(existingHeldOrderId)
        }
        val order = OrderEntity(
            id = orderId,
            orderNumber = orderNumber,
            shiftId = shiftId,
            cashierName = cashierName,
            customerName = customerName,
            tableNumber = tableNumber,
            orderType = orderType,
            status = OrderStatus.HELD,
            subtotal = totals.subtotal,
            discountType = discountType,
            discountValue = discountValue,
            discountAmount = totals.discountAmount,
            taxRate = taxRate,
            taxAmount = totals.taxAmount,
            totalAmount = totals.totalAmount
        )
        persistOrderEntities(order, items)
        return orderDao.getOrderWithItems(orderId)!!
    }

    suspend fun completeOrder(
        existingHeldOrderId: String?,
        shiftId: String,
        cashierName: String,
        customerName: String,
        tableNumber: String,
        orderType: OrderType,
        items: List<CartItem>,
        discountType: DiscountType,
        discountValue: Double,
        totals: CartTotals,
        taxRate: Double,
        paymentMethod: PaymentMethod,
        paidAmount: Long,
        paymentReference: String
    ): OrderWithItems {
        val orderId = existingHeldOrderId ?: UUID.randomUUID().toString()
        val existing = existingHeldOrderId?.let { orderDao.getOrderWithItems(it) }
        val orderNumber = existing?.order?.orderNumber ?: generateOrderNumber()
        if (existingHeldOrderId != null) {
            orderDao.deleteOrderById(existingHeldOrderId)
        }
        val changeAmount = if (paymentMethod == PaymentMethod.CASH) {
            (paidAmount - totals.totalAmount).coerceAtLeast(0L)
        } else {
            0L
        }
        val order = OrderEntity(
            id = orderId,
            orderNumber = orderNumber,
            shiftId = shiftId,
            cashierName = cashierName,
            customerName = customerName,
            tableNumber = tableNumber,
            orderType = orderType,
            status = OrderStatus.PAID,
            subtotal = totals.subtotal,
            discountType = discountType,
            discountValue = discountValue,
            discountAmount = totals.discountAmount,
            taxRate = taxRate,
            taxAmount = totals.taxAmount,
            totalAmount = totals.totalAmount,
            paymentMethod = paymentMethod,
            paidAmount = if (paymentMethod == PaymentMethod.CASH) paidAmount else totals.totalAmount,
            changeAmount = changeAmount,
            paymentReference = paymentReference
        )
        persistOrderEntities(order, items)

        // Deduct stock for tracked products (Pastry / Botolan)
        items.forEach { item ->
            menuDao.decrementStock(item.productId, item.quantity)
        }

        return orderDao.getOrderWithItems(orderId)!!
    }

    suspend fun deleteHeldOrder(orderId: String) {
        orderDao.deleteOrderById(orderId)
    }

    suspend fun voidOrder(order: OrderWithItems, reason: String, ownerName: String) {
        orderDao.voidOrder(order.order.id, reason, ownerName)
        // Restore stock for tracked products
        order.items.forEach { itemWithMods ->
            menuDao.incrementStock(itemWithMods.item.productId, itemWithMods.item.quantity)
        }
    }

    private suspend fun persistOrderEntities(order: OrderEntity, items: List<CartItem>) {
        val itemEntities = mutableListOf<OrderItemEntity>()
        val modEntities = mutableListOf<OrderItemModifierEntity>()
        for (cartItem in items) {
            val itemId = UUID.randomUUID().toString()
            itemEntities += OrderItemEntity(
                id = itemId,
                orderId = order.id,
                productId = cartItem.productId,
                productName = cartItem.productName,
                unitPrice = cartItem.unitPrice,
                quantity = cartItem.quantity,
                modifiersExtraPrice = cartItem.modifiersExtraPrice,
                lineTotal = cartItem.lineTotal,
                notes = cartItem.notes
            )
            cartItem.modifiers.forEach { mod ->
                modEntities += OrderItemModifierEntity(
                    orderItemId = itemId,
                    groupName = mod.groupName,
                    optionName = mod.optionName,
                    extraPrice = mod.extraPrice
                )
            }
        }
        orderDao.saveFullOrder(order, itemEntities, modEntities)
    }
}
