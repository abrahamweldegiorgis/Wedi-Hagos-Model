package com.example.wedihagosbusinessmodel1.components.charts

import android.annotation.SuppressLint
import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.wedihagosbusinessmodel1.ImportantObjects.roundTo2Decimals
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CustomChart(
    modifier: Modifier = Modifier,
    chartTitle: String,
    labels: List<String> ,
    rawPointsList: List<List<Float>>, // Each list is a curve
    maxPointsList: List<Pair<String, Float>>,
    curveColors: List<Color>,
    indicatorLabel: List<String>,
    steps: Int = 7
) {

    val maxY = rawPointsList.flatten().maxOrNull()?.coerceAtLeast(1f) ?: 1f

    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val animatedYsList = remember(rawPointsList) {
        rawPointsList.map { it.map { Animatable(0f) } }
    }

    val pathProgress = remember(rawPointsList) { Animatable(0f) }

    val tooltipAlpha by animateFloatAsState(
        targetValue = if (selectedIndex != null) 1f else 0f,
        animationSpec = tween(300), label = ""
    )

    val axisAlpha by animateFloatAsState(
        targetValue = if (pathProgress.value > 0.1f) 1f else 0f,
        animationSpec = tween(800, delayMillis = 300), label = ""
    )

    LaunchedEffect(rawPointsList) {
        animatedYsList.forEachIndexed { curveIndex, animList ->
            animList.forEachIndexed { pointIndex, animatable ->
                launch {
                    delay(pointIndex * 30L)
                    animatable.animateTo(
                        rawPointsList[curveIndex][pointIndex],
                        animationSpec = tween(1000, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
        pathProgress.animateTo(
            1f,
            animationSpec = tween(2000, easing = LinearOutSlowInEasing)
        )
    }

    val colorTertiary = MaterialTheme.colorScheme.tertiary
    val colorOutlineVariant = MaterialTheme.colorScheme.outlineVariant


    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(470.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(start = 16.dp, top = 16.dp, end = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            // Deposit and Withdrawal chart placeholder
            Text(
                chartTitle,
                fontWeight = FontWeight.Bold,
                fontFamily = tigrinyaFontFamily,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                maxPointsList.forEach { entry ->
                    MaxDetail(title = entry.first, value = entry.second.toDouble())
                }
            }
        }

        val context = LocalContext.current
        val typeface = remember {
            ResourcesCompat.getFont(context, R.font.abyssinica_regular)
        }

        Canvas(modifier = Modifier
            .fillMaxSize()
            .padding(start = 60.dp, end = 28.dp, top = 12.dp, bottom = 22.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val xOffset = 70f
                    val chartWidth = size.width - xOffset
                    val stepX = chartWidth / (labels.size - 1)
                    val relativeX = offset.x - xOffset
                    val index = (relativeX / stepX)
                        .roundToInt()
                        .coerceIn(0, labels.lastIndex)
                    selectedIndex = index
                }
            }
        ) {
            val xOffset = 70f
            val chartWidth = size.width - xOffset
            val chartHeight = size.height - 40f
            val stepX = chartWidth / (labels.size - 1)
            val stepY = chartHeight / maxY

            // Draw vertical lines and labels
            labels.forEachIndexed { i, label ->
                val x = xOffset + i * stepX
                drawLine(color = colorOutlineVariant.copy(alpha = axisAlpha), Offset(x, 0f), Offset(x, chartHeight), 1.5f)
                drawLine(color = colorTertiary.copy(alpha = axisAlpha), start = Offset(x, chartHeight), end = Offset(x, chartHeight + 8f), strokeWidth = 3f)
                drawContext.canvas.nativeCanvas.drawText(
                    label, x, size.height,
                    Paint().apply {
                        color = curveColors[0].copy(alpha = axisAlpha).toArgb()
                        textSize = 28f
                        textAlign = Paint.Align.CENTER
                        typeface?.let { this.typeface = it }
                    }
                )
            }

            // Draw horizontal lines and Y labels
            for (i in 0..steps) {
                val y = chartHeight - (i * chartHeight / steps)
                drawLine(color = colorOutlineVariant.copy(alpha = axisAlpha), Offset(0f, y), Offset(size.width, y), 1.5f)
                drawLine(color = colorTertiary.copy(alpha = axisAlpha), start = Offset(-8f, y), end = Offset(0f, y), strokeWidth = 3f)
                drawContext.canvas.nativeCanvas.drawText(
                    formatYAxisLabel(i * maxY / steps),
                    -50f, y + 10f,
                    Paint().apply {
                        color = curveColors[0].copy(alpha = axisAlpha).toArgb()
                        textSize = 26f
                        textAlign = Paint.Align.CENTER
                        typeface?.let { this.typeface = it }
                    }
                )
            }

            // Draw axis lines
            drawLine(color = curveColors[0], Offset(0f, 0f), Offset(0f, chartHeight), 2f)
            drawLine(color = curveColors[0], Offset(0f, chartHeight), Offset(size.width, chartHeight), 2f)

            // Draw each curve
            animatedYsList.forEachIndexed { curveIndex, animatedYs ->
                val customColor = curveColors[curveIndex % curveColors.size]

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
                    lineTo(xOffset + (animatedYs.size - 1) * stepX * pathProgress.value, chartHeight)
                    lineTo(xOffset, chartHeight)
                    close()
                }

                drawPath(animatedShadow, Brush.verticalGradient(listOf(customColor.copy(alpha = 0.5f), Color.Transparent)))
                drawPath(animatedPath, color = customColor, style = Stroke(width = 8f))

                // Dots
                animatedYs.forEachIndexed { i, animY ->
                    val x = xOffset + i * stepX
                    val y = chartHeight - animY.value * stepY
                    drawCircle(color = customColor, radius = 10f, center = Offset(x, y))
                }

                // Tooltip & highlight
                selectedIndex?.let { i ->
                    if (i in animatedYs.indices) {
                        val x = xOffset + i * stepX
                        val y = chartHeight - animatedYs[i].value * stepY
                        val value = animatedYs[i].value
                        // round to 2 digits
                        val tooltipValue = value.toDouble().roundTo2Decimals()
                        val tooltip = "${indicatorLabel[curveIndex]}: ${tooltipValue.toFormattedString()}"


                        val paint = Paint().apply {
                            color = Color.Black.toArgb()
                            textSize = 28f
                            textAlign = Paint.Align.LEFT
                            isAntiAlias = true
                            typeface?.let { this.typeface = it }
                        }

                        val pad = 8f
                        val tipWidth = paint.measureText(tooltip) + pad * 2
                        val tipHeight = 50f
                        val corner = 5f
                        val tooltipX = when (curveIndex % 2) {
                            0 -> (x - tipWidth - 10f).coerceAtLeast(0f) // left side for even index
                            else -> (x + 10f).coerceAtMost(size.width - tipWidth) // right side for odd index
                        }
                        val tooltipY = (y - tipHeight - 10f).coerceAtLeast(0f)

                        drawContext.canvas.nativeCanvas.drawRoundRect(
                            tooltipX,
                            tooltipY,
                            tooltipX + tipWidth,
                            tooltipY + tipHeight,
                            corner,
                            corner,
                            Paint().apply { color = Color.White.copy(alpha = 0.7f * tooltipAlpha).toArgb() }
                        )
                        drawContext.canvas.nativeCanvas.drawText(
                            tooltip,
                            tooltipX + pad,
                            tooltipY + tipHeight / 1.6f,
                            paint
                        )

                        drawLine(color = customColor, start = Offset(x, y), end = Offset(x, chartHeight), strokeWidth = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                        drawLine(color = customColor, start = Offset(0f, y), end = Offset(x, y), strokeWidth = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                        drawCircle(color = Color.Red, radius = 12f, center = Offset(x, y))
                    }
                }
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
private fun MaxDetail(
    title: String,
    value: Double
) {
    val animatedValue = remember { Animatable(0f) }

    LaunchedEffect(value) {
        // Animate from current value (no snapTo(0f))
        animatedValue.animateTo(
            targetValue = value.toFloat(),
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val symbol = stringResource(id = R.string.currency_us)

    val displayedValue = remember(animatedValue.value, value) {
        val isFinished = animatedValue.value == value.toFloat()
        val showValue = if (isFinished) value else animatedValue.value.toInt().toDouble()
        showValue.toFormattedString()
    }


    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$symbol $displayedValue",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = title,
            fontSize = 14.sp,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.Medium,
            color = if (title == stringResource(id = R.string.max_deposit)) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
    }
}

@SuppressLint("DefaultLocale")
fun formatYAxisLabel(value: Float): String {
    return when {
        value >= 1_000_000_000 -> String.format("%.1fቢ", value / 1_000_000_000)
        value >= 1_000_000 -> String.format("%.1fሚ", value / 1_000_000)
        value >= 10_000 -> String.format("%.1fሽ", value / 1_000)
        else -> value.roundToInt().toString()
    }
}
