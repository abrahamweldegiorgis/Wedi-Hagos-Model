package com.example.wedihagosbusinessmodel1.ui.workFlow

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.shortenMonth
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Report
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.data.entities.workFlowEntity.Budget
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import com.example.wedihagosbusinessmodel1.data.repository.WorkFlowRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class WorkFlowViewModel(
    private val workFlowRepository: WorkFlowRepository = Graph.workFlowRepository,
    private val sellsRepository: SellsRepository = Graph.sellRepository
): ViewModel() {

    var dateState: LocalDate by mutableStateOf(LocalDate.now())
    var descriptionState by mutableStateOf("")
    var amountState by mutableStateOf("")
    var currentCategoryState by mutableStateOf("")


    fun reset() {
        dateState = LocalDate.now()
        descriptionState = ""
        currentCategoryState = ""
        amountState = ""
    }

    var selectedBudgetKey by mutableStateOf<String?>(null)

    private val _selectedYear = MutableStateFlow(LocalDate.now().year)
    val selectedYear: StateFlow<Int> = _selectedYear


    private val _selectedMonth = MutableStateFlow(shortenMonth(LocalDate.now().month))
    val selectedMonth: StateFlow<Int> = _selectedMonth

    fun setYear(year: Int) { _selectedYear.value = year }
    fun setMonthRes(monthRes: Int) { _selectedMonth.value = monthRes }

    fun setFromDate(date: LocalDate) {
        _selectedYear.value = date.year
        _selectedMonth.value = shortenMonth(date.month)
    }



    val allBudgetList: StateFlow<List<Budget>> = workFlowRepository.getAllBudget
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSellsList: StateFlow<List<Sells>> = sellsRepository.getAllSells
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenseList: StateFlow<List<Expense>> = sellsRepository.getAllExpense
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFarmerExpenseList: StateFlow<List<FarmerExpense>> = sellsRepository.getAllFarmerExpense
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVarianceList: StateFlow<List<Report>> = sellsRepository.getAllVariance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFarmerPaymentList: StateFlow<List<FarmerPayment>> = sellsRepository.getAllFarmerPayment
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    fun addBudget(budget: Budget) {
        viewModelScope.launch(Dispatchers.IO) {
            workFlowRepository.addBudget(budget)
        }
    }

    fun updateBudget(budget: Budget) {
        viewModelScope.launch(Dispatchers.IO) {
            workFlowRepository.updateBudget(budget)
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch(Dispatchers.IO) {
            workFlowRepository.deleteBudget(budget)
        }
    }

    fun getBudgetById(budgetId: Int): Flow<Budget> {
        return workFlowRepository.getBudgetById(budgetId)
    }

}

enum class FinanceTab { Dashboard, CashFlow, SalesAnalysis }