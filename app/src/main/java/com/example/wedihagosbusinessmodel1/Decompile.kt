package com.example.wedihagosbusinessmodel1

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
@Composable
fun CustomLineChart1(
    modifier: Modifier = Modifier,
    steps: Int = 7,
) {

    val rawPoints = listOf(40f, 90f, 0f, 70f, 10f, 50f, 80f, 40f, 100f, 0f, 70f, 10f)
    val labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val maxY = (rawPoints.maxOrNull() ?: 0f).coerceAtLeast(1f)

    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val animatedYs = remember {
        rawPoints.map { Animatable(0f) }
    }

    val pathProgress = remember { Animatable(0f) }

    val tooltipAlpha by animateFloatAsState(
        targetValue = if (selectedIndex != null) 1f else 0f,
        animationSpec = tween(300), label = ""
    )

    val axisAlpha by animateFloatAsState(
        targetValue = if (pathProgress.value > 0.1f) 1f else 0f,
        animationSpec = tween(800, delayMillis = 300), label = ""
    )


    LaunchedEffect(Unit) {
        animatedYs.forEachIndexed { i, animatable ->
            launch {
                delay(i * 30L) // staggered animation
                animatable.animateTo(
                    targetValue = rawPoints[i],
                    animationSpec = tween(1000, easing = FastOutSlowInEasing)
                )
            }
        }
        pathProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(2000, easing = LinearOutSlowInEasing)
        )
    }

    val colorTertiary = MaterialTheme.colorScheme.tertiary
    val colorInversePrimary = MaterialTheme.colorScheme.inversePrimary
    val colorOutlineVariant = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(350.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 50.dp, end = 28.dp, top = 28.dp, bottom = 22.dp)
    ) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val xOffset = 70f
                    val chartWidth = size.width - xOffset
                    val stepX = chartWidth / (rawPoints.size - 1)
                    val relativeX = offset.x - xOffset
                    val index = (relativeX / stepX).roundToInt().coerceIn(0, rawPoints.lastIndex)
                    selectedIndex = index
                }
            }
        ) {
            val xOffset = 70f
            val chartWidth = size.width - xOffset
            val chartHeight = size.height - 40f
            val stepX = chartWidth / (rawPoints.size - 1)
            val stepY = chartHeight / maxY


            // Draw vertical lines and X labels
            labels.forEachIndexed { i, label ->
                val x = xOffset + i * stepX
                drawLine(color = colorOutlineVariant.copy(alpha = axisAlpha), start = Offset(x, 0f), end = Offset(x, chartHeight), strokeWidth = 1.5f)
                drawLine(color = colorTertiary.copy(alpha = axisAlpha), start = Offset(x, chartHeight), end = Offset(x, chartHeight + 8f), strokeWidth = 3f)
                drawContext.canvas.nativeCanvas.drawText(label, x, size.height, Paint().apply {
                    color = colorTertiary.copy(alpha = axisAlpha).toArgb()
                    textSize = 28f
                    textAlign = Paint.Align.CENTER
                })
            }


            // Draw horizontal lines and Y labels
            for (i in 0..steps) {
                val y = chartHeight - (i * chartHeight / steps)
                drawLine(color = colorOutlineVariant.copy(alpha = axisAlpha), start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1.5f)
                drawLine(color = colorTertiary.copy(alpha = axisAlpha), start = Offset(-8f, y), end = Offset(0f, y), strokeWidth = 3f)
                drawContext.canvas.nativeCanvas.drawText(
                    "${(i * maxY / steps).toInt()}",
                    -40f,
                    y + 10f,
                    Paint().apply {
                        color = colorTertiary.copy(alpha = axisAlpha).toArgb()
                        textSize = 28f
                        textAlign = Paint.Align.CENTER
                    })
            }

            // Draw axes
            drawLine(color = colorTertiary, start = Offset(0f, 0f), end = Offset(0f, chartHeight), strokeWidth = 2f)
            drawLine(color = colorTertiary, start = Offset(0f, chartHeight), end = Offset(size.width, chartHeight), strokeWidth = 2f)

            // Create path for curve and shadow
            val fullPath = Path().apply {
                for (i in animatedYs.indices) {
                    val x = xOffset + i * stepX
                    val y = chartHeight - animatedYs[i].value * stepY
                    if (i == 0) moveTo(x, y)
                    else {
                        val prevX = xOffset + (i - 1) * stepX
                        val prevY = chartHeight - animatedYs[i - 1].value * stepY
                        val cpx = (prevX + x) / 2
                        cubicTo(cpx, prevY, cpx, y, x, y)
                    }
                }
            }


            // Animate both path and shadow drawing
            val pathMeasure = PathMeasure()
            pathMeasure.setPath(fullPath, false)
            val animatedPath = Path().apply {
                pathMeasure.getSegment(0f, pathMeasure.length * pathProgress.value, this, true)
            }

            val animatedShadow = Path().apply {
                addPath(animatedPath)
                lineTo(xOffset + (rawPoints.size - 1) * stepX * pathProgress.value, chartHeight)
                lineTo(xOffset, chartHeight)
                close()
            }

            drawPath(path = animatedShadow, brush = Brush.verticalGradient(listOf(colorInversePrimary.copy(alpha = 0.5f), Color.Transparent)))
            drawPath(path = animatedPath, color = colorTertiary, style = Stroke(width = 8f))

            // Dots
            animatedYs.forEachIndexed { i, animY ->
                val x = xOffset + i * stepX
                val y = chartHeight - animY.value * stepY
                drawCircle(color = colorTertiary, radius = 10f, center = Offset(x, y))
            }

            // Tooltip & highlight
            selectedIndex?.let { i ->
                val x = xOffset + i * stepX
                val y = chartHeight - animatedYs[i].value * stepY
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

                val label = labels.getOrNull(i) ?: "?"
                val value = animatedYs.getOrNull(i)?.value?.toInt() ?: 0
                val tooltip = "$label: $value"

                val paint = Paint().apply {
                    color = Color.Black.toArgb()
                    textSize = 28f
                    textAlign = Paint.Align.LEFT
                    isAntiAlias = true
                }

                val pad = 8f
                val tipWidth = paint.measureText(tooltip) + pad * 2
                val tipHeight = 50f
                val corner = 5f
                val tooltipX = (x + 10f).coerceAtMost(size.width - tipWidth)
                val tooltipY = (y - tipHeight - 10f).coerceAtLeast(0f)

                drawContext.canvas.nativeCanvas.drawRoundRect(
                    tooltipX,
                    tooltipY,
                    tooltipX + tipWidth,
                    tooltipY + tipHeight,
                    corner,
                    corner,
                    Paint().apply {
                        color = Color.White.copy(alpha = 0.7f * tooltipAlpha).toArgb()
                    }
                )

                drawContext.canvas.nativeCanvas.drawText(
                    tooltip,
                    tooltipX + pad,
                    tooltipY + tipHeight / 1.6f,
                    paint
                )

                drawLine(color = colorTertiary, start = Offset(x, y), end = Offset(x, chartHeight), strokeWidth = 3f, pathEffect = dash)
                drawLine(color = colorTertiary, start = Offset(0f, y), end = Offset(x, y), strokeWidth = 3f, pathEffect = dash)

                drawCircle(color = Color.Red, radius = 12f, center = Offset(x, y))
            }
        }
    }
}



@Preview
@Composable
private fun PreviewChart() {
    CustomLineChart1()
}


