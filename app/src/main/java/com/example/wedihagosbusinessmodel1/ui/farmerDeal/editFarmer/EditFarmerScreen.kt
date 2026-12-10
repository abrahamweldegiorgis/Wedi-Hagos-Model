package com.example.wedihagosbusinessmodel1.ui.farmerDeal.editFarmer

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomDatePicker
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldL
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealCreationViewModel
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun EditFarmerScreen(
    farmerId: Int,
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel,
) {

    val getFarmerById by dealCreationViewModel.getFarmerWithProductsById(farmerId).collectAsStateWithLifecycle(initialValue = null)
    val farmer = getFarmerById?.farmer ?: return

    var farmerNameToUpdate by rememberSaveable { mutableStateOf(farmer.farmerName) }
    var contactToUpdate by rememberSaveable { mutableStateOf(farmer.contact) }
    var addressToUpdate by rememberSaveable { mutableStateOf(farmer.address) }
    var dateCreatedToUpdate by rememberSaveable { mutableStateOf(farmer.dateCreated) }


    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    BackHandler{ navController.navigateUp() }

    CustomDatePicker(
        showDatePicker = dealCreationViewModel.showDatePicker,
        startDate = dateCreatedToUpdate,
        onDoneClick = {
            dateCreatedToUpdate = it
            dealCreationViewModel.showDatePicker = false
        },
        onDismiss = { dealCreationViewModel.showDatePicker = false }
    )

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_farmer_deal_update),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = { navController.navigateUp() }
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
                                colorResource(id = R.color.Add_Loan_Date_Picker_background),
                                colorResource(id = R.color.Add_Loan_Date_Picker_background1)
                            )
                        )
                    )
                    .padding(10.dp)
            ) {

                Text(
                    text = dateCreatedToUpdate.toLongDateString(),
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
                value = farmerNameToUpdate,
                onValueChanged = { farmerNameToUpdate = it },
                leadingIcon = Icons.Outlined.Person
            )

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.contact_header),
                value = contactToUpdate,
                onValueChanged = { contactToUpdate = it },
                leadingIcon = Icons.Filled.Contacts,
                keyboardType = KeyboardType.Number
            )

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.address_header),
                value = addressToUpdate,
                onValueChanged = { addressToUpdate = it },
                leadingIcon = Icons.Filled.Place,
                imeAction = ImeAction.Done
            )

            Spacer(modifier = Modifier.padding(12.dp))

            val isChanged = farmer.farmerName != farmerNameToUpdate || farmer.contact != contactToUpdate || farmer.address != addressToUpdate || farmer.dateCreated != dateCreatedToUpdate

            Button(
                onClick = {
                    if (dealCreationViewModel.isFarmerExistsEdit(farmerNameToUpdate, addressToUpdate, farmer.farmerId)) {
                        snackBarController.showSnackbar(message = mContext.getString(R.string.farmer_already_exists))
                        return@Button
                    }

                    dealCreationViewModel.updateFarmer(
                        Farmer(
                            farmerId = farmer.farmerId,
                            farmerName = farmerNameToUpdate.trimEnd(),
                            contact = contactToUpdate,
                            address = addressToUpdate.trimEnd(),
                            dateCreated = dateCreatedToUpdate
                        )
                    )

                    Toast.makeText(mContext, R.string.farmer_updated_successfully, Toast.LENGTH_SHORT).show()
                    navController.navigateUp()
                },
                enabled = isChanged && farmerNameToUpdate.isNotEmpty() && addressToUpdate.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                colors = ButtonDefaults.buttonColors(
                    contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                    containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.update_farmer),
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    color = Color.Black
                )
            }
        }
    }
}