package com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.ProductDropDown
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Commission
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@Composable
fun AddProductScreen(
    farmerName: String,
    navigateToAddCommission: () -> Unit,
    navigateBackTOFarmerDeal: () -> Unit,
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel
) {

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        RegisteredFarmerDetails(
            title = stringResource(id = R.string.registration_details),
            farmerName = farmerName,
            contact = dealCreationViewModel.contactState,
            address = dealCreationViewModel.addressState,
            dateCreated = dealCreationViewModel.dateCreatedState,
            productsWithCommissions = dealCreationViewModel.productsWithCommissions,
            onDismiss = { showDialog = false }
        )
    }

    BackHandler {
        navController.navigateUp()
        dealCreationViewModel.resetProduct()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_product_and_transportation_deal_add),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    dealCreationViewModel.resetProduct()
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
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Centered Text
                Box(
                    modifier = Modifier.weight(1f), // Takes available space
                    contentAlignment = Alignment.Center // Centers the content
                ) {
                    Text(
                        text = stringResource(id = R.string.farmer_name, farmerName),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = tigrinyaFontFamily,
                        textDecoration = TextDecoration.Underline
                    )
                }

                IconButton(
                    onClick = { showDialog = true },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.show_detail),
                        contentDescription = null
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(10.dp))
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    CustomText(title = stringResource(id = R.string.selected_product), fontSize = 22.sp)
                    Spacer(modifier = Modifier.padding(8.dp))
                    ProductDropDown(
                        value = dealCreationViewModel.currentProductState,
                        onValueChanged = { dealCreationViewModel.currentProductState = it },
                        productList = dealCreationViewModel.productNameList,
                        containerColor = Color.Unspecified,
                        textColor = Color.Unspecified,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(vertical = 20.dp)
                    .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(10.dp))
            ) {
                Column {
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(color = colorResource(id = R.color.Loan_screen_background1).copy(0.2f))
                            .padding(8.dp)
                    ) {
                        CustomText(title = stringResource(id = R.string.transportation_details, dealCreationViewModel.currentProductState))
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        dealCreationViewModel.transportList.forEach { transportCategory ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .height(60.dp)
                                    .width(160.dp)
                                    .selectable(
                                        selected = dealCreationViewModel.selectedTransportState == transportCategory,
                                        onClick = { dealCreationViewModel.selectedTransportState = transportCategory }
                                    )
                            ) {
                                RadioButton(
                                    selected = dealCreationViewModel.selectedTransportState == transportCategory,
                                    onClick = { dealCreationViewModel.selectedTransportState = transportCategory },
                                    colors = RadioButtonDefaults.colors(colorResource(id = R.color.Deal_addFarmer_radio_button))
                                )

                                Text(
                                    text = transportCategory,
                                    fontSize = 20.sp,
                                    fontFamily = tigrinyaFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    ) {
                        CustomText(title = stringResource(id = R.string.transportation_cost, ":"), fontSize = 22.sp)
                        Spacer(modifier = Modifier.padding(12.dp))
                        DealOutlinedTextField(
                            value = dealCreationViewModel.transportationCostState,
                            onValueChanged = { dealCreationViewModel.transportationCostState = it }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(10.dp))
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp, horizontal = 16.dp)
                ) {
                    CustomText(title = stringResource(id = R.string.commission_kg_per_gabya), fontSize = 22.sp)
                    Spacer(modifier = Modifier.padding(12.dp))
                    DealOutlinedTextField(
                        value = dealCreationViewModel.kgCommissionState,
                        onValueChanged = { dealCreationViewModel.kgCommissionState = it },
                        imeAction = ImeAction.Done
                    )
                }
            }

            Spacer(modifier = Modifier.padding(10.dp))

            val transportCost = dealCreationViewModel.transportationCostState.toDoubleOrNull()
            val kgCommission = dealCreationViewModel.kgCommissionState.toDoubleOrNull()

            Button(
                onClick = {
                    if (dealCreationViewModel.productNameList.isEmpty()) {
                        dealCreationViewModel.resetProduct()
                        snackBarController.showSnackbar(message = mContext.getString(R.string.empty_product))
                        return@Button
                    }
                    navigateToAddCommission()
                },
                enabled = transportCost != null && transportCost >= 0 && kgCommission != null && kgCommission >= 0 && dealCreationViewModel.currentProductState.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                colors = ButtonDefaults.buttonColors(
                    contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                    containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.add_product),
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.padding(15.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            color = Color.Black,
                            fontSize = 16.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(stringResource(id = R.string.information))
                    }
                    append(stringResource(id = R.string.information_content))
                },
                fontFamily = tigrinyaFontFamily,
            )

            Spacer(modifier = Modifier.padding(45.dp))

            Button(
                onClick = {
                    dealCreationViewModel.insertDeal()
                    navigateBackTOFarmerDeal()
                },
                modifier = Modifier.fillMaxWidth(0.3f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                colors = ButtonDefaults.buttonColors(
                    contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                    containerColor = colorResource(id = R.color.Deal_addFarmer_button_background1)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.finish),
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    color = Color.Black
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegisteredFarmerDetails(
    title: String,
    farmerName: String,
    contact: String,
    address: String,
    dateCreated: LocalDate,
    productsWithCommissions: List<Pair<Product, List<Commission>>>,
    onDismiss: () -> Unit,
) {

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        content = {
            LazyColumn(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(20.dp))
                    .padding(top = 5.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
            ) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = title,
                            textDecoration = TextDecoration.Underline,
                            fontSize = 24.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontStyle = FontStyle.Italic,
                            color = colorResource(id = R.color.Detail_Deal_card_background)
                        )

                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.7f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f),
                                        colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.5f)
                                    )
                                )
                            )
                            .padding(10.dp)
                    ) {

                        val farmerInputList = listOf(
                            stringResource(id = R.string.farmer_name, farmerName),
                            stringResource(id = R.string.address, address),
                            stringResource(id = R.string.contact,contact),
                            stringResource(id = R.string.date_created, dateCreated.toLongDateString()),
                        )

                        farmerInputList.forEach {title ->
                            Text(
                                text = title,
                                fontSize = 20.sp,
                                fontFamily = tigrinyaFontFamily,
                                color = Color.Black.copy(0.8f)
                            )
                        }

                        Spacer(modifier = Modifier.padding(6.dp))

                        if (productsWithCommissions.isEmpty()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Transparent.copy(0.2f))
                                    .padding(10.dp)
                            ) {
                                CustomText(title = stringResource(id = R.string.empty_product_and_transportation_deal_list))
                            }
                        } else {
                            productsWithCommissions.forEach { productWithCommissionsData ->

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            1.dp,
                                            colorResource(id = R.color.Deal_addFarmer_button_border).copy(
                                                0.7f
                                            ),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .background(Color.Transparent.copy(0.2f))
                                        .padding(16.dp)

                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .border(
                                                1.dp,
                                                colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.4f),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .background(Color.Transparent.copy(0.25f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        CustomText(title = stringResource(id = R.string.product_name,productWithCommissionsData.first.productName), fontSize = 19.sp)
                                        CustomText(title = stringResource(id = R.string.transportation_cost,": ${productWithCommissionsData.first.selectedTransportDeal}"), fontSize = 19.sp)
                                        CustomText(title = stringResource(id = R.string.transportation_cost,": ${productWithCommissionsData.first.productTransportation}"), fontSize = 19.sp)
                                        CustomText(title = stringResource(id = R.string.kg_commission,": ${productWithCommissionsData.first.kgCommission}"), fontSize = 19.sp)
                                    }

                                    Spacer(modifier = Modifier.padding(6.dp))

                                    FlowRow(
                                        maxItemsInEachRow = 2,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        productWithCommissionsData.second.forEach { commissionData ->
                                            CommissionContainer(
                                                rangeTitle = commissionData.sellsAbove,
                                                commissionTitle = commissionData.commissionSells,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.W400
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun DealOutlinedTextField(
    value: String,
    onValueChanged: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Next
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.widthIn(130.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),
        colors = TextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedIndicatorColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
            unfocusedIndicatorColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.2f),
            cursorColor = Color.Red,
            focusedContainerColor = Color.LightGray,
            unfocusedContainerColor = Color.LightGray,
        ),
        textStyle = TextStyle(fontSize = 20.sp),
        singleLine = true
    )
}