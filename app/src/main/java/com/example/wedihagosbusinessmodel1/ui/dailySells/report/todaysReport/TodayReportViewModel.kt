package com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.HALF_PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.LATE_PAYMENT
import com.example.wedihagosbusinessmodel1.ImportantObjects.PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNPAID
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Report
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.ReportSubmission
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TodayReportViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository
): ViewModel() {

    var currentLossExcessState by mutableStateOf("")
    var amountState by mutableStateOf("")

    fun reset(){
        currentLossExcessState = ""
        amountState = ""
    }

    private val _date: MutableStateFlow<LocalDate> = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date.asStateFlow()

    fun setDate(date: LocalDate) {
        _date.value = date
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val sellsFlow: StateFlow<List<Sells>> = _date
        .flatMapLatest { sellsRepository.getSellsByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val farmerPaymentsFlow: StateFlow<List<FarmerPayment>> = _date
        .flatMapLatest { sellsRepository.getFarmerPaymentByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val expensesFlow: StateFlow<List<Expense>> = _date
        .flatMapLatest { sellsRepository.getExpenseByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val farmerExpensesFlow: StateFlow<List<FarmerExpense>> = _date
        .flatMapLatest { sellsRepository.getFarmerExpenseByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // If repository already filters by pay date, just reuse; otherwise filter by status
    @OptIn(ExperimentalCoroutinesApi::class)
    private val latePaymentsFlow: StateFlow<List<Sells>> = _date
        .flatMapLatest { sellsRepository.getSellsByPaymentDate(it) }
        .map { list -> list.filter { it.status == LATE_PAYMENT } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val variancesFlow: StateFlow<List<Report>> = _date
        .flatMapLatest { sellsRepository.getVarianceByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val reportSubmissionFlow: StateFlow<ReportSubmission?> = _date
        .flatMapLatest { sellsRepository.getReportSubmissionByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Derived totals
    private fun computeTotals(
        sells: List<Sells>,
        farmerPayments: List<FarmerPayment>,
        expenses: List<Expense>,
        farmerExpenses: List<FarmerExpense>,
        latePayments: List<Sells>
    ): ReportTotals {
        // Prefer domain constants/enums for statuses (avoid stringResource)
        val totalSells = sells.sumOf { it.total }
        val totalFarmerPayment = farmerPayments.sumOf { it.total }
        val totalPaidFarmerPayment = farmerPayments.filter { it.status == PAID }.sumOf { it.total }
        val totalHalfPaidFarmerPayment = farmerPayments.filter { it.status == HALF_PAID }.sumOf { it.total }
        val totalUnPaidFarmerPayment = farmerPayments.filter { it.status == UNPAID }.sumOf { it.total }

        val totalGabyas = sells.sumOf { it.quantity }
        val totalProductTransportCost = farmerPayments.sumOf { it.productTransport }
        val totalKgCommission = farmerPayments.sumOf { (it.pureKg - it.farmerKg) * it.price }
        val totalSellsCommission = farmerPayments.sumOf { (it.price - it.farmerSells) * it.farmerKg }

        val totalExpense = expenses.sumOf { it.total }
        val totalFarmerExpense = farmerExpenses.sumOf { it.total }
        val totalUnPaidCustomerSells = sells.filter { it.status == UNPAID || it.status == LATE_PAYMENT }.sumOf { it.total }
        val totalLatePayment = latePayments.sumOf { it.total }
        val totalBalance = totalSells - totalUnPaidCustomerSells - totalExpense - totalFarmerExpense + totalLatePayment

        return ReportTotals(
            totalSells = totalSells,
            totalFarmerPayment = totalFarmerPayment,
            totalPaidFarmerPayment = totalPaidFarmerPayment,
            totalHalfPaidFarmerPayment = totalHalfPaidFarmerPayment,
            totalUnPaidFarmerPayment = totalUnPaidFarmerPayment,
            totalGabyas = totalGabyas,
            totalProductTransportCost = totalProductTransportCost,
            totalKgCommission = totalKgCommission,
            totalSellsCommission = totalSellsCommission,
            totalExpense = totalExpense,
            totalFarmerExpense = totalFarmerExpense,
            totalUnPaidCustomerSells = totalUnPaidCustomerSells,
            totalLatePayment = totalLatePayment,
            totalBalance = totalBalance
        )
    }

    val reportSummaryState: StateFlow<TodayReportUiState> = combine(
        sellsFlow,
        farmerPaymentsFlow,
        expensesFlow,
        farmerExpensesFlow,
        latePaymentsFlow
    ) { sells, farmerPayments, expenses, farmerExpenses, latePayments ->
        val totals = computeTotals(sells, farmerPayments, expenses, farmerExpenses, latePayments)
        TodayReportUiState(
            sells = sells,
            farmerPayments = farmerPayments,
            expenses = expenses,
            farmerExpenses = farmerExpenses,
            latePayments = latePayments,
            totals = totals,
            isEmpty = sells.isEmpty() && expenses.isEmpty() && farmerExpenses.isEmpty() && latePayments.isEmpty()
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayReportUiState())


    fun insertVariances(report: Report) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.insertVariance(report)
        }
    }

    fun deleteVariances(report: Report) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.deleteVariance(report)
        }
    }

    fun upsertReportSubmissionForCurrentDate() {
        val currentDate = date.value
        viewModelScope.launch(Dispatchers.IO) {
            val existingSubmission = sellsRepository.getReportSubmissionByDate(currentDate).firstOrNull() // requires kotlinx-coroutines-flow firstOrNull
            if (existingSubmission == null) {
                sellsRepository.insertReportSubmission(ReportSubmission(date = currentDate))
            }
        }
    }

    fun deleteReportSubmissionIfEmptyForCurrentDate() {
        val current = reportSummaryState.value
        val existingSubmission = reportSubmissionFlow.value
        if (!current.isEmpty || existingSubmission == null) return
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.deleteReportSubmission(existingSubmission)
        }
    }

    fun updateReporterName(reportSubmission: ReportSubmission, reporterName: String){
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateReportSubmission(reportSubmission.copy(reporterName = reporterName))
        }
    }

    fun updateReviewerName(reportSubmission: ReportSubmission, reviewerName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateReportSubmission(reportSubmission.copy(reviewerName = reviewerName))
        }
    }

    fun updateReporterSignature(reportSubmission: ReportSubmission, reporterSignature: ByteArray) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateReportSubmission(reportSubmission.copy(reporterSignature = reporterSignature))
        }
    }

    fun updateReviewerSignature(reportSubmission: ReportSubmission, reviewerSignature: ByteArray) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateReportSubmission(reportSubmission.copy(reviewerSignature = reviewerSignature))
        }
    }
}

@Immutable
data class TodayReportUiState(
    val date: LocalDate = LocalDate.now(),
    val sells: List<Sells> = emptyList(),
    val farmerPayments: List<FarmerPayment> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val farmerExpenses: List<FarmerExpense> = emptyList(),
    val latePayments: List<Sells> = emptyList(),
    val totals: ReportTotals = ReportTotals(),
    val isEmpty: Boolean = true
)

data class ReportTotals(
    val totalSells: Double = 0.0,
    val totalFarmerPayment: Double = 0.0,
    val totalPaidFarmerPayment: Double = 0.0,
    val totalHalfPaidFarmerPayment: Double = 0.0,
    val totalUnPaidFarmerPayment: Double = 0.0,
    val totalGabyas: Int = 0,
    val totalProductTransportCost: Double = 0.0,
    val totalKgCommission: Double = 0.0,
    val totalSellsCommission: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalFarmerExpense: Double = 0.0,
    val totalUnPaidCustomerSells: Double = 0.0,
    val totalLatePayment: Double = 0.0,
    val totalBalance: Double = 0.0
)