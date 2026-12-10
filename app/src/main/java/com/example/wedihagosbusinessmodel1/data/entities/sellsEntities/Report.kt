package com.example.wedihagosbusinessmodel1.data.entities.sellsEntities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class Report(
    @PrimaryKey(autoGenerate = true)
    val reportId: Int = 0,
    val date: LocalDate,
    val variance: String,
    val amount : Double
)
