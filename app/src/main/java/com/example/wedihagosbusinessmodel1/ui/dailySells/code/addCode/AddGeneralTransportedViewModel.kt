package com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.relation.GeneralTransportedWithCodes
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.data.repository.FarmerDealRepository
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import com.example.wedihagosbusinessmodel1.ui.dailySells.homeSell.sellsCategoryList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class AddGeneralTransportedViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository,
    private val farmerDealRepository: FarmerDealRepository = Graph.farmerDealRepository
) : ViewModel() {

    var productNameList = ImportantObjects.DEFAULT_PRODUCTS.toMutableStateList()

    var currentProductState by mutableStateOf("")
    var quantityState by mutableStateOf("")
    var addressState by mutableStateOf("")
    var driverNameState by mutableStateOf("")
    var codeState by mutableStateOf("")
    var carTypeState by mutableStateOf("")

    var productWithQuantityList = mutableStateListOf<Pair<String, Int>>()

    // Functions to handle Category selection
    var selectedCategory by  mutableStateOf<Int?>(sellsCategoryList[0].title)
    var isExpanded by  mutableStateOf(false)

    fun reset() {
        productWithQuantityList.clear()
        addressState = ""
        codeState = ""
        driverNameState = ""
        carTypeState = ""
        quantityState = ""
        currentProductState = ""
        productNameList.clear()
        productNameList.addAll(ImportantObjects.DEFAULT_PRODUCTS)
    }

    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    fun setDate(newDate: LocalDate) { _date.value = newDate }

    // For a single current date, cache the list in a StateFlow
    @OptIn(ExperimentalCoroutinesApi::class)
    val getGeneralTransportedWithCodesByDate: StateFlow<List<GeneralTransportedWithCodes>> = _date
        .filterNotNull()
        .flatMapLatest { date ->
            sellsRepository.getGeneralTransportedWithCodesByDate(date)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    fun addGeneralTransported(generalTransported: GeneralTransported) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.insertGeneralTransported(generalTransported)
        }
    }

    fun deleteGeneralTransported(generalTransported: GeneralTransported) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.deleteGeneralTransported(generalTransported)
        }
    }

    fun updateGeneralTransported(generalTransported: GeneralTransported) {
        viewModelScope.launch(Dispatchers.IO) {
            sellsRepository.updateGeneralTransported(generalTransported)
        }
    }

    val getAllGeneralTransportedWithCodes: Flow<List<GeneralTransportedWithCodes>> =
        sellsRepository.getAllGeneralTransportedWithCodes

    fun getGeneralTransportedByDate(date: LocalDate): Flow<List<GeneralTransported>> =   //todo replace with the below function
        sellsRepository.getGeneralTransportedByDate(date)

    fun getCodesByGeneralTransportedById(generalTransportedId: Int): Flow<GeneralTransportedWithCodes> =
        sellsRepository.getCodesByGeneralTransportedById(generalTransportedId)


    val addressList: StateFlow<Set<String>> = farmerDealRepository
        .getAllFarmers
        .map { farmers -> farmers.map { it.address }.sorted().toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())


}