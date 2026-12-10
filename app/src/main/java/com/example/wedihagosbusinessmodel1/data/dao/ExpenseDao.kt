package com.example.wedihagosbusinessmodel1.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Update
    suspend fun updateExpense(expense: Expense)

    @Query("SELECT * FROM expense")
    fun getAllExpense(): Flow<List<Expense>>

    @Query("SELECT * FROM expense WHERE date = :date")
    fun getExpenseByDate(date: LocalDate): Flow<List<Expense>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmerExpense(farmerExpense: FarmerExpense)

    @Delete
    suspend fun deleteFarmerExpense(farmerExpense: FarmerExpense)

    @Update
    suspend fun updateFarmerExpense(farmerExpense: FarmerExpense)

    @Query("SELECT * FROM farmerExpense")
    fun getAllFarmerExpense(): Flow<List<FarmerExpense>>

    @Query("SELECT * FROM farmerExpense WHERE date = :date")
    fun getFarmerExpenseByDate(date: LocalDate): Flow<List<FarmerExpense>>


}