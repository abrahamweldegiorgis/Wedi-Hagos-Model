package com.example.wedihagosbusinessmodel1.ui.workFlow

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.DEPOSIT
import com.example.wedihagosbusinessmodel1.ImportantObjects.EXCESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.LATE_PAYMENT
import com.example.wedihagosbusinessmodel1.ImportantObjects.LOSS
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNPAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.WITHDRAWAL
import com.example.wedihagosbusinessmodel1.ImportantObjects.ZERO_VARIANCE
import com.example.wedihagosbusinessmodel1.ImportantObjects.shortenMonth
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.workFlow.dashboardDepositWithdrawal.DashBoardIncomeExpenseScreen
import com.example.wedihagosbusinessmodel1.ui.workFlow.sellsAnalysis.SalesAnalysis
import java.time.LocalDate
import kotlin.math.abs

@Composable
fun BudgetScreen(
    workFlowViewModel: WorkFlowViewModel,
    navController: NavController
) {

    // Use State once to avoid re-evaluating every recomposition
    val sellsList by workFlowViewModel.allSellsList.collectAsStateWithLifecycle()
    val expenseList by workFlowViewModel.allExpenseList.collectAsStateWithLifecycle()
    val farmerExpenseList by workFlowViewModel.allFarmerExpenseList.collectAsStateWithLifecycle()
    val variancesList by workFlowViewModel.allVarianceList.collectAsStateWithLifecycle()
    val budgetList by workFlowViewModel.allBudgetList.collectAsStateWithLifecycle()
    val farmerPaymentList by workFlowViewModel.allFarmerPaymentList.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(FinanceTab.CashFlow) }
    val selectedMonth by workFlowViewModel.selectedMonth.collectAsStateWithLifecycle()
    val selectedYear by workFlowViewModel.selectedYear.collectAsStateWithLifecycle()


    val sellsMap = remember(sellsList) {
        aggregateByDate(
            items = sellsList,
            dateSelector = { it.date },
            totalSelector = { it.total }
        )
    }

    val expenseMap = remember(expenseList) {
        aggregateByDate(
            items = expenseList,
            dateSelector = { it.date },
            totalSelector = { it.total }
        )
    }

    val farmerExpenseMap = remember(farmerExpenseList) {
        aggregateByDate(
            items = farmerExpenseList,
            dateSelector = { it.date },
            totalSelector = { it.total }
        )
    }

    val unpaidMap = remember(sellsList) {
        aggregateByDate(
            items = sellsList,
            dateSelector = { it.date },
            filter = { it.status in listOf(UNPAID, LATE_PAYMENT) },
            totalSelector = { it.total }
        )
    }

    val latePaymentMap = remember(sellsList) {
        aggregateByDate(
            items = sellsList,
            dateSelector = { it.paymentDate },
            filter = { it.status == LATE_PAYMENT },
            totalSelector = { it.total }
        )
    }

    val excessVarianceMap = remember(variancesList) {
        aggregateByDate(
            items = variancesList,
            dateSelector = { it.date },
            filter = { it.variance in listOf(EXCESS, ZERO_VARIANCE) },
            totalSelector = { it.amount }
        )
    }

    val lossVarianceMap = remember(variancesList) {
        aggregateByDate(
            items = variancesList,
            dateSelector = { it.date },
            filter = { it.variance == LOSS },
            totalSelector = { it.amount }
        )
    }

    // Step 2: Union all dates
    val allDates = sellsMap.keys +
            unpaidMap.keys +
            expenseMap.keys +
            farmerExpenseMap.keys +
            latePaymentMap.keys +
            excessVarianceMap.keys +
            lossVarianceMap.keys

    // Step 3: Calculate balance per date
    val dailyNetCashFlowByDate = allDates.associateWith { date ->

        val sell = sellsMap[date] ?: 0.0
        val unpaid = unpaidMap[date] ?: 0.0
        val expense = expenseMap[date] ?: 0.0
        val farmerExpense = farmerExpenseMap[date] ?: 0.0
        val late = latePaymentMap[date] ?: 0.0
        val excess = excessVarianceMap[date] ?: 0.0
        val loss = lossVarianceMap[date] ?: 0.0

        sell - unpaid - expense - farmerExpense + late + excess - loss
    }

    // Step 4: For the auto-computed balance rows
    val autoComputedBudgets = dailyNetCashFlowByDate
        .toSortedMap()
        .map { (date, amount) ->
            BudgetToAdd(
                id = "AUTO-" + date.toEpochDay(),  // stable per date
                date = date,
                description = stringResource(id = R.string.total_sells_balance),
                category = if (amount >= 0) DEPOSIT else WITHDRAWAL,
                amount = abs(amount),
                source = BudgetSource.AUTO,
                budgetId = null
            )
        }


    // For manual, user-entered budget rows (note: use the DB id)
    val manualBudgets = budgetList.map { budget ->
        BudgetToAdd(
            id = "BUD-" + budget.budgetId,
            date = budget.date,
            description = budget.description,
            category = budget.category,
            amount = budget.amount,
            source = BudgetSource.MANUAL,
            budgetId = budget.budgetId
        )
    }

    // Combine all budgets if needed
    val allBudgetList by remember(autoComputedBudgets, manualBudgets) {
        mutableStateOf(autoComputedBudgets + manualBudgets)
    }
    val currentNetAmount by remember(allBudgetList) {
        derivedStateOf { allBudgetList.sumOf { if (it.category == DEPOSIT) it.amount else -it.amount } }
    }

    val monthlyBudgets by remember(selectedYear, selectedMonth, allBudgetList) {
        derivedStateOf {
            allBudgetList.filter { it.date.year == selectedYear && shortenMonth(it.date.month) == selectedMonth }.sortedBy { it.date }
        }
    }

    val yearlyBudgets by remember(selectedYear, allBudgetList) {
        derivedStateOf {
            allBudgetList.filter { it.date.year == selectedYear }
        }
    }

    BackHandler {
        workFlowViewModel.setFromDate(LocalDate.now())
        navController.navigateUp()
    }


    Row(Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        // Sidebar
        FinanceSidebar(
            currentNetAmount = currentNetAmount,
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            selectedMonth = selectedMonth,
            onMonthSelected = { workFlowViewModel.setMonthRes(it) },
            selectedYear = selectedYear,
            onYearSelected = { workFlowViewModel.setYear(it) }
        )

        // Main content
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            when (selectedTab) {
                FinanceTab.Dashboard -> DashBoardIncomeExpenseScreen(
                    yearlyBudgets = yearlyBudgets,
                    selectedYear = selectedYear
                )

                FinanceTab.CashFlow -> DepositWithdrawalScreen(
                    sellsByDate = sellsMap,
                    unpaidByDate = unpaidMap,
                    expenseByDate = expenseMap,
                    farmerExpenseByDate = farmerExpenseMap,
                    latePaymentByDate = latePaymentMap,
                    excessVarianceByDate = excessVarianceMap,
                    lossVarianceByDate = lossVarianceMap,
                    budgetList = budgetList,
                    workFlowViewModel = workFlowViewModel,
                    monthlyBudgets = monthlyBudgets
                )

                FinanceTab.SalesAnalysis -> SalesAnalysis(
                    selectedYear = selectedYear,
                    sellsList = sellsList,
                    expenseList = expenseList,
                    farmerExpenseList = farmerExpenseList,
                    variancesList = variancesList,
                    farmerPaymentList = farmerPaymentList
                )
            }
        }
    }
}

// Aggregates any list into a date → total map
fun <T> aggregateByDate(
    items: List<T>,
    dateSelector: (T) -> LocalDate,
    totalSelector: (T) -> Double,
    filter: (T) -> Boolean = { true }
): Map<LocalDate, Double> = items
    .asSequence()
    .filter(filter)
    .groupBy(dateSelector)
    .mapValues { (_, group) -> group.sumOf(totalSelector) }