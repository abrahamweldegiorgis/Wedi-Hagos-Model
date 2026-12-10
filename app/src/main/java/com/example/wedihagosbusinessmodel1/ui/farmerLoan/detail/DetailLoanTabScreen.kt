package com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.detailLoan.LoanListScreen
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.finalLoan.FinalLoanScreen
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun DetailLoanTabScreen(
    farmerId: Int,
    navController: NavController,
    detailLoanViewModel: DetailLoanTabViewModel,
    promptManager: BiometricPromptManager
) {

    val tabTitles = listOf(
        stringResource(id = R.string.add_loan_tab),
        stringResource(id = R.string.final_loan_settlement_tab)
    )

    val pagerState = rememberPagerState{ tabTitles.size }

    LaunchedEffect(detailLoanViewModel.selectedTabIndex) {
        pagerState.animateScrollToPage(detailLoanViewModel.selectedTabIndex)
    }

    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress) {
            detailLoanViewModel.selectedTabIndex = pagerState.currentPage
        }
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_loan_detail_tab),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = { navController.navigateUp() }
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            TabRow(
                selectedTabIndex = detailLoanViewModel.selectedTabIndex,
                containerColor = colorResource(id = R.color.white),
                contentColor = colorResource(id = R.color.Detail_Loan_Tab_background),
                modifier = Modifier.padding(horizontal = 4.dp),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[detailLoanViewModel.selectedTabIndex])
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
                        selected = detailLoanViewModel.selectedTabIndex == index,
                        onClick = { detailLoanViewModel.selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontFamily = tigrinyaFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 16.sp,
                                color = colorResource(id = R.color.Detail_Loan_Tab_background)
                            )
                        }
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> LoanListScreen(farmerId = farmerId, navController = navController, detailLoanViewModel = detailLoanViewModel)
                    1 -> FinalLoanScreen(farmerId = farmerId, detailLoanViewModel = detailLoanViewModel, promptManager = promptManager)
                }
            }
        }
    }
}