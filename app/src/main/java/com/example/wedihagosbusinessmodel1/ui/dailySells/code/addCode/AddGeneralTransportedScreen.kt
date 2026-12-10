package com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomBasicTextFields
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.CustomTextField
import com.example.wedihagosbusinessmodel1.components.ExposedDropdownInteractiveOutlinedTf
import com.example.wedihagosbusinessmodel1.components.ProductDropDown
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddGeneralTransportedScreen(
    dateString: String,
    navController: NavController,
    addGeneralTransportedViewModel: AddGeneralTransportedViewModel
) {
    val addressList by addGeneralTransportedViewModel.addressList.collectAsStateWithLifecycle()

    val date = LocalDate.parse(dateString)

    // State for autocomplete suggestions
    val interactionSource = remember { MutableInteractionSource() }

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    BackHandler {
        navController.navigateUp()
        addGeneralTransportedViewModel.reset()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_add_general_transported_screen),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    addGeneralTransportedViewModel.reset()
                },
                actions = {
                    TopBarIcon(
                        icon = Icons.Rounded.Done,
                        onClick = {
                            addGeneralTransportedViewModel.apply {
                                if (addressState.isEmpty() || codeState.isEmpty() || driverNameState.isEmpty() || carTypeState.isEmpty() || productWithQuantityList.isEmpty()) {
                                    snackBarController.showSnackbar(message = mContext.getString(R.string.empty_field_message), actionLabel = "Close")
                                    return@TopBarIcon
                                }
                                if (addressState !in addressList) {
                                    snackBarController.showSnackbar(message = mContext.getString(R.string.invalid_address), actionLabel = "Close")
                                    return@TopBarIcon
                                }
                                addGeneralTransported(
                                    GeneralTransported(
                                        address = addressState,
                                        code = codeState,
                                        driver = driverNameState,
                                        carType = carTypeState,
                                        date = date,
                                        productWithQuantity = productWithQuantityList.toList(),
                                        totalQuantity = productWithQuantityList.sumOf { it.second }
                                    )
                                )
                                reset()
                                navController.navigateUp()
                            }
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        addGeneralTransportedViewModel.apply {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 26.dp, vertical = 10.dp)

            ) {
                CustomText(title = stringResource(id = R.string.date, date.toLongDateString()), fontSize = 24.sp)
                Spacer(modifier = Modifier.padding(10.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(2f)
                            .padding(horizontal = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CustomText(title = stringResource(id = R.string.address, ""))
                            ExposedDropdownInteractiveOutlinedTf(
                                value = addressState,
                                onValueChanged = { addressState = it },
                                list = addressList,
                                interactionSource = interactionSource,
                                leadingIcon = Icons.Filled.Place,
                            )
                        }
                        Spacer(modifier = Modifier.padding(10.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CustomText(title = stringResource(id = R.string.code, ""))
                            CustomBasicTextFields(
                                value = codeState,
                                onValueChanged = { codeState = it }
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(2f)
                            .padding(horizontal = 10.dp)
                    ) {
                        Spacer(modifier = Modifier.padding(8.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CustomText(title = stringResource(id = R.string.driver_name, ""))
                            CustomBasicTextFields(
                                value = driverNameState,
                                onValueChanged = { driverNameState = it }
                            )
                        }
                        Spacer(modifier = Modifier.padding(16.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CustomText(title = stringResource(id = R.string.car_type, ""))
                            CustomBasicTextFields(
                                value = carTypeState,
                                onValueChanged = { carTypeState = it }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.padding(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    colorResource(id = R.color.Add_Loan_Date_Picker_Date),
                                    colorResource(id = R.color.Detail_Loan_Table_Row_Selected1),
                                    colorResource(id = R.color.Add_Loan_Date_Picker_Date1)
                                )
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(2f)
                            .padding(horizontal = 16.dp)
                    ) {
                        CustomText(title = stringResource(id = R.string.selected_product))
                        Spacer(modifier = Modifier.padding(4.dp))
                        ProductDropDown(
                            value = currentProductState,
                            onValueChanged = { currentProductState = it },
                            productList = productNameList
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1.5f)
                            .padding(horizontal = 16.dp)
                    ) {
                        CustomText(title = stringResource(id = R.string.quantity, ""))
                        CustomTextField(
                            value = quantityState,
                            onValueChanged = { newQty ->
                                quantityState = newQty.filter { it.isDigit() }
                            }
                        )
                    }

                    val quantity = quantityState.toIntOrNull()

                    Button(
                        onClick = {
                            if (currentProductState.isNotEmpty() && quantity != null && quantity > 0) {
                                productWithQuantityList.add(currentProductState to quantity)

                                productNameList.remove(currentProductState)
                                currentProductState = ""
                                quantityState = ""
                            } else {
                                val msg = if(currentProductState.isEmpty()) R.string.select_product else  R.string.enter_quantity
                                snackBarController.showSnackbar(mContext.getString(msg))
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            color = colorResource(id = R.color.Deal_addFarmer_button_border)
                        ),
                        colors = ButtonDefaults.buttonColors(
                            contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                            containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.add),
                            fontSize = 22.sp,
                            fontFamily = tigrinyaFontFamily
                        )
                    }
                }
                Spacer(modifier = Modifier.padding(16.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    CustomText(
                        title = stringResource(id = R.string.product_list_title),
                        fontSize = 23.sp,
                        textDecoration = TextDecoration.Underline
                    )
                }

                Spacer(modifier = Modifier.padding(8.dp))

                if (productWithQuantityList.isNotEmpty()) {
                    FlowRow(
                        maxItemsInEachRow = 2,
                        verticalArrangement = Arrangement.Center
                    ) {
                        productWithQuantityList.forEach { pair ->
                            ProductQuantityContainer(pair)
                        }
                    }
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(color = Color.LightGray)
                            .padding(10.dp)
                    ) {
                        CustomText(
                            title = stringResource(id = R.string.empty_product_and_transportation_deal_list),
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductQuantityContainer(pair: Pair<String, Int>) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth(0.45f)
            .border(0.7.dp, Color.Black.copy(0.27f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        CustomProdQtyGtText( title = pair.first)
        CustomProdQtyGtText( title = pair.second.toString())

    }
}

@Composable
fun RowScope.CustomProdQtyGtText(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontFamily = tigrinyaFontFamily,
        fontWeight = FontWeight.Normal,
        maxLines = 1,
        modifier = modifier
            .weight(2f)
            .wrapContentWidth(Alignment.CenterHorizontally),
        overflow = TextOverflow.Ellipsis,
        color = colorResource(id = R.color.Detail_Loan_Table_cell_text1),
    )
}


@Preview
@Composable
private fun AddGeneralTransportedPreview() {
    WediHagosBusinessModel1Theme {
        AddGeneralTransportedScreen(
            navController = NavController(LocalContext.current),
            addGeneralTransportedViewModel = AddGeneralTransportedViewModel(),
            dateString = LocalDate.now().toString()
        )
    }
}