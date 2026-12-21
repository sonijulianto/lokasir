package com.lokasir.pos.data.local

import com.lokasir.pos.data.local.entity.CategoryEntity
import com.lokasir.pos.data.local.entity.ModifierGroupEntity
import com.lokasir.pos.data.local.entity.ModifierOptionEntity
import com.lokasir.pos.data.local.entity.ProductEntity
import com.lokasir.pos.data.local.entity.ProductModifierGroupCrossRef
import com.lokasir.pos.data.local.entity.StoreSettingsEntity
import com.lokasir.pos.data.local.entity.UserEntity
import com.lokasir.pos.data.local.entity.UserRole
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val db: LokasirDatabase
) {
    suspend fun seedIfEmpty() {
        val userDao = db.userDao()
        if (userDao.countUsers() == 0) {
            userDao.insertAll(
                listOf(
                    UserEntity(id = "user-owner", name = "Owner Lokasir", pin = "1234", role = UserRole.OWNER),
                    UserEntity(id = "user-kasir", name = "Kasir Pagi", pin = "0000", role = UserRole.CASHIER)
                )
            )
        }

        val settingsDao = db.storeSettingsDao()
        if (settingsDao.getSettings() == null) {
            settingsDao.upsertSettings(StoreSettingsEntity())
        }

        val menuDao = db.menuDao()
        if (menuDao.countCategories() > 0) return

        val catCoffee = CategoryEntity(id = "cat-coffee", name = "Coffee", sortOrder = 1)
        val catNonCoffee = CategoryEntity(id = "cat-non-coffee", name = "Non-Coffee", sortOrder = 2)
        val catPastry = CategoryEntity(id = "cat-pastry", name = "Pastry", sortOrder = 3)
        val catBottle = CategoryEntity(id = "cat-bottle", name = "Botolan", sortOrder = 4)
        menuDao.insertCategories(listOf(catCoffee, catNonCoffee, catPastry, catBottle))

        // Modifier Groups
        val grpTemp = ModifierGroupEntity(id = "mod-temp", name = "Suhu", isRequired = true, maxSelection = 1, sortOrder = 1)
        val grpSize = ModifierGroupEntity(id = "mod-size", name = "Ukuran Cup", isRequired = true, maxSelection = 1, sortOrder = 2)
        val grpSugar = ModifierGroupEntity(id = "mod-sugar", name = "Tingkat Gula", isRequired = false, maxSelection = 1, sortOrder = 3)
        val grpIce = ModifierGroupEntity(id = "mod-ice", name = "Tingkat Es", isRequired = false, maxSelection = 1, sortOrder = 4)
        val grpAddOn = ModifierGroupEntity(id = "mod-addon", name = "Add-On", isRequired = false, maxSelection = 5, sortOrder = 5)
        menuDao.insertModifierGroups(listOf(grpTemp, grpSize, grpSugar, grpIce, grpAddOn))

        val options = listOf(
            // Suhu
            ModifierOptionEntity(id = "opt-ice", groupId = grpTemp.id, name = "Iced", extraPrice = 0, isDefault = true, sortOrder = 1),
            ModifierOptionEntity(id = "opt-hot", groupId = grpTemp.id, name = "Hot", extraPrice = 0, isDefault = false, sortOrder = 2),
            // Ukuran
            ModifierOptionEntity(id = "opt-reg", groupId = grpSize.id, name = "Regular", extraPrice = 0, isDefault = true, sortOrder = 1),
            ModifierOptionEntity(id = "opt-lrg", groupId = grpSize.id, name = "Large", extraPrice = 5000, isDefault = false, sortOrder = 2),
            // Gula
            ModifierOptionEntity(id = "opt-sugar-normal", groupId = grpSugar.id, name = "Normal Sugar", extraPrice = 0, isDefault = true, sortOrder = 1),
            ModifierOptionEntity(id = "opt-sugar-less", groupId = grpSugar.id, name = "Less Sugar", extraPrice = 0, isDefault = false, sortOrder = 2),
            ModifierOptionEntity(id = "opt-sugar-no", groupId = grpSugar.id, name = "No Sugar", extraPrice = 0, isDefault = false, sortOrder = 3),
            // Es
            ModifierOptionEntity(id = "opt-ice-normal", groupId = grpIce.id, name = "Normal Ice", extraPrice = 0, isDefault = true, sortOrder = 1),
            ModifierOptionEntity(id = "opt-ice-less", groupId = grpIce.id, name = "Less Ice", extraPrice = 0, isDefault = false, sortOrder = 2),
            // Add-On
            ModifierOptionEntity(id = "opt-extra-shot", groupId = grpAddOn.id, name = "Extra Espresso Shot", extraPrice = 6000, sortOrder = 1),
            ModifierOptionEntity(id = "opt-oat-milk", groupId = grpAddOn.id, name = "Ganti Oat Milk", extraPrice = 8000, sortOrder = 2),
            ModifierOptionEntity(id = "opt-caramel", groupId = grpAddOn.id, name = "Caramel Syrup", extraPrice = 5000, sortOrder = 3),
            ModifierOptionEntity(id = "opt-whipped", groupId = grpAddOn.id, name = "Whipped Cream", extraPrice = 5000, sortOrder = 4)
        )
        menuDao.insertModifierOptions(options)

        val products = listOf(
            // Coffee
            ProductEntity(id = "prod-kopsus", categoryId = catCoffee.id, name = "Kopi Susu Gula Aren", description = "Espresso, susu segar, gula aren organik", price = 24000),
            ProductEntity(id = "prod-americano", categoryId = catCoffee.id, name = "Americano", description = "Double shot espresso & air mineral", price = 20000),
            ProductEntity(id = "prod-latte", categoryId = catCoffee.id, name = "Caffe Latte", description = "Espresso lembut dengan steamed milk", price = 26000),
            ProductEntity(id = "prod-cappuccino", categoryId = catCoffee.id, name = "Cappuccino", description = "Espresso dengan microfoam tebal", price = 26000),
            ProductEntity(id = "prod-caramel-macchiato", categoryId = catCoffee.id, name = "Caramel Macchiato", description = "Latte dengan vanilla & saus karamel", price = 30000),
            ProductEntity(id = "prod-v60", categoryId = catCoffee.id, name = "Manual Brew V60", description = "Single origin arabica pilihan", price = 28000),
            // Non-Coffee
            ProductEntity(id = "prod-matcha", categoryId = catNonCoffee.id, name = "Matcha Latte", description = "Uji matcha Jepang & susu segar", price = 28000),
            ProductEntity(id = "prod-chocolate", categoryId = catNonCoffee.id, name = "Belgian Chocolate", description = "Cokelat pekat creamy", price = 27000),
            ProductEntity(id = "prod-lychee-tea", categoryId = catNonCoffee.id, name = "Lychee Iced Tea", description = "Teh melati segar dengan buah leci", price = 22000),
            // Pastry (trackStock = true)
            ProductEntity(id = "prod-croissant", categoryId = catPastry.id, name = "Butter Croissant", description = "Flaky French butter croissant", price = 25000, trackStock = true, stockQty = 15),
            ProductEntity(id = "prod-pain-choco", categoryId = catPastry.id, name = "Pain au Chocolat", description = "Pastry renyah isi dark chocolate", price = 28000, trackStock = true, stockQty = 12),
            ProductEntity(id = "prod-brownies", categoryId = catPastry.id, name = "Fudgy Brownies", description = "Potongan brownies cokelat lumer", price = 22000, trackStock = true, stockQty = 10),
            // Botolan (trackStock = true)
            ProductEntity(id = "prod-kopsus-1l", categoryId = catBottle.id, name = "Kopi Susu 1 Liter", description = "Kemasan botol 1000ml untuk rame-rame", price = 85000, trackStock = true, stockQty = 8),
            ProductEntity(id = "prod-coldbrew-250", categoryId = catBottle.id, name = "Cold Brew 250ml", description = "Seduh dingin 16 jam, rasa halus", price = 32000, trackStock = true, stockQty = 10)
        )
        menuDao.insertProducts(products)

        val coffeeAndNonCoffeeIds = products
            .filter { it.categoryId == catCoffee.id || it.categoryId == catNonCoffee.id }
            .map { it.id }

        val refs = buildList {
            for (pid in coffeeAndNonCoffeeIds) {
                add(ProductModifierGroupCrossRef(pid, grpTemp.id))
                add(ProductModifierGroupCrossRef(pid, grpSize.id))
                add(ProductModifierGroupCrossRef(pid, grpSugar.id))
                add(ProductModifierGroupCrossRef(pid, grpIce.id))
                add(ProductModifierGroupCrossRef(pid, grpAddOn.id))
            }
        }
        menuDao.insertProductModifierRefs(refs)
    }
}
