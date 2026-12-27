package com.northfield.cruxledger.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.cruxledger.domain.model.BetaMarker
import com.northfield.cruxledger.domain.model.HoldRole
import com.northfield.cruxledger.ui.theme.HoldCruxColor
import com.northfield.cruxledger.ui.theme.HoldFinishColor
import com.northfield.cruxledger.ui.theme.HoldFootColor
import com.northfield.cruxledger.ui.theme.HoldHandColor
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun BetaPhotoCanvas(
    photoUri: String,
    markers: List<BetaMarker>,
    resetTransformSignal: Int,
    onAddMarker: (normalizedX: Float, normalizedY: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    val loadedBitmap by produceState<ImageBitmap?>(initialValue = null, photoUri) {
        value = if (photoUri.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(photoUri)
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@runCatching null
                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)?.asImageBitmap()
                }.getOrNull()
            }
        }
    }

    var zoom by remember(resetTransformSignal) { mutableFloatStateOf(1f) }
    var pan by remember(resetTransformSignal) { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val surfaceBg = MaterialTheme.colorScheme.surfaceContainer
    val outlineColor = MaterialTheme.colorScheme.outline
    val gridColor = outlineColor.copy(alpha = 0.25f)
    val splineColor = MaterialTheme.colorScheme.primaryContainer

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(surfaceBg)
            .border(1.dp, outlineColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .onSizeChanged { canvasSize = it }
            .testTag("beta_photo_canvas")
            .pointerInput(Unit) {
                detectTransformGestures { _, panDelta, zoomDelta, _ ->
                    val nextZoom = (zoom * zoomDelta).coerceIn(1f, 3.5f)
                    zoom = nextZoom
                    if (nextZoom <= 1.01f) {
                        pan = Offset.Zero
                    } else {
                        val maxPanX = (canvasSize.width * (nextZoom - 1f)) / 2f
                        val maxPanY = (canvasSize.height * (nextZoom - 1f)) / 2f
                        pan = Offset(
                            x = (pan.x + panDelta.x).coerceIn(-maxPanX, maxPanX),
                            y = (pan.y + panDelta.y).coerceIn(-maxPanY, maxPanY),
                        )
                    }
                }
            }
            .pointerInput(markers.size) {
                detectTapGestures { tapOffset ->
                    if (canvasSize.width <= 0 || canvasSize.height <= 0) return@detectTapGestures
                    val cx = canvasSize.width / 2f
                    val cy = canvasSize.height / 2f
                    val worldX = ((tapOffset.x - pan.x - cx) / zoom) + cx
                    val worldY = ((tapOffset.y - pan.y - cy) / zoom) + cy
                    val normX = (worldX / canvasSize.width.toFloat()).coerceIn(0.03f, 0.97f)
                    val normY = (worldY / canvasSize.height.toFloat()).coerceIn(0.03f, 0.97f)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAddMarker(normX, normY)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            fun mapPoint(nx: Float, ny: Float): Offset {
                val baseX = nx * size.width
                val baseY = ny * size.height
                return Offset(
                    x = cx + (baseX - cx) * zoom + pan.x,
                    y = cy + (baseY - cy) * zoom + pan.y,
                )
            }

            val bmp = loadedBitmap
            if (bmp != null) {
                val topLeft = mapPoint(0f, 0f)
                val bottomRight = mapPoint(1f, 1f)
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(topLeft.x.roundToInt(), topLeft.y.roundToInt()),
                    dstSize = IntSize(
                        (bottomRight.x - topLeft.x).roundToInt().coerceAtLeast(1),
                        (bottomRight.y - topLeft.y).roundToInt().coerceAtLeast(1),
                    ),
                )
            } else {
                // Procedural boulder topo wall grid when no custom photo is chosen
                val cols = 6
                val rows = 5
                for (c in 1 until cols) {
                    val x = c.toFloat() / cols
                    drawLine(gridColor, mapPoint(x, 0f), mapPoint(x, 1f), strokeWidth = 1.dp.toPx())
                }
                for (r in 1 until rows) {
                    val y = r.toFloat() / rows
                    drawLine(gridColor, mapPoint(0f, y), mapPoint(1f, y), strokeWidth = 1.dp.toPx())
                }
                // Subtle rock feature contours
                val contour = Path().apply {
                    val p0 = mapPoint(0.10f, 0.86f)
                    val p1 = mapPoint(0.42f, 0.56f)
                    val p2 = mapPoint(0.55f, 0.34f)
                    val p3 = mapPoint(0.84f, 0.14f)
                    moveTo(p0.x, p0.y)
                    cubicTo(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y)
                }
                drawPath(
                    path = contour,
                    color = outlineColor.copy(alpha = 0.22f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                    ),
                )
            }

            // Directional beta spline connecting markers in sequence order
            val sorted = markers.sortedBy { it.sequenceOrder }
            if (sorted.size >= 2) {
                val spline = Path()
                val first = mapPoint(sorted.first().normalizedX, sorted.first().normalizedY)
                spline.moveTo(first.x, first.y)
                for (i in 1 until sorted.size) {
                    val prev = mapPoint(sorted[i - 1].normalizedX, sorted[i - 1].normalizedY)
                    val curr = mapPoint(sorted[i].normalizedX, sorted[i].normalizedY)
                    val midX = (prev.x + curr.x) / 2f
                    spline.cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
                drawPath(
                    path = spline,
                    color = splineColor.copy(alpha = 0.90f),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }

            // Hold markers with numbered sequence callouts
            val radiusPx = 15.dp.toPx()
            sorted.forEach { marker ->
                val center = mapPoint(marker.normalizedX, marker.normalizedY)
                val fillColor = when (marker.role) {
                    HoldRole.HAND -> HoldHandColor
                    HoldRole.FOOT -> HoldFootColor
                    HoldRole.CRUX -> HoldCruxColor
                    HoldRole.FINISH -> HoldFinishColor
                }
                drawCircle(color = Color.White, radius = radiusPx + 2.dp.toPx(), center = center)
                drawCircle(color = fillColor, radius = radiusPx, center = center)
                val label = textMeasurer.measure(
                    text = marker.sequenceOrder.toString(),
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                )
                drawText(
                    textLayoutResult = label,
                    topLeft = Offset(
                        center.x - label.size.width / 2f,
                        center.y - label.size.height / 2f,
                    ),
                )
            }
        }
    }
}
