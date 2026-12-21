package com.lokasir.pos.data.local

import androidx.room.TypeConverter
import com.lokasir.pos.data.local.entity.CashMovementType
import com.lokasir.pos.data.local.entity.DiscountType
import com.lokasir.pos.data.local.entity.OrderStatus
import com.lokasir.pos.data.local.entity.OrderType
import com.lokasir.pos.data.local.entity.PaymentMethod
import com.lokasir.pos.data.local.entity.ShiftStatus
import com.lokasir.pos.data.local.entity.SyncStatus
import com.lokasir.pos.data.local.entity.UserRole

class LokasirTypeConverters {
    @TypeConverter fun fromUserRole(value: UserRole): String = value.name
    @TypeConverter fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter fun fromOrderType(value: OrderType): String = value.name
    @TypeConverter fun toOrderType(value: String): OrderType = OrderType.valueOf(value)

    @TypeConverter fun fromOrderStatus(value: OrderStatus): String = value.name
    @TypeConverter fun toOrderStatus(value: String): OrderStatus = OrderStatus.valueOf(value)

    @TypeConverter fun fromPaymentMethod(value: PaymentMethod): String = value.name
    @TypeConverter fun toPaymentMethod(value: String): PaymentMethod = PaymentMethod.valueOf(value)

    @TypeConverter fun fromDiscountType(value: DiscountType): String = value.name
    @TypeConverter fun toDiscountType(value: String): DiscountType = DiscountType.valueOf(value)

    @TypeConverter fun fromShiftStatus(value: ShiftStatus): String = value.name
    @TypeConverter fun toShiftStatus(value: String): ShiftStatus = ShiftStatus.valueOf(value)

    @TypeConverter fun fromCashMovementType(value: CashMovementType): String = value.name
    @TypeConverter fun toCashMovementType(value: String): CashMovementType = CashMovementType.valueOf(value)

    @TypeConverter fun fromSyncStatus(value: SyncStatus): String = value.name
    @TypeConverter fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)
}
