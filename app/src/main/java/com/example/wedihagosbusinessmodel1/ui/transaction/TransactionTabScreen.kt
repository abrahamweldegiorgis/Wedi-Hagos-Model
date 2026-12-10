package com.example.wedihagosbusinessmodel1.ui.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists.AllFacturListScreen
import com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists.AllFacturListViewModel
import com.example.wedihagosbusinessmodel1.ui.transaction.allUnPaidCustomers.AllUnPaidCustomersScreen
import com.example.wedihagosbusinessmodel1.ui.transaction.allUnPaidCustomers.AllUnPaidCustomersViewModel

@Composable
fun TransactionTabScreen(
    navController: NavController,
    allUnPaidCustomersViewModel: AllUnPaidCustomersViewModel,
    allFacturListViewModel: AllFacturListViewModel
) {

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    val tabTitles = listOf(
        stringResource(id = R.string.unpaid_customers_transaction_tab),
        stringResource(id = R.string.factur_lists_transaction_tab)
    )

    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_transaction_tab),
                backgroundRes = colorResource(id = R.color.deal_screen_appbar_background).copy(
                    0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    allUnPaidCustomersViewModel.resetSearch()
                    allFacturListViewModel.resetSearch()
                }
            )
        }
    ) {innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .background(color = colorResource(id = R.color.white))
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = colorResource(id = R.color.white),
                contentColor = colorResource(id = R.color.Detail_Loan_Tab_background),
                modifier = Modifier.padding(horizontal = 10.dp),
                indicator = { tabPositions ->
                  TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[selectedTabIndex])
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
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { CustomText(title = title, fontSize = 18.sp) },
                        selectedContentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                        unselectedContentColor = colorResource(id = R.color.Detail_Loan_Tab_background),
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(40.dp))
                            .background(
                                if (selectedTabIndex == index) colorResource(id = R.color.Detail_Loan_Tab_background).copy(0.9f)
                                else colorResource(id = R.color.white)
                            )
                    )
                }
            }
            when (selectedTabIndex) {
                0 -> AllUnPaidCustomersScreen(allUnPaidCustomersViewModel)
                1 -> AllFacturListScreen(allFacturListViewModel)
            }
        }
    }
}
