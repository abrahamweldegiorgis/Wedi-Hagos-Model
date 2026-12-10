package com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.detailLoan

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.DetailLoanTabViewModel
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun LoanListScreen(
    farmerId: Int,
    navController: NavController,
    detailLoanViewModel: DetailLoanTabViewModel
) {

    LaunchedEffect(farmerId) {
        detailLoanViewModel.setCurrentFarmerId(farmerId)
    }

    val farmerWithLoansById by detailLoanViewModel.farmerWithLoans.collectAsStateWithLifecycle()
    val farmerWithLoans = farmerWithLoansById ?: return

    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(loan: Loan) : Boolean {
        return longSelectedIds.contains(loan.loanId)
    }

    fun toggleLongSelection(loan: Loan) {
        if (longSelectedIds.contains(loan.loanId)) longSelectedIds.remove(loan.loanId)
        else longSelectedIds.add(loan.loanId)
    }

    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        detailLoanViewModel.events.collect { event ->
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

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        floatingActionButton = {
            if (longSelectedIds.isEmpty()) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddLoan(farmerId)) },
                    modifier = Modifier
                        .padding(all = 10.dp)
                        .border(
                            1.dp,
                            color = colorResource(id = R.color.Deal_FloatingButton_background),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    containerColor = colorResource(id = R.color.Deal_FloatingButton_text),
                    contentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                    content = { Icon(imageVector = Icons.Default.Add, contentDescription = null) }
                )
            }
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(id = R.string.farmer_name, farmerWithLoans.farmer.farmerName),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = tigrinyaFontFamily,
                    textDecoration = TextDecoration.Underline,
                    color = colorResource(id = R.color.Deal_card_content).copy(0.8f),
                    modifier = Modifier
                        .weight(1f)
                        .wrapContentWidth(Alignment.CenterHorizontally)
                )

                if (longSelectedIds.size >= 2) {
                    Button(
                        onClick = { showDialog = true },
                        modifier = Modifier.weight(0.4f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (farmerWithLoans.loans.size == longSelectedIds.size) stringResource(id = R.string.delete_all_content_loan)
                                else stringResource(id = R.string.delete_selected_loan, longSelectedIds.size),
                                fontSize = 16.sp,
                                fontFamily = tigrinyaFontFamily
                            )
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null
                            )
                        }
                    }
                }
            }
            val contactLabel = farmerWithLoans.farmer.contact.ifEmpty { stringResource(id = R.string.not_found) }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                FarmerTopText(text = stringResource(id = R.string.address, farmerWithLoans.farmer.address),textAlign = TextAlign.Start)
                FarmerTopText(text = stringResource(id = R.string.contact, contactLabel))
                FarmerTopText(text = stringResource(R.string.date_created, farmerWithLoans.farmer.dateCreated.toShortDateString()),textAlign = TextAlign.End)
            }

            if (farmerWithLoans.loans.isEmpty()) {
                EmptyItems(message = stringResource(id = R.string.empty_loan_record_list))
            } else {

                val headerTableTitlesWithWeight = listOf(
                    Pair(stringResource(id = R.string.date_header), 1.5f),
                    Pair(stringResource(id = R.string.taker_name_header), 2f),
                    Pair(stringResource(id = R.string.type_header), 1.5f),
                    Pair(stringResource(id = R.string.quantity_header), 1f),
                    Pair(stringResource(id = R.string.price_header), 1.5f),
                    Pair(stringResource(id = R.string.total_header), 2f),
                    Pair(stringResource(id = R.string.giver_name_header), 1.5f)
                )

                DetailLoanTable(
                    loans = farmerWithLoans.loans,
                    headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                    isSelected = { detailLoanViewModel.isSelected(it) },
                    onRowClicked = { loan ->
                        if (longSelectedIds.isNotEmpty() && !detailLoanViewModel.isSelected(loan)) toggleLongSelection(loan)
                            else detailLoanViewModel.toggleSelection(loan)
                    },
                    onRowLongClicked = { loan ->
                        if (!detailLoanViewModel.isSelected(loan)) toggleLongSelection(loan)
                    },
                    onEditClicked = { loan ->
                        navController.navigate(Screen.EditLoan(loan.loanId))
                    },
                    onDeleteClicked = { loan ->
                        detailLoanViewModel.deleteLoan(loan)
                        longSelectedIds.remove(loan.loanId)
                    },
                    showDelUpdIcon = { loan -> isLongSelected(loan) && longSelectedIds.size == 1},
                    showCheckBox = { loan -> longSelectedIds.size >= 2 && !detailLoanViewModel.isSelected(loan)},
                    isLongSelected = { loan -> isLongSelected(loan) }
                )
            }
        }
    }

    if (showDialog) {
        val selectedLoans = farmerWithLoans.loans.filter { it.loanId in longSelectedIds }
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_multiple_loan,longSelectedIds.size),
            onDismiss = { showDialog = false },
            onConfirm = {
                detailLoanViewModel.deleteMultipleLoans(selectedLoans)
                showDialog = false
                longSelectedIds.clear()
            }
        )
    }
}

@Composable
fun RowScope.FarmerTopText(text: String, textAlign: TextAlign = TextAlign.Center){
    Text(
        text = text,
        fontSize = 20.sp,
        fontFamily = tigrinyaFontFamily,
        fontStyle = FontStyle.Italic,
        textAlign = textAlign,
        color = colorResource(id = R.color.Deal_card_content).copy(0.8f),
        modifier = Modifier.weight(1f)
    )
}