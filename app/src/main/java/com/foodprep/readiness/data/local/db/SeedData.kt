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
        // 1. Drinking Water (4)
        ChecklistItemEntity(
            title = "3-day+ sealed drinking water reserve",
            description = "At least 3.8 L (1 gal) per person per day minimum — more for hot climates, illness, or pets.",
            category = ChecklistCategory.DRINKING_WATER.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Portable water filter (0.1 micron)",
            description = "Hollow-fiber squeeze or gravity filter for emergency water backup.",
            category = ChecklistCategory.DRINKING_WATER.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Unscented household bleach (fresh bottle)",
            description = "6%–8.25% sodium hypochlorite for emergency disinfection (8 drops/gal, wait 30 min).",
            category = ChecklistCategory.DRINKING_WATER.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Electrolyte / oral rehydration packets",
            description = "Supports safe hydration during heatwaves, fever, or heavy physical effort.",
            category = ChecklistCategory.DRINKING_WATER.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),

        // 2. Food Supplies (4)
        ChecklistItemEntity(
            title = "72-hour no-cook meal reserve packed",
            description = "Nut butter, meal bars, crackers, ready-to-eat beans/fish requiring zero power.",
            category = ChecklistCategory.FOOD_SUPPLIES.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Shelf-stable grain & protein base stocked",
            description = "White rice, rolled oats, dried lentils, canned beans, tuna, or chicken.",
            category = ChecklistCategory.FOOD_SUPPLIES.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Fruits, vegetables & comfort foods",
            description = "Canned produce, dried fruit, tea/coffee, honey (>12 mo old only), and seasonings.",
            category = ChecklistCategory.FOOD_SUPPLIES.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),
        ChecklistItemEntity(
            title = "Go-bag portable rations rotated",
            description = "Keep 2–3 days of lightweight food per household member inside evacuation packs.",
            category = ChecklistCategory.FOOD_SUPPLIES.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),

        // 3. Storage (4)
        ChecklistItemEntity(
            title = "Airtight pest-proof bins for dry staples",
            description = "Protect rice, oats, pasta, and crackers from moisture, insects, and rodents.",
            category = ChecklistCategory.STORAGE.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "FIFO shelf rotation & lid date labeling",
            description = "Move newer items to the back and mark purchase month clearly on cans/jugs.",
            category = ChecklistCategory.STORAGE.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Freezer & refrigerator thermometers placed",
            description = "Verify safe 4°C (40°F) threshold during and after power interruptions.",
            category = ChecklistCategory.STORAGE.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),
        ChecklistItemEntity(
            title = "Elevated cool, dark storage zone audited",
            description = "Keep cans and water jugs off damp concrete and away from water heaters/heat swings.",
            category = ChecklistCategory.STORAGE.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),

        // 4. Cooking Equipment (4)
        ChecklistItemEntity(
            title = "Manual can opener (primary + backup)",
            description = "Non-electric heavy-duty opener stored directly beside canned goods.",
            category = ChecklistCategory.COOKING_EQUIPMENT.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Outdoor camp stove & sealed fuel canisters",
            description = "Strictly for outdoor ventilated use only — never operate indoors (CO hazard).",
            category = ChecklistCategory.COOKING_EQUIPMENT.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Waterproof matches, lighter & ferro rod",
            description = "Keep two independent fire-starting methods sealed dry.",
            category = ChecklistCategory.COOKING_EQUIPMENT.name,
            isCompleted = true,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Headlamps, lantern & disposable tableware",
            description = "Hands-free prep light plus paper plates/cups to reduce dishwashing water use.",
            category = ChecklistCategory.COOKING_EQUIPMENT.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),

        // 5. Dietary Needs (4)
        ChecklistItemEntity(
            title = "Laminated household allergy & diet sheet",
            description = "List allergies, intolerances, medical restrictions, and safe meal pairings per person.",
            category = ChecklistCategory.DIETARY_NEEDS.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Dedicated allergen-free / GF storage bin",
            description = "Separate certified gluten-free or nut-free staples with dedicated clean utensils.",
            category = ChecklistCategory.DIETARY_NEEDS.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        ),
        ChecklistItemEntity(
            title = "Infant formula or special medical nutrition",
            description = "Verify strict printed 'Use By' dates monthly; prefer ready-to-feed when water is uncertain.",
            category = ChecklistCategory.DIETARY_NEEDS.name,
            isCompleted = false,
            isCustom = false,
            priority = 1
        ),
        ChecklistItemEntity(
            title = "Low-sodium, diabetic & pet food backups",
            description = "Include glucose tablets/juice boxes, low-sodium soups, and sealed pet rations if applicable.",
            category = ChecklistCategory.DIETARY_NEEDS.name,
            isCompleted = false,
            isCustom = false,
            priority = 2
        )
    )
}
