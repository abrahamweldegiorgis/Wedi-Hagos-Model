package com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.IN_PROGRESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.NOT_FOUND
import com.example.wedihagosbusinessmodel1.ImportantObjects.PER_KG
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Commission
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product
import com.example.wedihagosbusinessmodel1.data.entities.relation.GeneralTransportedWithCodes
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.repository.FarmerDealRepository
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class AddCodeViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository,
    private val farmerDealRepository: FarmerDealRepository = Graph.farmerDealRepository
) : ViewModel() {

    // One-shot UI events (snackBar, dialogs). Use SharedFlow to avoid replay on configuration change
    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events

    var currentProductState by mutableStateOf("")
    var sharedFarmerNameState by mutableStateOf("")
    var farmerNameState by mutableStateOf("")
    var codeState by mutableStateOf("")
    var quantityState by mutableStateOf("")

    fun reset() {
        sharedFarmerNameState = ""
        farmerNameState = ""
        codeState = ""
        currentProductState = ""
        quantityState = ""
    }

    // Functions to handle table row selection
    private val selectedIds = mutableStateListOf<Int>()

    fun isSelected(code: Code): Boolean {
        return selectedIds.contains(code.codeId)
    }

    fun toggleSelection(code: Code) {
        if (selectedIds.contains(code.codeId)) selectedIds.remove(code.codeId)
        else selectedIds.add(code.codeId)
    }

    private val _currentGeneralTransportedId = MutableStateFlow<Int?>(null)

    fun setCurrentGeneralTransportedId(id: Int) {
        _currentGeneralTransportedId.value = id
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val generalTransportedWithCodes: StateFlow<GeneralTransportedWithCodes?> = _currentGeneralTransportedId
        .filterNotNull()
        .flatMapLatest { id -> sellsRepository.getCodesByGeneralTransportedById(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    fun addCodeAndNormalizeFarmerPayments(code: Code, date: LocalDate) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                var normalizedPaymentsCount = 0

                // 1) fetch generalTransportedWithCodes
                val generalTransportedWithCodes = sellsRepository.getCodesByGeneralTransportedById(code.generalTransportedIdFk).first()
                val address = generalTransportedWithCodes.generalTransported.address

                // 2) fetch farmerList
                val farmerList = farmerDealRepository.getAllFarmers.first()
                val matchingFarmer = farmerList.first { it.address == address && it.farmerName == code.farmerName }

                val getFarmerWithProductsById = farmerDealRepository.getFarmerWithProductsById(matchingFarmer.farmerId).first()
                val product = getFarmerWithProductsById.products.first { it.productName == code.product }

                val getProductWithCommissionsById = farmerDealRepository.getProductWithCommissionsById(product.productId).first()
                val commissions = getProductWithCommissionsById.commissions.sortedByDescending { it.sellsAbove }

                // 3) Read affected payments once
                val paymentsOnDate = sellsRepository.getFarmerPaymentByDate(date).first()

                sellsRepository.runTransaction {
                    // 4) add code
                    sellsRepository.insertCode(code)

                    // 5) update farmerPayments
                    paymentsOnDate
                        .filter { it.code == code.codeName && it.product == code.product }
                        .forEach { payment ->
                            val updatedPayment = normalizePayment(
                                payment = payment,
                                code = code,
                                farmer = matchingFarmer,
                                product = product,
                                commissions = commissions
                            )

                            // Save updated payment back to the database
                            sellsRepository.updateFarmerPayment(updatedPayment)
                            normalizedPaymentsCount++
                        }
                }
                // 🟢 Build message dynamically
                buildString {
                    append("Code \"${code.codeName}\" added successfully. ")
                    if (normalizedPaymentsCount > 0) append("$normalizedPaymentsCount FarmerPayment${if (normalizedPaymentsCount > 1) "s" else ""} updated.")
                     else append("No related FarmerPayments found.")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while adding code")) } }
        }
    }


    fun updateCodeAndNormalizeFarmerPayments(
        code: Code,
        date: LocalDate,
        oldCodeName: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                var updatedPaymentsCount = 0
                var resetPaymentsCount = 0

                // 1) fetch generalTransportedWithCodes
                val generalTransportedWithCodes = sellsRepository.getCodesByGeneralTransportedById(code.generalTransportedIdFk).first()
                val address = generalTransportedWithCodes.generalTransported.address

                // 2) fetch farmerList
                val farmerList = farmerDealRepository.getAllFarmers.first()
                val matchingFarmer = farmerList.first { it.address == address && it.farmerName == code.farmerName }

                val getFarmerWithProductsById = farmerDealRepository.getFarmerWithProductsById(matchingFarmer.farmerId).first()
                val product = getFarmerWithProductsById.products.first { it.productName == code.product }

                val getProductWithCommissionsById = farmerDealRepository.getProductWithCommissionsById(product.productId).first()
                val commissions = getProductWithCommissionsById.commissions.sortedByDescending { it.sellsAbove }

                // 3) Read affected payments once
                val paymentsOnDate = sellsRepository.getFarmerPaymentByDate(date).first()

                // 4) Transaction: update code + update/reset payments
                sellsRepository.runTransaction {
                    // a) update code
                    sellsRepository.updateCode(code)

                    // b) Update payments that match the *new code*
                    paymentsOnDate
                        .filter { it.code == code.codeName && it.product == code.product }
                        .forEach { payment ->
                            val updatedPayment = normalizePayment(
                                payment = payment,
                                code = code,
                                farmer = matchingFarmer,
                                product = product,
                                commissions = commissions
                            )
                            // Save updated payment back to the database
                            sellsRepository.updateFarmerPayment(updatedPayment)
                            updatedPaymentsCount++
                    }

                    // c) Reset payments that referenced the *old code*
                    paymentsOnDate
                        .filter { it.code == oldCodeName && (oldCodeName != code.codeName || it.product != code.product) }
                        .forEach { payment ->
                            val resetPayment = resetPayment(payment = payment)
                            sellsRepository.updateFarmerPayment(resetPayment)
                            resetPaymentsCount++
                        }
                }
                // 6️⃣ Create combined message
                buildString {
                    if (updatedPaymentsCount > 0) append("$updatedPaymentsCount FarmerPayment${if (updatedPaymentsCount > 1) "s" else ""} Updated")
                    if (resetPaymentsCount > 0) {
                        if (isNotEmpty()) append(", ")
                        append("$resetPaymentsCount FarmerPayment${if (resetPaymentsCount > 1) "s" else ""} reset")
                    }
                    if (isEmpty()) append("No payments were affected")
                    append(" successfully.")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while updating code")) } }
        }
    }


    fun deleteCodeAndNormalizeFarmerPayments(
        code: Code,
        date: LocalDate
    ) = deleteMultipleCodeAndNormalizeFarmerPayments(listOf(code), date)

    fun deleteMultipleCodeAndNormalizeFarmerPayments(
        codes: List<Code>,
        date: LocalDate
    ) {
        if (codes.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                var normalizedPaymentsCount = 0

                // 1) Read affected payments once
                val paymentsOnDate = sellsRepository.getFarmerPaymentByDate(date).first()

                sellsRepository.runTransaction {
                    // 2) For each code:
                    codes.forEach { code ->
                        // a) Delete the code
                        sellsRepository.deleteCode(code)

                        // b) Normalize related payments
                        paymentsOnDate
                            .filter { it.code == code.codeName && it.product == code.product }
                            .forEach { payment ->
                                val resetPayment = resetPayment(payment)
                                sellsRepository.updateFarmerPayment(resetPayment)
                                normalizedPaymentsCount++
                            }
                    }
                }
                // 🟢 Build readable summary message
                buildString {
                    if (codes.size == 1) append("Code \"${codes.first().codeName}\" deleted successfully. ")
                     else append("${codes.size} codes deleted successfully. ")

                    if (normalizedPaymentsCount > 0) append("$normalizedPaymentsCount related FarmerPayment${if (normalizedPaymentsCount > 1) "s" else ""} reset.")
                     else append("No related FarmerPayments found.")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while deleting codes")) } }
        }
    }

    fun getCodeById(codeId: Int): Flow<Code> = sellsRepository.getCodeById(codeId)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(CodeSearchCategory.Code) // Default category
    val searchCategory: StateFlow<CodeSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: CodeSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = CodeSearchCategory.Code // Reset to default category
    }


    val filteredCodes: StateFlow<List<Code>> = combine(
        generalTransportedWithCodes,
        searchQuery,
        searchCategory
    ) { generalTransportedWithCodes, query, category ->

        val codeList = generalTransportedWithCodes?.codes ?: emptyList()

        if (query.isBlank()) return@combine codeList

        codeList.filter { codes ->
            when (category) {
                CodeSearchCategory.Code -> codes.codeName.contains(query, ignoreCase = true)
                CodeSearchCategory.SharedFarmerName -> codes.sharedFarmerName.contains(query, ignoreCase = true)
                CodeSearchCategory.FarmerName -> codes.farmerName.contains(query, ignoreCase = true)
                CodeSearchCategory.Product -> codes.product.contains(query, ignoreCase = true) // Assuming there's a 'status' property
            }
        }
    }
        .flowOn(Dispatchers.Default) // shift heavy work off main
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFarmerList: StateFlow<List<Farmer>> = farmerDealRepository
        .getAllFarmers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())



    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    fun setDate(newDate: LocalDate) {
        _date.value = newDate
    }

    // For a single current date, cache the list in a StateFlow
    @OptIn(ExperimentalCoroutinesApi::class)
    val allExistedCodes: StateFlow<List<Code>> = _date
        .flatMapLatest { date ->
            sellsRepository.getGeneralTransportedWithCodesByDate(date)
                .map { list -> list.flatMap { it.codes } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedFarmerId = MutableStateFlow<Int?>(null)

    fun setSelectedFarmerId(farmerId: Int?) {
        _selectedFarmerId.value = farmerId
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val farmerProductList: StateFlow<List<String>> = _selectedFarmerId
        .filterNotNull()
        .flatMapLatest { farmerId ->
            farmerDealRepository.getFarmerWithProductsById(farmerId)
                .map { farmerWithProducts ->
                    farmerWithProducts.products.map { it.productName }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun normalizePayment(
        payment: FarmerPayment,
        code: Code,
        farmer: Farmer,
        product: Product,
        commissions: List<Commission>
    ): FarmerPayment {
        val commission = commissions.firstOrNull { payment.price >= it.sellsAbove }

        val farmerKg = (payment.pureKg - (payment.quantity * product.kgCommission)).coerceAtLeast(0.0)
        val transportCost = if (product.selectedTransportDeal == PER_KG) product.productTransportation * farmerKg
         else product.productTransportation * payment.quantity

        val farmerSells = (payment.price - (commission?.commissionSells ?: 0.0)).coerceAtLeast(0.0)
        val total = (farmerSells * farmerKg) - transportCost

        return payment.copy(
            sharedFarmerName = code.sharedFarmerName,
            farmerName = code.farmerName,
            address = farmer.address,
            farmerKg = farmerKg,
            productTransportType = product.selectedTransportDeal,
            productTransport = transportCost,
            farmerSells = farmerSells,
            total = total
        )
    }

    private fun resetPayment(payment: FarmerPayment): FarmerPayment = payment.copy(
        sharedFarmerName = NOT_FOUND,
        farmerName = NOT_FOUND,
        address = NOT_FOUND,
        farmerKg = 0.0,
        productTransportType = NOT_FOUND,
        productTransport = 0.0,
        farmerSells = 0.0,
        total = 0.0,
        status = IN_PROGRESS
    )

}

enum class CodeSearchCategory(@StringRes val labelRes: Int, val widthDp: Int) {
    Code(R.string.code_header,100),
    SharedFarmerName(R.string.shared_farmer_name_header,200),
    FarmerName(R.string.farmer_name_header,160),
    Product(R.string.product_header,120)
}

sealed interface UiEvent {
    data class Message(val text: String): UiEvent
//    data class Message(@StringRes val resId: Int): UiEvent
    data class Error(val reason: String): UiEvent
}