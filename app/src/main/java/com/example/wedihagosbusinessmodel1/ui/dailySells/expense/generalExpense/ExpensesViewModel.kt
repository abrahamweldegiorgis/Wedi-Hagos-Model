package com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class ExpensesViewModel (
    private val sellsRepository: SellsRepository = Graph.sellRepository
): ViewModel()  {

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events

    var descriptionState by mutableStateOf("")
    var amountState by mutableStateOf("")
    var priceState by mutableStateOf("")

    fun reset(){
        descriptionState = ""
        amountState = ""
        priceState = ""
    }

    // Functions to handle tab selection
    var selectedTabIndex by mutableIntStateOf(0)


    // Functions to handle table row selection
    private val selectedIds = mutableStateListOf<Int>()

    fun isSelected(expense: Expense): Boolean {
        return selectedIds.contains(expense.expenseId)
    }

    fun toggleSelection(expense: Expense) {
        if (selectedIds.contains(expense.expenseId)) selectedIds.remove(expense.expenseId)
         else selectedIds.add(expense.expenseId)
    }

    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    fun setDate(newDate: LocalDate) {
        _date.value = newDate
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val expensesForDate: StateFlow<List<Expense>> = _date
        .flatMapLatest { date -> sellsRepository.getExpenseByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenses: StateFlow<List<Expense>> = sellsRepository
        .getAllExpense
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun insertExpense(expense: Expense){
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.insertExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) = deleteMultipleExpenses(listOf(expense))

    fun deleteMultipleExpenses(expenses: List<Expense>) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                sellsRepository.runTransaction {
                    expenses.forEach { expense ->
                        sellsRepository.deleteExpense(expense)
                    }
                }
                buildString {
                    if (expenses.size == 1) append("Expense \"${expenses.first().description}\" deleted successfully")
                    else append("${expenses.size} expenses deleted successfully")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while deleting expenses")) } }
        }
    }

    fun updateExpense(expense: Expense){
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateExpense(expense)
        }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(ExpenseSearchCategory.Description) // Default category
    val searchCategory: StateFlow<ExpenseSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: ExpenseSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = ExpenseSearchCategory.Description // Reset to default category
    }

    val filteredExpensesForDate = expensesForDate.applyExpenseFilter()
    val filteredExpenses = allExpenses.applyExpenseFilter()

    private fun Flow<List<Expense>>.applyExpenseFilter(): StateFlow<List<Expense>> = combine(
        this,
        searchQuery,
        searchCategory
    ) { expenseList, query, category ->

        if (query.isBlank()) return@combine expenseList

        expenseList.filter { expense ->
            when (category) {
                ExpenseSearchCategory.Description -> expense.description.contains(query, ignoreCase = true)
                ExpenseSearchCategory.Amount -> expense.amount.toString().contains(query, ignoreCase = true)
            }
        }
    }
        .flowOn(Dispatchers.Default) // shift heavy work off
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

}

enum class ExpenseSearchCategory(@StringRes val labelRes: Int, val widthDp: Int){
    Description(R.string.description_header,  180),
    Amount(R.string.amount_header, 110)
}