package com.example.wedihagosbusinessmodel1.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.wedihagosbusinessmodel1.data.entities.transaction.TokenFactur
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTokenFactur(tokenFactur: TokenFactur)

    @Update
    suspend fun updateTokenFactur(tokenFactur: TokenFactur)

    @Query("SELECT * FROM tokenFactur")
    fun getAllTokenFactur(): Flow<List<TokenFactur>>
}