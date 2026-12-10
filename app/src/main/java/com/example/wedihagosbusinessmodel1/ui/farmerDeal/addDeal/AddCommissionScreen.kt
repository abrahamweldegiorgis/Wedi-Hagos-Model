package com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn( ExperimentalLayoutApi::class)
@Composable
fun AddCommissionScreen(
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel,
    productName: String,
    farmerName: String
) {

    val commissions by dealCreationViewModel.sortedCommissionList.collectAsStateWithLifecycle()

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    LaunchedEffect(Unit) {
        dealCreationViewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> {
                    snackBarController.showSnackbar(event.text)
                }
                is UiEvent.Error -> {
                    snackBarController.showSnackbar("Error: ${event.reason}")
                }
            }
        }
    }

    BackHandler {
        navController.navigateUp()
        dealCreationViewModel.resetCommission()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_commission_deal_add),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    dealCreationViewModel.resetCommission()
                },
                actions = {
                    if (commissions.isNotEmpty()){
                        TopBarIcon(
                            icon = Icons.Rounded.Done,
                            onClick = {
                                dealCreationViewModel.onConfirmProduct(
                                    productName = dealCreationViewModel.currentProductState,
                                    transportDeal = dealCreationViewModel.selectedTransportState,
                                    transportationCost = dealCreationViewModel.transportationCostState.toDoubleOrNull() ?: 0.0,
                                    kgCommission = dealCreationViewModel.kgCommissionState.toDoubleOrNull() ?: 0.0,
                                    onConfirmed = {
                                        Toast.makeText(mContext, R.string.commission_added_successfully, Toast.LENGTH_SHORT).show()
                                        dealCreationViewModel.onProductConfirmed() // Add this method in that VM
                                        navController.navigateUp()
                                    }
                                )
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(10.dp)
        ) {
            Text(
                text = stringResource(id = R.string.farmer_name, farmerName),
                fontSize = 26.sp,
                fontFamily = tigrinyaFontFamily,
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline
            )

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .border(
                        1.dp, colorResource(id = R.color.Deal_addFarmer_box_border),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(16.dp)
            ) {
                CustomText(title = stringResource(id = R.string.product,productName), fontSize = 22.sp)
            }

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .border(
                        1.dp,
                        colorResource(id = R.color.Deal_addFarmer_box_border),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(16.dp)
            ) {
                CustomText(title = stringResource(id = R.string.sells_range), fontSize = 22.sp)
                Spacer(modifier = Modifier.width(12.dp))
                DealOutlinedTextField(
                    value = dealCreationViewModel.sellsRangeState,
                    onValueChanged = { dealCreationViewModel.sellsRangeState = it }
                )
            }

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .border(
                        1.dp,
                        colorResource(id = R.color.Deal_addFarmer_box_border),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(16.dp)
            ) {
                CustomText(title = stringResource(id = R.string.sells_commission), fontSize = 22.sp)
                Spacer(modifier = Modifier.width(12.dp))
                DealOutlinedTextField(
                    value = dealCreationViewModel.sellsCommissionState,
                    onValueChanged = { dealCreationViewModel.sellsCommissionState = it },
                    imeAction = ImeAction.Done
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val sellsRange = dealCreationViewModel.sellsRangeState.toDoubleOrNull()
            val sellsCommission = dealCreationViewModel.sellsCommissionState.toDoubleOrNull()

            Button(
                onClick = {
                    dealCreationViewModel.onAddCommissionClicked(
                        sellsAbove = sellsRange!!,
                        commissionSells = sellsCommission!!,
                        context = mContext   //todo do not pass context to vm let the UiEvent handle the StringRes
                    )
                    Toast.makeText(mContext, R.string.commission_added_successfully, Toast.LENGTH_SHORT).show()
                },
                enabled = sellsRange != null && sellsRange >= 0 && sellsCommission != null && sellsCommission >= 0,
                modifier = Modifier.fillMaxWidth(0.6f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                colors = ButtonDefaults.buttonColors(
                    contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                    containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.add_commission),
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                CustomText(
                    title = stringResource(id = R.string.commission_list_of, productName),
                    fontSize = 23.sp,
                    textDecoration = TextDecoration.Underline
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (commissions.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(color = Color.LightGray)
                        .padding(10.dp)
                ) {
                    CustomText(title = stringResource(id = R.string.empty_commission_list, productName))
                }

            } else {
                FlowRow(
                    maxItemsInEachRow = 2,
                    verticalArrangement = Arrangement.Center
                ) {
                    commissions.forEach { commission ->
                        CommissionContainer(
                            rangeTitle = commission.sellsAbove,
                            commissionTitle = commission.commissionSells
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun CommissionContainer(
    rangeTitle: Double,
    commissionTitle: Double,
    fontSize: TextUnit = 18.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    fontFamily: FontFamily = tigrinyaFontFamily
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth(0.49f)
            .border(0.7.dp, Color.Black.copy(0.27f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        CommissionText(title = stringResource(id = R.string.sells_above,rangeTitle),fontSize = fontSize, fontWeight = fontWeight, fontFamily = fontFamily)
        CommissionText(title = stringResource(id = R.string.commission,": $commissionTitle"),fontSize = fontSize, fontWeight = fontWeight, fontFamily = fontFamily)
    }
}

@Composable
fun RowScope.CommissionText(
    title: String,
    fontSize: TextUnit = 18.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    fontFamily: FontFamily = tigrinyaFontFamily
) {
    Text(
        text = title,
        fontSize = fontSize,
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        maxLines = 1,
        modifier = Modifier
            .weight(2f)
            .wrapContentWidth(Alignment.CenterHorizontally),
        overflow = TextOverflow.Ellipsis,
        color = colorResource(id = R.color.Detail_Loan_Table_cell_text1),
    )
}