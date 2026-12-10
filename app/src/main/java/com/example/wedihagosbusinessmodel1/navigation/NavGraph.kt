package com.example.wedihagosbusinessmodel1.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.ui.dailySells.FirstHomeDailySellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddCodeViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddGeneralTransportedViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.ExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.FarmerFacturViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.FarmerPaymentViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.ProfitViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.latePaidCustmers.LatePaidCustomersViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.TodayReportViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.unPaidCustmers.UnpaidCustomersViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealCreationViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.addLoan.AddLoanViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.DetailLoanTabViewModel
import com.example.wedihagosbusinessmodel1.ui.gabyaManagment.GabyaScreen
import com.example.wedihagosbusinessmodel1.ui.gabyaManagment.GabyaViewModel
import com.example.wedihagosbusinessmodel1.ui.homeApp.HomeScreen
import com.example.wedihagosbusinessmodel1.ui.note.addNote.AddNoteViewModel
import com.example.wedihagosbusinessmodel1.ui.transaction.TransactionTabScreen
import com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists.AllFacturListViewModel
import com.example.wedihagosbusinessmodel1.ui.transaction.allUnPaidCustomers.AllUnPaidCustomersViewModel
import com.example.wedihagosbusinessmodel1.ui.workFlow.BudgetScreen
import com.example.wedihagosbusinessmodel1.ui.workFlow.WorkFlowViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SetupNavGraph(
    dealCreationViewModel: DealCreationViewModel = viewModel(),
    addLoanViewModel: AddLoanViewModel = viewModel(),
    detailLoanViewModel: DetailLoanTabViewModel = viewModel(),
    addGeneralTransportedViewModel: AddGeneralTransportedViewModel = viewModel(),
    addCodeViewModel: AddCodeViewModel = viewModel(),
    firstHomeDailySellsViewModel: FirstHomeDailySellsViewModel = viewModel(),
    addSellsViewModel: AddSellsViewModel = viewModel(),
    farmerPaymentViewModel: FarmerPaymentViewModel = viewModel(),
    profitViewModel: ProfitViewModel = viewModel(),
    farmerFacturViewModel: FarmerFacturViewModel = viewModel(),
    expensesViewModel: ExpensesViewModel = viewModel(),
    farmerExpensesViewModel: FarmerExpensesViewModel = viewModel(),
    unpaidCustomersViewModel: UnpaidCustomersViewModel = viewModel(),
    latePaidCustomersViewModel: LatePaidCustomersViewModel = viewModel(),
    allUnPaidCustomersViewModel: AllUnPaidCustomersViewModel = viewModel(),
    allFacturListViewModel: AllFacturListViewModel = viewModel(),
    gabyaViewModel: GabyaViewModel = viewModel(),
    todayReportViewModel: TodayReportViewModel = viewModel(),
    addNoteViewModel: AddNoteViewModel = viewModel(),
    workFlowViewModel: WorkFlowViewModel = viewModel(),
    promptManager: BiometricPromptManager
) {

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.HomeGraph
    ) {

        composable<Screen.HomeGraph> {
            HomeScreen(
                navController,
                promptManager
            )
        }
        dealNavGraph(
            navController = navController,
            dealCreationViewModel = dealCreationViewModel
        )

        loanNavGraph(
            navController = navController,
            addLoanViewModel = addLoanViewModel,
            detailLoanViewModel = detailLoanViewModel,
            promptManager = promptManager
        )

        dailySellsNavGraph(
            navController = navController,
            addGeneralTransportedViewModel = addGeneralTransportedViewModel,
            firstHomeDailySellsViewModel = firstHomeDailySellsViewModel,
            addCodeViewModel = addCodeViewModel,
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

        composable<Screen.Transaction> {
            TransactionTabScreen(
                navController = navController,
                allUnPaidCustomersViewModel = allUnPaidCustomersViewModel,
                allFacturListViewModel = allFacturListViewModel
            )
        }

        composable<Screen.Gabya> {
            GabyaScreen(
                navController = navController,
                gabyaViewModel = gabyaViewModel
            )
        }

        noteNavGraph(
            navController = navController,
            addNoteViewModel = addNoteViewModel,
            promptManager = promptManager
        )

        composable<Screen.WorkFlow> {
            BudgetScreen(
                workFlowViewModel = workFlowViewModel,
                navController = navController
            )
        }
    }
}
