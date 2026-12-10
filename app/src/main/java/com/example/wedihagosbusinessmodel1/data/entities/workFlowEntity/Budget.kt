package com.example.wedihagosbusinessmodel1.data.entities.workFlowEntity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class Budget(
    @PrimaryKey(autoGenerate = true)
    val budgetId: Int = 0,
    val date: LocalDate,
    val description: String,
    val category: String,
    val amount: Double,
)
