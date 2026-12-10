package com.example.wedihagosbusinessmodel1.ui.workFlow.dashboardDepositWithdrawal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.CASH_FLOW_LIST
import com.example.wedihagosbusinessmodel1.ImportantObjects.DEPOSIT
import com.example.wedihagosbusinessmodel1.ImportantObjects.WITHDRAWAL
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.charts.CustomChart
import com.example.wedihagosbusinessmodel1.components.charts.RowDonutChart
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import com.example.wedihagosbusinessmodel1.ui.workFlow.BudgetToAdd
import java.time.Month

@Composable
fun DashBoardIncomeExpenseScreen(
    yearlyBudgets: List<BudgetToAdd>,
    selectedYear: Int
) {

    val monthlyDeposits = MutableList(12) { 0f }
    val monthlyWithdrawals = MutableList(12) { 0f }

    yearlyBudgets.forEach { budget ->
        val monthIndex =  budget.date.monthValue - 1
        when (budget.category) {
            DEPOSIT -> monthlyDeposits[monthIndex] += budget.amount.toFloat()
            WITHDRAWAL -> monthlyWithdrawals[monthIndex] += budget.amount.toFloat()
        }
    }

    val maxDeposit = monthlyDeposits.maxOrNull() ?: 0f
    val maxWithdrawal = monthlyWithdrawals.maxOrNull() ?: 0f

    val steps = if (yearlyBudgets.isEmpty()) 1 else 7

    val rawPointsList = listOf(
        monthlyDeposits,     // Curve 1: Deposits
        monthlyWithdrawals   // Curve 2: Withdrawals
    )

    val maxPointsList = listOf(
        stringResource(id = R.string.max_deposit) to maxDeposit,
        stringResource(id = R.string.max_withdrawal) to maxWithdrawal
    )

    val curveColors = listOf(
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary
    )

    val labels = listOf(
        stringResource(id = R.string.jan), stringResource(id = R.string.feb), stringResource(id = R.string.mar),
        stringResource(id = R.string.apr), stringResource(id = R.string.may), stringResource(id = R.string.jun),
        stringResource(id = R.string.jul), stringResource(id = R.string.aug), stringResource(id = R.string.sep),
        stringResource(id = R.string.oct), stringResource(id = R.string.nov), stringResource(id = R.string.dec)
    )


    val totalDepositByYear = remember(yearlyBudgets) { yearlyBudgets.filter { it.category == DEPOSIT }.sumOf { it.amount } }
    val totalWithdrawalByYear = remember(yearlyBudgets) { yearlyBudgets.filter { it.category == WITHDRAWAL }.sumOf { it.amount } }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            //  chart placeholder
            CustomChart(
                chartTitle = stringResource(id = R.string.deposit_and_withdrawal_chart_of_year,selectedYear),
                labels = labels,
                steps = steps,
                rawPointsList = rawPointsList,
                curveColors = curveColors,
                maxPointsList = maxPointsList,
                indicatorLabel = CASH_FLOW_LIST
            )

            Spacer(Modifier.height(16.dp))
            Text(stringResource(id = R.string.yearly_budget_categories_of_year,selectedYear), fontWeight = FontWeight.Bold, fontSize = 18.sp,fontFamily = tigrinyaFontFamily)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
            ) {
                ReportCard(stringResource(id = R.string.total_deposit), totalDepositByYear, Color(0xFF2D3748)) // Deep Slate Blue
                ReportCard(stringResource(id = R.string.total_withdrawal), totalWithdrawalByYear, Color(0xFFE53E3E)) // Elegant Red
            }
        }

        item{

            val months = Month.entries.toTypedArray()

            val depositByMonth = months.map { month ->
                yearlyBudgets.filter { it.category == DEPOSIT && it.date.month == month }.sumOf { it.amount }
            }

            val withdrawalByMonth = months.map { month ->
                yearlyBudgets.filter { it.category == WITHDRAWAL && it.date.month == month }.sumOf { it.amount }
            }

            val totalBalanceByMonth = months.map { month ->
                depositByMonth[month.ordinal] - withdrawalByMonth[month.ordinal]
            }

            Spacer(Modifier.height(16.dp))
            Text(stringResource(id = R.string.monthly_breakdown), fontWeight = FontWeight.Bold, fontSize = 18.sp,fontFamily = tigrinyaFontFamily)

            MonthlyCategoryTable(
                categoryData = listOf(
                    DEPOSIT to depositByMonth,
                    WITHDRAWAL to withdrawalByMonth,
                    stringResource(id = R.string.total_balance) to totalBalanceByMonth
                )
            )
        }

        item {

            val balanceEntries = listOf(
                stringResource(id = R.string.total_deposit) to totalDepositByYear,
                stringResource(id = R.string.total_withdrawal) to totalWithdrawalByYear
            )

            val balanceColors = listOf(
                Color(0xFF2D3748),  // Deposit
                Color(0xFFE53E3E)   // Withdrawal
            )

            Spacer(Modifier.height(16.dp))

            RowDonutChart(
                entries = balanceEntries,
                colors = balanceColors,
                strokeWidth = 50f,
                totalAmount = totalDepositByYear + totalWithdrawalByYear,
                netAmount = totalDepositByYear - totalWithdrawalByYear,
                totalTitle = stringResource(id = R.string.net_amount_of_year,selectedYear),
            )
        }
    }
}