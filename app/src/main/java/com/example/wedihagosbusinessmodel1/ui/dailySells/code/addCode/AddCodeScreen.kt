package com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldL
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.CustomTextField
import com.example.wedihagosbusinessmodel1.components.ExposedDropdownInteractiveOutlinedTf
import com.example.wedihagosbusinessmodel1.components.ProductDropDown
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AddCodeScreen(
    generalTransportedId: Int,
    navController: NavController,
    addCodeViewModel: AddCodeViewModel
) {

    LaunchedEffect(generalTransportedId) {
        addCodeViewModel.setCurrentGeneralTransportedId(generalTransportedId)
    }

    val generalTransportedWithCodes by addCodeViewModel.generalTransportedWithCodes.collectAsStateWithLifecycle()
    val data = generalTransportedWithCodes ?: return

    LaunchedEffect(data.generalTransported.date) {
        addCodeViewModel.setDate(data.generalTransported.date)
    }

    val allFarmerList by addCodeViewModel.allFarmerList.collectAsStateWithLifecycle()
    val isCodeDuplicated by addCodeViewModel.allExistedCodes.collectAsStateWithLifecycle()

    val isCodeExisted = isCodeDuplicated.any {
        (it.farmerName == addCodeViewModel.farmerNameState && it.sharedFarmerName == addCodeViewModel.sharedFarmerNameState
                && it.product == addCodeViewModel.currentProductState) || (it.codeName == addCodeViewModel.codeState)
    }

    val productNameList by remember(data) {
        derivedStateOf {
            data.generalTransported.productWithQuantity.map { it.first }.distinct()
        }
    }

    val farmerList = allFarmerList.filter { it.address == data.generalTransported.address }
    val farmerNameList = farmerList.map { it.farmerName }.sorted().toSet()

    // Update selected farmer when user changes name
    LaunchedEffect(addCodeViewModel.farmerNameState) {
        val farmerId = farmerList.firstOrNull { it.farmerName == addCodeViewModel.farmerNameState }?.farmerId
        addCodeViewModel.setSelectedFarmerId(farmerId)
    }

    val farmerProductList by addCodeViewModel.farmerProductList.collectAsStateWithLifecycle()

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }
    val interactionSource = remember { MutableInteractionSource() }


    LaunchedEffect(Unit) {
        addCodeViewModel.events.collect { event ->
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
        addCodeViewModel.reset()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_add_code_screen),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    addCodeViewModel.reset()
                }
            )
        },
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                CustomText(
                    title = stringResource(id = R.string.date, data.generalTransported.date.toShortDateString()),
                    fontSize = 22.sp
                )
                CustomText(
                    title = stringResource(id = R.string.code, data.generalTransported.code),
                    fontSize = 22.sp
                )
            }

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.shared_farmer_name_header),
                value = addCodeViewModel.sharedFarmerNameState,
                onValueChanged = { addCodeViewModel.sharedFarmerNameState = it },
                leadingIcon = Icons.Outlined.Person
            )

            ExposedDropdownInteractiveOutlinedTf(
                value = addCodeViewModel.farmerNameState,
                onValueChanged = { addCodeViewModel.farmerNameState = it },
                list = farmerNameList,
                interactionSource = interactionSource,
                label = stringResource(id = R.string.farmer_name_header),
                leadingIcon = Icons.Filled.Person
            )

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.code_header),
                value = addCodeViewModel.codeState,
                onValueChanged = { addCodeViewModel.codeState = it },
                leadingIcon = Icons.Rounded.QrCode
            )

            Spacer(modifier = Modifier.padding(8.dp))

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
                    .padding(10.dp),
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
                        value = addCodeViewModel.currentProductState,
                        onValueChanged = { addCodeViewModel.currentProductState = it },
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
                        value = addCodeViewModel.quantityState,
                        onValueChanged = { newQty ->
                            addCodeViewModel.quantityState = newQty.filter { it.isDigit() }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.padding(12.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val retry = stringResource(id = R.string.retry)

                val quantity = addCodeViewModel.quantityState.toIntOrNull() ?: 0

                Button(
                    onClick = {
                        if (addCodeViewModel.farmerNameState !in farmerNameList) {
                            snackBarController.showSnackbar(message = mContext.getString(R.string.invalid_farmer_name), actionLabel = retry)
                            return@Button
                        }
                        if (addCodeViewModel.currentProductState !in farmerProductList) {
                            snackBarController.showSnackbar(message = mContext.getString(R.string.check_product_existence), actionLabel = retry)
                            return@Button
                        }
                        if (isCodeExisted) {
                            snackBarController.showSnackbar(message = mContext.getString(R.string.conflict_code), actionLabel = retry)
                            return@Button
                        }

                        val newCode = Code(
                            sharedFarmerName = addCodeViewModel.sharedFarmerNameState,
                            farmerName = addCodeViewModel.farmerNameState,
                            codeName = addCodeViewModel.codeState,
                            product = addCodeViewModel.currentProductState,
                            quantity = quantity,
                            generalTransportedIdFk = generalTransportedId,
                        )

                        addCodeViewModel.addCodeAndNormalizeFarmerPayments(newCode, data.generalTransported.date)

                        navController.navigateUp()
                        addCodeViewModel.reset()
                    },
                    enabled = addCodeViewModel.sharedFarmerNameState.isNotEmpty() && addCodeViewModel.farmerNameState.isNotEmpty() &&
                            addCodeViewModel.codeState.isNotEmpty() && addCodeViewModel.currentProductState.isNotEmpty() && quantity > 0,
                    modifier = Modifier.fillMaxWidth(0.6f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(id = R.color.Deal_addFarmer_button_background),
                        contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background)
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.add_code),
                        fontSize = 20.sp,
                        fontFamily = tigrinyaFontFamily,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

