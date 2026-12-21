package com.lokasir.pos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "shifts")
data class ShiftEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val openedByUserId: String,
    val openedByName: String,
    val openedAt: Long = System.currentTimeMillis(),
    val openingCash: Long,
    val closedAt: Long? = null,
    val closedByName: String? = null,
    val expectedCash: Long = openingCash,
    val actualCash: Long? = null,
    val cashDifference: Long? = null,
    val notes: String = "",
    val status: ShiftStatus = ShiftStatus.OPEN,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING
)

@Entity(
    tableName = "cash_movements",
    foreignKeys = [
        ForeignKey(
            entity = ShiftEntity::class,
            parentColumns = ["id"],
            childColumns = ["shiftId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("shiftId")]
)
data class CashMovementEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val shiftId: String,
    val type: CashMovementType,
    val amount: Long,
    val reason: String,
    val createdByName: String,
    val createdAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING
)
