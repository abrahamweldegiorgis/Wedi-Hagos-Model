package com.example.wedihagosbusinessmodel1.data.entities.dealEntities


import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity
data class Farmer(
    @PrimaryKey(autoGenerate = true)
    val farmerId: Int = 0,
    val farmerName: String,
    val contact: String,
    val address: String,
    val dateCreated: LocalDate
)

