package com.example.wedihagosbusinessmodel1.ui.farmerLoan.addLoan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan
import com.example.wedihagosbusinessmodel1.data.repository.FarmerDealRepository
import com.example.wedihagosbusinessmodel1.data.repository.LoanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class AddLoanViewModel(
    private val loanRepository: LoanRepository = Graph.loanRepository,
    private val farmerDealRepository: FarmerDealRepository = Graph.farmerDealRepository
) : ViewModel() {

    var dateState: LocalDate by mutableStateOf(LocalDate.now())
    var takerState by mutableStateOf("")
    var typeState by mutableStateOf("")
    var quantityState by mutableStateOf("")
    var priceState by mutableStateOf("")
    var giverState by mutableStateOf("")

    fun reset(){
        dateState = LocalDate.now()
        takerState = ""
        typeState = ""
        quantityState = ""
        priceState = ""
        giverState = ""
    }

    var showDatePicker by mutableStateOf(false)

    var selectedAddress by mutableStateOf<String?>(null)

    val allFarmers: StateFlow<List<Farmer>> = farmerDealRepository
        .getAllFarmers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getLoanById(loanId: Int): Flow<Loan> = loanRepository.getLoanById(loanId)

    fun insertLoan(loan: Loan) {
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.insertLoan(loan)
        }
    }

    fun updateLoan(loan: Loan) {
        viewModelScope.launch {
            loanRepository.updateLoan(loan)
        }
    }

    val filteredFarmers: StateFlow<List<Farmer>> = combine(
        allFarmers,
        snapshotFlow { selectedAddress }
    ){ allFarmers, selectedAddress ->
        if (selectedAddress == null) allFarmers
        else allFarmers.filter { it.address == selectedAddress }
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    val addresses: StateFlow<List<String>> = allFarmers
        .map { farmers -> farmers.map { it.address }.distinct() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

}