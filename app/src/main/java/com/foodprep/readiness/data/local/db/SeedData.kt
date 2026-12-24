package com.foodprep.readiness.data.local.db

import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.model.WaterSourceType
import java.time.LocalDate

object SeedData {

    fun starterFoodItems(today: LocalDate = LocalDate.now()): List<FoodItemEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            FoodItemEntity(
                name = "Long-Grain White Rice",
                category = FoodCategory.GRAINS.name,
                quantity = 10.0,
                unit = "kg",
                caloriesPerUnit = 3650,
                expiryDateEpochDay = today.plusDays(720).toEpochDay(),
                storageLocation = StorageLocation.BASEMENT.name,
                lotOrBarcode = "MYLAR-R01",
                notes = "Sealed in Mylar bags with O2 absorbers",
                isFavorite = true,
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "Rolled Oats",
                category = FoodCategory.GRAINS.name,
                quantity = 4.0,
                unit = "kg",
                caloriesPerUnit = 3790,
                expiryDateEpochDay = today.plusDays(240).toEpochDay(),
                storageLocation = StorageLocation.PANTRY.name,
                lotOrBarcode = "OAT-24B",
                notes = "Works hot or soaked cold for no-power meals",
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "Canned Black Beans",
                category = FoodCategory.PROTEIN.name,
                quantity = 12.0,
                unit = "cans",
                caloriesPerUnit = 400,
                expiryDateEpochDay = today.plusDays(410).toEpochDay(),
                storageLocation = StorageLocation.PANTRY.name,
                lotOrBarcode = "BB-882",
                notes = "No-salt added, ready to eat straight from can",
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "Canned Tuna in Oil",
                category = FoodCategory.PROTEIN.name,
                quantity = 10.0,
                unit = "cans",
                caloriesPerUnit = 330,
                expiryDateEpochDay = today.plusDays(21).toEpochDay(),
                storageLocation = StorageLocation.PANTRY.name,
                lotOrBarcode = "TN-104",
                notes = "Rotate into weekly lunches soon",
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "Creamy Peanut Butter",
                category = FoodCategory.OILS_FATS.name,
                quantity = 3.0,
                unit = "jars",
                caloriesPerUnit = 2660,
                expiryDateEpochDay = today.plusDays(68).toEpochDay(),
                storageLocation = StorageLocation.CLOSET.name,
                lotOrBarcode = "PB-411",
                notes = "High calorie density, zero cooking needed",
                isFavorite = true,
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "Freeze-Dried Meal Pouches",
                category = FoodCategory.FREEZE_DRIED.name,
                quantity = 8.0,
                unit = "pouches",
                caloriesPerUnit = 620,
                expiryDateEpochDay = today.plusDays(1825).toEpochDay(),
                storageLocation = StorageLocation.GO_BAG.name,
                lotOrBarcode = "FD-901",
                notes = "Add boiling water; ideal for evacuation",
                isFavorite = true,
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "Powdered Whole Milk",
                category = FoodCategory.DAIRY.name,
                quantity = 2.0,
                unit = "tins",
                caloriesPerUnit = 2000,
                expiryDateEpochDay = today.plusDays(180).toEpochDay(),
                storageLocation = StorageLocation.PANTRY.name,
                lotOrBarcode = "MK-219",
                notes = "Keep sealed dry; mix 1:3 with potable water",
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "Canned Mixed Vegetables",
                category = FoodCategory.CANNED.name,
                quantity = 8.0,
                unit = "cans",
                caloriesPerUnit = 210,
                expiryDateEpochDay = today.plusDays(340).toEpochDay(),
                storageLocation = StorageLocation.PANTRY.name,
                lotOrBarcode = "MV-502",
                notes = "Liquid inside can also provides hydration",
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "High-Energy Trail Mix",
                category = FoodCategory.SNACKS.name,
                quantity = 6.0,
                unit = "bags",
                caloriesPerUnit = 1350,
                expiryDateEpochDay = today.plusDays(14).toEpochDay(),
                storageLocation = StorageLocation.VEHICLE.name,
                lotOrBarcode = "TM-032",
                notes = "Check heat exposure inside vehicle kit",
                updatedAtEpochMillis = now
            ),
            FoodItemEntity(
                name = "Electrolyte Drink Packets",
                category = FoodCategory.STAPLES.name,
                quantity = 2.0,
                unit = "boxes",
                caloriesPerUnit = 250,
                expiryDateEpochDay = today.plusDays(500).toEpochDay(),
                storageLocation = StorageLocation.GO_BAG.name,
                lotOrBarcode = "EL-710",
                notes = "Vital during heatwaves and illness",
                updatedAtEpochMillis = now
            )
        )
    }

    fun starterWaterEntries(today: LocalDate = LocalDate.now()): List<WaterEntryEntity> = listOf(
        WaterEntryEntity(
            label = "Bottled Spring Water Cases",
            sourceType = WaterSourceType.BOTTLED_CASE.name,
            containerCount = 4,
            litersPerContainer = 12.0,
            lastRotatedEpochDay = today.minusDays(45).toEpochDay(),
            rotationIntervalDays = 365,
            treated = true,
            storageLocation = StorageLocation.CLOSET.name,
            notes = "24 × 500 mL bottles per case, factory sealed"
        ),
        WaterEntryEntity(
            label = "Food-Grade 5-Gal Stackable Jugs",
            sourceType = WaterSourceType.FIVE_GAL_JUG.name,
            containerCount = 3,
            litersPerContainer = 18.9,
            lastRotatedEpochDay = today.minusDays(150).toEpochDay(),
            rotationIntervalDays = 180,
            treated = true,
            storageLocation = StorageLocation.BASEMENT.name,
            notes = "Keep off bare concrete using wooden pallet"
        ),
        WaterEntryEntity(
            label = "Evacuation Water Pouches",
            sourceType = WaterSourceType.COLLAPSIBLE_CUBE.name,
            containerCount = 2,
            litersPerContainer = 5.0,
            lastRotatedEpochDay = today.minusDays(20).toEpochDay(),
            rotationIntervalDays = 180,
            treated = true,
            storageLocation = StorageLocation.GO_BAG.name,
            notes = "Lightweight grab-and-go hydration"
        )
    )

    fun starterChecklistItems(): List<ChecklistItemEntity> = listOf(
        ChecklistItemEntity(
            title = "Manual can opener (non-electric)",
            description = "Store a backup heavy-duty manual opener with your canned goods.",
            category = ChecklistCategory.GEAR_TOOLS.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Camp stove & sealed fuel canisters",
            description = "For safe outdoor heating only — never burn indoors due to CO risk.",
            category = ChecklistCategory.COOKING_POWER.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Battery / solar lantern & headlamps",
            description = "Hands-free lighting for safe meal prep during blackouts.",
            category = ChecklistCategory.COOKING_POWER.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Portable water filter (0.1 micron)",
            description = "Hollow-fiber gravity or squeeze filter for backup disinfection.",
            category = ChecklistCategory.SANITATION.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Unscented household bleach (fresh bottle)",
            description = "6%–8.25% sodium hypochlorite for emergency water purification; replace yearly.",
            category = ChecklistCategory.SANITATION.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Freezer & refrigerator thermometer",
            description = "Helps verify safe 4°C (40°F) threshold after power interruptions.",
            category = ChecklistCategory.SANITATION.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),
        ChecklistItemEntity(
            title = "Waterproof matches & ferro rod",
            description = "Two independent fire-starting methods stored dry.",
            category = ChecklistCategory.GEAR_TOOLS.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Disposable plates, cups & heavy foil",
            description = "Reduces drinking water spent washing dishes during outages.",
            category = ChecklistCategory.GEAR_TOOLS.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),
        ChecklistItemEntity(
            title = "Label shelves by earliest expiry (FIFO)",
            description = "Move newest purchases to the back so older stock rotates first.",
            category = ChecklistCategory.ROTATION.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Quarterly pantry audit scheduled",
            description = "Inspect seals, check for dents/rust, pests, or moisture damage.",
            category = ChecklistCategory.ROTATION.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),
        ChecklistItemEntity(
            title = "Printed meal plan & dietary allergy sheet",
            description = "Laminated reference of no-cook meals and safe foods per member.",
            category = ChecklistCategory.DOCUMENTS.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),
        ChecklistItemEntity(
            title = "NOAA / hand-crank emergency radio",
            description = "Receive boil-water advisories and weather alerts with no cell network.",
            category = ChecklistCategory.DOCUMENTS.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "72-hour no-cook food packed in Go-Bag",
            description = "Bars, nut butter packets, ready-to-eat pouches requiring zero prep.",
            category = ChecklistCategory.GO_BAG.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Stainless steel bottle & water tablets",
            description = "Allows boiling and chemical backup on the move.",
            category = ChecklistCategory.GO_BAG.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        )
    )
}
