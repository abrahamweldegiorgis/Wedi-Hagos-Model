package com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.data.repository.FarmerDealRepository
import com.example.wedihagosbusinessmodel1.data.repository.LoanRepository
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class FarmerExpensesViewModel (
    private val sellsRepository: SellsRepository = Graph.sellRepository,
    private val farmerDealRepository: FarmerDealRepository = Graph.farmerDealRepository,
    val loanRepository: LoanRepository = Graph.loanRepository
): ViewModel() {

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events

    var takerNameState by mutableStateOf("")
    var typeState by mutableStateOf("")
    var quantityState by mutableStateOf("")
    var priceState by mutableStateOf("")
    var giverNameState by mutableStateOf("")
    var addressState by mutableStateOf("")
    var farmerNameState by mutableStateOf("")

    fun reset(){
        takerNameState = ""
        typeState = ""
        quantityState = ""
        priceState = ""
        giverNameState = ""
        addressState = ""
        farmerNameState = ""
    }

    // Functions to handle tab selection
    var selectedTabIndex by mutableIntStateOf(0)


    // Functions to handle table row selection
    private val selectedIds = mutableStateListOf<Int>()

    fun isSelected(farmerExpense: FarmerExpense): Boolean {
        return selectedIds.contains(farmerExpense.farmerExpenseId)
    }

    fun toggleSelection(farmerExpense: FarmerExpense) {
        if (selectedIds.contains(farmerExpense.farmerExpenseId)) selectedIds.remove(farmerExpense.farmerExpenseId)
        else selectedIds.add(farmerExpense.farmerExpenseId)
    }

    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    fun setDate(newDate: LocalDate) {
        _date.value = newDate
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val farmerExpenseForDate: StateFlow<List<FarmerExpense>> = _date
        .flatMapLatest { date -> sellsRepository.getFarmerExpenseByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFarmerExpenses: StateFlow<List<FarmerExpense>> = sellsRepository
        .getAllFarmerExpense
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    fun insertFarmerExpenseAndLoan(farmerExpense: FarmerExpense){
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {

                val farmer = farmerDealRepository.getAllFarmers.first()
                val matchingFarmer = farmer.first { it.address == farmerExpense.address && it.farmerName == farmerExpense.farmerName }

                sellsRepository.runTransaction {
                    sellsRepository.insertFarmerExpense(farmerExpense)
                    loanRepository.insertLoan(
                        Loan(
                            date = farmerExpense.date,
                            taker = farmerExpense.takerName,
                            type = farmerExpense.type,
                            quantity = farmerExpense.quantity,
                            price = farmerExpense.price,
                            total = farmerExpense.total,
                            giver = farmerExpense.giverName,
                            farmerIdLoanFk = matchingFarmer.farmerId
                        )
                    )
                }
                buildString {
                    append("FarmerExpense \"${farmerExpense.takerName}\" added successfully. \n")
                    append("Loan added to Farmer \"${matchingFarmer.farmerName}\".")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while adding FarmerExpense")) } }
        }
    }

    fun deleteFarmerExpenseWithLoan(farmerExpense: FarmerExpense) = deleteMultiFarmerExpenseWithLoans(listOf(farmerExpense))

    fun deleteMultiFarmerExpenseWithLoans(farmerExpense: List<FarmerExpense>){
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                var deletedLoanCount = 0

                sellsRepository.runTransaction {
                    farmerExpense.forEach { farmerExpense ->

                        sellsRepository.deleteFarmerExpense(farmerExpense)

                        val getLoanWithFarmer = loanRepository.getLoanByFarmerNameAndAddress(farmerExpense.farmerName, farmerExpense.address).first()
                        val matchingLoan = getLoanWithFarmer.loans.firstOrNull { it.date == farmerExpense.date && it.taker == farmerExpense.takerName && it.type == farmerExpense.type && it.quantity == farmerExpense.quantity }

                        if (matchingLoan != null) {
                            loanRepository.deleteLoan(matchingLoan)
                            deletedLoanCount++
                        }
                    }
                }

                buildString {
                    if (farmerExpense.size == 1) append("FarmerExpense \"${farmerExpense.first().takerName}\" deleted successfully. ")
                    else append("${farmerExpense.size} FarmerExpense deleted successfully. ")

                    if (deletedLoanCount > 0) append("$deletedLoanCount related Loan${if (deletedLoanCount > 1) "s" else ""} deleted.")
                    else append("No related Loan found.")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while deleting FarmerExpense")) } }
        }
    }

    fun updateFarmerExpense(
        updatedFarmerExpense: FarmerExpense,
        oldFarmerExpense: FarmerExpense
    ){
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {

                val farmers = farmerDealRepository.getAllFarmers.first()
                val matchingFarmer = farmers.first { it.address == updatedFarmerExpense.address && it.farmerName == updatedFarmerExpense.farmerName }

                val getLoanWithFarmer = loanRepository.getLoanByFarmerNameAndAddress(oldFarmerExpense.farmerName, oldFarmerExpense.address).first()
                val loanToUpdate = getLoanWithFarmer.loans.firstOrNull { it.date == oldFarmerExpense.date && it.taker == oldFarmerExpense.takerName && it.type == oldFarmerExpense.type && it.quantity == oldFarmerExpense.quantity }

                sellsRepository.runTransaction {
                    sellsRepository.updateFarmerExpense(updatedFarmerExpense)

                    if (loanToUpdate != null) {
                       val updatedLoan =  loanToUpdate.copy(
                                date = updatedFarmerExpense.date,
                                taker = updatedFarmerExpense.takerName,
                                type = updatedFarmerExpense.type,
                                quantity = updatedFarmerExpense.quantity,
                                price = updatedFarmerExpense.price,
                                total = updatedFarmerExpense.total,
                                giver = updatedFarmerExpense.giverName,
                                farmerIdLoanFk = matchingFarmer.farmerId
                            )
                        loanRepository.updateLoan(updatedLoan)
                    }
                }

                buildString {
                    append("FarmerExpense \"${updatedFarmerExpense.takerName}\" updated successfully.\n")
                    if (loanToUpdate != null) {
                        if (oldFarmerExpense.address != updatedFarmerExpense.address || oldFarmerExpense.farmerName != updatedFarmerExpense.farmerName) {
                            append("Loan transferred to \"${updatedFarmerExpense.farmerName}\" successfully.")
                        } else {
                            append("Loan details updated successfully.")
                        }
                    }
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while updating FarmerExpense")) } }
        }
    }


    val farmerList: StateFlow<List<Farmer>> = farmerDealRepository
        .getAllFarmers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    val addressList: StateFlow<Set<String>> = farmerList
        .map { farmers -> farmers.map { it.address }.sorted().toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())


    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(FarmerExpenseSearchCategory.Type) // Default category
    val searchCategory: StateFlow<FarmerExpenseSearchCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: FarmerExpenseSearchCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = FarmerExpenseSearchCategory.Type // Reset to default category
    }

    val filteredFarmerExpenses = allFarmerExpenses.applyFarmerExpenseFilter()

    private fun Flow<List<FarmerExpense>>.applyFarmerExpenseFilter() : StateFlow<List<FarmerExpense>> = combine(
        this,
        searchQuery,
        searchCategory
    ) { farmerExpenseList, query, category ->

        if (query.isBlank()) return@combine farmerExpenseList

        farmerExpenseList.filter { farmerExpense ->
            when (category) {
                FarmerExpenseSearchCategory.TakerName -> farmerExpense.takerName.contains(query, ignoreCase = true)
                FarmerExpenseSearchCategory.Type -> farmerExpense.type.contains(query, ignoreCase = true)
                FarmerExpenseSearchCategory.Amount -> farmerExpense.quantity.toString().contains(query, ignoreCase = true)
                FarmerExpenseSearchCategory.Price -> farmerExpense.price.toString().contains(query, ignoreCase = true)
                FarmerExpenseSearchCategory.GiverName -> farmerExpense.giverName.contains(query, ignoreCase = true)
            }
        }
    }
        .flowOn(Dispatchers.Default) // shift heavy work off
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

}

enum class FarmerExpenseSearchCategory(@StringRes val labelRes: Int, val widthDp: Int){
    TakerName(R.string.taker_name_header,  140),
    Type(R.string.type_header, 115),
    Amount(R.string.quantity_header, 115),
    Price(R.string.price_header, 140),
    GiverName(R.string.giver_name_header, 140)
}