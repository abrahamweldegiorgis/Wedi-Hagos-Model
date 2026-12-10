package com.example.wedihagosbusinessmodel1.ui.dailySells.seachAllSells

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.twotone.CheckBox
import androidx.compose.material.icons.twotone.CheckBoxOutlineBlank
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.AddEditFarmerExpenseDialog
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpenseInfoDialog
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpenseSearchCategory
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@Composable
fun AllFarmerExpenseFilter(
    dateRange: ClosedRange<LocalDate>?,
    farmerExpensesViewModel: FarmerExpensesViewModel,
    promptManager: BiometricPromptManager,
    snackBarController: SnackbarController
) {

    val filteredFarmerExpenses by farmerExpensesViewModel.filteredFarmerExpenses.collectAsStateWithLifecycle()

    val farmerExpenseInRange by remember(filteredFarmerExpenses, dateRange) {
        derivedStateOf {
            val ranged = dateRange?.let { range -> filteredFarmerExpenses.filter { it.date in range } } ?: filteredFarmerExpenses
            ranged.sortedBy { it.date }
        }
    }

    val searchQuery by farmerExpensesViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by farmerExpensesViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = FarmerExpenseSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(FarmerExpenseSearchCategory.entries).toMap()
    }

    val addressList by farmerExpensesViewModel.addressList.collectAsStateWithLifecycle()
    val farmerList by farmerExpensesViewModel.farmerList.collectAsStateWithLifecycle()


    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(farmerExpense: FarmerExpense): Boolean {
        return longSelectedIds.contains(farmerExpense.farmerExpenseId)
    }

    fun toggleLongSelection(farmerExpense: FarmerExpense) {
        if (longSelectedIds.contains(farmerExpense.farmerExpenseId)) longSelectedIds.remove(farmerExpense.farmerExpenseId)
        else longSelectedIds.add(farmerExpense.farmerExpenseId)
    }

    val mContext = LocalContext.current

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

    val cashString = stringResource(id = R.string.cash)


    var showDialogDeleteMultiple by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        farmerExpensesViewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> { snackBarController.showSnackbar(event.text) }
                is UiEvent.Error -> { snackBarController.showSnackbar("Error: ${event.reason}") }
            }
        }
    }


    if (farmerExpenseInRange.isEmpty() && searchQuery.isEmpty()) {
        EmptyItems(message = stringResource(id = R.string.empty_farmer_expense_list), fontSize = 18.sp)
    } else {

        CustomSearchField(
            searchQuery = searchQuery,
            onSearchQueryChange = farmerExpensesViewModel::setSearchQuery,
            searchCategory = searchCategory.label(),
            onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(farmerExpensesViewModel::setSearchCategory) },
            searchOptions = optionLabels,
            width = searchCategory.width
        )

        if (longSelectedIds.size >= 2) {
            DeleteAllButton(
                title = if (longSelectedIds.size == farmerExpenseInRange.size) stringResource(id = R.string.delete_all_content_farmer_expense)
                else stringResource(id = R.string.delete_selected_farmer_expense, longSelectedIds.size),
                onClick = { showDialogDeleteMultiple = true }
            )
        }

        val headerTableTitlesWithWeight = listOf(
            Pair(stringResource(id = R.string.date_header), 2f),
            Pair( stringResource(id = R.string.taker_name_header), 2f),
            Pair( stringResource(id = R.string.type_header), 2f),
            Pair( stringResource(id = R.string.quantity_header), 2f),
            Pair( stringResource(id = R.string.price_header), 2f),
            Pair( stringResource(id = R.string.total_header), 2f),
            Pair( stringResource(id = R.string.giver_name_header), 2f),
            Pair("ℹ\uFE0F", 0.6f)
        )

        GroupedFarmerExpensesTable(
            farmerExpenses = farmerExpenseInRange,
            headerTableTitlesWithWeight = headerTableTitlesWithWeight,
            isSelected = { farmerExpensesViewModel.isSelected(it) },
            onRowClicked = { farmerExpense ->
                if (longSelectedIds.isNotEmpty() && !farmerExpensesViewModel.isSelected(farmerExpense)) toggleLongSelection(farmerExpense)
                else farmerExpensesViewModel.toggleSelection(farmerExpense)
            },
            onRowLongClicked = { farmerExpense ->
                if (!farmerExpensesViewModel.isSelected(farmerExpense))
                    requireBiometricAuth(promptManager = promptManager, onUnlock = { toggleLongSelection(farmerExpense) })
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
            showDelUpdIcon = { farmerExpense -> isLongSelected(farmerExpense) && longSelectedIds.size == 1 },
            showCheckBox = { farmerExpense ->
                longSelectedIds.size >= 2 && !farmerExpensesViewModel.isSelected(
                    farmerExpense
                )
            },
            isLongSelected = { farmerExpense -> isLongSelected(farmerExpense) }
        )
    }

    if (showDialogDeleteMultiple) {
        val selectedFarmerExpenses = farmerExpenseInRange.filter { it.farmerExpenseId in longSelectedIds }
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
        val isChanged = farmerExpense.takerName != takerNameToUpdate || farmerExpense.type != typeToUpdate || farmerExpense.quantity.toString() != quantityToUpdate ||
                farmerExpense.price.toString() != priceToUpdate || farmerExpense.giverName != giverNameToUpdate || farmerExpense.address != addressToUpdate || farmerExpense.farmerName != farmerNameToUpdate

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
            buttonEnabled = isChanged && takerNameToUpdate.isNotEmpty() && typeToUpdate.isNotEmpty() && quantityToUpdate.isNotEmpty() && (if (typeToUpdate.contains(cashString, ignoreCase = true)) priceToUpdate.isEmpty()
            else priceToUpdate.isNotEmpty()) && giverNameToUpdate.isNotEmpty() && addressToUpdate.isNotEmpty() && farmerNameToUpdate.isNotEmpty(),
            buttonName = stringResource(id = R.string.update)
        )
    }
}

@Composable
private fun FarmerExpenseSearchCategory.label() = stringResource(labelRes)

val FarmerExpenseSearchCategory.width: Dp get() = widthDp.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupedFarmerExpensesTable(
    farmerExpenses: List<FarmerExpense>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (FarmerExpense) -> Boolean,
    onRowClicked: (FarmerExpense) -> Unit,
    onRowLongClicked: (FarmerExpense) -> Unit,
    onEditClicked: (FarmerExpense) -> Unit,
    onDeleteClicked: (FarmerExpense) -> Unit,
    showDelUpdIcon: (FarmerExpense) -> Boolean,
    showCheckBox: (FarmerExpense) -> Boolean,
    isLongSelected: (FarmerExpense) -> Boolean
) {

    var infoExpense by remember { mutableStateOf<FarmerExpense?>(null) }
    val cashLabel = stringResource(id = R.string.cash)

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

        val groupedByDate = farmerExpenses.groupBy { it.date }

        groupedByDate.forEach { (date, farmerExpenseForDate) ->
            stickyHeader { CustomStickyHeader(date.toShortDateString()) }

            itemsIndexed(farmerExpenseForDate, key = { _, farmerExpense -> farmerExpense.farmerExpenseId }) { index, farmerExpense ->

                val isEven = index % 2 == 0

                val baseColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
                val rowColor = if (isSelected(farmerExpense)) colorResource(id = R.color.Detail_Loan_Table_Row_Selected) else baseColor

                var showDialogDelete by remember { mutableStateOf(false) }

                if (showDialogDelete) {
                    CustomAlertDialog(
                        content = stringResource(id = R.string.delete_content_farmer_expense),
                        onDismiss = { showDialogDelete = false },
                        onConfirm = {
                            onDeleteClicked(farmerExpense)
                            showDialogDelete = false
                        }
                    )
                }

                val isExpanded = infoExpense?.farmerExpenseId == farmerExpense.farmerExpenseId
                val rotationAngle by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f, label = "")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .border(0.5.dp, Color.Black.copy(0.13f))
                        .background(
                            when {
                                farmerExpense.quantity == 0.0 || isLongSelected(farmerExpense) || farmerExpense.total == 0.0 -> colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                                isExpanded -> colorResource(id = R.color.Detail_Loan_Table_Total_cell_text).copy(0.4f)
                                else -> rowColor
                            }
                        )
                        .combinedClickable(
                            onClick = { onRowClicked(farmerExpense) },
                            onLongClick = { onRowLongClicked(farmerExpense) }
                        )
                ) {
                    if (showDelUpdIcon(farmerExpense)) {
                        EditIcon(onEditClicked = { onEditClicked(farmerExpense) })
                    }

                    if (showCheckBox(farmerExpense)) {
                        IconButton(onClick = { onRowClicked(farmerExpense) }) {
                            Icon(
                                imageVector = if (isLongSelected(farmerExpense)) Icons.TwoTone.CheckBox else Icons.TwoTone.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (isLongSelected(farmerExpense)) Color.Black.copy(0.7f) else Color.Black
                            )
                        }
                    }

                    val priceFormatted =
                        if (!farmerExpense.type.contains(cashLabel, ignoreCase = true)) farmerExpense.price.toFormattedString()
                        else "-"

                    // Each cell in the row
                    TableCellContainer(farmerExpense.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                    TableCellContainer(farmerExpense.takerName, headerTableTitlesWithWeight[1].second)
                    TableCellContainer(farmerExpense.type, headerTableTitlesWithWeight[2].second)
                    TableCellContainer(farmerExpense.quantity.toFormattedString(), headerTableTitlesWithWeight[3].second)
                    TableCellContainer(priceFormatted, headerTableTitlesWithWeight[4].second)
                    TableCellContainer(farmerExpense.total.toFormattedString(), headerTableTitlesWithWeight[5].second, showSymbol = true)
                    TableCellContainer(farmerExpense.giverName, headerTableTitlesWithWeight[6].second)
                    IconButton(
                        onClick = { infoExpense = farmerExpense },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isExpanded) MaterialTheme.colorScheme.tertiaryContainer else Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(headerTableTitlesWithWeight[7].second)
                            .size(20.dp)
                            .align(Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Expand",
                            modifier = Modifier
                                .rotate(rotationAngle)
                                .align(Alignment.CenterVertically)
                        )
                    }

                    if (showDelUpdIcon(farmerExpense)) {
                        DeleteIcon(onDeleteClicked = { showDialogDelete = true })
                    }
                }

                if (isExpanded) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .background(colorResource(id = R.color.Add_Sells_Total_Amout_background).copy(0.7f))
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.farmer_name, farmerExpense.farmerName),
                            fontSize = 18.sp,
                            fontFamily = tigrinyaFontFamily
                        )
                        Text(
                            text = stringResource(id = R.string.farmer_address, farmerExpense.address),
                            fontSize = 18.sp,
                            fontFamily = tigrinyaFontFamily
                        )
                    }
                }
            }
        }

        item {

            val sumOfTotal = remember(farmerExpenses) {  farmerExpenses.sumOf { it.total } }

            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble() + headerTableTitlesWithWeight[2].second.toDouble() +
                    headerTableTitlesWithWeight[3].second.toDouble() + headerTableTitlesWithWeight[4].second.toDouble()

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
                TableCellContainer(title = stringResource(id = R.string.grand_total_farmer_expense_table) , fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfTotal.toFormattedString(), weight = headerTableTitlesWithWeight[5].second, fontWeight = FontWeight.Bold, showSymbol = true)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[6].second + headerTableTitlesWithWeight[7].second)
            }
        }
    }

    // Info dialog/sheet
    if (infoExpense != null) {
        FarmerExpenseInfoDialog(
            farmerExpense = infoExpense!!,
            onDismiss = { infoExpense = null }
        )
    }
}