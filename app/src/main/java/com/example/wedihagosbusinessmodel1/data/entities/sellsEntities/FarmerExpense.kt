package com.example.wedihagosbusinessmodel1.data.entities.sellsEntities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class FarmerExpense(
    @PrimaryKey(autoGenerate = true)
    val farmerExpenseId: Int = 0,
    val takerName: String,
    val type: String,
    val quantity: Double,
    val price: Double,
    val total: Double,
    val giverName: String,
    val date: LocalDate,
    val address: String,
    val farmerName: String
)
