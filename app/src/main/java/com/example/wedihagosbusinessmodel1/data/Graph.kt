package com.example.wedihagosbusinessmodel1.data

import android.content.Context
import com.example.wedihagosbusinessmodel1.data.repository.FarmerDealRepository
import com.example.wedihagosbusinessmodel1.data.repository.LoanRepository
import com.example.wedihagosbusinessmodel1.data.repository.NoteRepository
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import com.example.wedihagosbusinessmodel1.data.repository.WorkFlowRepository


object Graph {
    lateinit var database: FarmerDatabase
        private set

    val farmerDealRepository by lazy {
        FarmerDealRepository(
            farmerDealDao = database.farmerDealDao()
        )
    }
    val loanRepository by lazy {
        LoanRepository(
            loanDao = database.loanDao()
        )
    }

    val sellRepository by lazy {
        SellsRepository(
            db = database,
            codeDao = database.codeDao(),
            sellsDao = database.sellsDao(),
            expenseDao = database.expenseDao(),
            reportDao = database.reportDao(),
            transactionDao = database.transactionDao()
        )
    }

    val noteRepository by lazy {
        NoteRepository(
            noteDao = database.noteDao()
        )
    }

    val workFlowRepository by lazy {
        WorkFlowRepository(
            workFlowDao = database.workFlowDao()
        )
    }


    fun provide(context: Context){
        database = FarmerDatabase.getInstance(context)
    }
}