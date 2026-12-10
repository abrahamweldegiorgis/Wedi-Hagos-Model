package com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.rounded.Description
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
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
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.AuthenticationState
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchField
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@Composable
fun ExpenseScreen(
    date: LocalDate,
    expensesViewModel: ExpensesViewModel,
    promptManager: BiometricPromptManager,
    authenticationState: AuthenticationState,
    onAuthenticationSuccess: () -> Unit = {}
) {

    LaunchedEffect(date) {
        expensesViewModel.setDate(date)
    }

    val expenses by expensesViewModel.expensesForDate.collectAsStateWithLifecycle()
    val filteredExpenses by expensesViewModel.filteredExpensesForDate.collectAsStateWithLifecycle()

    val searchQuery by expensesViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by expensesViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = ExpenseSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(ExpenseSearchCategory.entries).toMap()
    }

    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(expense: Expense): Boolean {
        return longSelectedIds.contains(expense.expenseId)
    }

    fun toggleLongSelection(expense: Expense) {
        if (longSelectedIds.contains(expense.expenseId)) longSelectedIds.remove(expense.expenseId)
        else longSelectedIds.add(expense.expenseId)
    }

    LaunchedEffect(authenticationState) {
        if (authenticationState == AuthenticationState.Locked) longSelectedIds.clear()
    }

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var descriptionToUpdate by rememberSaveable { mutableStateOf("") }
    var amountToUpdate by rememberSaveable { mutableStateOf("") }
    var priceToUpdate by rememberSaveable { mutableStateOf("") }


    var showAddExpenseDialog by rememberSaveable { mutableStateOf(false) }

    if (showAddExpenseDialog) {
        AddEditExpenseDialog(
            descriptionValue = expensesViewModel.descriptionState,
            onDescriptionChange = { expensesViewModel.descriptionState = it },
            amountValue = expensesViewModel.amountState,
            onAmountChange = { expensesViewModel.amountState = it },
            priceValue = expensesViewModel.priceState,
            onPriceChange = { expensesViewModel.priceState = it },
            onDismiss = {
                showAddExpenseDialog = false
                expensesViewModel.reset()
            },
            onConfirm = {
                val amount = if (expensesViewModel.amountState.isNotEmpty()) expensesViewModel.amountState.toDoubleOrNull() ?: 0.0 else 1.0
                val price = if (expensesViewModel.priceState.isNotEmpty()) expensesViewModel.priceState.toDoubleOrNull() ?: 0.0 else 1.0

                expensesViewModel.insertExpense(
                    Expense(
                        date = date,
                        description = expensesViewModel.descriptionState,
                        amount = amount.roundTo2Decimals(),
                        price = price.roundTo2Decimals(),
                        total = (amount * price).roundTo2Decimals()
                    )
                )

                showAddExpenseDialog = false
                expensesViewModel.reset()
            },
            buttonEnabled = expensesViewModel.descriptionState.isNotEmpty() && (expensesViewModel.amountState.isNotEmpty() || expensesViewModel.priceState.isNotEmpty()),
            buttonLabel = stringResource(id = R.string.add)
        )
    }

    var showDialogDeleteMultipleExpense by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        expensesViewModel.events.collect { event ->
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
                    onClick = { showAddExpenseDialog = true },
                    modifier = Modifier
                        .padding(all = 10.dp)
                        .border(
                            1.dp,
                            color = colorResource(id = R.color.Deal_FloatingButton_background),
                            shape = RoundedCornerShape(16.dp)
                        ),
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
            if (expenses.isEmpty()) {
                EmptyItems(message = stringResource(id = R.string.empty_expense_list), fontSize = 19.sp)
            } else {

                CustomSearchField(
                    searchQuery = searchQuery,
                    onSearchQueryChange = expensesViewModel::setSearchQuery,
                    searchCategory = searchCategory.label(),
                    onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(expensesViewModel::setSearchCategory) },
                    searchOptions = optionLabels,
                    width = searchCategory.width
                )

                if (longSelectedIds.size >= 2) {
                    DeleteAllButton(
                        title = if (longSelectedIds.size == expenses.size) stringResource(id = R.string.delete_all_content_expense) else stringResource(id = R.string.delete_selected_expense, longSelectedIds.size),
                        onClick = { showDialogDeleteMultipleExpense = true }
                    )
                }

                val headerTableTitlesWithWeight = listOf(
                    Pair(stringResource(id = R.string.description_header), 2f),
                    Pair(stringResource(id = R.string.amount_header), 2f),
                    Pair(stringResource(id = R.string.price_header), 2f),
                    Pair(stringResource(id = R.string.total_header), 2f)
                )

                ExpenseTable(
                    expenses = filteredExpenses,
                    headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                    isSelected = { expensesViewModel.isSelected(it) },
                    onRowClicked = { expense ->
                        if (longSelectedIds.isNotEmpty() && !expensesViewModel.isSelected(expense)) toggleLongSelection(expense)
                        else expensesViewModel.toggleSelection(expense)
                    },
                    onRowLongClicked = { expense ->
                        if (!expensesViewModel.isSelected(expense) && authenticationState == AuthenticationState.Unlocked) toggleLongSelection(expense)
                        else if (!expensesViewModel.isSelected(expense))
                            requireBiometricAuth(
                                promptManager = promptManager,
                                onUnlock = {
                                    toggleLongSelection(expense)
                                    onAuthenticationSuccess()
                                }
                            )
                    },
                    onEditClicked = { expense ->
                        editingExpense = expense
                        descriptionToUpdate = expense.description
                        amountToUpdate = expense.amount.toString()
                        priceToUpdate = expense.price.toString()
                    },
                    onDeleteClicked = { expense ->
                        expensesViewModel.deleteExpense(expense)
                        longSelectedIds.remove(expense.expenseId)
                    },
                    showDelUpdIcon = { expense -> isLongSelected(expense) && longSelectedIds.size == 1 },
                    showCheckBox = { expense -> longSelectedIds.size >= 2 && !expensesViewModel.isSelected(expense) },
                    isLongSelected = { expense -> isLongSelected(expense) }
                )
            }
        }
    }

    if (showDialogDeleteMultipleExpense) {
        val selectedExpenses = expenses.filter { it.expenseId in longSelectedIds }
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_multiple_expense, longSelectedIds.size),
            onDismiss = { showDialogDeleteMultipleExpense = false },
            onConfirm = {
                expensesViewModel.deleteMultipleExpenses(selectedExpenses)
                showDialogDeleteMultipleExpense = false
                longSelectedIds.clear()
            }
        )
    }

    if (editingExpense != null) {
        val expense = editingExpense!!
        val isChanged = descriptionToUpdate != expense.description || amountToUpdate != expense.amount.toString() || priceToUpdate != expense.price.toString()

        AddEditExpenseDialog(
            descriptionValue = descriptionToUpdate,
            onDescriptionChange = { descriptionToUpdate = it },
            amountValue = amountToUpdate,
            onAmountChange = { amountToUpdate = it },
            priceValue = priceToUpdate,
            onPriceChange = { priceToUpdate = it },
            onDismiss = { editingExpense = null },
            onConfirm = {
                val amount = if (amountToUpdate.isNotEmpty()) amountToUpdate.toDoubleOrNull() ?: 0.0 else 1.0
                val price = if (priceToUpdate.isNotEmpty()) priceToUpdate.toDoubleOrNull() ?: 0.0 else 1.0

                expensesViewModel.updateExpense(
                    Expense(
                        expenseId = expense.expenseId,
                        date = expense.date,
                        description = descriptionToUpdate,
                        amount = amount.roundTo2Decimals(),
                        price = price.roundTo2Decimals(),
                        total = (amount * price).roundTo2Decimals()
                    )
                )

                editingExpense = null
                longSelectedIds.clear()
                snackBarController.showSnackbar(message = mContext.getString(R.string.expense_updated_successfully))

            },
            buttonEnabled = isChanged && descriptionToUpdate.isNotEmpty() && (amountToUpdate.isNotEmpty() || priceToUpdate.isNotEmpty()),
            buttonLabel = stringResource(id = R.string.update)
        )
    }
}

@Composable
fun ExpenseSearchCategory.label(): String = stringResource(labelRes)

val ExpenseSearchCategory.width: Dp get() = widthDp.dp


@Composable
fun AddEditExpenseDialog(
    descriptionValue: String,
    onDescriptionChange: (String) -> Unit,
    amountValue: String,
    onAmountChange: (String) -> Unit,
    priceValue: String,
    onPriceChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    buttonEnabled: Boolean,
    buttonLabel: String
) {

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        content = {
            Column(
                modifier = Modifier
                    .padding(vertical = 12.dp, horizontal = 40.dp)
                    .fillMaxWidth()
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
                        text = stringResource(id = R.string.expense_details),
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
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colorResource(id = R.color.white))
                        .padding(10.dp)
                ) {
                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.description_header),
                        value = descriptionValue,
                        onValueChanged = onDescriptionChange,
                        leadingIcon = Icons.Rounded.Description,
                        imeAction = ImeAction.Next
                    )
                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.quantity_header),
                        value = amountValue,
                        onValueChanged = onAmountChange,
                        leadingIcon = Icons.Rounded.Numbers,
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    )
                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.price_header),
                        value = priceValue,
                        onValueChanged = onPriceChange,
                        leadingIcon = Icons.Filled.MonetizationOn,
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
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
                            text = buttonLabel,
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