package com.example.wedihagosbusinessmodel1.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface SellsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSells(sells: Sells) : Long

    @Update
    suspend fun updateSell(sells: Sells)

    @Delete
    suspend fun deleteSells(sells: Sells)

    @Query("SELECT * FROM sells")
    fun getAllSells(): Flow<List<Sells>>

    @Query("SELECT * FROM sells WHERE sellId = :sellId")
    fun getSellById(sellId: Int) : Flow<Sells>

    @Query("SELECT * FROM sells WHERE date = :date")
    fun getSellsByDate(date: LocalDate): Flow<List<Sells>>

    @Query("SELECT * FROM sells WHERE date = :date AND product = :product")
    fun getSellsByDateAndProduct(date: LocalDate, product: String): Flow<List<Sells>>

    @Query("SELECT * FROM sells WHERE paymentDate = :paymentDate")
    fun getSellsByPaymentDate(paymentDate: LocalDate): Flow<List<Sells>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmerPayment(farmerPayment: FarmerPayment)

    @Update
    suspend fun updateFarmerPayment(farmerPayment: FarmerPayment)


    @Query("SELECT * FROM FarmerPayment")
    fun getAllFarmerPayment(): Flow<List<FarmerPayment>>

    @Query("SELECT * FROM farmerpayment WHERE sellIdFK = :sellId")
    fun getFarmerPaymentBySellId(sellId: Int): Flow<FarmerPayment>

    @Query("SELECT * FROM farmerpayment WHERE date = :date")
    fun getFarmerPaymentByDate(date: LocalDate) : Flow<List<FarmerPayment>>

    @Query("SELECT * FROM farmerPayment WHERE date = :date AND product = :product")
    fun getFarmerPaymentByDateAndProduct(date: LocalDate, product: String): Flow<List<FarmerPayment>>

    @Transaction
    @Query("SELECT * FROM FarmerPayment WHERE address = :address AND farmerName = :farmerName AND (status = 'ኣይተኸፍለን' OR status = 'ፍርቒ ተኸፊሉ')")
    fun getFarmerPaymentsBYAddressFarmerNameAndStatus(address: String, farmerName: String) : Flow<List<FarmerPayment>>

}
