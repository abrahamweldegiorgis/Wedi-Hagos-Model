package com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.entities.transaction.TokenFactur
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

class AllFacturListViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository
) : ViewModel() {

    var takerNameState by mutableStateOf("")
    var tokenDateState: LocalDate? by mutableStateOf(null)

    var showDatePicker by mutableStateOf(false)

    val allFarmerPayment: StateFlow<List<FarmerPayment>> = sellsRepository
        .getAllFarmerPayment
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allTokenFactur: StateFlow<List<TokenFactur>> = sellsRepository
        .getAllTokenFactur
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun upsertTokenFactur(
        paymentKey: Collection<PaymentKey>,
        takerName: String,
        tokenDate: LocalDate
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val snapshot = allTokenFactur.value
            paymentKey.forEach { paymentKey ->
                val existingTokenFactur = snapshot.firstOrNull { token ->
                    token.sellsDte == paymentKey.date &&
                            token.farmerName == paymentKey.farmerName &&
                            token.sharedFarmerName == paymentKey.sharedFarmerName &&
                            token.product == paymentKey.product
                }

                if (existingTokenFactur == null) {
                    // Insert a new TokenFactur
                    sellsRepository.insertTokenFactur(
                        TokenFactur(
                            sellsDte = paymentKey.date,
                            farmerName = paymentKey.farmerName,
                            sharedFarmerName = paymentKey.sharedFarmerName,
                            product = paymentKey.product,
                            takerName = takerName,
                            tokenDate = tokenDate
                        )
                    )
                } else {
                    // Update the existing TokenFactur
                    sellsRepository.updateTokenFactur(
                        existingTokenFactur.copy(
                            takerName = takerName,
                            tokenDate = tokenDate
                        )
                    )
                }
            }
        }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(AllFacturSearchCategory.FarmerName) // Default category
    val searchCategory: StateFlow<AllFacturSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: AllFacturSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = AllFacturSearchCategory.FarmerName // Reset to default category
    }

    private val tokenFacturMap = allTokenFactur.map { list ->
        list.associateBy { PaymentKey(it.sellsDte, it.farmerName, it.sharedFarmerName, it.product) }
    }

    val groupedFarmerPayments: StateFlow<List<GroupedFarmerPayment>> = combine(
        allFarmerPayment,
        tokenFacturMap
    ) { farmerPayments, tokenFacturMap ->
        farmerPayments.groupBy {
            PaymentKey(
                it.date,
                it.farmerName,
                it.sharedFarmerName,
                it.product
            )
        }.map { (paymentKey, farmerPayments) ->
            val quantity = farmerPayments.sumOf { it.quantity }
            val farmerKg = farmerPayments.sumOf { it.farmerKg }
            val pureKg = farmerPayments.sumOf { it.pureKg }
            val productTransport = farmerPayments.sumOf { it.productTransport }
            val total = farmerPayments.sumOf { it.total }

            val takerName = tokenFacturMap[paymentKey]?.takerName ?: ""
            val tokenDate = tokenFacturMap[paymentKey]?.tokenDate

            GroupedFarmerPayment(
                key = paymentKey,
                farmerPaymentId = farmerPayments.first().farmerPaymentId,
                code = farmerPayments.first().code,
                sharedFarmerName = paymentKey.sharedFarmerName,
                farmerName = paymentKey.farmerName,
                quantity = quantity,
                pureKg = pureKg,
                farmerKg = farmerKg,
                price = farmerPayments.first().price,
                farmerSells = farmerPayments.first().farmerSells,
                productTransportType = farmerPayments.first().productTransportType,
                productTransport = productTransport,
                total = total,
                status = farmerPayments.first().status,
                date = paymentKey.date,
                product = paymentKey.product,
                address = farmerPayments.first().address,
                takerName = takerName,
                tokenDate = tokenDate
            )
        }.sortedByDescending { it.key.date }
    }
        .flowOn(Dispatchers.Default) // shift heavy work off main
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredGroupedFarmerPayments: StateFlow<List<GroupedFarmerPayment>> = combine(
        groupedFarmerPayments,
        searchQuery,
        searchCategory
    ) { groupedFarmerPaymentList, query, category ->

        if (query.isBlank()) return@combine groupedFarmerPaymentList

        groupedFarmerPaymentList.filter { farmerPayment ->
            val day = farmerPayment.date.dayOfMonth
            val month = farmerPayment.date.monthValue
            val year = farmerPayment.date.year

            val digitKey = "%02d%02d%04d".format(day, month, year)

            when (category) {
                AllFacturSearchCategory.SellDate -> {
                    val qDigits = query.trim().replace(Regex("[/.\\-\\s]"), "")
                    qDigits.isNotEmpty() && digitKey.contains(qDigits)
                }
                AllFacturSearchCategory.FarmerName -> farmerPayment.farmerName.contains(query, ignoreCase = true)
                AllFacturSearchCategory.SharedFarmerName -> farmerPayment.sharedFarmerName.contains(query, ignoreCase = true)
                AllFacturSearchCategory.Product -> farmerPayment.product.contains(query, ignoreCase = true)
                AllFacturSearchCategory.Status -> farmerPayment.status == query
            }
        }
    }
//        .debounce(300) // Debounce for performance
        .flowOn(Dispatchers.Default) // shift heavy work off main
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}

enum class AllFacturSearchCategory(@StringRes val labelRes: Int, val widthDp: Int) {
    SellDate(R.string.sells_date_header, 145),
    FarmerName(R.string.farmer_name_header, 155),
    SharedFarmerName(R.string.shared_farmer_name_header, 195),
    Product(R.string.product_header, 115),
    Status(R.string.status_header, 115),
}