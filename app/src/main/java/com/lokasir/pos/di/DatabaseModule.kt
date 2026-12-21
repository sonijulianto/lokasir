package com.lokasir.pos.di

import android.content.Context
import androidx.room.Room
import com.lokasir.pos.data.local.LokasirDatabase
import com.lokasir.pos.data.local.dao.MenuDao
import com.lokasir.pos.data.local.dao.OrderDao
import com.lokasir.pos.data.local.dao.ShiftDao
import com.lokasir.pos.data.local.dao.StoreSettingsDao
import com.lokasir.pos.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LokasirDatabase {
        return Room.databaseBuilder(
            context,
            LokasirDatabase::class.java,
            "lokasir_pos.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides fun provideUserDao(db: LokasirDatabase): UserDao = db.userDao()
    @Provides fun provideMenuDao(db: LokasirDatabase): MenuDao = db.menuDao()
    @Provides fun provideOrderDao(db: LokasirDatabase): OrderDao = db.orderDao()
    @Provides fun provideShiftDao(db: LokasirDatabase): ShiftDao = db.shiftDao()
    @Provides fun provideStoreSettingsDao(db: LokasirDatabase): StoreSettingsDao = db.storeSettingsDao()
}
