package com.example.wedihagosbusinessmodel1.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Commission
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product
import com.example.wedihagosbusinessmodel1.data.entities.relation.FarmerWithProducts
import com.example.wedihagosbusinessmodel1.data.entities.relation.ProductWithCommissions
import kotlinx.coroutines.flow.Flow


@Dao
interface FarmerDealDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmer(farmer: Farmer) : Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product) : Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
     suspend fun insertCommission(commission: Commission)


    @Transaction
    @Query("SELECT * FROM farmer")
    fun getAllFarmers() : Flow<List<Farmer>>

    @Transaction
    @Query("SELECT * FROM product")
    fun getAllProducts() : Flow<List<Product>>

    @Transaction
    @Query("SELECT * FROM commission")
    fun getAllCommissions() : Flow<List<Commission>>

    @Transaction
    @Query("SELECT * FROM farmer WHERE farmerId = :farmerId")
    fun getFarmerWithProductsById(farmerId: Int) : Flow<FarmerWithProducts>


    @Transaction
    @Query("SELECT * FROM product WHERE productId = :productId")
    fun getProductWithCommissionsById(productId: Int): Flow<ProductWithCommissions>

    @Transaction
    @Query("SELECT * FROM farmer WHERE farmerName = :farmerName AND address = :address")
    fun getFarmerWithProductsByNameAndAddress(farmerName: String, address: String) : Flow<FarmerWithProducts>


    @Delete
    suspend fun deleteFarmer(farmer: Farmer)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Delete
    suspend fun deleteCommission(commission: Commission)

    @Update
    suspend fun updateFarmer(farmer: Farmer)

    @Update
    suspend fun updateProduct(product: Product)

    @Update
    suspend fun updateCommission(commission: Commission)


}