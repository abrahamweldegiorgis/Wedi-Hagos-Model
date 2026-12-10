package com.example.wedihagosbusinessmodel1.ui.workFlow.sellsAnalysis

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.EXCESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.HALF_PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.IN_PROGRESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.LATE_PAYMENT
import com.example.wedihagosbusinessmodel1.ImportantObjects.LOSS
import com.example.wedihagosbusinessmodel1.ImportantObjects.PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.PAYMENT_CLOSED
import com.example.wedihagosbusinessmodel1.ImportantObjects.PENDING
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNPAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.charts.ColumnDonutChart
import com.example.wedihagosbusinessmodel1.components.charts.CustomChart
import com.example.wedihagosbusinessmodel1.components.charts.RowDonutChart
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Report
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import com.example.wedihagosbusinessmodel1.ui.workFlow.dashboardDepositWithdrawal.MonthlyCategoryTable
import com.example.wedihagosbusinessmodel1.ui.workFlow.dashboardDepositWithdrawal.ReportCard
import java.time.Month
import kotlin.math.abs

@Composable
fun SalesAnalysis(
    selectedYear: Int,
    sellsList: List<Sells>,
    expenseList: List<Expense>,
    farmerExpenseList: List<FarmerExpense>,
    variancesList: List<Report>,
    farmerPaymentList: List<FarmerPayment>
) {

    val months = remember { Month.entries.toTypedArray() }

    val yearlySells = remember(selectedYear, sellsList) { sellsList.filter { it.date.year == selectedYear } }
    val yearlyFarmerPayments = remember(selectedYear, farmerPaymentList) { farmerPaymentList.filter { it.date.year == selectedYear } }
    val yearlyExpense = remember(selectedYear, expenseList) { expenseList.filter { it.date.year == selectedYear } }
    val yearlyFarmerExpense = remember(selectedYear, farmerExpenseList) { farmerExpenseList.filter { it.date.year == selectedYear } }
    val yearlyVariance = remember(selectedYear, variancesList) { variancesList.filter { it.date.year == selectedYear } }

    val totalSells = remember(yearlySells) { yearlySells.sumOf { it.total } }

    val monthLabels = listOf(
        stringResource(id = R.string.jan), stringResource(id = R.string.feb), stringResource(id = R.string.mar),
        stringResource(id = R.string.apr), stringResource(id = R.string.may), stringResource(id = R.string.jun),
        stringResource(id = R.string.jul), stringResource(id = R.string.aug), stringResource(id = R.string.sep),
        stringResource(id = R.string.oct), stringResource(id = R.string.nov), stringResource(id = R.string.dec)
    )

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            SalesOverviewSection(
                selectedYear = selectedYear,
                yearlySells = yearlySells,
                yearlyExpenses = yearlyExpense,
                yearlyFarmerExpenses = yearlyFarmerExpense,
                yearlyVariances = yearlyVariance,
                labels = monthLabels
            )

            Spacer(modifier = Modifier.height(16.dp))

            val allPendingSells = sellsList.filter { it.date.year == selectedYear && it.status == PENDING }
            val datePendingList = allPendingSells.map { it.date }.distinct()
            val formattedDateList = datePendingList.map { it.toShortDateString() }

            if(allPendingSells.isNotEmpty()){ // Notification card
                NotificationCard(stringResource(id = R.string.notification_content_sells,allPendingSells.size,PENDING,formattedDateList))
            }
        }

        item {

            val monthly = remember(yearlySells, yearlyExpense, yearlyFarmerExpense, yearlyVariance) {
                monthlySellsExpenses(yearlySells, yearlyExpense, yearlyFarmerExpense, yearlyVariance)
            }

            val sellsByMonth = monthly.sells.toList()
            val paidSellsByMonth = monthly.paid.toList()
            val unpaidSellsByMonth = monthly.unpaid.toList()
            val expensesByMonth = monthly.expenses.toList()
            val farmerExpensesByMonth = monthly.farmerExpenses.toList()
            val varianceByMonth = monthly.variance.toList()

            val totalBalanceByMonth = List(12) { i ->
                sellsByMonth[i] - unpaidSellsByMonth[i] - expensesByMonth[i] - farmerExpensesByMonth[i] + varianceByMonth[i]
            }

            Spacer(Modifier.height(16.dp))
            Text(stringResource(id = R.string.monthly_breakdown), fontWeight = FontWeight.SemiBold, fontSize = 18.sp, fontFamily = tigrinyaFontFamily)

            MonthlyCategoryTable(
                categoryData = listOf(
                    stringResource(id = R.string.total_sells) to sellsByMonth,
                    stringResource(id = R.string.paid_sells) to paidSellsByMonth,
                    stringResource(id = R.string.unpaid_sells) to unpaidSellsByMonth,
                    stringResource(id = R.string.expenses) to expensesByMonth,
                    stringResource(id = R.string.farmer_expenses) to farmerExpensesByMonth,
                    stringResource(id = R.string.excess_or_loss) to varianceByMonth,
                    stringResource(id = R.string.total_balance) to totalBalanceByMonth
                )
            )
        }

        item {

            val paidSells = remember(yearlySells) { yearlySells.filter { it.status == PAID || it.status == LATE_PAYMENT }.sumOf { it.total } }
            val unpaidSells = remember(yearlySells) { yearlySells.filter { it.status == UNPAID }.sumOf { it.total } }
            val pendingSells = remember(yearlySells) { yearlySells.filter { it.status == PENDING }.sumOf { it.total } }

            val expenses = remember(yearlyExpense) { yearlyExpense.sumOf { it.total } }
            val farmerExpenses = remember(yearlyFarmerExpense) { yearlyFarmerExpense.sumOf { it.total } }

            val excessVariance = remember(yearlyVariance) { yearlyVariance.filter { it.variance == EXCESS }.sumOf { it.amount } }
            val lossVariance = remember(yearlyVariance) { yearlyVariance.filter { it.variance == LOSS }.sumOf { it.amount } }
            val variance = excessVariance - lossVariance

            val varianceLabel = when {
                variance == 0.0 -> stringResource(id = R.string.excess_or_loss)
                variance > 0 -> stringResource(id = R.string.net_excess)
                else -> stringResource(id = R.string.net_loss)
            }

            val sellEntries = listOf(
                stringResource(id = R.string.total_paid_sells) to paidSells,
                stringResource(id = R.string.total_unpaid_sells) to unpaidSells,
                stringResource(id = R.string.total_pending_sells) to pendingSells
            )

            val expenseEntry = listOf(
                stringResource(id = R.string.total_expense) to expenses,
                stringResource(id = R.string.total_farmer_expense) to farmerExpenses
            )

            val varianceEntry = listOf(
                stringResource(id = R.string.total_excess) to excessVariance,
                stringResource(id = R.string.total_loss) to lossVariance
            )

            val sellsColors = listOf(
                Color(0xFF2D3748),  // Sells
                Color(0xFFDC2626),  // Unpaid Sells - strong red (alert, danger)
                Color(0xFF718096)
            )

            val expenseColors = listOf(
                Color(0xFFDD6B20),
                Color(0xFF805AD5)
            )

            val varianceColors = listOf(
                Color(0xFF7F9CF5),
                Color(0xFFFF6B6B)
            )

            Spacer(Modifier.height(16.dp))

            RowDonutChart(
                entries = sellEntries,
                colors = sellsColors,
                strokeWidth = 50f,
                totalAmount = totalSells,
                totalTitle = stringResource(id = R.string.total_sells_of_year,selectedYear),
            )

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(2.dp)
            ) {
                ColumnDonutChart(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Transparent.copy(0.05f))
                        .padding(24.dp),
                    donatSize = 210.dp,
                    entries = expenseEntry,
                    colors = expenseColors,
                    strokeWidth = 40f,
                    totalAmount = expenses + farmerExpenses,
                    totalTitle = stringResource(id = R.string.total_expenses_of_year,selectedYear),
                    totalFontSize = 14.sp
                )

                Spacer(Modifier.width(16.dp))

                ColumnDonutChart(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Transparent.copy(0.05f))
                        .padding(24.dp),
                    donatSize = 210.dp,
                    entries = varianceEntry,
                    colors = varianceColors,
                    strokeWidth = 40f,
                    totalAmount = excessVariance + lossVariance,
                    netAmount = abs(variance),
                    totalTitle = "$varianceLabel $selectedYear",
                    totalFontSize = 14.sp
                )
            }
        }

        item{

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.Gray, thickness = 2.dp)

            Spacer(modifier = Modifier.height(16.dp))

            FarmerPaymentAndProfitOverviewSection(
                selectedYear = selectedYear,
                yearlySells = yearlySells,
                yearlyFarmerPayments = yearlyFarmerPayments,
                labels = monthLabels
            )
            Spacer(modifier = Modifier.height(16.dp))

            val allInProgressFarmerPayments = farmerPaymentList.filter { it.date.year == selectedYear && it.status == IN_PROGRESS }
            val dateInProgressList = allInProgressFarmerPayments.map { it.date }.distinct()
            val formattedDateList = dateInProgressList.map { it.toShortDateString() }

            if(allInProgressFarmerPayments.isNotEmpty()){ // Notification card
                NotificationCard(stringResource(id = R.string.notification_content_farmer_payments,allInProgressFarmerPayments.size,IN_PROGRESS,formattedDateList))
            }
        }

        item {

            val sellsByMonth = months.map { month ->
                sellsList.filter { it.date.year == selectedYear && it.date.month == month }.sumOf { it.total }
            }

            val farmerPaymentByMonth = months.map { month ->
                farmerPaymentList.filter { it.date.year == selectedYear && it.date.month == month }.sumOf { it.total }
            }

            val profitByMonth = sellsByMonth.zip(farmerPaymentByMonth) { sells, payment ->
                sells - payment
            }

            Spacer(Modifier.height(16.dp))
            Text(stringResource(id = R.string.monthly_breakdown),fontWeight = FontWeight.SemiBold, fontSize = 18.sp, fontFamily = tigrinyaFontFamily)

            MonthlyCategoryTable(
                categoryData = listOf(
                    stringResource(id = R.string.total_sells) to sellsByMonth,
                    stringResource(id = R.string.facturs) to farmerPaymentByMonth,
                    stringResource(id = R.string.profits) to profitByMonth
                )
            )
            Divider()
        }

        item {

            val totalFarmerPayment = remember(yearlyFarmerPayments) { yearlyFarmerPayments.sumOf { it.total } }
            val totalProfit = totalSells - totalFarmerPayment

            val paidFarmerPaymentList = remember(yearlyFarmerPayments) { yearlyFarmerPayments.filter { it.status == PAID || it.status == PAYMENT_CLOSED }.sumOf { it.total } }
            val unpaidFarmerPaymentList = remember(yearlyFarmerPayments) { yearlyFarmerPayments.filter { it.status == UNPAID }.sumOf { it.total } }
            val halfPaidFarmerPaymentList = remember(yearlyFarmerPayments) { yearlyFarmerPayments.filter { it.status == HALF_PAID }.sumOf { it.total } }
            val inProgressFarmerPayments = remember(yearlyFarmerPayments) { yearlyFarmerPayments.filter { it.status == IN_PROGRESS }.sumOf { it.total } }

            val shareHoldersEntries = listOf(
                stringResource(id = R.string.total_factur) to totalFarmerPayment,
                stringResource(id = R.string.total_profit) to totalProfit
            )

            val farmerPaymentsEntry = listOf(
                stringResource(id = R.string.total_paid_facturs) to paidFarmerPaymentList,
                stringResource(id = R.string.total_unpaid_facturs) to unpaidFarmerPaymentList,
                stringResource(id = R.string.total_half_paid_facturs) to halfPaidFarmerPaymentList,
                stringResource(id = R.string.total_inProgress_facturs) to inProgressFarmerPayments
            )

            val sellsColors = listOf(
                Color(0xFFDD6B20),
                Color(0xFF10B981),
                Color(0xFF5521C9)
            )

            val farmerPaymentsColors = listOf(
                Color(0xFF2B6CB0), // Classic Blue – Paid
                Color(0xFFB22222), // Firebrick – Unpaid
                Color(0xFFDAA520), // Goldenrod – Half Paid
                Color(0xFF696969)  // Dim Gray – InProgress
            )

            Spacer(Modifier.height(16.dp))

            RowDonutChart(
                donatSize = 220.dp,
                entries = shareHoldersEntries,
                colors = sellsColors,
                strokeWidth = 40f,
                totalAmount = totalSells,
                totalTitle = stringResource(id = R.string.total_sells_of_year,selectedYear),
            )

            Spacer(Modifier.height(16.dp))

            RowDonutChart(
                donatSize = 220.dp,
                entries = farmerPaymentsEntry,
                colors = farmerPaymentsColors,
                strokeWidth = 40f,
                totalAmount = totalFarmerPayment,
                totalTitle = stringResource(id = R.string.total_factur_of_year,selectedYear),
            )
        }
    }
}

@Composable
private fun SalesOverviewSection(
    selectedYear: Int,
    yearlySells: List<Sells>,
    yearlyExpenses: List<Expense>,
    yearlyFarmerExpenses: List<FarmerExpense>,
    yearlyVariances: List<Report>,
    labels: List<String>,
) {
    // Compute once, in Double
    val (total, paid, unpaid) = remember(yearlySells) {
        var total = 0.0
        var paid = 0.0
        var unpaid = 0.0

        for (sell in yearlySells) {
            total += sell.total
            when (sell.status) {
                PAID, LATE_PAYMENT -> paid += sell.total
                UNPAID -> unpaid += sell.total
            }
        }
        Triple(total, paid, unpaid)
    }

    val expense = remember(yearlyExpenses) {
        yearlyExpenses.sumOf { it.total }
    }

    val farmerExpense = remember(yearlyFarmerExpenses) {
        yearlyFarmerExpenses.sumOf { it.total }
    }

    val variance = remember(yearlyVariances) {
        var excess = 0.0
        var loss = 0.0
        for (variance in yearlyVariances) {
            if (variance.variance == EXCESS) {
                excess += variance.amount
            } else if (variance.variance == LOSS) {
                loss += variance.amount
            }
        }
        excess - loss
    }

    val varianceLabel = when {
        variance == 0.0 -> stringResource(id = R.string.excess_or_loss)
        variance > 0 -> stringResource(id = R.string.net_excess)
        else -> stringResource(id = R.string.net_loss)
    }


    val monthly = remember(yearlySells) {
        val totals = DoubleArray(12)
        val paidArr = DoubleArray(12)
        val unpaidArr = DoubleArray(12)
        for (sell in yearlySells) {
            val monthIndex = sell.date.monthValue - 1
            totals[monthIndex] += sell.total
            when (sell.status) {
                PAID, LATE_PAYMENT -> paidArr[monthIndex] += sell.total
                UNPAID -> unpaidArr[monthIndex] += sell.total
            }
        }
        Triple(totals, paidArr, unpaidArr)
    }

    val max = remember(monthly) {
        val (totals, paid, unpaid) = monthly
        Triple(totals.maxOrNull() ?: 0.0, paid.maxOrNull() ?: 0.0, unpaid.maxOrNull() ?: 0.0)
    }

    CustomChart(
        chartTitle = stringResource(R.string.sales_chart_of_year, selectedYear),
        labels = labels,
        steps = gridSteps(max.first.toFloat()),
        rawPointsList = listOf(
            monthly.first.map { it.toFloat() },
            monthly.second.map { it.toFloat() },
            monthly.third.map { it.toFloat() },
        ),
        curveColors = listOf(
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        ),
        maxPointsList = listOf(
            stringResource(R.string.max_total_sells) to max.first.toFloat(),
            stringResource(R.string.max_paid_sells) to max.second.toFloat(),
            stringResource(R.string.max_unpaid_sells) to max.third.toFloat(),
        ),
        indicatorLabel = listOf(
            stringResource(R.string.total_sells),
            stringResource(R.string.paid_sells),
            stringResource(R.string.unpaid_sells),
        )
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(stringResource(id = R.string.yearly_sells_categories), fontWeight = FontWeight.SemiBold, fontSize = 20.sp, fontFamily = tigrinyaFontFamily)
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
    ) {
        ReportCard(stringResource(id = R.string.total_sells), total, Color(0xFF2D3748)) // Deep Slate Blue
        ReportCard(stringResource(id = R.string.total_paid_sells), paid, Color(0xFFDD6B20)) // Elegant Amber
        ReportCard(stringResource(id = R.string.total_unpaid_sells),unpaid, Color(0xFFE53E3E)) // Elegant Red
    }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
    ) {
        ReportCard(stringResource(id = R.string.total_expense), expense,Color(0xFF4A5568)) // Blue-Gray
        ReportCard(stringResource(id = R.string.total_farmer_expense), farmerExpense, Color(0xFF805AD5)) // Royal Purple
        ReportCard(varianceLabel, abs(variance),  Color(0xFF718096)) // Sage Green
    }
}

@Composable
fun FarmerPaymentAndProfitOverviewSection(
    selectedYear: Int,
    yearlySells: List<Sells>,
    yearlyFarmerPayments: List<FarmerPayment>,
    labels: List<String>
) {

    val totalSells = remember(yearlySells) {
        yearlySells.sumOf { it.total }
    }

    val totalFarmerPayment = remember(yearlyFarmerPayments) {
        yearlyFarmerPayments.sumOf { it.total }
    }

    val totalProfit = totalSells - totalFarmerPayment


    val monthly = remember(yearlySells, yearlyFarmerPayments) {
        val sells = DoubleArray(12)
        val farmerPayments = DoubleArray(12)
        val profits = DoubleArray(12)
        for (sell in yearlySells) {
            val monthIndex = sell.date.monthValue - 1
            sells[monthIndex] += sell.total
        }
        for (farmerPayment in yearlyFarmerPayments) {
            val monthIndex = farmerPayment.date.monthValue - 1
            farmerPayments[monthIndex] += farmerPayment.total
        }

        for (i in 0 until 12) {
            profits[i] = sells[i] - farmerPayments[i]
        }

        Triple(sells, farmerPayments, profits)
    }

    val max = remember(monthly) {
        val (sells, farmerPayments, profits) = monthly
        Triple(sells.maxOrNull() ?: 0.0, farmerPayments.maxOrNull() ?: 0.0, profits.maxOrNull() ?: 0.0)
    }

    CustomChart(
        chartTitle = stringResource(R.string.sales_chart_of_year, selectedYear),
        labels = labels,
        steps = gridSteps(max.first.toFloat()),
        rawPointsList = listOf(
            monthly.first.map { it.toFloat() },
            monthly.second.map { it.toFloat() },
            monthly.third.map { it.toFloat() },
        ),
        curveColors = listOf(
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        ),
        maxPointsList = listOf(
            stringResource(id = R.string.max_total_sells) to max.first.toFloat(),
            stringResource(id = R.string.max_farmer_payments) to max.second.toFloat(),
            stringResource(id = R.string.max_profit) to max.third.toFloat(),
        ),
        indicatorLabel = listOf(
            stringResource(id = R.string.total_sells),
            stringResource(id = R.string.farmer_payment),
            stringResource(id = R.string.profit)
        )
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(stringResource(id = R.string.yearly_farmer_payments_and_profits_categories), fontWeight = FontWeight.SemiBold, fontSize = 18.sp, fontFamily = tigrinyaFontFamily)
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
    ) {
        ReportCard(stringResource(id = R.string.total_sells), totalSells, Color(0xFF2D3748)) // Deep Slate Blue
        ReportCard(stringResource(id = R.string.total_factur), totalFarmerPayment, Color(0xFFDD6B20)) // Elegant Amber
        ReportCard(stringResource(id = R.string.total_profit),totalProfit, Color(0xFF10B981)) // Elegant Red
    }
}

@Composable
fun NotificationCard(message: String) {
    Card(
        backgroundColor = Color(0xFFEDEDED),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(id = R.string.notification),
                color = Color.Gray,
                fontFamily = tigrinyaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
            Text(
                text = message,
                fontWeight = FontWeight.SemiBold,
                fontFamily = tigrinyaFontFamily,
                fontSize = 16.sp
            )
        }
    }
}

private fun monthlySellsExpenses(
    yearlySells: List<Sells>,
    yearlyExpenses: List<Expense>,
    yearlyFarmerExpenses: List<FarmerExpense>,
    yearlyVariances: List<Report>,
): MonthlyAggregates {
    val sellsArr = DoubleArray(12)
    val paidArr = DoubleArray(12)
    val unpaidArr = DoubleArray(12)
    val expArr = DoubleArray(12)
    val farmerExpArr = DoubleArray(12)
    val varianceArr = DoubleArray(12)

    // Sells
    for (s in yearlySells) {
        val i = s.date.monthValue - 1
        sellsArr[i] += s.total
        when (s.status) {
            PAID, LATE_PAYMENT -> paidArr[i] += s.total
            UNPAID -> unpaidArr[i] += s.total
            else -> Unit
        }
    }

    // Expenses
    for (e in yearlyExpenses) {
        val i = e.date.monthValue - 1
        expArr[i] += e.total
    }

    // Farmer Expenses
    for (f in yearlyFarmerExpenses) {
        val i = f.date.monthValue - 1
        farmerExpArr[i] += f.total
    }

    // Variances: +Excess, -Loss (assumes amounts are positive)
    for (v in yearlyVariances) {
        val i = v.date.monthValue - 1
        if (v.variance == EXCESS) varianceArr[i] += v.amount
        else if (v.variance == LOSS) varianceArr[i] -= v.amount
    }

    return MonthlyAggregates(
        sells = sellsArr,
        paid = paidArr,
        unpaid = unpaidArr,
        expenses = expArr,
        farmerExpenses = farmerExpArr,
        variance = varianceArr,
    )
}

private data class MonthlyAggregates(
    val sells: DoubleArray,
    val paid: DoubleArray,
    val unpaid: DoubleArray,
    val expenses: DoubleArray,
    val farmerExpenses: DoubleArray,
    val variance: DoubleArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MonthlyAggregates

        if (!sells.contentEquals(other.sells)) return false
        if (!paid.contentEquals(other.paid)) return false
        if (!unpaid.contentEquals(other.unpaid)) return false
        if (!expenses.contentEquals(other.expenses)) return false
        if (!farmerExpenses.contentEquals(other.farmerExpenses)) return false
        if (!variance.contentEquals(other.variance)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = sells.contentHashCode()
        result = 31 * result + paid.contentHashCode()
        result = 31 * result + unpaid.contentHashCode()
        result = 31 * result + expenses.contentHashCode()
        result = 31 * result + farmerExpenses.contentHashCode()
        result = 31 * result + variance.contentHashCode()
        return result
    }
}

fun gridSteps(max: Float): Int = when {
    max <= 0f -> 1
    max < 1_000f -> 5
    max < 10_000f -> 6
    else -> 7
}