package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.IN_PROGRESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.NOT_FOUND
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.repository.FarmerDealRepository
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.BadgeCounts
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.DateProductQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class FarmerPaymentViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository,
    private val farmerDealRepository: FarmerDealRepository = Graph.farmerDealRepository
) : ViewModel() {

    // Functions to handle tab selection
    var selectedTabIndex by mutableIntStateOf(0)

    // Functions to handle table row selection
    private val selectedIds = mutableStateListOf<Int>()

    fun isSelected(farmerPayment: FarmerPayment): Boolean {
        return selectedIds.contains(farmerPayment.farmerPaymentId)
    }

    fun toggleSelection(farmerPayment: FarmerPayment) {
        if (selectedIds.contains(farmerPayment.farmerPaymentId)) selectedIds.remove(farmerPayment.farmerPaymentId)
         else selectedIds.add(farmerPayment.farmerPaymentId)
    }

    private val _farmerPaymentQuery = MutableStateFlow(DateProductQuery(LocalDate.now(),""))
    val farmerPaymentQuery: StateFlow<DateProductQuery> = _farmerPaymentQuery.asStateFlow()

    fun setFarmerPaymentQuery(date: LocalDate, product: String) {
        _farmerPaymentQuery.update { it.copy(date = date, product = product) }
    }

    val allFarmers: StateFlow<List<Farmer>> = farmerDealRepository
        .getAllFarmers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    @OptIn(ExperimentalCoroutinesApi::class)
    val farmerPaymentForDateAndProduct: StateFlow<List<FarmerPayment>> = farmerPaymentQuery
        .flatMapLatest { query ->
            sellsRepository.getFarmerPaymentByDateAndProduct(query.date, query.product)
        }
        .stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000), emptyList())

    val allFarmerPayments: StateFlow<List<FarmerPayment>> = sellsRepository
        .getAllFarmerPayment
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    // check if farmer's product has free transport or zero transport
    val freeTransportPayments: StateFlow<List<FarmerPayment>> = combine(
            allFarmerPayments,
            allFarmers
        ) { payments, farmers ->

            payments.filter { payment ->

                // Find the farmer for this payment
                val farmer = farmers.find { it.farmerName == payment.farmerName && it.address == payment.address } ?: return@filter false

                // Fetch farmer's products
                val farmerProducts = farmerDealRepository.getFarmerWithProductsById(farmer.farmerId).first().products

                // Find matching product with free transport
                val matchedProduct = farmerProducts.find { it.productName == payment.product && it.productTransportation == 0.0 } ?: return@filter false

                // Finally ensure the payment transportCost is also 0
                payment.productTransport == matchedProduct.productTransportation
            }
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    fun updateFarmerPaymentStatus(farmerPayment: FarmerPayment, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateFarmerPayment(farmerPayment.copy(status = newStatus))
        }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(FarmerPaymentSearchCategory.FarmerName) // Default category
    val searchCategory: StateFlow<FarmerPaymentSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: FarmerPaymentSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = FarmerPaymentSearchCategory.FarmerName // Reset to default category
    }

    val filteredFarmerPaymentsForDateAndProduct = farmerPaymentForDateAndProduct.applyFarmerPaymentFilter()
    val filteredFarmerPayments = allFarmerPayments.applyFarmerPaymentFilter()

    private fun Flow<List<FarmerPayment>>.applyFarmerPaymentFilter(): StateFlow<List<FarmerPayment>> = combine(
        this,
        searchQuery,
        searchCategory
    ) { farmerPaymentList, query, category ->

        if (query.isBlank()) return@combine farmerPaymentList

        farmerPaymentList.filter { farmerPayment ->
            when (category) {
                FarmerPaymentSearchCategory.Code -> farmerPayment.code.contains(query, ignoreCase = true)
                FarmerPaymentSearchCategory.SharedFarmerName -> farmerPayment.sharedFarmerName.contains(query, ignoreCase = true)
                FarmerPaymentSearchCategory.FarmerName -> farmerPayment.farmerName.contains(query, ignoreCase = true)
                FarmerPaymentSearchCategory.Price -> farmerPayment.price.toString().contains(query, ignoreCase = true)
                FarmerPaymentSearchCategory.FarmerSells -> farmerPayment.farmerSells.toString().contains(query, ignoreCase = true)
                FarmerPaymentSearchCategory.Status -> farmerPayment.status == query // Assuming there's a 'status' property
                FarmerPaymentSearchCategory.Product -> farmerPayment.product.contains(query, ignoreCase = true)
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


//    @OptIn(ExperimentalCoroutinesApi::class)
//    val badgeCountsByProduct: StateFlow<Map<String, BadgeCounts>> = _date
//        .flatMapLatest { date ->
//            sellsRepository.getFarmerPaymentByDate(date) // a single query returning all farmerPayments of the day
//                .map { paymentsOfDay ->
//                    paymentsOfDay
//                        .groupBy { it.product }
//                        .mapValues { (_, list) ->
//                            BadgeCounts(
//                                errorCount = list.count { it.quantity == 0 || it.farmerSells == 0.0 || it.productTransport == 0.0 },
//                                inProgressCount = list.count { it.status == IN_PROGRESS }
//                            )
//                        }
//                }
//        }
//        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    @OptIn(ExperimentalCoroutinesApi::class)
    val badgeCountsByProduct: StateFlow<Map<String, BadgeCounts>> = _date
        .flatMapLatest { date ->
            sellsRepository.getFarmerPaymentByDate(date)
                .map { paymentsOfDay ->
                    paymentsOfDay
                        .groupBy { it.product }
                        .mapValues { (_, list) ->
                            BadgeCounts(
                                errorCount = list.count { payment ->

                                    // 1. Check quantity and farmerSells as before
                                    val isQuantityOrSellsZero = payment.quantity == 0 || payment.farmerSells == 0.0

                                    // 2. Check if transport cost is actually an error
                                    val isTransportError = if (payment.productTransport == 0.0 && payment.farmerName != NOT_FOUND) {

                                        // Load the farmer's product deal
                                        val farmerProducts = farmerDealRepository
                                            .getFarmerWithProductsByNameAndAddress(payment.farmerName, payment.address)
                                            .first()
                                            .products

                                        // Find the matching product
                                        val matchingProduct = farmerProducts.find { it.productName == payment.product }

                                        // Only consider as error if the deal's transport is NOT zero
                                        matchingProduct?.productTransportation != 0.0
                                    } else {
                                        false
                                    }

                                    // Count as error if any condition is true
                                    isQuantityOrSellsZero || isTransportError
                                },
                                inProgressCount = list.count { it.status == IN_PROGRESS }
                            )
                        }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())


}

enum class FarmerPaymentSearchCategory(@StringRes val labelRes: Int, val widthDp: Int) {
    Code(R.string.code_header,100),
    SharedFarmerName(R.string.shared_farmer_name_header,200),
    FarmerName(R.string.farmer_name_header,160),
    Price(R.string.price_header,140),
    FarmerSells(R.string.farmer_sells_header,175),
    Status(R.string.status_header,120),
    Product(R.string.product_header,120)   // needed for allSearch
}