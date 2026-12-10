package com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.ImportantObjects.TRANSPORT_LIST
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Commission
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product
import com.example.wedihagosbusinessmodel1.data.entities.relation.FarmerWithProducts
import com.example.wedihagosbusinessmodel1.data.entities.relation.ProductWithCommissions
import com.example.wedihagosbusinessmodel1.data.repository.FarmerDealRepository
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class DealCreationViewModel(
    private val farmerDealRepository: FarmerDealRepository = Graph.farmerDealRepository,
    private val sellsRepository: SellsRepository = Graph.sellRepository
): ViewModel() {
    // Farmer
    var farmerNameState by  mutableStateOf("")
    var contactState by  mutableStateOf("")
    var addressState by  mutableStateOf("")
    var dateCreatedState: LocalDate by mutableStateOf(LocalDate.now())


    fun resetFarmer(){
        farmerNameState = ""
        contactState = ""
        addressState = ""
        dateCreatedState = LocalDate.now()
    }

    // Product
    var productNameList = ImportantObjects.DEFAULT_PRODUCTS.toMutableStateList()
    var currentProductState by mutableStateOf("")

    val transportList = TRANSPORT_LIST
    var selectedTransportState by mutableStateOf(transportList[0])

    var transportationCostState by mutableStateOf("")
    var kgCommissionState by mutableStateOf("")

    fun removeProduct(product: String) {
        productNameList.remove(product)
    }

    fun resetProduct() {
        currentProductState = ""
        transportationCostState = ""
        kgCommissionState = ""
    }

    fun resetProductList() {
        productNameList.clear()
        productNameList.addAll(ImportantObjects.DEFAULT_PRODUCTS)
    }

    fun onProductConfirmed() {
        removeProduct(currentProductState)
        currentProductState = productNameList.firstOrNull().orEmpty()
        transportationCostState = ""
        kgCommissionState = ""
    }

    // Commission
    var sellsRangeState by mutableStateOf("")
    var sellsCommissionState by mutableStateOf("")

    private val _commissionList = MutableStateFlow<List<Commission>>(emptyList())
    val commissionList: StateFlow<List<Commission>> = _commissionList

    // Derived sorted list once
    val sortedCommissionList: StateFlow<List<Commission>> = _commissionList
        .map { commissionList -> commissionList.sortedBy { it.sellsAbove } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events

    fun resetCommission() {
        sellsRangeState = ""
        sellsCommissionState = ""
        _commissionList.value = emptyList()
    }

    fun resetCommissionEdit(){
        sellsRangeState = ""
        sellsCommissionState = ""
    }

    fun isSellsRangeExisting(sellsRange: Double) =
        _commissionList.value.any { it.sellsAbove == sellsRange }

    fun onAddCommissionClicked(sellsAbove: Double, commissionSells: Double,context: Context) {
        if (isSellsRangeExisting(sellsAbove)) {
            viewModelScope.launch { _events.emit(UiEvent.Message(context.getString(R.string.conflict_sell_range))) }
            return
        }
        val newCommission = Commission(sellsAbove = sellsAbove, commissionSells = commissionSells, productIdFk = 0)
        _commissionList.value += newCommission
        sellsRangeState = ""
        sellsCommissionState = ""
    }

    // Instead of mutating lists in Composable, expose a method the UI calls.
    fun onConfirmProduct(
        productName: String,
        transportDeal: String,
        transportationCost: Double,
        kgCommission: Double,
        onConfirmed: () -> Unit
    ) {
        val product = Product(
            productName = productName,
            selectedTransportDeal = transportDeal,
            productTransportation = transportationCost,
            kgCommission = kgCommission,
            farmerIdFk = 0
        )
        // If you must keep this state in this VM:
        // Consider exposing productsWithCommissions as StateFlow instead
        productsWithCommissions.add(product to _commissionList.value.sortedBy { it.sellsAbove })
        resetCommission()
        onConfirmed()
    }

    val productsWithCommissions = mutableStateListOf<Pair<Product, List<Commission>>>()

    fun clearDraft() {
        productsWithCommissions.clear()
        resetFarmer()
        resetProduct()
        resetCommission()
    }

    var showDatePicker by mutableStateOf(false)
    var isRevealed by mutableStateOf(false)

    val allFarmersList: StateFlow<List<Farmer>> = farmerDealRepository
        .getAllFarmers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertDeal(){
        val farmer = Farmer(
            farmerName = farmerNameState.trimEnd(),
            contact = contactState.trim(),
            address = addressState.trimEnd(),
            dateCreated = dateCreatedState
        )
        val snapshot = productsWithCommissions
        viewModelScope.launch(Dispatchers.IO) {
            farmerDealRepository.addFarmerWithProductsAndCommissions(farmer, snapshot)
            // After saving, clear draft on Main
            viewModelScope.launch {
                clearDraft()
                resetProductList()
            }
        }
    }

    fun addMoreProductOfFarmerDeal(farmerId: Int){
        val snapshot = productsWithCommissions
        viewModelScope.launch(Dispatchers.IO) {
            farmerDealRepository.addMoreProductsOfFarmer(farmerId, snapshot)
            // After saving, clear draft on Main
            viewModelScope.launch {
                productsWithCommissions.clear()
                resetProductList()
            }
        }
    }

    fun isFarmerExists(farmerName: String, address: String): Boolean = allFarmersList.value.any { it.farmerName == farmerName && it.address == address }
    fun isFarmerExistsEdit(farmerName: String, address: String, farmerId: Int): Boolean = allFarmersList.value.any { it.farmerName == farmerName && it.address == address && it.farmerId != farmerId }


    fun getFarmerWithProductsById(farmerId: Int) : Flow<FarmerWithProducts> =
        farmerDealRepository.getFarmerWithProductsById(farmerId)

    fun getProductWithCommissionsById(productId: Int) : Flow<ProductWithCommissions> =
        farmerDealRepository.getProductWithCommissionsById(productId)

    fun deleteFarmer(farmer: Farmer) {
        viewModelScope.launch(Dispatchers.IO) {
            farmerDealRepository.deleteFarmer(farmer)
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            farmerDealRepository.deleteProduct(product)
        }
    }

    fun deleteCommission(commission: Commission) = deleteMultipleCommissions(listOf(commission))

    fun deleteMultipleCommissions(commissions: List<Commission>) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                sellsRepository.runTransaction {
                    commissions.forEach { commission ->
                        farmerDealRepository.deleteCommission(commission)
                    }
                }
                buildString {
                    if (commissions.size == 1) append("Commission \"${commissions.first().sellsAbove}\" deleted successfully")
                    else append("${commissions.size} commissions deleted successfully")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while deleting commissions")) } }
        }
    }

    fun updateFarmer(farmer: Farmer) {
        viewModelScope.launch(Dispatchers.IO) {
            farmerDealRepository.updateFarmer(farmer)
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            farmerDealRepository.updateProduct(product)
        }
    }

    fun updateCommission(commission: Commission) {
        viewModelScope.launch(Dispatchers.IO) {
            farmerDealRepository.updateCommission(commission)
        }
    }

    fun addCommission(commission: Commission) {
        viewModelScope.launch(Dispatchers.IO) {
            farmerDealRepository.addCommission(commission)
        }
    }


    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(FarmerDealFilterCategory.FarmerName) // Default category
    val searchCategory: StateFlow<FarmerDealFilterCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: FarmerDealFilterCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = FarmerDealFilterCategory.FarmerName  // Reset to default category
    }


    val filteredFarmers: StateFlow<List<Farmer>> = combine(
        allFarmersList,
        searchQuery,
        searchCategory
    ) { farmers, query, category ->

        if (query.isBlank()) return@combine farmers

        farmers.filter { farmer ->
            when (category) {
                FarmerDealFilterCategory.FarmerName -> farmer.farmerName.contains(query, ignoreCase = true)
                FarmerDealFilterCategory.Address -> farmer.address.contains(query, ignoreCase = true)
                FarmerDealFilterCategory.Contact -> farmer.contact.contains(query, ignoreCase = true)
            }
        }
    }
//        .debounce(300) // Debounce for performance
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

}

enum class FarmerDealFilterCategory(@StringRes val labelRes: Int, val widthDp: Int){
    FarmerName(R.string.farmer_name_header, 160),
    Address(R.string.address_header, 140),
    Contact(R.string.contact_header, 160)
}