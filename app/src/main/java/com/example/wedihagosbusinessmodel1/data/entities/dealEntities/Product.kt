package com.example.wedihagosbusinessmodel1.data.entities.dealEntities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Farmer::class,
            parentColumns = ["farmerId"],
            childColumns = ["farmerIdFk"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)

data class Product(
    @PrimaryKey(autoGenerate = true)
    val productId: Int = 0,
    val productName: String,
    val selectedTransportDeal: String,
    val productTransportation: Double,
    val kgCommission: Double,
    val farmerIdFk: Int
)
