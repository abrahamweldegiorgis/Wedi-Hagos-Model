package com.example.wedihagosbusinessmodel1.data.entities.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product

data class FarmerWithProducts(
    @Embedded val farmer: Farmer,
    @Relation(
        parentColumn = "farmerId",
        entityColumn = "farmerIdFk"
    )
    val products: List<Product>
)
