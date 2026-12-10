package com.example.wedihagosbusinessmodel1.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.FinalLoanSubmission
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan
import com.example.wedihagosbusinessmodel1.data.entities.relation.FarmerWithLoan
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoan(loan: Loan)

    @Delete
    suspend fun deleteLoan(loan: Loan)

    @Update
    suspend fun updateLoan(loan: Loan)

    @Query("SELECT * FROM loan WHERE loanId = :loanId")
    fun getLoanById(loanId: Int): Flow<Loan>

    @Transaction
    @Query("SELECT * FROM farmer WHERE farmerId = :farmerId")
    fun getFarmerWithLoanByFarmerId(farmerId: Int): Flow<FarmerWithLoan>

    @Query("SELECT * FROM farmer WHERE farmerName = :farmerName AND address = :address")
    fun getLoanByFarmerNameAndAddress(farmerName: String,address: String): Flow<FarmerWithLoan>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinalLoanSubmission(finalLoanSubmission: FinalLoanSubmission)

    @Delete
    suspend fun deleteFinalLoanSubmission(finalLoanSubmission: FinalLoanSubmission)

    @Update
    suspend fun updateFinalLoanSubmission(finalLoanSubmission: FinalLoanSubmission)


    @Query("SELECT * FROM FinalLoanSubmission WHERE farmerIdLoanFk = :farmerId LIMIT 1")
    fun getFinalLoanSubmissionByFarmerId(farmerId: Int): Flow<FinalLoanSubmission?>


}