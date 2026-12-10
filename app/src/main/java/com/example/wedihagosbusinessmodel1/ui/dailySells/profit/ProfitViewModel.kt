package com.example.wedihagosbusinessmodel1.ui.dailySells.profit

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.DateProductQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

class ProfitViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository
): ViewModel() {

    var selectedTabIndex by mutableIntStateOf(0)

    private val selectedIds = mutableStateListOf<Int>()

    fun isSelected(farmerPayment: FarmerPayment): Boolean {
        return selectedIds.contains(farmerPayment.farmerPaymentId)
    }

    fun toggleLoanSelection(farmerPayment: FarmerPayment) {
        if (selectedIds.contains(farmerPayment.farmerPaymentId)) selectedIds.remove(farmerPayment.farmerPaymentId)
         else selectedIds.add(farmerPayment.farmerPaymentId)
    }

    private val _profitQuery = MutableStateFlow(DateProductQuery(LocalDate.now(), ""))
    val profitQuery: StateFlow<DateProductQuery> = _profitQuery.asStateFlow()

    fun setProfitQuery(date: LocalDate, product: String){
        _profitQuery.update { it.copy(date = date, product = product) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val farmerPaymentForDateAndProduct: StateFlow<List<FarmerPayment>> = profitQuery
        .flatMapLatest { query ->
            sellsRepository.getFarmerPaymentByDateAndProduct(query.date, query.product)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFarmerPayments: StateFlow<List<FarmerPayment>> = sellsRepository
        .getAllFarmerPayment
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(ProfitSearchCategory.Code) // Default category
    val searchCategory: StateFlow<ProfitSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: ProfitSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = ProfitSearchCategory.Code // Reset to default category
    }

    val filteredFarmerPaymentsForDateAndProduct = farmerPaymentForDateAndProduct.applyFarmerPaymentFilter()
    val filteredFarmerPayments = allFarmerPayments.applyFarmerPaymentFilter()

    private fun Flow<List<FarmerPayment>>.applyFarmerPaymentFilter(): StateFlow<List<FarmerPayment>> = combine(
        this,
        searchQuery,
        searchCategory
    ) { farmerPayments, query, category ->

        if (query.isBlank()) return@combine farmerPayments

        farmerPayments.filter { farmerPayment ->
            when(category){
                ProfitSearchCategory.Code -> farmerPayment.code.contains(query, ignoreCase = true)
                ProfitSearchCategory.Price -> farmerPayment.price.toString().contains(query, ignoreCase = true)
                ProfitSearchCategory.Product -> farmerPayment.product.contains(query, ignoreCase = true)
            }
        }
    }
        .flowOn(Dispatchers.Default) // shift heavy work off main
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    fun setDate(newDate: LocalDate) {
        _date.value = newDate
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allProducts: StateFlow<List<String>> = _date
        .flatMapLatest { date ->
            sellsRepository.getGeneralTransportedByDate(date)
                .map { list ->
                    list.flatMap { generalTransport -> generalTransport.productWithQuantity.map { it.first } }.distinct() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

}

enum class ProfitSearchCategory(@StringRes val labelRes: Int, val widthDp: Int){
    Code(R.string.code_header,100),
    Price(R.string.price_header,140),
    Product(R.string.product_header,120)   // needed for allSearch
}