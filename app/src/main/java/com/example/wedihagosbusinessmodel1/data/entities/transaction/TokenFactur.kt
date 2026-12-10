package com.example.wedihagosbusinessmodel1.data.entities.transaction

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class TokenFactur(
    @PrimaryKey(autoGenerate = true)
    val tokenFacturId: Int = 0,
    val sellsDte: LocalDate,
    val farmerName: String,
    val sharedFarmerName: String,
    val product: String,
    val takerName: String = "",
    val tokenDate: LocalDate? = null
)
