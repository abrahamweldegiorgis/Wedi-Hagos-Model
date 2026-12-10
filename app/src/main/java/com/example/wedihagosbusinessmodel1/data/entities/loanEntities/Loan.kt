package com.example.wedihagosbusinessmodel1.data.entities.loanEntities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import java.time.LocalDate

@Entity(
    foreignKeys = [
            ForeignKey(
                entity = Farmer::class,
                parentColumns = ["farmerId"],
                childColumns = ["farmerIdLoanFk"],
                onDelete = ForeignKey.CASCADE
            )
        ]
)
data class Loan(
    @PrimaryKey(autoGenerate = true)
    val loanId: Int = 0,
    val date: LocalDate,
    val taker: String,
    val type: String,
    val quantity: Double,
    val price: Double,
    val total: Double,
    val giver: String,
    val farmerIdLoanFk: Int
)
