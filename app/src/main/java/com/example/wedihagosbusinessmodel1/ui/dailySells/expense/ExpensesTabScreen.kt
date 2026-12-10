package com.example.wedihagosbusinessmodel1.ui.dailySells.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.AuthenticationState
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpenseScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.ExpenseScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.ExpensesViewModel
import java.time.LocalDate

@Composable
fun ExpensesTabScreen(
    date: LocalDate,
    expensesViewModel: ExpensesViewModel,
    farmerExpensesViewModel: FarmerExpensesViewModel,
    promptManager: BiometricPromptManager,
    authenticationState: AuthenticationState,
    onAuthenticationSuccess: () -> Unit = {}
) {
    val tabTitles = listOf(
        stringResource(id = R.string.expenses),
        stringResource(id = R.string.farmer_expenses)
    )

    Column {
        TabRow(
            selectedTabIndex = expensesViewModel.selectedTabIndex,
            containerColor = colorResource(id = R.color.white),
            contentColor = colorResource(id = R.color.Detail_Loan_Tab_background),
            modifier = Modifier.padding(end = 10.dp),
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[expensesViewModel.selectedTabIndex])
                        .height(2.dp),
                    color = colorResource(id = R.color.Detail_Loan_Tab_background) // effectively hide
                )
                        },
            divider = {
                val base = colorResource(id = R.color.Detail_Loan_Tab_background)
                HorizontalDivider(
                    thickness = 1.dp,
                    color = base.copy(alpha = 0.12f)
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = expensesViewModel.selectedTabIndex == index,
                    onClick = { expensesViewModel.selectedTabIndex = index },
                    text = { CustomText(title = title, fontSize = 18.sp) },
                    selectedContentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                    unselectedContentColor = colorResource(id = R.color.Detail_Loan_Tab_background),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(40.dp))
                        .background(
                            if (expensesViewModel.selectedTabIndex == index) colorResource(id = R.color.Detail_Loan_Tab_background).copy(0.9f)
                            else colorResource(id = R.color.white)
                        )
                )
            }
        }
        when (expensesViewModel.selectedTabIndex) {
            0 -> ExpenseScreen(
                date = date,
                expensesViewModel = expensesViewModel,
                promptManager = promptManager,
                authenticationState = authenticationState,
                onAuthenticationSuccess = onAuthenticationSuccess
            )
            1 -> FarmerExpenseScreen(
                date = date,
                farmerExpensesViewModel = farmerExpensesViewModel,
                promptManager = promptManager,
                authenticationState = authenticationState,
                onAuthenticationSuccess = onAuthenticationSuccess
            )
        }
    }
}