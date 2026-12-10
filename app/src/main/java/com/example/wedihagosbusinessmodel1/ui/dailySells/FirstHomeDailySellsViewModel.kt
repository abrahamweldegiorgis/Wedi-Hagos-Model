package com.example.wedihagosbusinessmodel1.ui.dailySells

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.LATE_PAYMENT
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class FirstHomeDailySellsViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository
) : ViewModel() {

    val allGeneralTransportedList: StateFlow<List<GeneralTransported>> = sellsRepository
        .getAllGeneralTransported
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenseList: StateFlow<List<Expense>> = sellsRepository
        .getAllExpense
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFarmerExpenseList: StateFlow<List<FarmerExpense>> = sellsRepository
        .getAllFarmerExpense
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSellsList: StateFlow<List<Sells>> = sellsRepository
        .getAllSells
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latePaidSellsList: StateFlow<List<LocalDate>> = allSellsList
        .map { sells ->
            sells
                .filter { it.status == LATE_PAYMENT }
                .map { it.paymentDate }
                .distinct()
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDates: StateFlow<List<LocalDate>> = combine(
        allGeneralTransportedList,
        allExpenseList,
        allFarmerExpenseList,
        latePaidSellsList
    ){ generalTransportedList, expenseList, farmerExpenseList, latePaidSellsList ->
        buildList {
            addAll(generalTransportedList.map { it.date })
            addAll(expenseList.map { it.date })
            addAll(farmerExpenseList.map { it.date })
            addAll(latePaidSellsList)
        }
            .distinct()
            .sortedDescending()
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var showDatePicker by mutableStateOf(false)


    var selectedCategory by mutableStateOf<FilterCategory?>(null)

    // Selection state (tabs/year/month/day) owned by VM
    // ------------------------------
    private val _selectedTab = MutableStateFlow(DateTab.CurrentWeek)
    val selectedTab: StateFlow<DateTab> = _selectedTab

    private val _selectedYear = MutableStateFlow<Int?>(null)
    val selectedYear: StateFlow<Int?> = _selectedYear

    private val _selectedMonth = MutableStateFlow<Int?>(null)
    val selectedMonth: StateFlow<Int?> = _selectedMonth

    fun onTabSelected(tab: DateTab) { _selectedTab.value = tab }
    fun onYearSelected(year: Int?) { _selectedYear.value = year }
    fun onMonthSelected(month: Int?) { _selectedMonth.value = month }

    // Derived: years, months, days based on available dates
    // ------------------------------
    val availableYears: StateFlow<List<Int>> = allDates
        .map { dates -> dates.map { it.year }.distinct().sortedDescending() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Months for the selected year (values 1..12)
    val availableMonths: StateFlow<List<Int>> = combine(allDates, selectedYear) { dates, year ->
        year?.let {
            dates.filter { it.year == year }
                .map { it.monthValue }
                .distinct()
                .sorted()
        } ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val availableDays: StateFlow<List<Int>> = combine(allDates, selectedYear, selectedMonth) { dates, year, month ->
        when {
            year != null && month != null -> dates.filter { it.year == year && it.monthValue == month }.map { it.dayOfMonth }.distinct().sorted()
            year != null -> dates.filter { it.year == year }.map { it.dayOfMonth }.distinct().sorted()
            else -> dates.map { it.dayOfMonth }.distinct().sorted()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    //  Per-tab lists (Current week / Current month)
    // ------------------------------
    fun currentWeekRange(today: LocalDate = LocalDate.now()): Pair<LocalDate, LocalDate> {
        val start = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val end = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        return start to end
    }

    val currentWeekDates: StateFlow<List<LocalDate>> = allDates
        .map { dates ->
            val (start, end) = currentWeekRange()
            dates.filter { !it.isBefore(start) && !it.isAfter(end) }.sorted()
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val currentMonthDates: StateFlow<List<LocalDate>> = allDates
        .map { dates ->
            val now = LocalDate.now()
            dates.filter { it.monthValue == now.monthValue && it.year == now.year }.sorted()
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Final list based on tab selection (used by UI)
    val visibleDates: StateFlow<List<LocalDate>> = combine(selectedTab, currentWeekDates, currentMonthDates, allDates) { tab, week, month, allDates ->
        when (tab) {
            DateTab.CurrentWeek -> week
            DateTab.CurrentMonth -> month
            DateTab.AllDates  -> allDates
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

}

enum class DateTab { CurrentWeek, CurrentMonth, AllDates }

enum class FilterCategory {
    GENERAL_TRANSPORTED, SELLS, FARMER_PAYMENT, PROFIT, FACTUR, EXPENSE, FARMER_EXPENSE
}