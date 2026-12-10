package com.example.wedihagosbusinessmodel1.ui.dailySells.seachAllSells

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.CheckBox
import androidx.compose.material.icons.twotone.CheckBoxOutlineBlank
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.ImportantObjects.roundTo2Decimals
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomStickyHeader
import com.example.wedihagosbusinessmodel1.components.DeleteAllButton
import com.example.wedihagosbusinessmodel1.components.DeleteIcon
import com.example.wedihagosbusinessmodel1.components.EditIcon
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchField
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.AddEditExpenseDialog
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.ExpenseSearchCategory
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.ExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.label
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.width
import java.time.LocalDate

@Composable
fun AllExpenseFilter(
    dateRange: ClosedRange<LocalDate>?,
    expensesViewModel: ExpensesViewModel,
    promptManager: BiometricPromptManager,
    snackBarController: SnackbarController
) {

    val filteredExpenses by expensesViewModel.filteredExpenses.collectAsStateWithLifecycle()

    val expenseInRange by remember(filteredExpenses, dateRange) {
        derivedStateOf {
            val ranged = dateRange?.let { range -> filteredExpenses.filter { it.date in range } } ?: filteredExpenses
            ranged.sortedBy { it.date }
        }
    }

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

    val mContext = LocalContext.current

    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var descriptionToUpdate by rememberSaveable { mutableStateOf("") }
    var amountToUpdate by rememberSaveable { mutableStateOf("") }
    var priceToUpdate by rememberSaveable { mutableStateOf("") }


    var showDialogDeleteMultipleExpense by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        expensesViewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> { snackBarController.showSnackbar(event.text) }
                is UiEvent.Error -> { snackBarController.showSnackbar("Error: ${event.reason}") }
            }
        }
    }

    if (expenseInRange.isEmpty() && searchQuery.isEmpty()) {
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
                title = if (longSelectedIds.size == expenseInRange.size) stringResource(id = R.string.delete_all_content_expense)
                else stringResource(id = R.string.delete_selected_expense, longSelectedIds.size),
                onClick = { showDialogDeleteMultipleExpense = true }
            )
        }


        val headerTableTitlesWithWeight = listOf(
            Pair(stringResource(id = R.string.date_header), 2f),
            Pair(stringResource(id = R.string.description_header), 2f),
            Pair(stringResource(id = R.string.amount_header), 2f),
            Pair(stringResource(id = R.string.price_header), 2f),
            Pair(stringResource(id = R.string.total_header), 2f),
        )

        GroupedExpenseTable(
            expenses = expenseInRange,
            headerTableTitlesWithWeight = headerTableTitlesWithWeight,
            isSelected = { expensesViewModel.isSelected(it) },
            onRowClicked = { expense ->
                if (longSelectedIds.isNotEmpty() && !expensesViewModel.isSelected(expense)) toggleLongSelection(expense)
                else expensesViewModel.toggleSelection(expense)
            },
            onRowLongClicked = { expense ->
                if (!expensesViewModel.isSelected(expense))
                    requireBiometricAuth(promptManager = promptManager, onUnlock = { toggleLongSelection(expense) })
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

    if (showDialogDeleteMultipleExpense) {
        val selectedExpenses = expenseInRange.filter { it.expenseId in longSelectedIds }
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


@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupedExpenseTable(
    expenses: List<Expense>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (Expense) -> Boolean,
    onRowClicked: (Expense) -> Unit,
    onRowLongClicked: (Expense) -> Unit,
    onEditClicked: (Expense) -> Unit,
    onDeleteClicked: (Expense) -> Unit,
    showDelUpdIcon: (Expense) -> Boolean,
    showCheckBox: (Expense) -> Boolean,
    isLongSelected: (Expense) -> Boolean
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .border(1.dp, Color.White.copy(0.3f))
            .background(colorResource(id = R.color.Detail_Loan_Table_Header_background1))
    ) {
        headerTableTitlesWithWeight.forEach { (title, weight) ->
            TableHeaderCell(title = title, weight = weight)
        }
    }

    // Table Rows
    LazyColumn(modifier = Modifier.fillMaxWidth()) {

        val groupedByDate = expenses.groupBy { it.date }

        groupedByDate.forEach { (date, expenseForDate) ->
            stickyHeader { CustomStickyHeader(date.toShortDateString()) }

            itemsIndexed(expenseForDate, key = { _, expense -> expense.expenseId }) { index, expense ->

                val isEven = index % 2 == 0

                val baseColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
                val rowColor = if (isSelected(expense)) colorResource(id = R.color.Detail_Loan_Table_Row_Selected) else baseColor

                var showDialogDelete by remember { mutableStateOf(false) }

                if (showDialogDelete) {
                    CustomAlertDialog(
                        content = stringResource(id = R.string.delete_content_expense),
                        onDismiss = { showDialogDelete = false },
                        onConfirm = {
                            onDeleteClicked(expense)
                            showDialogDelete = false
                        }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .border(0.5.dp, Color.Black.copy(0.13f))
                        .background(
                            if (expense.amount == 0.0 || isLongSelected(expense) || expense.total == 0.0) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                            else rowColor
                        )
                        .combinedClickable(
                            onClick = { onRowClicked(expense) },
                            onLongClick = { onRowLongClicked(expense) }
                        )
                ) {
                    if (showDelUpdIcon(expense)) {
                        EditIcon(onEditClicked = { onEditClicked(expense) })
                    }

                    if (showCheckBox(expense)) {
                        IconButton(onClick = { onRowClicked(expense) }) {
                            Icon(
                                imageVector = if (isLongSelected(expense)) Icons.TwoTone.CheckBox else Icons.TwoTone.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (isLongSelected(expense)) Color.Black.copy(0.7f) else Color.Black
                            )
                        }
                    }

                    // Each cell in the row
                    TableCellContainer(expense.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                    TableCellContainer(expense.description, headerTableTitlesWithWeight[1].second)
                    TableCellContainer(expense.amount.toFormattedString(), headerTableTitlesWithWeight[2].second)
                    TableCellContainer(expense.price.toFormattedString(), headerTableTitlesWithWeight[3].second)
                    TableCellContainer(expense.total.toFormattedString(), headerTableTitlesWithWeight[4].second, showSymbol = true)

                    if (showDelUpdIcon(expense)) {
                        DeleteIcon(onDeleteClicked = { showDialogDelete = true })
                    }
                }
            }
        }

        item {

            val sumOfTotal = remember(expenses) { expenses.sumOf { it.total } }

            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble() + headerTableTitlesWithWeight[2].second.toDouble() + headerTableTitlesWithWeight[3].second.toDouble()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(
                                colorResource(id = R.color.Add_Loan_Date_Picker_background).copy(0.8f),
                                colorResource(id = R.color.Add_Loan_Date_Picker_background1).copy(0.9f)
                            )
                        )
                    )
            ) {
                TableCellContainer(title = stringResource(id = R.string.grand_total_expense_table), fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[4].second, showSymbol = true)
            }
        }
    }
}