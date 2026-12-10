package com.example.wedihagosbusinessmodel1.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.addLoan.AddLoanScreen
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.addLoan.AddLoanViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.DetailLoanTabScreen
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.DetailLoanTabViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.editLoan.EditLoanScreen
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.homeLoan.FarmerLoanScreen

fun NavGraphBuilder.loanNavGraph(
    navController: NavHostController,
    addLoanViewModel: AddLoanViewModel,
    detailLoanViewModel: DetailLoanTabViewModel,
    promptManager: BiometricPromptManager
) {
    navigation<Screen.LoanGraph>(startDestination = Screen.FarmerLoan) {
        composable<Screen.FarmerLoan> {
            FarmerLoanScreen(
                navController = navController,
                addLoanViewModel = addLoanViewModel
            )
        }

        composable<Screen.DetailLoanTab> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.DetailLoanTab>()
            DetailLoanTabScreen(
                farmerId = args.farmerId,
                navController = navController,
                detailLoanViewModel = detailLoanViewModel,
                promptManager = promptManager
            )
        }

        composable<Screen.AddLoan> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AddLoan>()
            AddLoanScreen(
                farmerId = args.farmerId,
                navController = navController,
                addLoanViewModel = addLoanViewModel
            )
        }

        composable<Screen.EditLoan> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EditLoan>()
            EditLoanScreen(
                loanId = args.loanId,
                navController = navController,
                addLoanViewModel = addLoanViewModel
            )
        }
    }
}