package com.example.wedihagosbusinessmodel1.ui.workFlow

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate
import kotlin.math.abs


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FinanceSidebar(
    currentNetAmount: Double,
    selectedTab: FinanceTab,
    onTabSelected: (FinanceTab) -> Unit,
    selectedMonth: Int,
    onMonthSelected: (Int) -> Unit,
    selectedYear: Int,
    onYearSelected: (Int) -> Unit
) {

    val months = listOf(
        R.string.jan,R.string.feb,R.string.mar, R.string.apr,R.string.may,R.string.jun,
        R.string.jul,R.string.aug,R.string.sep, R.string.oct,R.string.nov, R.string.dec
    )

    val years = (2010..LocalDate.now().plusYears(10).year).toList()
    val yearListState = rememberLazyListState()

    LaunchedEffect(selectedYear) {
        val index = years.indexOf(selectedYear)
        if (index > 0) {
            yearListState.animateScrollToItem(index - 1)
        } else {
            yearListState.animateScrollToItem(0)
        }
    }

    val animatedAmount by animateFloatAsState(
        targetValue = currentNetAmount.toFloat(),
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "NetAmount"
    )

    val formattedAmount = remember(animatedAmount,currentNetAmount) {
        val isFinished = animatedAmount == currentNetAmount.toFloat()
        val displayAmount = if (isFinished) currentNetAmount else animatedAmount.toInt().toDouble()
        displayAmount.toFormattedString()
    }

    Surface(
        color = Color(0xFF131213),
        modifier = Modifier
            .fillMaxHeight()
            .width(208.dp)
            .padding(8.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(id = R.string.total_net_amount), color = Color.Gray, fontSize = 14.sp, fontFamily = tigrinyaFontFamily)
                Text(formattedAmount, color = Color.Cyan, fontSize = formatAmountSize(abs(currentNetAmount)), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontFamily = tigrinyaFontFamily)
                Text(stringResource(id = R.string.nakfa), color = Color.Gray, fontSize = 14.sp, fontFamily = tigrinyaFontFamily)
                Spacer(modifier = Modifier.height(16.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FinanceTab.entries.forEach { item ->
                    val isSelected = item == selectedTab
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color.DarkGray else Color.Transparent)
                            .clickable { onTabSelected(item) }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = when (item) {
                                FinanceTab.Dashboard -> Icons.Default.Dashboard
                                FinanceTab.CashFlow -> Icons.Default.AttachMoney
                                FinanceTab.SalesAnalysis -> Icons.Default.PieChart
                            },
                            contentDescription = item.toLabel(),
                            tint = if (isSelected) Color.Yellow else Color.LightGray
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.toLabel(),
                            color = if (isSelected) Color.White else Color.Gray,
                            fontFamily = tigrinyaFontFamily
                        )
                    }
                }
            }

            LazyRow(
                state = yearListState,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                items(years.size) { index ->
                    val year = years[index]
                    val isSelected = year == selectedYear
                    Text(
                        text = year.toString(),
                        fontFamily = tigrinyaFontFamily,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color.White else Color.Transparent)
                            .clickable { onYearSelected(year) }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        color = if (isSelected) Color.Black else Color.LightGray,
                        fontSize = 16.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (selectedTab == FinanceTab.CashFlow) {
                    FlowRow {
                        months.forEach { month ->
                            val isSelected = month == selectedMonth
                            Text(
                                text = stringResource(id = month),
                                fontFamily = tigrinyaFontFamily,
                                modifier = Modifier
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .clickable { onMonthSelected(month) }
                                    .padding(6.dp),
                                color = if (isSelected) Color.Black else Color.LightGray,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(stringResource(id = R.string.personal_finance_tracker), color = Color.Gray, fontSize = 13.sp, textAlign = TextAlign.Center,fontFamily = tigrinyaFontFamily)
                Text(stringResource(id = R.string.wedi_hagos_berdura), color = Color.Gray, fontSize = 11.sp,fontFamily = tigrinyaFontFamily)
            }
        }
    }
}

fun formatAmountSize(value: Double): TextUnit {
    return when {
        value >= 1_000_000_000 -> 20.sp
        value >= 100_000_000 -> 22.sp
        value >= 10_000_000 -> 24.sp
        value >= 1_000_000 -> 26.sp
        else -> 34.sp
    }
}

@Composable
fun FinanceTab.toLabel(): String {
    return when (this){
        FinanceTab.Dashboard -> stringResource(id = R.string.dashboard)
        FinanceTab.CashFlow -> stringResource(id = R.string.cash_flow)
        FinanceTab.SalesAnalysis -> stringResource(id = R.string.sales_analysis)
    }
}