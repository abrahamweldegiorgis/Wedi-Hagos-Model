package com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomDatePicker
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldL
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun AddFarmerScreen(
    navigateToAddProduct: () -> Unit,
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel
) {

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    BackHandler{
        navController.navigateUp()
        dealCreationViewModel.clearDraft()
        dealCreationViewModel.resetProductList()
    }

    CustomDatePicker(
        showDatePicker = dealCreationViewModel.showDatePicker,
        onDoneClick = {
            dealCreationViewModel.dateCreatedState = it
            dealCreationViewModel.showDatePicker = false
        },
        onDismiss = { dealCreationViewModel.showDatePicker = false }
    )


    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_farmer_deal_add),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    dealCreationViewModel.clearDraft()
                    dealCreationViewModel.resetProductList()
                }
            )
        }
    ) { innerPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = { dealCreationViewModel.showDatePicker = true })
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color.Black)
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(
                                colorResource(id = R.color.Add_Loan_Date_Picker_background1).copy(0.9f),
                                colorResource(id = R.color.Add_Loan_Date_Picker_background).copy(0.9f)
                            )
                        )
                    )
                    .padding(10.dp)
            ) {
                Text(
                    text = dealCreationViewModel.dateCreatedState.toLongDateString(),
                    fontSize = 22.sp,
                    color = Color.Black,
                    fontFamily = tigrinyaFontFamily,
                    modifier = Modifier.padding(10.dp)
                )

                IconButton(onClick = { dealCreationViewModel.showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null
                    )
                }
            }

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.farmer_name_header),
                value = dealCreationViewModel.farmerNameState,
                onValueChanged = { dealCreationViewModel.farmerNameState = it },
                leadingIcon = Icons.Outlined.Person
            )

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.contact_header),
                value = dealCreationViewModel.contactState,
                onValueChanged = { dealCreationViewModel.contactState = it },
                leadingIcon = Icons.Filled.Contacts,
                keyboardType = KeyboardType.Number
            )

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.address_header),
                value = dealCreationViewModel.addressState,
                onValueChanged = { dealCreationViewModel.addressState = it },
                leadingIcon = Icons.Filled.Place,
                imeAction = ImeAction.Done
            )

            Spacer(modifier = Modifier.padding(12.dp))

            Button(
                onClick = {
                    if (dealCreationViewModel.isFarmerExists(dealCreationViewModel.farmerNameState, dealCreationViewModel.addressState)) {
                        snackBarController.showSnackbar(message = mContext.getString(R.string.farmer_already_exists))
                        return@Button
                    }
                    Toast.makeText(mContext, R.string.farmer_added_successfully, Toast.LENGTH_SHORT).show()
                    navigateToAddProduct()
                },
                enabled = dealCreationViewModel.farmerNameState.isNotEmpty() && dealCreationViewModel.addressState.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                colors = ButtonDefaults.buttonColors(
                    contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                    containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.add_farmer),
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    color = Color.Black
                )
            }
        }
    }
}
