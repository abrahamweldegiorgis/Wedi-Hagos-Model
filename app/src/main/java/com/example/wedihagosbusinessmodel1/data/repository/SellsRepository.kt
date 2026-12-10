package com.example.wedihagosbusinessmodel1.data.repository

import androidx.room.withTransaction
import com.example.wedihagosbusinessmodel1.data.FarmerDatabase
import com.example.wedihagosbusinessmodel1.data.dao.CodeDao
import com.example.wedihagosbusinessmodel1.data.dao.ExpenseDao
import com.example.wedihagosbusinessmodel1.data.dao.ReportDao
import com.example.wedihagosbusinessmodel1.data.dao.SellsDao
import com.example.wedihagosbusinessmodel1.data.dao.TransactionDao
import com.example.wedihagosbusinessmodel1.data.entities.relation.GeneralTransportedWithCodes
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Report
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.ReportSubmission
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.data.entities.transaction.TokenFactur
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class SellsRepository(
    private val db: FarmerDatabase,
    private val codeDao: CodeDao,
    private val sellsDao: SellsDao,
    private val expenseDao: ExpenseDao,
    private val reportDao: ReportDao,
    private val transactionDao: TransactionDao
) {

    // Helper: run any block inside a Room transaction
    suspend fun <T> runTransaction(block: suspend () -> T): T = db.withTransaction { block() }


    suspend fun insertGeneralTransported(generalTransported: GeneralTransported) {
        codeDao.insertGeneralTransported(generalTransported)
    }

    suspend fun deleteGeneralTransported(generalTransported: GeneralTransported) {
        codeDao.deleteGeneralTransported(generalTransported)
    }

    suspend fun insertCode(code: Code) {
        codeDao.insertCode(code)
    }

    suspend fun deleteCode(code: Code) {
        codeDao.deleteCode(code)
    }

    suspend fun updateCode(code: Code) {
        codeDao.updateCode(code)
    }

    suspend fun updateGeneralTransported(generalTransported: GeneralTransported) {
        codeDao.updateGeneralTransported(generalTransported)
    }

    fun getCodeById(codeId: Int) : Flow<Code> = codeDao.getCodeById(codeId)

    val getAllGeneralTransported: Flow<List<GeneralTransported>> = codeDao.getAllGeneralTransported()

    fun getGeneralTransportedByDate(date: LocalDate) : Flow<List<GeneralTransported>> = codeDao.getGeneralTransportedByDate(date)

    val getAllGeneralTransportedWithCodes : Flow<List<GeneralTransportedWithCodes>> = codeDao.getAllGeneralTransportedWithCodes()

    fun getGeneralTransportedWithCodesByDate(date: LocalDate): Flow<List<GeneralTransportedWithCodes>> = codeDao.getGeneralTransportedWithCodesByDate(date)

    fun getCodesByGeneralTransportedById(generalTransportedId: Int) : Flow<GeneralTransportedWithCodes> = codeDao.getCodesWithGeneralTransportedById(generalTransportedId)


    suspend fun deleteSells(sells: Sells) {
        sellsDao.deleteSells(sells)
    }

    val getAllSells : Flow<List<Sells>> = sellsDao.getAllSells()

    fun getSellById(sellId: Int) : Flow<Sells> = sellsDao.getSellById(sellId)

    fun getSellsByDate(date: LocalDate) : Flow<List<Sells>> = sellsDao.getSellsByDate(date)

    fun getSellsByDateAndProduct(date: LocalDate, product: String) : Flow<List<Sells>> = sellsDao.getSellsByDateAndProduct(date,product)

    suspend fun updateSell(sells: Sells) {
        sellsDao.updateSell(sells)
    }

    suspend fun updateFarmerPayment(farmerPayment: FarmerPayment) {
        sellsDao.updateFarmerPayment(farmerPayment)
    }

    suspend fun insertSells(sells: Sells): Int {
        return sellsDao.insertSells(sells).toInt()
    }

    suspend fun insertFarmerPayment(farmerPayment: FarmerPayment) {
        sellsDao.insertFarmerPayment(farmerPayment)
    }

    val getAllFarmerPayment : Flow<List<FarmerPayment>> = sellsDao.getAllFarmerPayment()

    fun getFarmerPaymentBySellId(sellId: Int) : Flow<FarmerPayment> = sellsDao.getFarmerPaymentBySellId(sellId)

    fun getFarmerPaymentByDate(date: LocalDate) : Flow<List<FarmerPayment>> = sellsDao.getFarmerPaymentByDate(date)

    fun getFarmerPaymentByDateAndProduct(date: LocalDate, product: String) : Flow<List<FarmerPayment>> = sellsDao.getFarmerPaymentByDateAndProduct(date,product)

    fun getFarmerPaymentsBYAddressFarmerNameAndStatus(address: String, farmerName: String) :
            Flow<List<FarmerPayment>> = sellsDao.getFarmerPaymentsBYAddressFarmerNameAndStatus(address,farmerName)

    fun getSellsByPaymentDate(payDate: LocalDate) : Flow<List<Sells>> = sellsDao.getSellsByPaymentDate(payDate)

    suspend fun insertExpense(expense: Expense) {
        expenseDao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
    }

    val getAllExpense : Flow<List<Expense>> = expenseDao.getAllExpense()

    fun getExpenseByDate(date: LocalDate) : Flow<List<Expense>> = expenseDao.getExpenseByDate(date)


    suspend fun insertFarmerExpense(farmerExpense: FarmerExpense) {
        expenseDao.insertFarmerExpense(farmerExpense)
    }

    suspend fun deleteFarmerExpense(farmerExpense: FarmerExpense) {
        expenseDao.deleteFarmerExpense(farmerExpense)
    }

    suspend fun updateFarmerExpense(farmerExpense: FarmerExpense) {
        expenseDao.updateFarmerExpense(farmerExpense)
    }

    val getAllFarmerExpense : Flow<List<FarmerExpense>> = expenseDao.getAllFarmerExpense()

    fun getFarmerExpenseByDate(date: LocalDate) : Flow<List<FarmerExpense>> = expenseDao.getFarmerExpenseByDate(date)


    suspend fun insertVariance(report: Report) {
        reportDao.insertVariance(report)
    }

    suspend fun deleteVariance(report: Report) {
        reportDao.deleteVariance(report)
    }

    fun getVarianceByDate(date: LocalDate) : Flow<List<Report>> = reportDao.getVarianceByDate(date)

    val getAllVariance : Flow<List<Report>> = reportDao.getAllVariance()


    suspend fun insertReportSubmission(reportSubmission: ReportSubmission) {
        reportDao.insertReportSubmission(reportSubmission)
    }
    suspend fun deleteReportSubmission(reportSubmission: ReportSubmission) {
        reportDao.deleteReportSubmission(reportSubmission)
    }

    suspend fun updateReportSubmission(reportSubmission: ReportSubmission) {
        reportDao.updateReportSubmission(reportSubmission)
    }

    fun getReportSubmissionByDate(date: LocalDate) : Flow<ReportSubmission?> = reportDao.getReportSubmissionByDate(date)

    suspend fun insertTokenFactur(tokenFactur: TokenFactur) {
        transactionDao.insertTokenFactur(tokenFactur)
    }

    suspend fun updateTokenFactur(tokenFactur: TokenFactur) {
        transactionDao.updateTokenFactur(tokenFactur)
    }

    val getAllTokenFactur : Flow<List<TokenFactur>> = transactionDao.getAllTokenFactur()

}