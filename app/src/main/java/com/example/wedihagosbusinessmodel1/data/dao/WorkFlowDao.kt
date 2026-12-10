package com.example.wedihagosbusinessmodel1.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.wedihagosbusinessmodel1.data.entities.workFlowEntity.Budget
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkFlowDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget)

    @Update
    suspend fun updateBudget(budget: Budget)

    @Delete
    suspend fun deleteBudget(budget: Budget)

    @Query("SELECT * FROM budget WHERE budgetId = :budgetId")
    fun getBudgetById(budgetId: Int): Flow<Budget>

    @Query("SELECT * FROM budget")
    fun getAllBudget(): Flow<List<Budget>>

}