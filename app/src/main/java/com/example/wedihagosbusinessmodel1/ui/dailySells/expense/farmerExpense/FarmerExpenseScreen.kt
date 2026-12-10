package com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.ImportantObjects.roundTo2Decimals
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldL
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.DeleteAllButton
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.ExposedDropdownInteractiveOutlinedTf
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.AuthenticationState
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@Composable
fun FarmerExpenseScreen(
    date: LocalDate,
    farmerExpensesViewModel: FarmerExpensesViewModel,
    promptManager: BiometricPromptManager,
    authenticationState: AuthenticationState,
    onAuthenticationSuccess: () -> Unit = {}
) {
    LaunchedEffect(date) {
        farmerExpensesViewModel.setDate(date)
    }

    val farmerExpenses by farmerExpensesViewModel.farmerExpenseForDate.collectAsStateWithLifecycle()

    val addressList by farmerExpensesViewModel.addressList.collectAsStateWithLifecycle()
    val farmerList by farmerExpensesViewModel.farmerList.collectAsStateWithLifecycle()

    // filter farmerName
    val farmerNameAddList by remember(farmerList, farmerExpensesViewModel.addressState) {
        derivedStateOf { farmerList.filter { it.address == farmerExpensesViewModel.addressState }.map { it.farmerName }.toSet() }
    }

    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(farmerExpense: FarmerExpense): Boolean {
        return longSelectedIds.contains(farmerExpense.farmerExpenseId)
    }

    fun toggleLongSelection(farmerExpense: FarmerExpense) {
        if (longSelectedIds.contains(farmerExpense.farmerExpenseId)) longSelectedIds.remove(farmerExpense.farmerExpenseId)
         else longSelectedIds.add(farmerExpense.farmerExpenseId)
    }

    LaunchedEffect(authenticationState) {
        if (authenticationState == AuthenticationState.Locked) longSelectedIds.clear()
    }

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    var editingFarmerExpense by remember { mutableStateOf<FarmerExpense?>(null) }
    var takerNameToUpdate by rememberSaveable { mutableStateOf("") }
    var typeToUpdate by rememberSaveable { mutableStateOf("") }
    var quantityToUpdate by rememberSaveable { mutableStateOf("") }
    var priceToUpdate by rememberSaveable { mutableStateOf("") }
    var giverNameToUpdate by rememberSaveable { mutableStateOf("") }
    var addressToUpdate by rememberSaveable { mutableStateOf("") }
    var farmerNameToUpdate by rememberSaveable { mutableStateOf("") }

    val farmerNameUpdateList by remember(farmerList, addressToUpdate) {
        derivedStateOf { farmerList.filter { it.address == addressToUpdate }.map { it.farmerName }.toSet() }
    }


    var showAddFExpenseDialog by remember { mutableStateOf(false) }
    val cashString = stringResource(id = R.string.cash)

    if (showAddFExpenseDialog) {
        AddEditFarmerExpenseDialog(
            takerNameValue = farmerExpensesViewModel.takerNameState,
            onTakerNameChange = { farmerExpensesViewModel.takerNameState = it },
            typeValue = farmerExpensesViewModel.typeState,
            onTypeChange = { farmerExpensesViewModel.typeState = it },
            quantityValue = farmerExpensesViewModel.quantityState,
            onQuantityChange = { farmerExpensesViewModel.quantityState = it },
            priceValue = farmerExpensesViewModel.priceState,
            onPriceChange = { farmerExpensesViewModel.priceState = it },
            giverNameValue = farmerExpensesViewModel.giverNameState,
            onGiverNameChange = { farmerExpensesViewModel.giverNameState = it },
            addressValue = farmerExpensesViewModel.addressState,
            onAddressChange = { farmerExpensesViewModel.addressState = it },
            farmerNameValue = farmerExpensesViewModel.farmerNameState,
            onFarmerNameChange = { farmerExpensesViewModel.farmerNameState = it },
            addressList = addressList,
            farmerNameList = farmerNameAddList,
            onDismiss = {
                showAddFExpenseDialog = false
                farmerExpensesViewModel.reset()
            },
            onConfirm = {
                if (farmerExpensesViewModel.farmerNameState !in farmerNameAddList) {
                    snackBarController.showSnackbar(mContext.getString(R.string.invalid_farmer_name), "Retry")
                    return@AddEditFarmerExpenseDialog
                }

                val quantity = farmerExpensesViewModel.quantityState.toDoubleOrNull() ?: 0.0
                val price =
                    if (!farmerExpensesViewModel.typeState.contains(cashString, ignoreCase = true)) {
                        farmerExpensesViewModel.priceState.toDoubleOrNull() ?: 0.0
                    } else 1.0

                val newExpense = FarmerExpense(
                    takerName = farmerExpensesViewModel.takerNameState,
                    type = farmerExpensesViewModel.typeState,
                    quantity = quantity.roundTo2Decimals(),
                    price = price.roundTo2Decimals(),
                    total = (quantity * price).roundTo2Decimals(),
                    giverName = farmerExpensesViewModel.giverNameState,
                    date = date,
                    address = farmerExpensesViewModel.addressState,
                    farmerName = farmerExpensesViewModel.farmerNameState
                )

                farmerExpensesViewModel.insertFarmerExpenseAndLoan(newExpense)

                farmerExpensesViewModel.reset()
                showAddFExpenseDialog = false

            },
            buttonEnabled = farmerExpensesViewModel.takerNameState.isNotEmpty() && farmerExpensesViewModel.typeState.isNotEmpty() && farmerExpensesViewModel.quantityState.isNotEmpty() &&
                    (if (farmerExpensesViewModel.typeState.contains(cashString, ignoreCase = true)) farmerExpensesViewModel.priceState.isEmpty() else farmerExpensesViewModel.priceState.isNotEmpty()) &&
                    farmerExpensesViewModel.giverNameState.isNotEmpty() && farmerExpensesViewModel.addressState.isNotEmpty() && farmerExpensesViewModel.farmerNameState.isNotEmpty(),
            buttonName = stringResource(id = R.string.add)
        )
    }

    var showDialogDeleteMultiple by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        farmerExpensesViewModel.events.collect { event ->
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
                    onClick = { showAddFExpenseDialog = true },
                    modifier = Modifier
                        .padding(all = 10.dp)
                        .border(1.dp, color = colorResource(id = R.color.Deal_FloatingButton_background), shape = RoundedCornerShape(16.dp)),
                    containerColor = colorResource(id = R.color.Deal_FloatingButton_text).copy(0.75f),
                    contentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp),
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
                .padding(top = 8.dp, end = 8.dp)
        ) {
            if (farmerExpenses.isEmpty()) {
                EmptyItems(
                    message = stringResource(id = R.string.empty_farmer_expense_list),
                    fontSize = 18.sp
                )
            } else {

                if (longSelectedIds.size >= 2) {
                    DeleteAllButton(
                        title = if (longSelectedIds.size == farmerExpenses.size) stringResource(id = R.string.delete_all_content_farmer_expense)
                        else stringResource(id = R.string.delete_selected_farmer_expense, longSelectedIds.size),
                        onClick = { showDialogDeleteMultiple = true }
                    )
                }

                val headerTableTitlesWithWeight = listOf(
                    Pair(stringResource(id = R.string.taker_name_header), 2f),
                    Pair(stringResource(id = R.string.type_header), 2f),
                    Pair(stringResource(id = R.string.quantity_header), 2f),
                    Pair(stringResource(id = R.string.price_header), 2f),
                    Pair(stringResource(id = R.string.total_header), 2f),
                    Pair(stringResource(id = R.string.giver_name_header), 2f),
                    Pair("ℹ\uFE0F", 0.6f)
                )

                FarmerExpensesTable(
                    farmerExpenses = farmerExpenses,
                    headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                    isSelected = { farmerExpensesViewModel.isSelected(it) },
                    onRowClicked = { farmerExpense ->
                        if (longSelectedIds.isNotEmpty() && !farmerExpensesViewModel.isSelected(farmerExpense)) toggleLongSelection(farmerExpense)
                        else farmerExpensesViewModel.toggleSelection(farmerExpense)
                    },
                    onRowLongClicked = { farmerExpense ->
                        if (!farmerExpensesViewModel.isSelected(farmerExpense) && authenticationState == AuthenticationState.Unlocked) toggleLongSelection(farmerExpense)
                        else if (!farmerExpensesViewModel.isSelected(farmerExpense))
                            requireBiometricAuth(
                                promptManager = promptManager,
                                onUnlock = {
                                    toggleLongSelection(farmerExpense)
                                    onAuthenticationSuccess()
                                }
                            )
                    },
                    onEditClicked = { farmerExpenses ->
                        editingFarmerExpense = farmerExpenses
                        takerNameToUpdate = farmerExpenses.takerName
                        typeToUpdate = farmerExpenses.type
                        quantityToUpdate = farmerExpenses.quantity.toString()
                        priceToUpdate = if (farmerExpenses.type.contains(cashString, ignoreCase = true)) "" else farmerExpenses.price.toString()
                        giverNameToUpdate = farmerExpenses.giverName
                        addressToUpdate = farmerExpenses.address
                        farmerNameToUpdate = farmerExpenses.farmerName
                    },
                    onDeleteClicked = { farmerExpense ->
                        farmerExpensesViewModel.deleteFarmerExpenseWithLoan(farmerExpense)
                        longSelectedIds.remove(farmerExpense.farmerExpenseId)
                    },
                    showDelUpdIcon = { farmerExpense -> isLongSelected(farmerExpense) && longSelectedIds.size == 1},
                    showCheckBox = { farmerExpense -> longSelectedIds.size >= 2 && !farmerExpensesViewModel.isSelected(farmerExpense)},
                    isLongSelected = { farmerExpense -> isLongSelected(farmerExpense) }
                )
            }
        }
    }

    if (showDialogDeleteMultiple) {
        val selectedFarmerExpenses = farmerExpenses.filter { it.farmerExpenseId in longSelectedIds }
        CustomAlertDialog(
           content = stringResource(id = R.string.delete_content_multiple_farmer_expense,longSelectedIds.size),
            onDismiss = { showDialogDeleteMultiple = false },
            onConfirm = {
                farmerExpensesViewModel.deleteMultiFarmerExpenseWithLoans(selectedFarmerExpenses)
                showDialogDeleteMultiple = false
                longSelectedIds.clear()
            }
        )
    }

    if (editingFarmerExpense != null) {
        val farmerExpense = editingFarmerExpense!!

        val priceValue = if (typeToUpdate.contains(cashString, ignoreCase = true)) "1.0" else priceToUpdate
        val isChanged = farmerExpense.takerName != takerNameToUpdate || farmerExpense.type != typeToUpdate || farmerExpense.quantity.toString() != quantityToUpdate ||
                farmerExpense.price.toString() != priceValue || farmerExpense.giverName != giverNameToUpdate || farmerExpense.address != addressToUpdate || farmerExpense.farmerName != farmerNameToUpdate

        AddEditFarmerExpenseDialog(
            takerNameValue = takerNameToUpdate,
            onTakerNameChange = { takerNameToUpdate = it },
            typeValue = typeToUpdate,
            onTypeChange = { typeToUpdate = it },
            quantityValue = quantityToUpdate,
            onQuantityChange = { quantityToUpdate = it },
            priceValue = priceToUpdate,
            onPriceChange = { priceToUpdate = it },
            giverNameValue = giverNameToUpdate,
            onGiverNameChange = { giverNameToUpdate = it },
            addressValue = addressToUpdate,
            onAddressChange = { addressToUpdate = it },
            farmerNameValue = farmerNameToUpdate,
            onFarmerNameChange = { farmerNameToUpdate = it },
            addressList = addressList,
            farmerNameList = farmerNameUpdateList,
            onDismiss = { editingFarmerExpense = null },
            onConfirm = {
                if (farmerNameToUpdate !in farmerNameUpdateList) {
                    snackBarController.showSnackbar(message = mContext.getString(R.string.invalid_farmer_name))
                    return@AddEditFarmerExpenseDialog
                }

                val quantity = quantityToUpdate.toDoubleOrNull() ?: 0.0
                val price =
                    if (!typeToUpdate.contains(cashString, ignoreCase = true)) {
                        priceToUpdate.toDoubleOrNull() ?: 0.0
                    } else 1.0

                val updatedFarmerExpense = FarmerExpense(
                    farmerExpenseId = farmerExpense.farmerExpenseId,
                    date = farmerExpense.date,
                    takerName = takerNameToUpdate,
                    type = typeToUpdate,
                    quantity = quantity.roundTo2Decimals(),
                    price = price.roundTo2Decimals(),
                    total = (quantity * price).roundTo2Decimals(),
                    giverName = giverNameToUpdate,
                    address = addressToUpdate,
                    farmerName = farmerNameToUpdate
                )

                farmerExpensesViewModel.updateFarmerExpense(updatedFarmerExpense,  farmerExpense)

                editingFarmerExpense = null
                longSelectedIds.clear()

            },
            buttonEnabled = isChanged && takerNameToUpdate.isNotEmpty() && typeToUpdate.isNotEmpty() && quantityToUpdate.isNotEmpty() &&
                    (if (typeToUpdate.contains(cashString, ignoreCase = true)) priceToUpdate.isEmpty() else priceToUpdate.isNotEmpty()) &&
                    giverNameToUpdate.isNotEmpty() && addressToUpdate.isNotEmpty() && farmerNameToUpdate.isNotEmpty(),
            buttonName = stringResource(id = R.string.update)
        )
    }
}


@Composable
fun AddEditFarmerExpenseDialog(
    takerNameValue: String,
    onTakerNameChange: (String) -> Unit,
    typeValue: String,
    onTypeChange: (String) -> Unit,
    quantityValue: String,
    onQuantityChange: (String) -> Unit,
    priceValue: String,
    onPriceChange: (String) -> Unit,
    giverNameValue: String,
    onGiverNameChange: (String) -> Unit,
    addressValue: String,
    onAddressChange: (String) -> Unit,
    farmerNameValue: String,
    onFarmerNameChange: (String) -> Unit,
    addressList: Set<String>,
    farmerNameList: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    buttonEnabled: Boolean,
    buttonName: String
) {

    val interactionSource = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        content = {
            Column(
                modifier = Modifier
                    .padding(vertical = 12.dp, horizontal = 40.dp)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(20.dp))
                    .padding(top = 5.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(id = R.string.farmer_expense_details),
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
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colorResource(id = R.color.white))
                        .padding(10.dp)
                ) {
                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.taker_name_header),
                        value = takerNameValue,
                        onValueChanged = onTakerNameChange,
                        leadingIcon = Icons.Outlined.Person
                    )
                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.type_header),
                        value = typeValue,
                        onValueChanged = onTypeChange,
                        leadingIcon = Icons.AutoMirrored.Rounded.Label
                    )
                    CustomOutlinedTextFieldL(
                        label = if (typeValue.contains(stringResource(id = R.string.cash), ignoreCase = true)) stringResource(id = R.string.amount_header)
                        else stringResource(id = R.string.quantity_header),
                        value = quantityValue,
                        onValueChanged = onQuantityChange,
                        leadingIcon = Icons.Rounded.Numbers,
                        keyboardType = KeyboardType.Number
                    )
                    if (!typeValue.contains(stringResource(id = R.string.cash), ignoreCase = true)) {
                        CustomOutlinedTextFieldL(
                            label = stringResource(id = R.string.price_header),
                            value = priceValue,
                            onValueChanged = onPriceChange,
                            leadingIcon = Icons.Rounded.MonetizationOn,
                            keyboardType = KeyboardType.Number
                        )
                    } else {
                        onPriceChange("")
                    }
                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.giver_name_header),
                        value = giverNameValue,
                        onValueChanged = onGiverNameChange,
                        leadingIcon = Icons.Outlined.Person
                    )
                    Spacer(modifier = Modifier.padding(16.dp))

                    Text(
                        text = stringResource(id = R.string.title_add_farmer_expense_to_loan),
                        color = Color.DarkGray.copy(0.7f),
                        fontSize = 20.sp,
                        fontFamily = tigrinyaFontFamily,
                        fontWeight = FontWeight.Medium,
                    )

                    Spacer(modifier = Modifier.padding(1.dp))
                    ExposedDropdownInteractiveOutlinedTf(
                        value = addressValue,
                        onValueChanged = onAddressChange,
                        list = addressList,
                        interactionSource = interactionSource,
                        label = stringResource(id = R.string.farmer_address_header),
                        leadingIcon = Icons.Filled.Person
                    )
                    ExposedDropdownInteractiveOutlinedTf(
                        value = farmerNameValue,
                        onValueChanged = onFarmerNameChange,
                        list = farmerNameList,
                        interactionSource = interactionSource,
                        label = stringResource(id = R.string.farmer_name_header),
                        placeholder = if (addressValue.isEmpty()) stringResource(id = R.string.select_address_first_to_get_list_of_farmer_names) else "",
                        leadingIcon = Icons.Filled.Person
                    )

                    Button(
                        onClick = onConfirm,
                        enabled = buttonEnabled,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    ) {
                        Text(
                            text = buttonName,
                            fontSize = 20.sp,
                            fontFamily = tigrinyaFontFamily,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    )
}