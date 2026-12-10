package com.example.wedihagosbusinessmodel1.data.repository

import com.example.wedihagosbusinessmodel1.data.dao.LoanDao
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.FinalLoanSubmission
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan
import com.example.wedihagosbusinessmodel1.data.entities.relation.FarmerWithLoan
import kotlinx.coroutines.flow.Flow

class LoanRepository(
    private val loanDao: LoanDao
) {

    suspend fun insertLoan(loan: Loan) {
        loanDao.insertLoan(loan)
    }

    suspend fun deleteLoan(loan: Loan) {
        loanDao.deleteLoan(loan)
    }

    suspend fun updateLoan(loan: Loan){
        loanDao.updateLoan(loan)
    }

    fun getLoanById(loanId: Int): Flow<Loan> = loanDao.getLoanById(loanId)

    fun getLoansWithFarmerByFarmerId(farmerId: Int): Flow<FarmerWithLoan> =
        loanDao.getFarmerWithLoanByFarmerId(farmerId)

    fun getLoanByFarmerNameAndAddress(farmerName: String,address: String): Flow<FarmerWithLoan> =
        loanDao.getLoanByFarmerNameAndAddress(farmerName, address)

    suspend fun insertFinalLoanSubmission(finalLoanSubmission: FinalLoanSubmission) {
        loanDao.insertFinalLoanSubmission(finalLoanSubmission)
    }

    suspend fun deleteFinalLoanSubmission(finalLoanSubmission: FinalLoanSubmission) {
        loanDao.deleteFinalLoanSubmission(finalLoanSubmission)
    }

    suspend fun updateFinalLoanSubmission(finalLoanSubmission: FinalLoanSubmission) {
        loanDao.updateFinalLoanSubmission(finalLoanSubmission)
    }

    suspend fun updateInvestorSignature(finalLoanSubmission: FinalLoanSubmission, signature: ByteArray?) {
        loanDao.updateFinalLoanSubmission(finalLoanSubmission = finalLoanSubmission.copy( investorSignature = signature) )
    }

    suspend fun updateFarmerSignature(finalLoanSubmission: FinalLoanSubmission, signature: ByteArray?) {
        loanDao.updateFinalLoanSubmission(finalLoanSubmission = finalLoanSubmission.copy( farmerSignature = signature) )
    }

    fun getFinalLoanSubmissionByFarmerId(farmerId: Int): Flow<FinalLoanSubmission?> =
        loanDao.getFinalLoanSubmissionByFarmerId(farmerId)

}