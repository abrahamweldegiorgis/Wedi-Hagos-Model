package com.example.wedihagosbusinessmodel1.data.entities.sellsEntities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val expenseId: Int = 0,
    val description: String,
    val amount: Double,
    val price: Double,
    val total: Double,
    val date: LocalDate
)
