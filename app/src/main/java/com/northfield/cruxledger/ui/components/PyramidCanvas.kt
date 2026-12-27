package com.northfield.cruxledger.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.cruxledger.domain.model.PyramidRungSummary
import kotlin.math.max
import kotlin.math.min

@Composable
fun PyramidCanvas(
    rungs: List<PyramidRungSummary>,
    selectedRank: Int?,
    onSelectRank: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val haptics = LocalHapticFeedback.current

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val outlineColor = MaterialTheme.colorScheme.outline
    val highlightFill = MaterialTheme.colorScheme.primaryContainer

    val rowHeightDp = 40.dp
    val canvasHeight = max(170, rungs.size * 42 + 20).dp

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(canvasHeight)
            .testTag("pyramid_canvas")
            .pointerInput(rungs) {
                detectTapGestures { tapOffset ->
                    if (rungs.isEmpty()) return@detectTapGestures
                    val rowPx = rowHeightDp.toPx()
                    val topPad = 10.dp.toPx()
                    val index = ((tapOffset.y - topPad) / rowPx).toInt()
                    if (index in rungs.indices) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectRank(rungs[index].canonicalRank)
                    }
                }
            },
    ) {
        if (rungs.isEmpty()) return@Canvas
        val leftLabelWidth = 58.dp.toPx()
        val rightCountWidth = 56.dp.toPx()
        val barAreaWidth = (size.width - leftLabelWidth - rightCountWidth).coerceAtLeast(60f)
        val rowPx = rowHeightDp.toPx()
        val barHeight = (rowPx * 0.66f)
        val topPad = 10.dp.toPx()
        val centerX = leftLabelWidth + (barAreaWidth / 2f)

        rungs.forEachIndexed { index, rung ->
            val yTop = topPad + index * rowPx
            val tierRatio = (index + 1).toFloat() / rungs.size.toFloat()
            val maxSlotWidth = barAreaWidth * (0.34f + 0.66f * tierRatio)
            val fillWidth = max(
                if (rung.sendCount > 0) 14f else 0f,
                maxSlotWidth * min(1f, rung.completionFraction),
            )

            val slotLeft = centerX - (maxSlotWidth / 2f)
            val barTop = yTop + (rowPx - barHeight) / 2f
            val isSelected = selectedRank == rung.canonicalRank

            // Target foundation outline
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(slotLeft, barTop),
                size = Size(maxSlotWidth, barHeight),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            )

            if (isSelected) {
                drawRoundRect(
                    color = primaryColor,
                    topLeft = Offset(slotLeft - 2f, barTop - 2f),
                    size = Size(maxSlotWidth + 4f, barHeight + 4f),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx()),
                )
            } else {
                drawRoundRect(
                    color = outlineColor.copy(alpha = 0.35f),
                    topLeft = Offset(slotLeft, barTop),
                    size = Size(maxSlotWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            if (fillWidth > 0f) {
                val barColor = when {
                    index == 0 -> highlightFill
                    rung.completionFraction >= 1f -> secondaryColor
                    else -> primaryColor
                }
                val fillLeft = centerX - (fillWidth / 2f)
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(fillLeft, barTop),
                    size = Size(fillWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                )
            }

            val gradeLayout = textMeasurer.measure(
                text = rung.displayLabel,
                style = TextStyle(
                    color = if (isSelected) primaryColor else onSurface,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected || index == 0) FontWeight.Bold else FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
            )
            drawText(
                textLayoutResult = gradeLayout,
                topLeft = Offset(4.dp.toPx(), barTop + (barHeight - gradeLayout.size.height) / 2f),
            )

            val countText = "${rung.sendCount}/${rung.targetCount}"
            val countLayout = textMeasurer.measure(
                text = countText,
                style = TextStyle(
                    color = onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
            )
            drawText(
                textLayoutResult = countLayout,
                topLeft = Offset(
                    size.width - countLayout.size.width - 4.dp.toPx(),
                    barTop + (barHeight - countLayout.size.height) / 2f,
                ),
            )
        }
    }
}
