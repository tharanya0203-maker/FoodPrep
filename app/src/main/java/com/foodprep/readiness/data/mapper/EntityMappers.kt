package com.foodprep.readiness.data.mapper

import com.foodprep.readiness.data.local.db.ChecklistItemEntity
import com.foodprep.readiness.data.local.db.EmergencyFoodEntryEntity
import com.foodprep.readiness.data.local.db.FoodItemEntity
import com.foodprep.readiness.data.local.db.WaterEntryEntity
import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.EmergencyFoodEntry
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.model.WaterEntry
import com.foodprep.readiness.domain.model.WaterSourceType

fun FoodItemEntity.toDomain(): FoodItem = FoodItem(
    id = id,
    name = name,
    category = FoodCategory.fromName(category),
    quantity = quantity,
    unit = unit,
    caloriesPerUnit = caloriesPerUnit,
    expiryDateEpochDay = expiryDateEpochDay,
    storageLocation = StorageLocation.fromName(storageLocation),
    lotOrBarcode = lotOrBarcode,
    notes = notes,
    isFavorite = isFavorite,
    updatedAtEpochMillis = updatedAtEpochMillis
)

fun FoodItem.toEntity(): FoodItemEntity = FoodItemEntity(
    id = id,
    name = name.trim(),
    category = category.name,
    quantity = quantity.coerceAtLeast(0.0),
    unit = unit.trim().ifEmpty { "units" },
    caloriesPerUnit = caloriesPerUnit.coerceAtLeast(0),
    expiryDateEpochDay = expiryDateEpochDay,
    storageLocation = storageLocation.name,
    lotOrBarcode = lotOrBarcode.trim(),
    notes = notes.trim(),
    isFavorite = isFavorite,
    updatedAtEpochMillis = updatedAtEpochMillis
)

fun WaterEntryEntity.toDomain(): WaterEntry = WaterEntry(
    id = id,
    label = label,
    sourceType = WaterSourceType.fromName(sourceType),
    containerCount = containerCount,
    litersPerContainer = litersPerContainer,
    lastRotatedEpochDay = lastRotatedEpochDay,
    rotationIntervalDays = rotationIntervalDays,
    treated = treated,
    storageLocation = StorageLocation.fromName(storageLocation),
    notes = notes
)

fun WaterEntry.toEntity(): WaterEntryEntity = WaterEntryEntity(
    id = id,
    label = label.trim(),
    sourceType = sourceType.name,
    containerCount = containerCount.coerceAtLeast(0),
    litersPerContainer = litersPerContainer.coerceAtLeast(0.1),
    lastRotatedEpochDay = lastRotatedEpochDay,
    rotationIntervalDays = rotationIntervalDays.coerceAtLeast(1),
    treated = treated,
    storageLocation = storageLocation.name,
    notes = notes.trim()
)

fun ChecklistItemEntity.toDomain(): ReadinessChecklistItem = ReadinessChecklistItem(
    id = id,
    title = title,
    description = description,
    category = ChecklistCategory.fromName(category),
    isCompleted = isCompleted,
    isCustom = isCustom,
    priority = priority
)

fun ReadinessChecklistItem.toEntity(): ChecklistItemEntity = ChecklistItemEntity(
    id = id,
    title = title.trim(),
    description = description.trim(),
    category = category.name,
    isCompleted = isCompleted,
    isCustom = isCustom,
    priority = priority.coerceIn(1, 3)
)

fun EmergencyFoodEntryEntity.toDomain(): EmergencyFoodEntry = EmergencyFoodEntry(
    id = id,
    name = name,
    prepCategory = PrepCategory.fromId(prepCategoryId),
    pantryCategory = FoodCategory.fromName(pantryCategory),
    description = description,
    storageInstructions = storageInstructions,
    shelfLifeConditions = shelfLifeConditions,
    preparationSteps = preparationSteps,
    equipmentNeeded = equipmentNeeded,
    allergens = allergens,
    dietaryTags = dietaryTags,
    noCookReady = noCookReady,
    sourceNote = sourceNote
)
