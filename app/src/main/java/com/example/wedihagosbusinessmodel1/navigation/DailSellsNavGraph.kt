package com.example.wedihagosbusinessmodel1.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.ui.dailySells.FirstHomeDailySellsScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.FirstHomeDailySellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.EditCodeScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.EditGeneralTransportedScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddCodeScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddCodeViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddGeneralTransportedScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddGeneralTransportedViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.homeCode.CodeScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.ExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.FarmerFacturViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.FarmerPaymentViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.homeSell.HomeSellScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.editSells.EditSellsScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.ProfitViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.latePaidCustmers.LatePaidCustomersViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.TodayReportViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.unPaidCustmers.UnpaidCustomersViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.seachAllSells.SearchScreen

fun NavGraphBuilder.dailySellsNavGraph(
    navController: NavHostController,
    firstHomeDailySellsViewModel: FirstHomeDailySellsViewModel,
    addGeneralTransportedViewModel: AddGeneralTransportedViewModel,
    addCodeViewModel: AddCodeViewModel,
    addSellsViewModel: AddSellsViewModel,
    farmerPaymentViewModel: FarmerPaymentViewModel,
    profitViewModel: ProfitViewModel,
    farmerFacturViewModel: FarmerFacturViewModel,
    expensesViewModel: ExpensesViewModel,
    farmerExpensesViewModel: FarmerExpensesViewModel,
    unpaidCustomersViewModel: UnpaidCustomersViewModel,
    latePaidCustomersViewModel: LatePaidCustomersViewModel,
    todayReportViewModel: TodayReportViewModel,
    promptManager: BiometricPromptManager

) {
    navigation<Screen.DailySellsGraph>(startDestination = Screen.FirstHomeDailySells) {  //todo it was homesells make sure for the start destination
        composable<Screen.FirstHomeDailySells> {
            FirstHomeDailySellsScreen(
                navController = navController,
                firstHomeDailySellsViewModel = firstHomeDailySellsViewModel
            )
        }

        composable<Screen.SearchScreen> {
            SearchScreen(
                navController = navController,
                addGeneralTransportedViewModel = addGeneralTransportedViewModel,
                addSellsViewModel = addSellsViewModel,
                firstHomeDailySellsViewModel = firstHomeDailySellsViewModel,
                farmerPaymentViewModel = farmerPaymentViewModel,
                profitViewModel = profitViewModel,
                farmerFacturViewModel = farmerFacturViewModel,
                expensesViewModel = expensesViewModel,
                farmerExpensesViewModel = farmerExpensesViewModel,
                promptManager = promptManager
            )
        }

        composable<Screen.HomeSells> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.HomeSells>()
            HomeSellScreen(
                dateString = args.date,
                navController = navController,
                addGeneralTransportedViewModel = addGeneralTransportedViewModel,
                addSellsViewModel = addSellsViewModel,
                farmerPaymentViewModel = farmerPaymentViewModel,
                profitViewModel = profitViewModel,
                farmerFacturViewModel = farmerFacturViewModel,
                expensesViewModel = expensesViewModel,
                farmerExpensesViewModel = farmerExpensesViewModel,
                unpaidCustomersViewModel = unpaidCustomersViewModel,
                latePaidCustomersViewModel = latePaidCustomersViewModel,
                todayReportViewModel = todayReportViewModel,
                promptManager = promptManager
            )
        }

        composable<Screen.AddGeneralTransported> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AddGeneralTransported>()
            AddGeneralTransportedScreen(
                dateString = args.date,
                navController = navController,
                addGeneralTransportedViewModel = addGeneralTransportedViewModel,

            )

        }

        composable<Screen.EditGeneralTransported> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EditGeneralTransported>()
            EditGeneralTransportedScreen(
                generalTransportedId = args.generalTransportedId,
                navController = navController,
                addGeneralTransportedViewModel = addGeneralTransportedViewModel
            )
        }


        composable<Screen.Code> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.Code>()
            CodeScreen(
                generalTransportedId = args.generalTransportedId,
                navController = navController,
                addCodeViewModel = addCodeViewModel,
                promptManager = promptManager
            )
        }

        composable<Screen.AddCode> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AddCode>()
            AddCodeScreen(
                generalTransportedId = args.generalTransportedId,
                navController = navController,
                addCodeViewModel = addCodeViewModel
            )
        }

        composable<Screen.EditCode> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EditCode>()
            EditCodeScreen(
                codeId = args.codeId,
                navController = navController,
                addCodeViewModel = addCodeViewModel
            )
        }

        composable<Screen.AddSells> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AddSells>()
            AddSellsScreen(
                dateString = args.date,
                product = args.product,
                navController = navController,
                addSellsViewModel = addSellsViewModel
            )
        }

        composable<Screen.EditSells> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EditSells>()
            EditSellsScreen(
                sellId = args.sellId,
                navController = navController,
                addSellsViewModel = addSellsViewModel
            )
        }
    }
}