package com.example.wedihagosbusinessmodel1.data.repository

import com.example.wedihagosbusinessmodel1.data.dao.FarmerDealDao
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Commission
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product
import com.example.wedihagosbusinessmodel1.data.entities.relation.FarmerWithProducts
import com.example.wedihagosbusinessmodel1.data.entities.relation.ProductWithCommissions
import kotlinx.coroutines.flow.Flow

class FarmerDealRepository(
    private val farmerDealDao: FarmerDealDao
) {

    val getAllFarmers: Flow<List<Farmer>> = farmerDealDao.getAllFarmers()

    val getAllProducts: Flow<List<Product>> = farmerDealDao.getAllProducts()

    val getAllCommissions: Flow<List<Commission>> = farmerDealDao.getAllCommissions()

    suspend fun addFarmerWithProductsAndCommissions(
        farmer: Farmer,
        productsWithCommissions: List<Pair<Product, List<Commission>>>
    ) {
        // Insert farmer and get ID
        val farmerId = farmerDealDao.insertFarmer(farmer).toInt()

        // Iterate through products and their associated commissions
        for ((product, commissions) in productsWithCommissions) {

            // Set the farmer ID in the product before inserting
            val productWithFarmerId = product.copy(farmerIdFk = farmerId)

            // Insert product and get ID
            val productId = farmerDealDao.insertProduct(productWithFarmerId).toInt()

            // Insert each commission associated with the product
            for (commission in commissions) {

                // Set the product ID in the commission before inserting
                val commissionWithProductId = commission.copy(productIdFk = productId)

                farmerDealDao.insertCommission(commissionWithProductId)
            }
        }
    }

    fun getFarmerWithProductsById(farmerId: Int): Flow<FarmerWithProducts> =
        farmerDealDao.getFarmerWithProductsById(farmerId)

    fun getProductWithCommissionsById(productId: Int): Flow<ProductWithCommissions> =
        farmerDealDao.getProductWithCommissionsById(productId)

    fun getFarmerWithProductsByNameAndAddress(farmerName: String, address: String): Flow<FarmerWithProducts> =
        farmerDealDao.getFarmerWithProductsByNameAndAddress(farmerName, address)


    suspend fun deleteFarmer(farmer: Farmer) {
        farmerDealDao.deleteFarmer(farmer)
    }

    suspend fun deleteProduct(product: Product) {
        farmerDealDao.deleteProduct(product)
    }

    suspend fun deleteCommission(commission: Commission) {
        farmerDealDao.deleteCommission(commission)
    }

    suspend fun addCommission(commission: Commission) {
        farmerDealDao.insertCommission(commission)
    }

    suspend fun updateFarmer(farmer: Farmer) {
        farmerDealDao.updateFarmer(farmer)
    }

    suspend fun updateProduct(product: Product) {
        farmerDealDao.updateProduct(product)
    }

    suspend fun updateCommission(commission: Commission) {
        farmerDealDao.updateCommission(commission)
    }

    suspend fun addMoreProductsOfFarmer(
        farmerId: Int,
        productsWithCommissions: List<Pair<Product, List<Commission>>>
    ) {

        // Iterate through products and their associated commissions
        for ((product, commissions) in productsWithCommissions) {

            // Set the farmer ID in the product before inserting
            val productWithFarmerId = product.copy(farmerIdFk = farmerId)

            // Insert product and get ID
            val productId = farmerDealDao.insertProduct(productWithFarmerId).toInt()

            // Insert each commission associated with the product
            for (commission in commissions) {

                // Set the product ID in the commission before inserting
                val commissionWithProductId = commission.copy(productIdFk = productId)

                farmerDealDao.insertCommission(commissionWithProductId)
            }
        }
    }

}