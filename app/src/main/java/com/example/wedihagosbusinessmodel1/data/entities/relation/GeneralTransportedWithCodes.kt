package com.example.wedihagosbusinessmodel1.data.entities.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported

data class GeneralTransportedWithCodes(
    @Embedded val generalTransported: GeneralTransported,
    @Relation(
        parentColumn = "generalTransportedId",
        entityColumn = "generalTransportedIdFk"
    )
    val codes: List<Code>
)
