package com.example.wedihagosbusinessmodel1.ui.dailySells.homeSell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.AuthenticationState
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddGeneralTransportedViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.homeCode.GeneralTransportedScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.ExpensesTabScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.ExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.FarmerFacturTabScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.FarmerFacturViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.FarmerPaymentTabScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.FarmerPaymentViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells.SellsTabScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.ProfitTabScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.ProfitViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.ReportTabScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.latePaidCustmers.LatePaidCustomersViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.TodayReportViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.unPaidCustmers.UnpaidCustomersViewModel
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@Composable
fun HomeSellScreen(
    dateString: String,
    navController: NavController,
    addGeneralTransportedViewModel: AddGeneralTransportedViewModel,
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

    var authState by rememberSaveable { mutableStateOf(AuthenticationState.Locked)}
    val windowInfo = rememberWindowInfo()

    val date: LocalDate = LocalDate.parse(dateString)

    var isCollapsed by rememberSaveable { mutableStateOf(false) }

    val sidebarWeight  by remember(addGeneralTransportedViewModel.isExpanded, windowInfo.screenWidthInfo,isCollapsed) {
        derivedStateOf {
            when {
                addGeneralTransportedViewModel.isExpanded && windowInfo.screenWidthInfo is WindowInfo.WindowType.Expanded -> 0.75f
                addGeneralTransportedViewModel.isExpanded -> 1f
                windowInfo.screenWidthInfo is WindowInfo.WindowType.Expanded -> 0.3f
                isCollapsed -> 0f
                else -> 0.4f
            }
        }
    }

    BackHandler(enabled = true) {
        navController.navigateUp()
        addSellsViewModel.resetSearch()
        farmerPaymentViewModel.resetSearch()
        profitViewModel.resetSearch()
        farmerFacturViewModel.resetSearch()
        expensesViewModel.resetSearch()
        unpaidCustomersViewModel.resetSearch()
        latePaidCustomersViewModel.resetSearch()
        addGeneralTransportedViewModel.selectedCategory = sellsCategoryList[0].title
    }


    Scaffold(
        containerColor = colorResource(id = R.color.white),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.current_sells,date.toLongDateString()),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                textAlign = TextAlign.Center,
                onBackNavClicked = {
                    navController.navigateUp()
                    addSellsViewModel.resetSearch()
                    farmerPaymentViewModel.resetSearch()
                    profitViewModel.resetSearch()
                    farmerFacturViewModel.resetSearch()
                    expensesViewModel.resetSearch()
                    unpaidCustomersViewModel.resetSearch()
                    latePaidCustomersViewModel.resetSearch()
                    addGeneralTransportedViewModel.selectedCategory = sellsCategoryList[0].title
                },
                actions = {
                    TopBarIcon(
                        onClick = {
                            if (authState == AuthenticationState.Unlocked) authState = AuthenticationState.Locked
                             else requireBiometricAuth(promptManager = promptManager, onUnlock = { authState = AuthenticationState.Unlocked })
                        },
                        icon = if (authState == AuthenticationState.Unlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                        tint = if (authState == AuthenticationState.Unlocked) Color.Green else Color.White
                    )
                }
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .pointerInput(!addGeneralTransportedViewModel.isExpanded) {
                    if (addGeneralTransportedViewModel.isExpanded) return@pointerInput
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount > 30) isCollapsed = false
                        if (dragAmount < -30) isCollapsed = true
                    }
                }
        ) {
            Row(Modifier.fillMaxSize()) {

                // Sidebar only visible when not collapsed
                if (sidebarWeight > 0.01f) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(sidebarWeight)
                            .clip(shape = RoundedCornerShape(10.dp))
                            .padding(1.dp)
                    ) {
                        items(sellsCategoryList, key = { it.title }) { category ->
                            if (addGeneralTransportedViewModel.isExpanded) {
                                CategoryTextCard(
                                    category = stringResource(id = category.title),
                                    isSelected = addGeneralTransportedViewModel.selectedCategory == category.title,
                                    onClickAction = {
                                        if (addGeneralTransportedViewModel.selectedCategory == category.title) {
                                            addGeneralTransportedViewModel.isExpanded = false
                                        } else {
                                            addGeneralTransportedViewModel.selectedCategory = category.title
                                            if (addGeneralTransportedViewModel.selectedCategory in listOf(R.string.farmer_payment, R.string.profit, R.string.factur, R.string.report) && authState == AuthenticationState.Locked) {
                                                requireBiometricAuth(promptManager = promptManager, onUnlock = { authState = AuthenticationState.Unlocked })
                                            }
                                        }
                                    }
                                )
                            } else {
                                CategoryIconCard(
                                    icon = category.icon,
                                    isSelected = addGeneralTransportedViewModel.selectedCategory == category.title,
                                    onClickAction = {
                                        if (addGeneralTransportedViewModel.selectedCategory == category.title) {
                                            addGeneralTransportedViewModel.isExpanded = true
                                        } else {
                                            addGeneralTransportedViewModel.selectedCategory = category.title
                                            if (addGeneralTransportedViewModel.selectedCategory in listOf(R.string.farmer_payment, R.string.profit, R.string.factur, R.string.report) && authState == AuthenticationState.Locked) {
                                                requireBiometricAuth(promptManager = promptManager, onUnlock = { authState = AuthenticationState.Unlocked })
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.padding(4.dp))
                    VerticalDivider(modifier = Modifier.width(1.5.dp).background(color = Color.Black))
                }

                Spacer(modifier = Modifier.padding(4.dp))

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(4.5f - sidebarWeight)
                ) {
                    when (addGeneralTransportedViewModel.selectedCategory) {
                        R.string.code_header -> GeneralTransportedScreen(
                            date = date,
                            navController = navController,
                            addGeneralTransportedViewModel = addGeneralTransportedViewModel,
                            promptManager = promptManager,
                            authenticationState = authState,
                            onAuthenticationSuccess = { authState = AuthenticationState.Unlocked }
                        )

                        R.string.sells -> SellsTabScreen(
                            date = date,
                            navController = navController,
                            addSellsViewModel = addSellsViewModel,
                            promptManager = promptManager,
                            authenticationState = authState,
                            onAuthenticationSuccess = { authState = AuthenticationState.Unlocked }
                        )

                        R.string.farmer_payment -> AuthGate(
                            authState = authState,
                            promptManager = promptManager,
                            onUnlock = { authState = AuthenticationState.Unlocked },
                            content = {
                                FarmerPaymentTabScreen(
                                    date = date,
                                    farmerPaymentViewModel = farmerPaymentViewModel
                                )
                            }
                        )

                        R.string.profit -> AuthGate(
                            authState = authState,
                            promptManager = promptManager,
                            onUnlock = { authState = AuthenticationState.Unlocked },
                            content = {
                                ProfitTabScreen(
                                    date = date,
                                    profitViewModel = profitViewModel
                                )
                            }
                        )

                        R.string.factur -> AuthGate(
                            authState = authState,
                            promptManager = promptManager,
                            onUnlock = { authState = AuthenticationState.Unlocked },
                            content = {
                                FarmerFacturTabScreen(
                                    date = date,
                                    farmerFacturViewModel = farmerFacturViewModel
                                )
                            }
                        )

                        R.string.expenses -> ExpensesTabScreen(
                            date = date,
                            expensesViewModel = expensesViewModel,
                            farmerExpensesViewModel = farmerExpensesViewModel,
                            promptManager = promptManager,
                            authenticationState = authState,
                            onAuthenticationSuccess = { authState = AuthenticationState.Unlocked }
                        )

                        R.string.report -> AuthGate(
                            authState = authState,
                            promptManager = promptManager,
                            onUnlock = { authState = AuthenticationState.Unlocked },
                            content = {
                                ReportTabScreen(
                                    date = date,
                                    unpaidCustomersViewModel = unpaidCustomersViewModel,
                                    latePaidCustomersViewModel = latePaidCustomersViewModel,
                                    todayReportViewModel = todayReportViewModel
                                )
                            }
                        )
                    }
                }
            }

            // 👇 HINT HANDLE (always visible)
            AnimatedVisibility(visible = isCollapsed, modifier = Modifier.align(Alignment.CenterStart)) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(80.dp)
                        .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                        .background(Color.DarkGray.copy(alpha = 0.8f)) // stronger contrast
                        .clickable { isCollapsed = false },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = "Expand",
                        tint = Color.White // high contrast
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthGate(
    authState: AuthenticationState,
    promptManager: BiometricPromptManager,
    onUnlock: () -> Unit,
    content: @Composable () -> Unit
) {
    when (authState) {
        AuthenticationState.Unlocked -> content()
        else -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .clickable { requireBiometricAuth(promptManager = promptManager, onUnlock = onUnlock) }
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(id = R.string.on_authentication_fail),
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                fontFamily = tigrinyaFontFamily,
                color = Color.Black
            )
        }
    }
}