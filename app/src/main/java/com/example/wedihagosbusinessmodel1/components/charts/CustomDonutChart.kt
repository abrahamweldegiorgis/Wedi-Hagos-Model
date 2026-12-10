package com.example.wedihagosbusinessmodel1.components.charts

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@SuppressLint("DefaultLocale")
@Composable
fun ColumnDonutChart(
    modifier: Modifier = Modifier,
    donatSize: Dp = 240.dp,
    entries: List<Pair<String, Double>>,
    colors: List<Color>,
    strokeWidth: Float,
    totalAmount: Double,
    netAmount: Double = totalAmount,
    totalTitle: String,
    totalFontSize: TextUnit = 16.sp
) {

    val animationProgress = remember(totalAmount) { Animatable(0f) }

    LaunchedEffect(totalAmount) {
        if (totalAmount > 0) {
            animationProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 3000, easing = FastOutSlowInEasing)
            )
        }
    }

    val animatedValue = remember { Animatable(0f) }

    LaunchedEffect(totalAmount) {
        animatedValue.animateTo(
            targetValue = netAmount.toFloat(),
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val formattedValue = remember(animatedValue.value,netAmount) {
        val isFinished = animatedValue.value == netAmount.toFloat()
        val displayValue = if (isFinished) netAmount else animatedValue.value.toInt().toDouble()
        displayValue.toFormattedString()
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(donatSize)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = 360f * animationProgress.value
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    }
            ) {

                val diameter = size.minDimension
                val arcSize = Size(diameter, diameter)
                val topLeft = Offset(
                    (size.width - diameter) / 2,
                    (size.height - diameter) / 2
                )

                if (totalAmount == 0.0) {
                    drawArc(
                        color = Color(0xFFC4B4CC),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )
                } else {
                    var startAngle = -90f
                    entries.forEachIndexed { index, entry ->
                        val sweep = (entry.second / totalAmount.toFloat()) * 360f * animationProgress.value
                        drawArc(
                            color = colors[index % colors.size],
                            startAngle = startAngle,
                            sweepAngle = sweep.toFloat(),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )
                        startAngle += sweep.toFloat()
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(totalTitle, fontSize = totalFontSize, color = Color.Gray,fontFamily = tigrinyaFontFamily)
                Text(formattedValue, fontSize = 24.sp, color = Color.Black,fontFamily = tigrinyaFontFamily)
                Text(stringResource(id = R.string.nakfa), fontSize = 14.sp, color = Color.Gray,fontFamily = tigrinyaFontFamily)
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 24.dp, horizontal = 16.dp)
        ) {
            entries.forEachIndexed { index, entry ->

                Row(
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    
                ) {
                    Text(
                        text = entry.first,
                        color = colors[index % colors.size],
                        fontSize = 16.sp,
                        fontFamily = tigrinyaFontFamily,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    
                    AnimateDonatValue(value = if (totalAmount == 0.0) 0f else ((entry.second / totalAmount) * 100).toFloat(),addPreSuff = "%" , modifier = Modifier.weight(1f))
                    
                    AnimateDonatValue(value = entry.second.toFloat(),addPreSuff = stringResource(id = R.string.currency_us),modifier = Modifier.weight(0.41f))
                }
            }
        }
    }
}



@SuppressLint("DefaultLocale")
@Composable
fun RowDonutChart(
    donatSize: Dp = 240.dp,
    entries: List<Pair<String, Double>>,
    colors: List<Color>,
    strokeWidth: Float,
    totalAmount: Double,
    netAmount: Double = totalAmount,
    totalTitle: String,
    totalFontSize: TextUnit = 16.sp
) {

    val animationProgress = remember(totalAmount) { Animatable(0f) }

    LaunchedEffect(totalAmount) {
        if (totalAmount > 0) {
            animationProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 3000, easing = FastOutSlowInEasing)
            )
        }
    }

    val animatedValue = remember { Animatable(0f) }

    LaunchedEffect(netAmount) {
        animatedValue.animateTo(
            targetValue = netAmount.toFloat(),
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val formattedValue = remember(animatedValue.value,netAmount) {
        val isFinished = animatedValue.value == netAmount.toFloat()
        val displayValue = if (isFinished) netAmount else animatedValue.value.toInt().toDouble()
        displayValue.toFormattedString()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Transparent.copy(0.05f))
            .padding(24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(donatSize)
                .weight(1f)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = 360f * animationProgress.value
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    }
            ) {

                val diameter = size.minDimension
                val arcSize = Size(diameter, diameter)
                val topLeft = Offset(
                    (size.width - diameter) / 2,
                    (size.height - diameter) / 2
                )

                if (totalAmount == 0.0) {
                    drawArc(
                        color = Color(0xFFC4B4CC),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )
                } else {
                    var startAngle = -90f
                    entries.forEachIndexed { index, entry ->
                        val sweep = (entry.second / totalAmount.toFloat()) * 360f * animationProgress.value
                        drawArc(
                            color = colors[index % colors.size],
                            startAngle = startAngle,
                            sweepAngle = sweep.toFloat(),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )
                        startAngle += sweep.toFloat()
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(totalTitle, fontSize = totalFontSize, color = Color.Gray,fontFamily = tigrinyaFontFamily)
                Text(formattedValue, fontSize = 26.sp, color = Color.Black,fontFamily = tigrinyaFontFamily)
                Text(stringResource(id = R.string.nakfa), fontSize = 14.sp, color = Color.Gray,fontFamily = tigrinyaFontFamily)
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1.2f)
        ) {
            entries.forEachIndexed { index, entry ->

                Row(
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = entry.first,
                        color = colors[index % colors.size],
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = tigrinyaFontFamily,
                        modifier = Modifier.weight(1f)
                    )

                    AnimateDonatValue(value = if (totalAmount == 0.0) 0f else ((entry.second / totalAmount) * 100).toFloat(),addPreSuff = "%" , modifier = Modifier.weight(1f))

                    AnimateDonatValue(value = entry.second.toFloat(),addPreSuff = stringResource(id = R.string.currency_us),modifier = Modifier.weight(0.41f))
                }
            }
        }
    }
}



@Composable
fun LoanProgressDonut(
    donutSize: Dp = 220.dp,
    strokeWidth: Float = 26f,
    totalLoan: Double,
    amountPaid: Double,

    // Colors for states
    ongoingColor: Color = Color(0xFF3F51B5),   // Blue for ongoing
    repaidColor: Color = Color(0xFF4CAF50),    // Green for fully repaid
    surplusColor: Color = Color(0xFFB28900),   // Gold for surplus
    centerTextColor: Color = Color.Black,
    labelColor: Color = Color.Gray,
    currencyLabel: String = stringResource(id = R.string.nakfa), // adapt to your currency
) {
    val total = totalLoan.coerceAtLeast(0.0)
    val remaining = (total - amountPaid).coerceAtLeast(0.0)
    val surplus = (amountPaid - total).coerceAtLeast(0.0)

    // 0..1 for progress ring
    val targetProgress = if (total == 0.0) 0f else (amountPaid / total).toFloat().coerceIn(0f, 1f)

    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(total, amountPaid) {
        progressAnim.animateTo(
            targetValue = targetProgress,
            animationSpec = tween(1600, easing = FastOutSlowInEasing)
        )
    }

    // Choose ring color by state
    val stateColor = when {
        surplus > 0.0 -> surplusColor
        remaining == 0.0 && total > 0.0 -> repaidColor
        else -> ongoingColor
    }

    // A tiny overshoot visualization for surplus: a slim outer arc showing up to +20% scaled to ~36°
    val surplusRatio = if (total == 0.0) 0f else (surplus / total).toFloat()
    val surplusSweep = (surplusRatio.coerceIn(0f, 0.2f)) * 180f // up to 36° (20% of 180) for subtlety

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Transparent.copy(0.05f))
            .padding(24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(donutSize)
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val diameter = size.minDimension
                val arcSize = Size(diameter, diameter)
                val topLeft = Offset(
                    (size.width - diameter) / 2,
                    (size.height - diameter) / 2
                )

                // Track
                drawArc(
                    color =  Color(0xFFE5E7EB),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                // Progress
                val progressSweep = 360f * progressAnim.value
                if (progressSweep > 0f) {
                    drawArc(
                        color = stateColor,
                        startAngle = -90f,
                        sweepAngle = progressSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Surplus outer arc (subtle extension beyond 100%)
                if (surplus > 0.0 && surplusSweep > 0f) {
                    // Draw slightly larger oval to appear as an outer ring
                    val inset = -(strokeWidth * 0.20f) // expand by 20% of stroke
                    val outerTopLeft = Offset(topLeft.x + inset, topLeft.y + inset)
                    val outerSize = Size(arcSize.width - 2 * inset, arcSize.height - 2 * inset)

                    drawArc(
                        color = surplusColor,
                        startAngle = -90f,
                        sweepAngle = surplusSweep,
                        useCenter = false,
                        topLeft = outerTopLeft,
                        size = outerSize,
                        style = Stroke(width = strokeWidth * 0.6f, cap = StrokeCap.Round)
                    )
                }
            }

            // Center label block
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val percent = if (total == 0.0) 0 else ((amountPaid / total) * 100).toInt().coerceAtMost(100)
                val statusText = when {
                    surplus > 0.0 -> "+${surplus.toFormattedString()} $currencyLabel ${stringResource(R.string.surplus)}"
                    else -> "$percent% ${stringResource(id = R.string.paid)}"
                }

                val lowerLabel = when {
                    surplus > 0.0 -> stringResource(id = R.string.loan_fully_repaid)
                    remaining == 0.0 && total > 0.0 -> stringResource(id = R.string.loan_fully_repaid)
                    else -> stringResource(id = R.string.remained,remaining.toFormattedString())
                }

                Text(
                    text = statusText,
                    color = stateColor,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontFamily = tigrinyaFontFamily
                )

                Text(
                    text = lowerLabel,
                    color = centerTextColor,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = tigrinyaFontFamily
                )
            }
        }

        // Numeric labels block
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1.2f)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                LabeledMetric(
                    title = stringResource(id = R.string.total_loan),
                    value = total.toFloat(),
                    color = labelColor
                )
                LabeledMetric(
                    title = stringResource(R.string.total_factur),
                    value = amountPaid.toFloat(),
                    color = ongoingColor
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                LabeledMetric(
                    title = stringResource(R.string.amount_remaining_loan),
                    value = remaining.toFloat(),
                    color = Color(0xFF6B7280)
                )
                if (surplus > 0.0) {
                    LabeledMetric(
                        title = stringResource(R.string.amount_surplus_factur),
                        value = surplus.toFloat(),
                        color = surplusColor
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.LabeledMetric(title: String, value: Float, color: Color) {
    Column(modifier = Modifier.weight(1f)) {
        Text(title, color = color, fontSize = 16.sp, fontFamily = tigrinyaFontFamily)
        AnimateDonatValue(value = value, fontSize = 20.sp,fontFamily = tigrinyaFontFamily)
    }
}


@Composable
private fun AnimateDonatValue(
    value: Float,
    addPreSuff: String = "",
    fontSize: TextUnit = 14.sp,
    fontFamily: FontFamily = FontFamily.Default,
    modifier: Modifier = Modifier
) {

    val animatedValue = remember { Animatable(0f) }

    LaunchedEffect(value) {
        if (!value.isNaN()) {
            animatedValue.animateTo(
                targetValue = value,
                animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
            )
        }
    }

    val formattedValue= remember(animatedValue.value, value) {
        val displayValue = if (value.isNaN()) 0.0 else {
            val isFinished = animatedValue.value == value
            val animated = if (isFinished) value.toDouble() else animatedValue.value.toInt().toDouble()
            animated
        }
        displayValue.toFormattedString()
    }

    val symbol = stringResource(id = R.string.currency_us)
    Text(
        text = when(addPreSuff){
            symbol -> "$symbol $formattedValue"
            "%" -> "$formattedValue%"
            else -> formattedValue
        },
        fontSize = fontSize,
        fontWeight =  FontWeight.SemiBold ,
        fontFamily = fontFamily,
        color =  Color(0xFF2D3748) ,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}


