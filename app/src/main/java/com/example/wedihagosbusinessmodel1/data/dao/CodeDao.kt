package com.example.wedihagosbusinessmodel1.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.wedihagosbusinessmodel1.data.entities.relation.GeneralTransportedWithCodes
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CodeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeneralTransported(generalTransported: GeneralTransported)

    @Delete
    suspend fun deleteGeneralTransported(generalTransported: GeneralTransported)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCode(code: Code)

    @Delete
    suspend fun deleteCode(code: Code)

    @Transaction
    @Query("SELECT * FROM generalTransported")
    fun getAllGeneralTransported(): Flow<List<GeneralTransported>>

    @Transaction
    @Query("SELECT * FROM generalTransported Where date = :date")
    fun getGeneralTransportedByDate(date: LocalDate): Flow<List<GeneralTransported>>

    @Transaction
    @Query("SELECT * FROM generalTransported")
    fun getAllGeneralTransportedWithCodes(): Flow<List<GeneralTransportedWithCodes>>

    @Transaction
    @Query("SELECT * FROM GeneralTransported WHERE date = :date")
    fun getGeneralTransportedWithCodesByDate(date: LocalDate): Flow<List<GeneralTransportedWithCodes>>

    @Transaction
    @Query("SELECT * FROM generaltransported WHERE address = :address")
    fun getGeneralTransportedByAddress(address: String) : Flow<List<GeneralTransported>>

    @Transaction
    @Query("SELECT * FROM GeneralTransported WHERE generalTransportedId = :generalTransportedId")
    fun getCodesWithGeneralTransportedById(generalTransportedId: Int): Flow<GeneralTransportedWithCodes>

    @Query("SELECT * FROM code WHERE codeId = :codeId")
    fun getCodeById(codeId: Int): Flow<Code>

    @Query("SELECT * FROM generaltransported WHERE generalTransportedId = :generalTransportedId")
    fun getGeneralTransportedById(generalTransportedId: Int): Flow<GeneralTransported>

    @Update
    suspend fun updateGeneralTransported(generalTransported: GeneralTransported)

    @Update
    suspend fun updateCode(code: Code)

}
