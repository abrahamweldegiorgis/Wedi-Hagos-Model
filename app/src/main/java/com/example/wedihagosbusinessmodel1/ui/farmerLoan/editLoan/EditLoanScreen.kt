package com.example.wedihagosbusinessmodel1.ui.farmerLoan.editLoan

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
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Numbers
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
import com.example.wedihagosbusinessmodel1.ImportantObjects.roundTo2Decimals
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomDatePicker
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldL
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.addLoan.AddLoanViewModel
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun EditLoanScreen(
    loanId: Int,
    navController: NavController,
    addLoanViewModel: AddLoanViewModel
) {
    val getLoanById by addLoanViewModel.getLoanById(loanId).collectAsStateWithLifecycle(initialValue = null)
    val loan = getLoanById ?: return

    val cashString = stringResource(id = R.string.cash)

    var dateToUpdate by rememberSaveable{ mutableStateOf(loan.date) }
    var takerToUpdate by rememberSaveable { mutableStateOf(loan.taker)}
    var typeToUpdate by rememberSaveable { mutableStateOf(loan.type)  }
    var quantityToUpdate by rememberSaveable { mutableStateOf(loan.quantity.toString())  }
    var priceToUpdate by rememberSaveable { mutableStateOf(if (loan.type.contains(cashString,ignoreCase = true)) "" else loan.price.toString())  }
    var giverToUpdate by rememberSaveable { mutableStateOf(loan.giver)  }

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    CustomDatePicker(
        showDatePicker = addLoanViewModel.showDatePicker,
        startDate = loan.date,
        onDoneClick = {
            dateToUpdate = it
            addLoanViewModel.showDatePicker = false
        },
        onDismiss = { addLoanViewModel.showDatePicker = false }
    )

    BackHandler { navController.navigateUp() }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_loan_update),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = { navController.navigateUp() }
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
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = { addLoanViewModel.showDatePicker = true })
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
                    text = dateToUpdate.toLongDateString(),
                    fontSize = 22.sp,
                    color = Color.Black,
                    fontFamily = tigrinyaFontFamily,
                    modifier = Modifier.padding(10.dp)
                )

                IconButton(onClick = { addLoanViewModel.showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null
                    )
                }
            }

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.taker_name_header),
                value = takerToUpdate,
                onValueChanged = { takerToUpdate = it },
                leadingIcon = Icons.Outlined.Person
            )

            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.type_header),
                value = typeToUpdate,
                onValueChanged = { typeToUpdate = it },
                leadingIcon = Icons.AutoMirrored.Rounded.Label
            )

            CustomOutlinedTextFieldL(
                label = if (typeToUpdate.contains(cashString, ignoreCase = true)) stringResource(id = R.string.amount_header)
                else stringResource(id = R.string.quantity_header),
                value = quantityToUpdate,
                onValueChanged = { quantityToUpdate = it },
                leadingIcon = Icons.Rounded.Numbers,
                keyboardType = KeyboardType.Number
            )

            if (!typeToUpdate.contains(cashString, ignoreCase = true)) {
                CustomOutlinedTextFieldL(
                    label = stringResource(id = R.string.price_header),
                    value = priceToUpdate,
                    onValueChanged = { priceToUpdate = it },
                    leadingIcon = Icons.Rounded.MonetizationOn,
                    keyboardType = KeyboardType.Number
                )
            } else {
                priceToUpdate = ""
            }


            CustomOutlinedTextFieldL(
                label = stringResource(id = R.string.giver_name_header),
                value = giverToUpdate,
                onValueChanged = { giverToUpdate = it },
                leadingIcon = Icons.Outlined.Person,
                imeAction = ImeAction.Done
            )

            Spacer(modifier = Modifier.padding(12.dp))

            val priceValue = if (typeToUpdate.contains(cashString, ignoreCase = true)) "1.0" else priceToUpdate

            val isChanged = loan.date != dateToUpdate || loan.taker != takerToUpdate || loan.type != typeToUpdate || loan.quantity.toString() != quantityToUpdate ||
                     loan.price.toString() != priceValue || loan.giver != giverToUpdate

            Button(
                onClick = {

                    val quantity = quantityToUpdate.toDoubleOrNull() ?: 0.0
                    val price =
                        if (!typeToUpdate.contains(cashString, ignoreCase = true)) {
                            priceToUpdate.toDoubleOrNull() ?: 0.0
                        } else 1.0

                    val updatedLoan = Loan(
                        loanId = loan.loanId,
                        date = dateToUpdate,
                        taker = takerToUpdate,
                        type = typeToUpdate,
                        quantity = quantity.roundTo2Decimals(),
                        price = price.roundTo2Decimals(),
                        total = (quantity * price).roundTo2Decimals(),
                        giver = giverToUpdate,
                        farmerIdLoanFk = loan.farmerIdLoanFk
                    )

                    addLoanViewModel.updateLoan(updatedLoan)

                    snackBarController.showSnackbar(message = mContext.getString(R.string.loan_updated_successfully))
                    navController.navigateUp()
                },
                enabled = isChanged && takerToUpdate.isNotEmpty() && typeToUpdate.isNotEmpty() && quantityToUpdate.isNotEmpty() &&
                        (if (typeToUpdate.contains(cashString, ignoreCase = true)) priceToUpdate.isEmpty() else priceToUpdate.isNotEmpty()) && giverToUpdate.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(0.65f).padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                colors = ButtonDefaults.buttonColors(
                    contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                    containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.update_loan),
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    color = Color.Black
                )
            }
        }
    }
}