package com.foodprep.readiness.ui.categories

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.foodprep.readiness.domain.model.PrepCategory
import com.foodprep.readiness.ui.theme.BerryWarm
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.FreshMintPale
import com.foodprep.readiness.ui.theme.LeafGold
import com.foodprep.readiness.ui.theme.WaterBlueLight
import com.foodprep.readiness.ui.theme.WaterSoftLight

data class PrepCategoryVisual(
    val icon: ImageVector,
    val tint: Color,
    val container: Color
)

fun PrepCategory.visual(): PrepCategoryVisual = when (this) {
    PrepCategory.READY_TO_EAT -> PrepCategoryVisual(
        icon = Icons.Rounded.Bolt,
        tint = Color(0xFFB56911),
        container = Color(0xFFFFF1D6)
    )
    PrepCategory.SHELF_STABLE -> PrepCategoryVisual(
        icon = Icons.Rounded.Grain,
        tint = ForestGreen,
        container = Color(0xFFF6EEDB)
    )
    PrepCategory.CANNED_FOODS -> PrepCategoryVisual(
        icon = Icons.Rounded.TakeoutDining,
        tint = BerryWarm,
        container = Color(0xFFFAE8E3)
    )
    PrepCategory.DRINKING_WATER -> PrepCategoryVisual(
        icon = Icons.Rounded.WaterDrop,
        tint = WaterBlueLight,
        container = WaterSoftLight
    )
    PrepCategory.BASIC_SUPPLIES -> PrepCategoryVisual(
        icon = Icons.Rounded.Build,
        tint = ForestGreen,
        container = FreshMintPale
    )
    PrepCategory.SPECIAL_DIETARY -> PrepCategoryVisual(
        icon = Icons.Rounded.HealthAndSafety,
        tint = Color(0xFFAD4E5E),
        container = Color(0xFFFBE9ED)
    )
    PrepCategory.FOOD_STORAGE -> PrepCategoryVisual(
        icon = Icons.Rounded.Inventory2,
        tint = FreshGreen,
        container = Color(0xFFE7F5EC)
    )
    PrepCategory.MEAL_PLANNING -> PrepCategoryVisual(
        icon = Icons.Rounded.CalendarMonth,
        tint = LeafGold,
        container = Color(0xFFFCF3DF)
    )
}
