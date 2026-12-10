package com.example.wedihagosbusinessmodel1.data.entities.dealEntities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["productId"],
            childColumns = ["productIdFk"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)

data class Commission(
    @PrimaryKey(autoGenerate = true)
    val commissionId : Int = 0,
    val sellsAbove: Double,
    val commissionSells: Double,
    val productIdFk: Int
)
