package com.example.wedihagosbusinessmodel1.data.entities.sellsEntities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class GeneralTransported(
    @PrimaryKey(autoGenerate = true)
    val generalTransportedId: Int = 0,
    val address: String,
    val driver: String,
    val code: String,
    val carType: String,
    val productWithQuantity: List<Pair<String,Int>>,
    val totalQuantity: Int,
    val date: LocalDate
)

