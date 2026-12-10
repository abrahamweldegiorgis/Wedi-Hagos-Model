package com.example.wedihagosbusinessmodel1.ui.dailySells.report.unPaidCustmers

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.LATE_PAYMENT
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNPAID
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class UnpaidCustomersViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository
): ViewModel() {

    // Functions to handle tab selection
    var selectedTabIndex by mutableIntStateOf(0)


    // Functions to handle table row selection
    private val selectedIds = mutableStateListOf<Int>()

    fun isSelected(sells: Sells): Boolean {
        return selectedIds.contains(sells.sellId)
    }

    fun toggleLoanSelection(sells: Sells) {
        if (selectedIds.contains(sells.sellId)) selectedIds.remove(sells.sellId)
        else selectedIds.add(sells.sellId)
    }

    private val _date: MutableStateFlow<LocalDate> = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    fun setDate(date: LocalDate) {
        _date.value = date
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val unpaidSells: StateFlow<List<Sells>> = _date
        .flatMapLatest { date ->
            sellsRepository.getSellsByDate(date)
                .map { sells ->
                    sells.filter { it.status == UNPAID || it.status == LATE_PAYMENT }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(UnPaidSellsSearchCategory.CustomerName) // Default category
    val searchCategory: StateFlow<UnPaidSellsSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: UnPaidSellsSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = UnPaidSellsSearchCategory.CustomerName // Reset to default category
    }

    val filteredUnpaidSells: StateFlow<List<Sells>> = combine(
        unpaidSells,
        searchQuery,
        searchCategory
    ) { unpaidSells, query, category ->

        if (query.isBlank()) return@combine unpaidSells

        unpaidSells.filter { sells ->
            val day = sells.paymentDate.dayOfMonth
            val month = sells.paymentDate.monthValue
            val year = sells.paymentDate.year

            // Compact key for the date
            val digitKey = "%02d%02d%04d".format(day, month, year)

            when (category) {
                UnPaidSellsSearchCategory.CustomerName -> sells.customerName.contains(query, ignoreCase = true)
                UnPaidSellsSearchCategory.Product -> sells.product.contains(query, ignoreCase = true)
                UnPaidSellsSearchCategory.PaymentDate -> {
                    // Remove ONLY '/', '-', '.' and whitespace
                    val qDigits = query.trim().replace(Regex("[/.\\-\\s]"), "")
                    // Partial match is preserved via contains on the compact key
                    qDigits.isNotEmpty() && digitKey.contains(qDigits)
                }
            }
        }
    }
        .flowOn(Dispatchers.Default) // shift heavy work off main
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

enum class UnPaidSellsSearchCategory(@StringRes val labelRes: Int, val widthDp: Int) {
    CustomerName(R.string.customer_name_header, 140),
    Product(R.string.product_header, 110),
    PaymentDate(R.string.payment_date_header, 155)
}