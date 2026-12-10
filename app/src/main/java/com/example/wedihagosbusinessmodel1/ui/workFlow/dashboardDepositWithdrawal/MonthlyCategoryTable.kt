package com.example.wedihagosbusinessmodel1.ui.workFlow.dashboardDepositWithdrawal

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.shortenMonth
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.Month
import kotlin.math.abs


@Composable
fun MonthlyCategoryTable(
    categoryData: List<Pair<String,List<Double>>>
) {
    val months = Month.entries.toTypedArray()

    Column(Modifier.fillMaxWidth()) {
        // Header Row
        Row(
            Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Text(stringResource(id = R.string.category), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f),fontFamily = tigrinyaFontFamily)
            months.forEach { month ->
                val monthName = shortenMonth(month)
                Text(stringResource(id = monthName), fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,fontFamily = tigrinyaFontFamily)
            }
        }

        // Data Rows
        categoryData.forEach { (label, values) ->
            val isExcessOrLossRow = label == stringResource(id = R.string.excess_or_loss)
            val isTotalRow = label == stringResource(id = R.string.total_balance)

            if (isTotalRow) {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    thickness = 2.dp,
                    color = Color.Gray
                )
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .then(if (isTotalRow) Modifier else Modifier)
            ) {
                Text(
                    label,
                    modifier = Modifier.weight(1.8f),
                    fontWeight = if (isTotalRow) FontWeight.Bold else FontWeight.Normal,
                    color = if (isTotalRow) Color(0xFF2D3748) else Color.Unspecified,
                    fontFamily = tigrinyaFontFamily,
                )

                values.forEach { value ->
                    AnimatedValueCell(
                        value = value ,
                        modifier = Modifier.weight(1f),
                        isExcessOrLossRow = isExcessOrLossRow,
                        isTotal = isTotalRow
                    )
                }
            }
        }
    }
}


@Composable
fun AnimatedValueCell(
    value: Double,
    modifier: Modifier = Modifier,
    isExcessOrLossRow: Boolean,
    isTotal: Boolean = false
) {

    val animatedValue by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "AnimatedValue"
    )

    val excessLabel = stringResource(id = R.string.excess_short_indicator)
    val lossLabel = stringResource(id = R.string.loss_short_indicator)

    val formattedValue = remember(animatedValue, value) {
        val isFinished = animatedValue == value.toFloat()
        val displayValue = if (isFinished) value else animatedValue.toInt().toDouble()
        when {
            displayValue == 0.0 -> "-"
            displayValue < 0 && isExcessOrLossRow -> "${abs(displayValue).toFormattedString()}$lossLabel"
            displayValue > 0 && isExcessOrLossRow -> "${displayValue.toFormattedString()}$excessLabel"
            else -> displayValue.toFormattedString()
        }
    }

    Text(
        text = formattedValue,
        fontSize = 14.sp,
        fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
        color = if (isTotal) Color(0xFF2D3748) else Color.Unspecified,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}