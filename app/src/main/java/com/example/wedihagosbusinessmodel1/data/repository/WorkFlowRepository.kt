package com.example.wedihagosbusinessmodel1.data.repository

import com.example.wedihagosbusinessmodel1.data.dao.WorkFlowDao
import com.example.wedihagosbusinessmodel1.data.entities.workFlowEntity.Budget
import kotlinx.coroutines.flow.Flow

class WorkFlowRepository(
    private val workFlowDao: WorkFlowDao
) {
    val getAllBudget: Flow<List<Budget>> = workFlowDao.getAllBudget()

    suspend fun addBudget(budget: Budget) {
        workFlowDao.insertBudget(budget)
    }

    suspend fun updateBudget(budget: Budget) {
        workFlowDao.updateBudget(budget)
    }

    suspend fun deleteBudget(budget: Budget) {
        workFlowDao.deleteBudget(budget)
    }

    fun getBudgetById(budgetId: Int): Flow<Budget> {
        return workFlowDao.getBudgetById(budgetId)
    }

}