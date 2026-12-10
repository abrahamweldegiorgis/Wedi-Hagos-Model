package com.example.wedihagosbusinessmodel1.data.entities.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Commission
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product

data class ProductWithCommissions(
    @Embedded val product: Product,
    @Relation(
        parentColumn = "productId",
        entityColumn = "productIdFk"
    )
    val commissions: List<Commission>
)
