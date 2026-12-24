package com.foodprep.readiness

import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.model.UnitSystem
import com.foodprep.readiness.domain.model.WaterEntry
import com.foodprep.readiness.domain.model.WaterSourceType
import com.foodprep.readiness.domain.usecase.ReadinessCalculator
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadinessCalculatorTest {

    private val calculator = ReadinessCalculator()
    private val fixedToday = LocalDate.of(2026, 6, 1)

    @Test
    fun `empty inventory produces zero overall score and balanced warning`() {
        val settings = HouseholdSettings(adults = 2, children = 0, targetDays = 7)
        val summary = calculator.calculate(
            foodItems = emptyList(),
            waterEntries = emptyList(),
            checklistItems = emptyList(),
            settings = settings,
            today = fixedToday
        )

        assertEquals(0, summary.overallScore)
        assertEquals(0, summary.foodScore)
        assertEquals(0, summary.waterScore)
        assertEquals("Vulnerable", summary.readinessTier)
        assertEquals("No food or water logged", summary.limitingFactor)
    }

    @Test
    fun `expired food is excluded from usable calories and lowers freshness`() {
        val settings = HouseholdSettings(adults = 1, children = 0, targetDays = 1, caloriesPerAdultPerDay = 2000)
        val fresh = FoodItem(
            id = 1,
            name = "Rice",
            category = FoodCategory.GRAINS,
            quantity = 1.0,
            unit = "bag",
            caloriesPerUnit = 2000,
            expiryDateEpochDay = fixedToday.plusDays(120).toEpochDay(),
            storageLocation = StorageLocation.PANTRY
        )
        val expired = FoodItem(
            id = 2,
            name = "Old Crackers",
            category = FoodCategory.SNACKS,
            quantity = 1.0,
            unit = "box",
            caloriesPerUnit = 1500,
            expiryDateEpochDay = fixedToday.minusDays(5).toEpochDay(),
            storageLocation = StorageLocation.CLOSET
        )

        val summary = calculator.calculate(
            foodItems = listOf(fresh, expired),
            waterEntries = emptyList(),
            checklistItems = emptyList(),
            settings = settings,
            today = fixedToday
        )

        assertEquals(3500L, summary.totalCaloriesAvailable)
        assertEquals(2000L, summary.usableCalories)
        assertEquals(1, summary.expiredCount)
        assertEquals(100, summary.foodScore)
        assertEquals(80, summary.freshnessScore)
    }

    @Test
    fun `limiting factor selects water when water days are lower than food days`() {
        val settings = HouseholdSettings(
            adults = 1,
            children = 0,
            targetDays = 10,
            caloriesPerAdultPerDay = 2000,
            waterLitersPerPersonPerDay = 4.0
        )
        val food = FoodItem(
            id = 1,
            name = "Oats",
            category = FoodCategory.GRAINS,
            quantity = 10.0,
            unit = "kg",
            caloriesPerUnit = 2000, // 10 days food
            expiryDateEpochDay = fixedToday.plusDays(200).toEpochDay(),
            storageLocation = StorageLocation.PANTRY
        )
        val water = WaterEntry(
            id = 1,
            label = "Water Jug",
            sourceType = WaterSourceType.FIVE_GAL_JUG,
            containerCount = 1,
            litersPerContainer = 12.0, // 3 days water
            lastRotatedEpochDay = fixedToday.minusDays(10).toEpochDay()
        )
        val checklist = listOf(
            ReadinessChecklistItem(
                id = 1,
                title = "Can opener",
                category = ChecklistCategory.COOKING_EQUIPMENT,
                isCompleted = true
            )
        )

        val summary = calculator.calculate(
            foodItems = listOf(food),
            waterEntries = listOf(water),
            checklistItems = checklist,
            settings = settings,
            today = fixedToday
        )

        assertEquals(10.0, summary.foodDaysCovered, 0.01)
        assertEquals(3.0, summary.waterDaysCovered, 0.01)
        assertEquals(3.0, summary.estimatedSurvivalDays, 0.01)
        assertEquals("Water supply", summary.limitingFactor)
        assertEquals(100, summary.checklistScore)
    }

    @Test
    fun `export report includes key sections and flagged items`() {
        val settings = HouseholdSettings(
            adults = 2,
            children = 0,
            targetDays = 3,
            unitSystem = UnitSystem.IMPERIAL
        )
        val urgentItem = FoodItem(
            id = 1,
            name = "Canned Tuna",
            category = FoodCategory.PROTEIN,
            quantity = 2.0,
            unit = "cans",
            caloriesPerUnit = 300,
            expiryDateEpochDay = fixedToday.plusDays(10).toEpochDay(),
            storageLocation = StorageLocation.PANTRY
        )
        val summary = calculator.calculate(
            foodItems = listOf(urgentItem),
            waterEntries = emptyList(),
            checklistItems = emptyList(),
            settings = settings,
            today = fixedToday
        )

        val report = calculator.buildExportReport(
            summary = summary,
            foodItems = listOf(urgentItem),
            waterEntries = emptyList(),
            checklistItems = emptyList(),
            settings = settings,
            today = fixedToday
        )

        assertTrue(report.contains("FOODPREP — EMERGENCY READINESS REPORT"))
        assertTrue(report.contains("PRIORITY ROTATION / EXPIRING ITEMS"))
        assertTrue(report.contains("Canned Tuna"))
        assertTrue(report.contains("gal"))
    }
}
