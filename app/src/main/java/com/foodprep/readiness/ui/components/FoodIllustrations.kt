package com.foodprep.readiness.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.ui.theme.BerryWarm
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.ForestGreenDeep
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.FreshGreenBright
import com.foodprep.readiness.ui.theme.FreshMintPale
import com.foodprep.readiness.ui.theme.FreshMintSoft
import com.foodprep.readiness.ui.theme.GrainCream
import com.foodprep.readiness.ui.theme.LeafGold
import com.foodprep.readiness.ui.theme.PureWhite
import com.foodprep.readiness.ui.theme.WarmCream
import com.foodprep.readiness.ui.theme.WarmCreamDeep
import com.foodprep.readiness.ui.theme.WarmCreamSoft
import com.foodprep.readiness.ui.theme.WaterBlueLight

/**
 * Crisp FoodPrep brand emblem: shield with warm grain/leaf mark.
 */
@Composable
fun FoodPrepLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.30f))
            .background(
                Brush.linearGradient(
                    colors = listOf(ForestGreenDeep, ForestGreen, FreshGreen)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height

            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.06f)
                lineTo(w * 0.88f, h * 0.22f)
                lineTo(w * 0.88f, h * 0.52f)
                cubicTo(w * 0.88f, h * 0.74f, w * 0.70f, h * 0.88f, w * 0.50f, h * 0.94f)
                cubicTo(w * 0.30f, h * 0.88f, w * 0.12f, h * 0.74f, w * 0.12f, h * 0.52f)
                lineTo(w * 0.12f, h * 0.22f)
                close()
            }
            drawPath(shield, color = PureWhite.copy(alpha = 0.96f))

            val leaf = Path().apply {
                moveTo(w * 0.50f, h * 0.24f)
                cubicTo(w * 0.70f, h * 0.38f, w * 0.70f, h * 0.64f, w * 0.50f, h * 0.72f)
                cubicTo(w * 0.30f, h * 0.64f, w * 0.30f, h * 0.38f, w * 0.50f, h * 0.24f)
                close()
            }
            drawPath(
                leaf,
                brush = Brush.verticalGradient(colors = listOf(FreshGreenBright, ForestGreen))
            )
            drawLine(
                color = WarmCream,
                start = Offset(w * 0.50f, h * 0.36f),
                end = Offset(w * 0.50f, h * 0.72f),
                strokeWidth = w * 0.06f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Scenic hero artwork representing stocked emergency pantry staples:
 * mason jar of golden grains, reserve tin can, water bottle, and fresh leaves.
 */
@Composable
fun FoodPrepHeroIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft glowing cream sun circle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(FreshMintSoft.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w * 0.56f, h * 0.42f),
                radius = h * 0.55f
            ),
            radius = h * 0.55f,
            center = Offset(w * 0.56f, h * 0.42f)
        )

        // Subtle curved shelf hill
        val hill = Path().apply {
            moveTo(0f, h * 0.84f)
            quadraticTo(w * 0.5f, h * 0.70f, w, h * 0.86f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hill, color = FreshGreenBright.copy(alpha = 0.30f))

        // Decorative back leaf left
        val backLeaf = Path().apply {
            moveTo(w * 0.16f, h * 0.80f)
            quadraticTo(w * 0.02f, h * 0.50f, w * 0.18f, h * 0.28f)
            quadraticTo(w * 0.30f, h * 0.50f, w * 0.16f, h * 0.80f)
            close()
        }
        drawPath(backLeaf, color = FreshGreenBright.copy(alpha = 0.75f))
        drawLine(
            color = ForestGreen.copy(alpha = 0.45f),
            start = Offset(w * 0.16f, h * 0.78f),
            end = Offset(w * 0.18f, h * 0.38f),
            strokeWidth = w * 0.015f,
            cap = StrokeCap.Round
        )

        // Tall Water Reserve Bottle (right background)
        val bottleLeft = w * 0.67f
        val bottleWidth = w * 0.22f
        val bottleTop = h * 0.30f
        drawRoundRect(
            color = Color(0xFFD6EEF8),
            topLeft = Offset(bottleLeft, bottleTop),
            size = Size(bottleWidth, h * 0.53f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        // Bottle neck & cap
        drawRoundRect(
            color = PureWhite.copy(alpha = 0.9f),
            topLeft = Offset(bottleLeft + bottleWidth * 0.25f, bottleTop - h * 0.09f),
            size = Size(bottleWidth * 0.5f, h * 0.11f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawRoundRect(
            color = WaterBlueLight,
            topLeft = Offset(bottleLeft + bottleWidth * 0.20f, bottleTop - h * 0.13f),
            size = Size(bottleWidth * 0.6f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        // Water wave inside bottle
        drawRoundRect(
            color = WaterBlueLight.copy(alpha = 0.55f),
            topLeft = Offset(bottleLeft + w * 0.015f, bottleTop + h * 0.18f),
            size = Size(bottleWidth - w * 0.03f, h * 0.33f),
            cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
        )
        drawLine(
            color = PureWhite.copy(alpha = 0.7f),
            start = Offset(bottleLeft + bottleWidth * 0.24f, bottleTop + h * 0.08f),
            end = Offset(bottleLeft + bottleWidth * 0.24f, bottleTop + h * 0.44f),
            strokeWidth = w * 0.018f,
            cap = StrokeCap.Round
        )

        // Glass Mason Jar of Grains (center foreground)
        val jarLeft = w * 0.31f
        val jarWidth = w * 0.33f
        val jarTop = h * 0.26f
        val jarHeight = h * 0.58f
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(jarLeft, jarTop),
            size = Size(jarWidth, jarHeight),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Warm golden grain fill inside jar
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(LeafGold, Color(0xFFD98E2B)),
                startY = jarTop + h * 0.16f,
                endY = jarTop + jarHeight
            ),
            topLeft = Offset(jarLeft + w * 0.025f, jarTop + h * 0.16f),
            size = Size(jarWidth - w * 0.05f, jarHeight - h * 0.185f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        // Grain seed dots
        val dots = listOf(
            Offset(0.39f, 0.55f), Offset(0.46f, 0.49f), Offset(0.54f, 0.58f),
            Offset(0.42f, 0.67f), Offset(0.50f, 0.64f), Offset(0.56f, 0.72f),
            Offset(0.38f, 0.73f)
        )
        dots.forEach { pt ->
            drawCircle(
                color = GrainCream.copy(alpha = 0.85f),
                radius = w * 0.016f,
                center = Offset(w * pt.x, h * pt.y)
            )
        }
        // Cream label band across jar
        drawRoundRect(
            color = WarmCream,
            topLeft = Offset(jarLeft + w * 0.03f, jarTop + h * 0.22f),
            size = Size(jarWidth - w * 0.06f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawLine(
            color = ForestGreen,
            start = Offset(jarLeft + w * 0.07f, jarTop + h * 0.28f),
            end = Offset(jarLeft + jarWidth - w * 0.07f, jarTop + h * 0.28f),
            strokeWidth = w * 0.022f,
            cap = StrokeCap.Round
        )
        // Jar lid (Forest Green metal lid)
        drawRoundRect(
            color = FreshGreenBright,
            topLeft = Offset(jarLeft + w * 0.04f, jarTop - h * 0.06f),
            size = Size(jarWidth - w * 0.08f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
        )
        drawRoundRect(
            color = PureWhite.copy(alpha = 0.4f),
            topLeft = Offset(jarLeft + w * 0.07f, jarTop - h * 0.04f),
            size = Size(jarWidth * 0.35f, h * 0.02f),
            cornerRadius = CornerRadius(w * 0.01f, w * 0.01f)
        )

        // Small Reserve Tin Can (left foreground)
        val canLeft = w * 0.11f
        val canWidth = w * 0.25f
        val canTop = h * 0.50f
        val canHeight = h * 0.35f
        drawRoundRect(
            color = WarmCreamSoft,
            topLeft = Offset(canLeft, canTop),
            size = Size(canWidth, canHeight),
            cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
        )
        drawRect(
            color = BerryWarm,
            topLeft = Offset(canLeft, canTop + canHeight * 0.26f),
            size = Size(canWidth, canHeight * 0.48f)
        )
        drawOval(
            color = WarmCream,
            topLeft = Offset(canLeft + canWidth * 0.28f, canTop + canHeight * 0.37f),
            size = Size(canWidth * 0.44f, canHeight * 0.26f)
        )
        drawOval(
            color = Color(0xFFD5CFC4),
            topLeft = Offset(canLeft, canTop - h * 0.03f),
            size = Size(canWidth, h * 0.06f)
        )

        // Sparkle accents
        drawCircle(color = GrainCream, radius = w * 0.02f, center = Offset(w * 0.84f, h * 0.14f))
        drawCircle(color = FreshMintSoft, radius = w * 0.016f, center = Offset(w * 0.28f, h * 0.16f))
        drawCircle(color = LeafGold.copy(alpha = 0.9f), radius = w * 0.012f, center = Offset(w * 0.58f, h * 0.12f))
    }
}

/**
 * Charming custom mini food illustration badge for each pantry category.
 */
@Composable
fun FoodCategoryIllustration(
    category: FoodCategory,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val bgColor = when (category) {
        FoodCategory.GRAINS -> Color(0xFFFAF0DA)
        FoodCategory.PROTEIN -> Color(0xFFF6E7DC)
        FoodCategory.CANNED -> FreshMintPale
        FoodCategory.FREEZE_DRIED -> Color(0xFFE7F2EC)
        FoodCategory.SNACKS -> Color(0xFFFFF2D8)
        FoodCategory.DAIRY -> Color(0xFFF2F6F8)
        FoodCategory.PRODUCE -> Color(0xFFE8F6E8)
        FoodCategory.OILS_FATS -> Color(0xFFFEF0D4)
        FoodCategory.STAPLES -> Color(0xFFF2ECE0)
        FoodCategory.INFANT_SPECIAL -> Color(0xFFFBEAE8)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height

            when (category) {
                FoodCategory.GRAINS -> {
                    // Warm rice/grain bowl with leaf accent
                    val rice = Path().apply {
                        moveTo(w * 0.14f, h * 0.52f)
                        quadraticTo(w * 0.50f, h * 0.16f, w * 0.86f, h * 0.52f)
                        close()
                    }
                    drawPath(rice, color = PureWhite)
                    drawArc(
                        color = ForestGreen,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.10f, h * 0.28f),
                        size = Size(w * 0.80f, h * 0.56f)
                    )
                    drawRoundRect(
                        color = LeafGold,
                        topLeft = Offset(w * 0.30f, h * 0.78f),
                        size = Size(w * 0.40f, h * 0.10f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawCircle(color = LeafGold, radius = w * 0.05f, center = Offset(w * 0.40f, h * 0.44f))
                    drawCircle(color = LeafGold, radius = w * 0.045f, center = Offset(w * 0.56f, h * 0.39f))
                }

                FoodCategory.PROTEIN -> {
                    // Bean / protein jar
                    drawRoundRect(
                        color = BerryWarm,
                        topLeft = Offset(w * 0.20f, h * 0.26f),
                        size = Size(w * 0.60f, h * 0.62f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawRoundRect(
                        color = WarmCream,
                        topLeft = Offset(w * 0.26f, h * 0.46f),
                        size = Size(w * 0.48f, h * 0.24f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                    drawRoundRect(
                        color = ForestGreen,
                        topLeft = Offset(w * 0.26f, h * 0.14f),
                        size = Size(w * 0.48f, h * 0.14f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                }

                FoodCategory.CANNED -> {
                    // Classic pantry reserve can
                    drawRoundRect(
                        color = FreshGreen,
                        topLeft = Offset(w * 0.20f, h * 0.20f),
                        size = Size(w * 0.60f, h * 0.66f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                    drawRect(
                        color = WarmCream,
                        topLeft = Offset(w * 0.20f, h * 0.40f),
                        size = Size(w * 0.60f, h * 0.26f)
                    )
                    drawOval(
                        color = WarmCreamDeep,
                        topLeft = Offset(w * 0.20f, h * 0.13f),
                        size = Size(w * 0.60f, h * 0.14f)
                    )
                    drawCircle(color = ForestGreen, radius = w * 0.075f, center = Offset(w * 0.50f, h * 0.53f))
                }

                FoodCategory.FREEZE_DRIED -> {
                    // Alpine meal pouch with peak
                    drawRoundRect(
                        color = ForestGreen,
                        topLeft = Offset(w * 0.18f, h * 0.16f),
                        size = Size(w * 0.64f, h * 0.72f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    val peak = Path().apply {
                        moveTo(w * 0.28f, h * 0.66f)
                        lineTo(w * 0.50f, h * 0.36f)
                        lineTo(w * 0.72f, h * 0.66f)
                        close()
                    }
                    drawPath(peak, color = FreshMintSoft)
                    drawLine(
                        color = LeafGold,
                        start = Offset(w * 0.24f, h * 0.26f),
                        end = Offset(w * 0.76f, h * 0.26f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                }

                FoodCategory.SNACKS -> {
                    // Energy bar + nut cluster
                    drawRoundRect(
                        color = LeafGold,
                        topLeft = Offset(w * 0.14f, h * 0.42f),
                        size = Size(w * 0.72f, h * 0.36f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    drawRoundRect(
                        color = ForestGreen,
                        topLeft = Offset(w * 0.26f, h * 0.42f),
                        size = Size(w * 0.48f, h * 0.36f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                    drawCircle(color = BerryWarm, radius = w * 0.09f, center = Offset(w * 0.38f, h * 0.28f))
                    drawCircle(color = FreshGreen, radius = w * 0.08f, center = Offset(w * 0.58f, h * 0.26f))
                }

                FoodCategory.DAIRY -> {
                    // Milk carton
                    drawRoundRect(
                        color = PureWhite,
                        topLeft = Offset(w * 0.24f, h * 0.30f),
                        size = Size(w * 0.52f, h * 0.58f),
                        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
                    )
                    val topFold = Path().apply {
                        moveTo(w * 0.24f, h * 0.32f)
                        lineTo(w * 0.50f, h * 0.14f)
                        lineTo(w * 0.76f, h * 0.32f)
                        close()
                    }
                    drawPath(topFold, color = WaterBlueLight)
                    drawRect(
                        color = WaterBlueLight.copy(alpha = 0.75f),
                        topLeft = Offset(w * 0.24f, h * 0.52f),
                        size = Size(w * 0.52f, h * 0.14f)
                    )
                }

                FoodCategory.PRODUCE -> {
                    // Fresh green apple & leaf
                    drawCircle(
                        color = FreshGreenBright,
                        radius = w * 0.28f,
                        center = Offset(w * 0.44f, h * 0.58f)
                    )
                    drawCircle(
                        color = FreshGreen,
                        radius = w * 0.25f,
                        center = Offset(w * 0.60f, h * 0.58f)
                    )
                    drawLine(
                        color = Color(0xFF6B4F2B),
                        start = Offset(w * 0.51f, h * 0.34f),
                        end = Offset(w * 0.54f, h * 0.16f),
                        strokeWidth = w * 0.07f,
                        cap = StrokeCap.Round
                    )
                    drawOval(
                        color = ForestGreen,
                        topLeft = Offset(w * 0.54f, h * 0.16f),
                        size = Size(w * 0.24f, h * 0.13f)
                    )
                }

                FoodCategory.OILS_FATS -> {
                    // Golden nut-butter / oil jar
                    drawRoundRect(
                        color = LeafGold,
                        topLeft = Offset(w * 0.22f, h * 0.30f),
                        size = Size(w * 0.56f, h * 0.56f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawRoundRect(
                        color = Color(0xFFD98E2B),
                        topLeft = Offset(w * 0.28f, h * 0.50f),
                        size = Size(w * 0.44f, h * 0.22f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                    drawRoundRect(
                        color = ForestGreenDeep,
                        topLeft = Offset(w * 0.28f, h * 0.16f),
                        size = Size(w * 0.44f, h * 0.15f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                }

                FoodCategory.STAPLES -> {
                    // Herb & spice jar
                    drawRoundRect(
                        color = FreshMintSoft,
                        topLeft = Offset(w * 0.26f, h * 0.30f),
                        size = Size(w * 0.48f, h * 0.56f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    drawRoundRect(
                        color = ForestGreen,
                        topLeft = Offset(w * 0.26f, h * 0.16f),
                        size = Size(w * 0.48f, h * 0.15f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                    drawCircle(color = FreshGreen, radius = w * 0.06f, center = Offset(w * 0.44f, h * 0.62f))
                    drawCircle(color = LeafGold, radius = w * 0.06f, center = Offset(w * 0.58f, h * 0.54f))
                }

                FoodCategory.INFANT_SPECIAL -> {
                    // Warm heart care jar
                    drawRoundRect(
                        color = PureWhite,
                        topLeft = Offset(w * 0.22f, h * 0.28f),
                        size = Size(w * 0.56f, h * 0.58f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                    )
                    drawRoundRect(
                        color = BerryWarm,
                        topLeft = Offset(w * 0.28f, h * 0.15f),
                        size = Size(w * 0.44f, h * 0.14f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                    drawCircle(color = BerryWarm, radius = w * 0.11f, center = Offset(w * 0.44f, h * 0.56f))
                    drawCircle(color = BerryWarm, radius = w * 0.11f, center = Offset(w * 0.56f, h * 0.56f))
                    val tip = Path().apply {
                        moveTo(w * 0.34f, h * 0.60f)
                        lineTo(w * 0.50f, h * 0.77f)
                        lineTo(w * 0.66f, h * 0.60f)
                        close()
                    }
                    drawPath(tip, color = BerryWarm)
                }
            }
        }
    }
}

/**
 * Water reserve droplet illustration for the Water tab hero banner.
 */
@Composable
fun WaterReserveIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            color = PureWhite.copy(alpha = 0.14f),
            radius = h * 0.46f,
            center = Offset(w * 0.52f, h * 0.52f)
        )

        val drop = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.80f, h * 0.50f, w * 0.80f, h * 0.86f, w * 0.50f, h * 0.86f)
            cubicTo(w * 0.20f, h * 0.86f, w * 0.20f, h * 0.50f, w * 0.50f, h * 0.14f)
            close()
        }
        drawPath(
            drop,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFCFF1FC), PureWhite)
            )
        )
        drawArc(
            color = WaterBlueLight.copy(alpha = 0.35f),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.30f, h * 0.50f),
            size = Size(w * 0.40f, h * 0.24f),
            style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = PureWhite.copy(alpha = 0.8f),
            radius = w * 0.055f,
            center = Offset(w * 0.42f, h * 0.50f)
        )
    }
}

/**
 * Shield + checkmark illustration for the Checklist header banner.
 */
@Composable
fun ChecklistReadyIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.26f)
            lineTo(w * 0.84f, h * 0.56f)
            cubicTo(w * 0.84f, h * 0.74f, w * 0.68f, h * 0.86f, w * 0.50f, h * 0.90f)
            cubicTo(w * 0.32f, h * 0.86f, w * 0.16f, h * 0.74f, w * 0.16f, h * 0.56f)
            lineTo(w * 0.16f, h * 0.26f)
            close()
        }
        drawPath(shield, color = PureWhite.copy(alpha = 0.92f))

        val check = Path().apply {
            moveTo(w * 0.34f, h * 0.51f)
            lineTo(w * 0.46f, h * 0.63f)
            lineTo(w * 0.68f, h * 0.39f)
        }
        drawPath(
            check,
            color = FreshGreen,
            style = Stroke(width = w * 0.095f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Friendly empty-state wicker basket with peeking leaves.
 */
@Composable
fun EmptyPantryIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            color = FreshMintPale,
            radius = h * 0.45f,
            center = Offset(w * 0.50f, h * 0.52f)
        )
        // Left leaf
        drawOval(
            color = FreshGreenBright,
            topLeft = Offset(w * 0.28f, h * 0.22f),
            size = Size(w * 0.22f, h * 0.28f)
        )
        // Right leaf
        drawOval(
            color = ForestGreen,
            topLeft = Offset(w * 0.50f, h * 0.20f),
            size = Size(w * 0.20f, h * 0.26f)
        )
        // Basket body
        drawRoundRect(
            color = LeafGold,
            topLeft = Offset(w * 0.20f, h * 0.46f),
            size = Size(w * 0.60f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFFD98E2B),
            topLeft = Offset(w * 0.16f, h * 0.42f),
            size = Size(w * 0.68f, h * 0.09f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawLine(
            color = WarmCream.copy(alpha = 0.7f),
            start = Offset(w * 0.30f, h * 0.62f),
            end = Offset(w * 0.70f, h * 0.62f),
            strokeWidth = w * 0.03f,
            cap = StrokeCap.Round
        )
    }
}
