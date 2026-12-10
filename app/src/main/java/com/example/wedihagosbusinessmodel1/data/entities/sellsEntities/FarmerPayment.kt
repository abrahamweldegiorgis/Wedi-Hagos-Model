package com.example.wedihagosbusinessmodel1.data.entities.sellsEntities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Sells::class,
            parentColumns = ["sellId"],
            childColumns = ["sellIdFK"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)


data class FarmerPayment(
    @PrimaryKey(autoGenerate = true)
    val farmerPaymentId: Int = 0,
    val code: String,
    val sharedFarmerName: String,
    val farmerName: String,
    val quantity: Int,
    val pureKg: Double,
    val farmerKg: Double,
    val price: Double,
    val farmerSells: Double,
    val productTransportType: String,
    val productTransport: Double,
    val total: Double,
    val status: String,
    val date: LocalDate,
    val product: String,
    val address : String,
    val sellIdFK: Int
)
