package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.IN_PROGRESS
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

class FarmerFacturViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository
) : ViewModel() {

    // Functions to handle tab selection
    var selectedTabIndex by mutableIntStateOf(0)

    private val _facturQuery = MutableStateFlow(DateProductQuery(LocalDate.now(),""))
    val facturQuery: StateFlow<DateProductQuery> = _facturQuery.asStateFlow()

    fun setFacturQuery(date: LocalDate, product: String) {
        _facturQuery.update { it.copy(date = date, product = product) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val farmerPaymentForDateAndProduct: StateFlow<List<FarmerPayment>> = facturQuery
        .flatMapLatest { query ->
            sellsRepository.getFarmerPaymentByDateAndProduct(query.date, query.product)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val farmerPaymentsByDate: StateFlow<List<FarmerPayment>> = facturQuery
        .map { it.date }
//        .distinctUntilChanged()
        .flatMapLatest { date ->
            sellsRepository.getFarmerPaymentByDate(date)
                .map { list ->
                    list.filterNot { it.status == IN_PROGRESS }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFarmerPayments: StateFlow<List<FarmerPayment>> = sellsRepository
        .getAllFarmerPayment
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(FacturSearchCategory.FarmerName) // Default category
    val searchCategory: StateFlow<FacturSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: FacturSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = FacturSearchCategory.FarmerName // Reset to default category
    }

    val filteredFactursByDateAndProduct = farmerPaymentForDateAndProduct.applyFarmerPaymentFilter()
    val filteredFacturs = allFarmerPayments.applyFarmerPaymentFilter()

    private fun Flow<List<FarmerPayment>>.applyFarmerPaymentFilter(): StateFlow<List<FarmerPayment>> = combine(
        this,
            searchQuery,
            searchCategory
        ) { farmerPaymentList, query, category ->

        val validFarmerPayments = farmerPaymentList.filterNot { it.status == IN_PROGRESS }

        if (query.isBlank()) return@combine validFarmerPayments

        validFarmerPayments.filter { farmerPayment ->
            when (category) {
                FacturSearchCategory.SharedFarmerName -> farmerPayment.sharedFarmerName.contains(query, ignoreCase = true)
                FacturSearchCategory.FarmerName -> farmerPayment.farmerName.contains(query, ignoreCase = true)
                FacturSearchCategory.Status -> farmerPayment.status == query
                FacturSearchCategory.Address -> farmerPayment.address.contains(query, ignoreCase = true)
                FacturSearchCategory.Product -> farmerPayment.product.contains(query, ignoreCase = true)
            }
        }
    }
        .flowOn(Dispatchers.Default)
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

enum class FacturSearchCategory(@StringRes val labelRes: Int, val widthDp: Int){
    SharedFarmerName(R.string.shared_farmer_name_header,200),
    FarmerName(R.string.farmer_name_header,160),
    Address(R.string.address_header,135),
    Status(R.string.status_header,120),
    Product(R.string.product_header,120)
}