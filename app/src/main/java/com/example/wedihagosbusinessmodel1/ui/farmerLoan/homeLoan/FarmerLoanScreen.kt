package com.example.wedihagosbusinessmodel1.ui.farmerLoan.homeLoan

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.addLoan.AddLoanViewModel
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import kotlin.math.abs

@Composable
fun FarmerLoanScreen(
    navController: NavController,
    addLoanViewModel: AddLoanViewModel
) {
    val allFarmers by addLoanViewModel.allFarmers.collectAsStateWithLifecycle()
    val addresses by addLoanViewModel.addresses.collectAsStateWithLifecycle()
    val filteredFarmers by addLoanViewModel.filteredFarmers.collectAsStateWithLifecycle()

    // collapsed by default 👇
    var isCollapsed by rememberSaveable { mutableStateOf(false) }

    val leftWeight by animateFloatAsState(
        targetValue = if (isCollapsed) 0f else 1.5f,
        label = "leftColumnWidthAnimation"
    )


    BackHandler {
        navController.navigateUp()
        addLoanViewModel.selectedAddress = null
    }

    Scaffold(
        containerColor = colorResource(id = R.color.Gabya_background2),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_loan_home),
                backgroundRes = colorResource(id = R.color.Loan_Screen_appbar_background).copy(0.2f),
                onBackNavClicked = {
                    navController.navigateUp()
                    addLoanViewModel.selectedAddress = null
                }
            )
        }
    ) { innerPadding ->
        if (allFarmers.isEmpty()) {
            EmptyItems(
                message = stringResource(id = R.string.empty_farmer_deal_list),
                backgroundColor = Color.Transparent,
                textColor = colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            )
        } else {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            if (abs(dragAmount) > 30) {
                                if (dragAmount < 0) isCollapsed = true
                                if (dragAmount > 0) isCollapsed = false
                            }
                        }
                    }
            ) {
                Row(Modifier.fillMaxSize()) {
                    if (leftWeight > 0.01f) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(leftWeight)
                                .padding(vertical = 2.dp)
                                .clip(shape = RoundedCornerShape(10.dp))
                                .background(color = colorResource(id = R.color.Loan_screen_background1).copy(0.3f))
                                .padding(bottom = 16.dp, top = 12.dp)
                        ) {
                            items(addresses, key = { it }) { address ->
                                AddressCard(
                                    farmerAddress = address,
                                    isSelected = addLoanViewModel.selectedAddress == address,
                                    onClickAction = { addLoanViewModel.selectedAddress = address }
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(6f - leftWeight)
                            .background(color = colorResource(id = R.color.Loan_screen_background).copy(0.5f))
                    ) {
                        itemsIndexed(items = filteredFarmers, key = { _, farmer -> farmer.farmerId }) { index, farmer ->
                            LoanCard(
                                farmer = farmer,
                                index = index + 1,
                                navigateToDetailLoan = { navController.navigate(Screen.DetailLoanTab(farmer.farmerId)) }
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
}

@Preview
@Composable
private fun FarmerDealScreenPreview() {
    WediHagosBusinessModel1Theme {
        FarmerLoanScreen(
            navController = rememberNavController(),
            addLoanViewModel = AddLoanViewModel()
        )
    }
}
