package com.foodprep.readiness.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ScreenLayoutMetrics(
    val isCompact: Boolean,
    val isExpanded: Boolean,
    val horizontalPadding: Dp,
    val maxContentWidth: Dp
)

/**
 * Adaptive layout wrapper ensuring polished margins on compact (<360dp),
 * standard (360-599dp), and large/foldable (>=600dp) Android screens.
 */
@Composable
fun ResponsiveContainer(
    modifier: Modifier = Modifier,
    content: @Composable (ScreenLayoutMetrics) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val metrics = when {
            maxWidth < 360.dp -> ScreenLayoutMetrics(
                isCompact = true,
                isExpanded = false,
                horizontalPadding = 12.dp,
                maxContentWidth = 720.dp
            )
            maxWidth >= 600.dp -> ScreenLayoutMetrics(
                isCompact = false,
                isExpanded = true,
                horizontalPadding = 24.dp,
                maxContentWidth = 720.dp
            )
            else -> ScreenLayoutMetrics(
                isCompact = false,
                isExpanded = false,
                horizontalPadding = 16.dp,
                maxContentWidth = 720.dp
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = metrics.maxContentWidth)
        ) {
            content(metrics)
        }
    }
}
