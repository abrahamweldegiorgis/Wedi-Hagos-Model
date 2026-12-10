package com.example.wedihagosbusinessmodel1.data.entities.sellsEntities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class Sells(
    @PrimaryKey(autoGenerate = true)
    val sellId: Int = 0,
    val code: String,
    var gabyaNumberAndIsCompleted: List<Pair<String, Boolean >>,  //gabyaNumber: String , isCompleted: Boolean
    val customerName: String,
    val quantity: Int,
    val kg: Double,
    val pureKg: Double,
    val price: Double,
    val total: Double,
    val status: String,
    val thijaBabya: Double,
    val date: LocalDate,
    val product: String,
    val paymentDate: LocalDate
)