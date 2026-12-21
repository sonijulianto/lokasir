package com.lokasir.pos.data.local.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class ModifierGroupWithOptions(
    @Embedded val group: ModifierGroupEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "groupId"
    )
    val options: List<ModifierOptionEntity>
)

data class ProductWithModifiers(
    @Embedded val product: ProductEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        entity = ModifierGroupEntity::class,
        associateBy = Junction(
            value = ProductModifierGroupCrossRef::class,
            parentColumn = "productId",
            entityColumn = "modifierGroupId"
        )
    )
    val modifierGroups: List<ModifierGroupWithOptions>
)

data class OrderItemWithModifiers(
    @Embedded val item: OrderItemEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderItemId"
    )
    val modifiers: List<OrderItemModifierEntity>
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        entity = OrderItemEntity::class,
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemWithModifiers>
)
