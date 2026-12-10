package com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.PAYMENT_CLOSED
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.FinalLoanSubmission
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan
import com.example.wedihagosbusinessmodel1.data.entities.relation.FarmerWithLoan
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.repository.LoanRepository
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.finalLoan.GroupedLoanFactur
import com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists.PaymentKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate


data class AddressAndFarmerNameQuery(val address: String, val farmerName: String)

class DetailLoanTabViewModel(
    private val loanRepository: LoanRepository = Graph.loanRepository,
    private val sellsRepository: SellsRepository = Graph.sellRepository
): ViewModel() {

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events

    // Functions to handle tab selection
    var selectedTabIndex by  mutableIntStateOf(0)

    // Functions to handle table row selection
    private val selectedIds =  mutableStateListOf<Int>()

    fun isSelected(loan: Loan) : Boolean {
        return selectedIds.contains(loan.loanId)
    }

    fun toggleSelection(loan: Loan) {
        if (selectedIds.contains(loan.loanId)) selectedIds.remove(loan.loanId)
        else selectedIds.add(loan.loanId)
    }

    var showDatePicker by mutableStateOf(false)
    var openDateFor by  mutableStateOf<DateField?>(null)

    private val _currentFarmerId = MutableStateFlow<Int?>(null)

    fun setCurrentFarmerId(id: Int) {
        _currentFarmerId.value = id
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val farmerWithLoans: StateFlow<FarmerWithLoan?> = _currentFarmerId
        .filterNotNull()
        .flatMapLatest { id ->
            loanRepository.getLoansWithFarmerByFarmerId(id)
                .map { farmerWithLoan ->
                    farmerWithLoan.copy(
                        loans = farmerWithLoan.loans.sortedBy { it.date }
                    )
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun deleteLoan(loan: Loan) {
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.deleteLoan(loan)
        }
    }

    fun deleteMultipleLoans(loans: List<Loan>) {
        viewModelScope.launch(Dispatchers.IO) {
           runCatching {
               sellsRepository.runTransaction {
                   loans.forEach { loan ->
                       loanRepository.deleteLoan(loan)
                   }
               }
               buildString {
                   if (loans.size == 1) append("Loan \"${loans.first().taker}\" deleted successfully")
                   else append("${loans.size} loans deleted successfully")
               }
           }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
           }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while deleting loans")) } }
        }
    }

    private val _farmerDetailsQuery: MutableStateFlow<AddressAndFarmerNameQuery> = MutableStateFlow(AddressAndFarmerNameQuery("", ""))
    val farmerDetailsQuery: StateFlow<AddressAndFarmerNameQuery> = _farmerDetailsQuery.asStateFlow()

    fun setAddressAndFarmerName(address: String, farmerName: String) {
        _farmerDetailsQuery.update { it.copy(address = address, farmerName = farmerName) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val unPaidAndHalfPaidFacturs: StateFlow<List<FarmerPayment>> = farmerDetailsQuery
        .flatMapLatest { query ->
            sellsRepository.getFarmerPaymentsBYAddressFarmerNameAndStatus(query.address, query.farmerName)
                .map { payments ->
                    payments.sortedBy { it.date }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    val groupedUnPaidAndHalfPaidFacturs: StateFlow<List<GroupedLoanFactur>> = unPaidAndHalfPaidFacturs
        .map { farmerPayments ->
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
                GroupedLoanFactur(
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
                    address = farmerPayments.first().address
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    fun deleteLoansAndUpdateFactursForFarmer(address: String, farmerName: String,farmerId: Int){
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val unPaidAndHalfPaidFacturs = sellsRepository.getFarmerPaymentsBYAddressFarmerNameAndStatus(address, farmerName).first()

                val farmerWithLoan = loanRepository.getLoansWithFarmerByFarmerId(farmerId).first()   // farmerWithLoans.value


                sellsRepository.runTransaction {
                    unPaidAndHalfPaidFacturs.forEach { farmerPayment ->
                        sellsRepository.updateFarmerPayment(farmerPayment.copy(status = PAYMENT_CLOSED))
                    }

                    farmerWithLoan.loans.forEach { loan ->
                        loanRepository.deleteLoan(loan)
                    }
                }

                buildString {
                    if (unPaidAndHalfPaidFacturs.size == 1) append("Factur \"${unPaidAndHalfPaidFacturs.first().code}\" status updated successfully")
                    else append("${unPaidAndHalfPaidFacturs.size} facturs status updated successfully")
                    if (farmerWithLoan.loans.size == 1) append("Loan \"${farmerWithLoan.loans.first().taker}\" deleted successfully")
                    else append("${farmerWithLoan.loans.size} loans deleted successfully")
                }
            }.onSuccess { message -> withContext(Dispatchers.Main) { _events.emit(UiEvent.Message(message)) }
            }.onFailure { withContext(Dispatchers.Main) { _events.emit(UiEvent.Error(it.message ?: "Transaction failed while updating factur status and deleting loan")) } }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val finalLoanSubmissionByFarmerId: StateFlow<FinalLoanSubmission?> = _currentFarmerId
        .filterNotNull()
        .flatMapLatest { id -> loanRepository.getFinalLoanSubmissionByFarmerId(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    fun ensureFinalLoanSubmissionExists(farmerId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = loanRepository.getFinalLoanSubmissionByFarmerId(farmerId).firstOrNull()
            if (existing == null) {
                loanRepository.insertFinalLoanSubmission(
                    FinalLoanSubmission(farmerIdLoanFk = farmerId)
                )
            }
        }
    }

    fun updateInvestorDate(finalLoanSubmission: FinalLoanSubmission, date: LocalDate?){
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.updateFinalLoanSubmission(finalLoanSubmission.copy(investorDate = date))
        }
    }

    fun updateFarmerDate(finalLoanSubmission: FinalLoanSubmission, date: LocalDate?){
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.updateFinalLoanSubmission(finalLoanSubmission.copy(farmerDate = date))
        }
    }

    fun updateInvestorName(finalLoanSubmission: FinalLoanSubmission, name: String){
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.updateFinalLoanSubmission(finalLoanSubmission.copy(investorName = name))
        }
    }

    fun updateFarmerName(finalLoanSubmission: FinalLoanSubmission, name: String){
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.updateFinalLoanSubmission(finalLoanSubmission.copy(farmerName = name))
        }
    }

    fun updateInvestorSignature(finalLoanSubmission: FinalLoanSubmission, signature: ByteArray?) {
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.updateInvestorSignature(finalLoanSubmission, signature)
        }
    }

    fun updateFarmerSignature(finalLoanSubmission: FinalLoanSubmission, signature: ByteArray?) {
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.updateFarmerSignature(finalLoanSubmission, signature)
        }
    }

    fun updateDescription(finalLoanSubmission: FinalLoanSubmission, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.updateFinalLoanSubmission(finalLoanSubmission.copy(description = description))
        }
    }

    fun updateAllFinalLoanSubmission(finalLoanSubmission: FinalLoanSubmission) {
        viewModelScope.launch(Dispatchers.IO) {
            loanRepository.updateFinalLoanSubmission(
                finalLoanSubmission.copy(
                    investorDate = null,
                    farmerDate = null,
                    investorName = "",
                    farmerName = "",
                    investorSignature = null,
                    farmerSignature = null,
                    description = ""
                )
            )
        }
    }
}

enum class DateField { Investor, Farmer }