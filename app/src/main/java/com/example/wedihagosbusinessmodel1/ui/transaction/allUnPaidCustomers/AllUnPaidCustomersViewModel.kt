package com.example.wedihagosbusinessmodel1.ui.transaction.allUnPaidCustomers

import androidx.annotation.StringRes
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNPAID
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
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
import kotlinx.coroutines.launch
import java.time.LocalDate

class AllUnPaidCustomersViewModel (
    private val sellsRepository: SellsRepository = Graph.sellRepository
): ViewModel() {

    // Functions to handle table row selection
    private val selectedIds = mutableStateListOf<Int>()

    fun isSelected(sells: Sells): Boolean {
        return selectedIds.contains(sells.sellId)
    }

    fun toggleSelection(sells: Sells) {
        if (selectedIds.contains(sells.sellId)) {
            selectedIds.remove(sells.sellId)
        } else {
            selectedIds.add(sells.sellId)
        }
    }

    val allSells: StateFlow<List<Sells>> = sellsRepository
        .getAllSells
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allUnpaidSells: StateFlow<List<Sells>> = allSells
        .map { sell ->
            sell
                .filter { it.status == UNPAID }
                .sortedByDescending { it.date }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun updateSellsStatusAndPaymentDate(sell: Sells, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateSell(sell.copy(status = newStatus, paymentDate = LocalDate.now()))

        }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(AllUnPaidSearchCategory.CustomerName) // Default category
    val searchCategory: StateFlow<AllUnPaidSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: AllUnPaidSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = AllUnPaidSearchCategory.CustomerName // Reset to default category
    }


    val filteredUnpaidSells: StateFlow<List<Sells>> = combine(
        allUnpaidSells,
        searchQuery,
        searchCategory
    ) { unpaidSells, query, category ->

        if (query.isBlank()) return@combine unpaidSells

        unpaidSells.filter { sells ->
            val day = sells.date.dayOfMonth
            val month = sells.date.monthValue
            val year = sells.date.year

            // Compact key for the date
            val digitKey = "%02d%02d%04d".format(day, month, year)

            when (category) {
                AllUnPaidSearchCategory.SellDate ->  {
                    // Remove ONLY '/', '-', '.' and whitespace
                    val qDigits = query.trim().replace(Regex("[/.\\-\\s]"), "")
                    // Partial match is preserved via contains on the compact key
                    qDigits.isNotEmpty() && digitKey.contains(qDigits)
                }
                AllUnPaidSearchCategory.CustomerName -> sells.customerName.contains(query, ignoreCase = true)
                AllUnPaidSearchCategory.Product -> sells.product.contains(query, ignoreCase = true)
            }
        }
    }
//        .debounce(300) // Debounce for performance
        .flowOn(Dispatchers.Default) // shift heavy work off main
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

}

enum class AllUnPaidSearchCategory(@StringRes val labelRes: Int, val widthDp: Int) {
    SellDate(R.string.sells_date_header, 143),
    CustomerName(R.string.customer_name_header, 140),
    Product(R.string.product_header, 110)
}