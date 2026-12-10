package com.example.wedihagosbusinessmodel1.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.AddCommissionScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.AddFarmerScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.AddProductScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealCreationViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.detailDeal.DetailDealScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.detailDeal.DetailProductWithCommissionsScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.editFarmer.EditCommissionScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.editFarmer.EditFarmerScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.editFarmer.EditProductScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.editFarmer.addMoreProductDeal.AddMoreCommissionScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.editFarmer.addMoreProductDeal.AddMoreProductScreen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.homeDeal.FarmerDealScreen

fun NavGraphBuilder.dealNavGraph(
    navController: NavHostController,
    dealCreationViewModel: DealCreationViewModel
) {
    navigation<Screen.FarmerDealGraph>(startDestination = Screen.FarmerDeal) {
        composable<Screen.FarmerDeal> {
            FarmerDealScreen(
                navigateToAddFarmer = { navController.navigate(Screen.AddFarmer) },
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }
        composable<Screen.AddFarmer> {
            AddFarmerScreen(
                navigateToAddProduct = { navController.navigate(Screen.AddProduct(dealCreationViewModel.farmerNameState)) },
                navController = navController, //todo change navController to rememberNavController
                dealCreationViewModel
            )
        }

        composable<Screen.AddProduct> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AddProduct>()
            AddProductScreen(
                navigateToAddCommission = { navController.navigate(Screen.AddCommission( dealCreationViewModel.farmerNameState, dealCreationViewModel.currentProductState) ) },
                navigateBackTOFarmerDeal = { navController.popBackStack( Screen.FarmerDeal, inclusive = false) },
                navController = navController,
                farmerName = args.farmerName,
                dealCreationViewModel = dealCreationViewModel
            )
        }

        composable<Screen.AddCommission> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AddCommission>()
            AddCommissionScreen(
                farmerName = args.farmerName,
                productName = args.productName,
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }


        composable<Screen.DetailDeal> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.DetailDeal>()
            DetailDealScreen(
                farmerId = args.farmerId,
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }

        composable<Screen.DetailDeal2> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.DetailDeal2>()
            DetailProductWithCommissionsScreen(
                productId = args.productId,
                farmerName = args.farmerName,
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }

        composable<Screen.EditFarmer> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EditFarmer>()
            EditFarmerScreen(
                farmerId = args.farmerId,
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }

        composable<Screen.EditProduct> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EditProduct>()
            EditProductScreen(
                productId = args.productId,
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }

        composable<Screen.EditCommission> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EditCommission>()
            EditCommissionScreen(
                productId = args.productId,
                farmerName = args.farmerName,
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }

        composable<Screen.AddMoreProduct>{ backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AddMoreProduct>()
            AddMoreProductScreen(
                farmerId = args.farmerId,
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }

        composable<Screen.AddMoreCommission> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AddMoreCommission>()
            AddMoreCommissionScreen(
                productName = args.productName,
                farmerName = args.farmerName,
                navController = navController,
                dealCreationViewModel = dealCreationViewModel
            )
        }
    }
}