package com.lokasir.pos.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lokasir.pos.data.local.dao.MenuDao
import com.lokasir.pos.data.local.dao.OrderDao
import com.lokasir.pos.data.local.dao.ShiftDao
import com.lokasir.pos.data.local.dao.StoreSettingsDao
import com.lokasir.pos.data.local.dao.UserDao
import com.lokasir.pos.data.local.entity.CashMovementEntity
import com.lokasir.pos.data.local.entity.CategoryEntity
import com.lokasir.pos.data.local.entity.ModifierGroupEntity
import com.lokasir.pos.data.local.entity.ModifierOptionEntity
import com.lokasir.pos.data.local.entity.OrderEntity
import com.lokasir.pos.data.local.entity.OrderItemEntity
import com.lokasir.pos.data.local.entity.OrderItemModifierEntity
import com.lokasir.pos.data.local.entity.ProductEntity
import com.lokasir.pos.data.local.entity.ProductModifierGroupCrossRef
import com.lokasir.pos.data.local.entity.ShiftEntity
import com.lokasir.pos.data.local.entity.StoreSettingsEntity
import com.lokasir.pos.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        ModifierGroupEntity::class,
        ModifierOptionEntity::class,
        ProductModifierGroupCrossRef::class,
        ShiftEntity::class,
        CashMovementEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        OrderItemModifierEntity::class,
        StoreSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(LokasirTypeConverters::class)
abstract class LokasirDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun menuDao(): MenuDao
    abstract fun orderDao(): OrderDao
    abstract fun shiftDao(): ShiftDao
    abstract fun storeSettingsDao(): StoreSettingsDao
}
