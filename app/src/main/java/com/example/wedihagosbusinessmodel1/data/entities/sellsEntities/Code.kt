package com.example.wedihagosbusinessmodel1.data.entities.sellsEntities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = GeneralTransported::class,
            parentColumns = ["generalTransportedId"],
            childColumns = ["generalTransportedIdFk"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)

data class Code(
    @PrimaryKey(autoGenerate = true)
    val codeId: Int = 0,
    val codeName: String,
    val sharedFarmerName: String,
    val farmerName: String,
    val product: String,
    val quantity: Int,
    val generalTransportedIdFk: Int
)
