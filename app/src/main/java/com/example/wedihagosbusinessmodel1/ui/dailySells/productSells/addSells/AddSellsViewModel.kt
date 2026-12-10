package com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.DEFAULT_KG_DEDUCTION_PER_GABYA
import com.example.wedihagosbusinessmodel1.ImportantObjects.IN_PROGRESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.NOT_FOUND
import com.example.wedihagosbusinessmodel1.ImportantObjects.PENDING
import com.example.wedihagosbusinessmodel1.ImportantObjects.PER_KG
import com.example.wedihagosbusinessmodel1.ImportantObjects.SELL_STATUS
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.data.repository.FarmerDealRepository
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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class DateProductQuery(val date: LocalDate, val product: String)

class AddSellsViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository,
    private val farmerDealRepository: FarmerDealRepository = Graph.farmerDealRepository
): ViewModel() {

    // One-shot UI events (snackBar, dialogs). Use SharedFlow to avoid replay on configuration change
    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events

    var codeState by mutableStateOf("")
    var gabyaNoState by mutableStateOf("")
    var customerNameState by mutableStateOf("")
    var quantityState by mutableStateOf("")
    var kgState by mutableStateOf("")
    var priceState by mutableStateOf("")

    var thijaBabyaState by mutableStateOf("")
    var currentStatusState by mutableStateOf(SELL_STATUS[0])


    private val _deductionMode = MutableStateFlow(DeductionMode.Standard)
    val deductionMode: StateFlow<DeductionMode> = _deductionMode.asStateFlow()

    // Text entered in the "Custom" field; kept only in memory
    private val _customDeductionText = MutableStateFlow("")
    val customDeductionText: StateFlow<String> = _customDeductionText

    // Parse the text to a usable number; clamp to >= 0
    private val customDeductionValueFlow: Flow<Double> = customDeductionText
        .map { txt ->
            txt.toDoubleOrNull()?.let { if (it < 0) 0.0 else it } ?: 0.0
        }

    // Expose the active per-gabya deduction based on mode
    val perGabyaDeduction: StateFlow<Double> = combine(
        deductionMode,
        customDeductionValueFlow
    ) { mode, customVal ->
            when (mode) {
                DeductionMode.Standard -> DEFAULT_KG_DEDUCTION_PER_GABYA
                DeductionMode.None -> 0.0
                DeductionMode.Custom -> customVal
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DEFAULT_KG_DEDUCTION_PER_GABYA)

    fun setDeductionMode(mode: DeductionMode) { _deductionMode.value = mode }

    fun onCustomDeductionTextChange(txt: String) {
        _customDeductionText.value = txt
        // Auto-switch to Custom mode when user starts typing a valid number
        txt.toDoubleOrNull()?.let { if (it >= 0.0) setDeductionMode(DeductionMode.Custom) }
    }

    fun reset(){
        codeState = ""
        gabyaNoState = ""
        customerNameState = ""
        quantityState = ""
        kgState = ""
        priceState = ""
        thijaBabyaState = ""
        currentStatusState = SELL_STATUS[0]
        _deductionMode.value = DeductionMode.Standard
        _customDeductionText.value = ""
    }

    fun resetDeduction(){
        _deductionMode.value = DeductionMode.Standard
        _customDeductionText.value = ""
    }

    // Functions to handle tab selection
    var selectedTabIndex by mutableIntStateOf(0)


    // Functions to handle table row selection
    private val selectedIds = mutableStateListOf<Int>()

    fun isSelected(sells: Sells): Boolean {
        return selectedIds.contains(sells.sellId)
    }

    fun toggleSelection(sells: Sells) {
        if (selectedIds.contains(sells.sellId)) selectedIds.remove(sells.sellId)
        else selectedIds.add(sells.sellId)
    }

    var isCodeLocked by mutableStateOf(true)

    private val _sellsQuery = MutableStateFlow(DateProductQuery(LocalDate.now(),""))
    val sellsQuery: StateFlow<DateProductQuery> = _sellsQuery.asStateFlow()

    fun setSellsQuery(date: LocalDate, product: String) {
        _sellsQuery.update { it.copy(date = date, product = product) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val sellsForDateAndProduct: StateFlow<List<Sells>> = sellsQuery
        .flatMapLatest { query ->
            sellsRepository.getSellsByDateAndProduct(query.date, query.product)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSells: StateFlow<List<Sells>> = sellsRepository
        .getAllSells
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertSellsAndFarmerPayments(sell: Sells){
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                // 1) Fetch codes for this date and flatten to Code+Address
                val generalTransportedWithCodes = sellsRepository.getGeneralTransportedWithCodesByDate(sell.date).first()
                val allCodesWithAddress: List<Pair<Code, String>> = generalTransportedWithCodes
                    .flatMap { it.codes.map { code -> code to it.generalTransported.address } }

                // 2) Resolve matching code for sell.code + sell.product
                val matchingCode = allCodesWithAddress.firstOrNull { it.first.codeName == sell.code && it.first.product == sell.product }

                // 3) Compute FarmerPayment fields
                val farmerPayment: FarmerPayment = if (matchingCode != null) {
                    val (code, address) = matchingCode

                    // farmer -> product -> commissions
                    val farmerList = farmerDealRepository.getAllFarmers.first()
                    val farmer = farmerList.first { it.farmerName == code.farmerName && it.address == address }

                    val getFarmerWithProductsById = farmerDealRepository.getFarmerWithProductsById(farmer.farmerId).first()
                    val product = getFarmerWithProductsById.products.first { it.productName == sell.product }

                    val getProductWithCommissionsById = farmerDealRepository.getProductWithCommissionsById(product.productId).first()
                    val commissions = getProductWithCommissionsById.commissions.sortedByDescending { it.sellsAbove }
                        .firstOrNull { sell.price >= it.sellsAbove }

                    val farmerKg = (sell.pureKg - (sell.quantity * product.kgCommission)).coerceAtLeast(0.0)
                    val transportCost = if (product.selectedTransportDeal == PER_KG) product.productTransportation * farmerKg
                        else product.productTransportation * sell.quantity

                    val farmerSells = (sell.price - (commissions?.commissionSells ?: 0.0)).coerceAtLeast(0.0)
                    val total = (farmerSells * farmerKg) - transportCost

                    FarmerPayment(
                        code = sell.code,
                        sharedFarmerName = code.sharedFarmerName,
                        farmerName = code.farmerName,
                        address = address,
                        quantity = sell.quantity,
                        pureKg = sell.pureKg,
                        farmerKg = farmerKg,
                        productTransportType = product.selectedTransportDeal,
                        productTransport = transportCost,
                        price = sell.price,
                        farmerSells = farmerSells,
                        total = total,
                        status = IN_PROGRESS,
                        product = sell.product,
                        date = sell.date,
                        sellIdFK = 0        // temp; will be set after we insert the sell
                    )
                } else {
                    // fallback if no matching code found
                    FarmerPayment(
                        code = sell.code,
                        sharedFarmerName = NOT_FOUND,
                        farmerName = NOT_FOUND,
                        address = NOT_FOUND,
                        quantity = sell.quantity,
                        pureKg = sell.pureKg,
                        farmerKg = 0.0,
                        productTransportType = NOT_FOUND,
                        productTransport = 0.0,
                        price = sell.price,
                        farmerSells = 0.0,
                        total = 0.0,
                        status = IN_PROGRESS,
                        product = sell.product,
                        date = sell.date,
                        sellIdFK = 0        // temp; will be set after we insert the sell
                    )
                }
                // 4) Persist atomically: insert sell, then payment with FK
                sellsRepository.runTransaction {
                    val sellId = sellsRepository.insertSells(sell)
                    sellsRepository.insertFarmerPayment(farmerPayment.copy(sellIdFK = sellId))
                }

                buildString {
                    append("Sell for code \"${sell.code}\" added successfully. ")
                    append(if (matchingCode != null) "FarmerPayment added successfully." else "FarmerPayment added with fallback.")
                }
            }.onSuccess{ message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main){_events.emit(UiEvent.Error(it.message ?: "Failed to add sell and farmer payment")) } }
        }
    }

    fun deleteSells(sells: Sells) = deleteMultipleSells(listOf(sells))

    fun deleteMultipleSells(sells: List<Sells>) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                sellsRepository.runTransaction {
                    sells.forEach { sell ->
                        sellsRepository.deleteSells(sell)
                    }
                }
                buildString {
                    if (sells.size == 1) append("Sell \"${sells.first().code}\" of ${sells.first().customerName} deleted successfully")
                    else append("${sells.size} sells deleted successfully")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while deleting sells")) } }
        }
    }

    fun updateSellStatus(sell: Sells, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateSell(sell.copy(status = newStatus))
        }
    }

    fun updateSellsAndFarmerPayments(sell: Sells, oldCode: String){
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                // 1) Fetch codes for this date and flatten to Code+Address
                val generalTransportedWithCodes = sellsRepository.getGeneralTransportedWithCodesByDate(sell.date).first()
                val allCodesWithAddress: List<Pair<Code, String>> = generalTransportedWithCodes
                    .flatMap { it.codes.map { code -> code to it.generalTransported.address } }

                // 2) Resolve matching code for sell.code + sell.product
                val matchingCode = allCodesWithAddress.firstOrNull { it.first.codeName == sell.code && it.first.product == sell.product }

                // 3) Load existing FarmerPayment of this sell
                val paymentToUpdate = sellsRepository.getFarmerPaymentBySellId(sell.sellId).first()

                // 4) Compute FarmerPayment fields
                val updatedPayment: FarmerPayment = if (matchingCode != null) {
                    val (code, address) = matchingCode

                    // farmer -> product -> commissions
                    val farmerList = farmerDealRepository.getAllFarmers.first()
                    val farmer = farmerList.first { it.farmerName == code.farmerName && it.address == address }

                    val getFarmerWithProductsById = farmerDealRepository.getFarmerWithProductsById(farmer.farmerId).first()
                    val product = getFarmerWithProductsById.products.first { it.productName == sell.product }

                    val getProductWithCommissionsById = farmerDealRepository.getProductWithCommissionsById(product.productId).first()
                    val commissions = getProductWithCommissionsById.commissions.sortedByDescending { it.sellsAbove }
                            .firstOrNull { sell.price >= it.sellsAbove }

                    val farmerKg = (sell.pureKg - (sell.quantity * product.kgCommission)).coerceAtLeast(0.0)
                    val transportCost = if (product.selectedTransportDeal == PER_KG) product.productTransportation * farmerKg
                        else product.productTransportation * sell.quantity

                    val farmerSells = (sell.price - (commissions?.commissionSells ?: 0.0)).coerceAtLeast(0.0)
                    val total = (farmerSells * farmerKg) - transportCost

                    paymentToUpdate.copy(
                        code = sell.code,
                        sharedFarmerName = code.sharedFarmerName,
                        farmerName = code.farmerName,
                        address = address,
                        quantity = sell.quantity,
                        pureKg = sell.pureKg,
                        farmerKg = farmerKg,
                        productTransportType = product.selectedTransportDeal,
                        productTransport = transportCost,
                        price = sell.price,
                        farmerSells = farmerSells,
                        total = total,
                        status = if (sell.code == oldCode) paymentToUpdate.status else IN_PROGRESS
                    )
                } else {
                    // No matching code found – set fallback fields and mark pending
                    paymentToUpdate.copy(
                        code = sell.code,
                        sharedFarmerName = NOT_FOUND,
                        farmerName = NOT_FOUND,
                        address = NOT_FOUND,
                        quantity = sell.quantity,
                        pureKg = sell.pureKg,
                        farmerKg = 0.0,
                        productTransportType = NOT_FOUND,
                        productTransport = 0.0,
                        price = sell.price,
                        farmerSells = 0.0,
                        total = 0.0,
                        status = IN_PROGRESS
                    )
                }

                // 5) Persist atomically: update sell, then payment with FK
                sellsRepository.runTransaction {
                    sellsRepository.updateSell(sell)
                    sellsRepository.updateFarmerPayment(updatedPayment)
                }

                buildString {
                    append("Sell for code \"${sell.code}\" updated successfully. ")
                    append(if (matchingCode != null) "FarmerPayment updated successfully." else "FarmerPayment updated with fallback.")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Failed to update sell and farmer payment")) } }
        }
    }

    fun getSellById(sellId: Int): Flow<Sells> {
        return sellsRepository.getSellById(sellId)
    }


    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(SellSearchCategory.CustomerName) // Default category
    val searchCategory: StateFlow<SellSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: SellSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = SellSearchCategory.CustomerName // Reset to default category
    }

    val filteredSellsForDateAndProduct = sellsForDateAndProduct.applySellFilter()
    val filteredSells = allSells.applySellFilter()

    private fun Flow<List<Sells>>.applySellFilter(): StateFlow<List<Sells>> = combine(
        this,
        searchQuery,
        searchCategory
    ) { sellsList, query, category ->

        if (query.isBlank()) return@combine sellsList

        sellsList.filter { sells ->
            when (category) {
                SellSearchCategory.Code -> sells.code.contains(query, ignoreCase = true)
                SellSearchCategory.CustomerName -> sells.customerName.contains(query, ignoreCase = true)
                SellSearchCategory.Price -> sells.price.toString().contains(query, ignoreCase = true)
                SellSearchCategory.Status -> sells.status == query // Assuming there's a 'status' property
                SellSearchCategory.GabyaNumber -> sells.gabyaNumberAndIsCompleted.any { it.first.contains(query, ignoreCase = true) } // Convert List<Pair<String, Boolean>> to String
                SellSearchCategory.Product -> sells.product.contains(query, ignoreCase = true)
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


    @OptIn(ExperimentalCoroutinesApi::class)
    val badgeCountsByProduct: StateFlow<Map<String, BadgeCounts>> = _date
        .flatMapLatest { date ->
            sellsRepository.getSellsByDate(date) // a single query returning all sells of the day
                .map { sellsOfDay ->
                    sellsOfDay
                        .groupBy { it.product }
                        .mapValues { (_, list) ->
                            BadgeCounts(
                            errorCount = list.count { it.quantity == 0 || it.price == 0.0 || it.pureKg == 0.0 || it.kg == 0.0 },
                            inProgressCount = list.count { it.status == PENDING }
                        )
                    }
                }
                .flowOn(Dispatchers.Default)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())


    @OptIn(ExperimentalCoroutinesApi::class)
    val allCodesForDate: StateFlow<List<Pair<Code, String>>> = _date    // make sure to use a separate date for add/edit sells when the screen can open simultaneously
        .flatMapLatest { date ->
            sellsRepository.getGeneralTransportedWithCodesByDate(date)
                .map { list ->
                    list.flatMap { gtWithCodes -> gtWithCodes.codes.map { code -> code to gtWithCodes.generalTransported.address } }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

}

enum class SellSearchCategory(@StringRes val labelRes: Int, val widthDp: Int){
    Code(R.string.code_header,100),
    GabyaNumber(R.string.gabya_no_header,120),
    CustomerName(R.string.customer_name_header,150),
    Price(R.string.price_header,150),
    Status(R.string.status_header,120),
    Product(R.string.product_header,120)   // needed for allSearch
}

data class BadgeCounts(
    val errorCount: Int,
    val inProgressCount: Int
)

enum class DeductionMode { Standard, None, Custom }