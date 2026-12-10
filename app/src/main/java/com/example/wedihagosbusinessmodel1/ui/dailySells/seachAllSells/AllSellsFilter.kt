package com.example.wedihagosbusinessmodel1.ui.dailySells.seachAllSells

import android.widget.Toast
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.ALL_SELL_STATUS
import com.example.wedihagosbusinessmodel1.ImportantObjects.SELL_STATUS
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.ImportantObjects.statusBackgroundColor
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomStickyHeader
import com.example.wedihagosbusinessmodel1.components.DeleteAllButton
import com.example.wedihagosbusinessmodel1.components.DeleteIcon
import com.example.wedihagosbusinessmodel1.components.EditIcon
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchFieldStatusAware
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.SellSearchCategory
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells.TableCellContainerWIthList
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells.TableCellContainerWithStatus
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells.label
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells.width
import java.time.LocalDate

@Composable
fun AllSellsFilter(
    dateRange: ClosedRange<LocalDate>?,
    addSellsViewModel: AddSellsViewModel,
    navController: NavController,
    promptManager: BiometricPromptManager,
    snackBarController: SnackbarController
) {

    val filteredSells by addSellsViewModel.filteredSells.collectAsStateWithLifecycle()

    val sellInRange by remember(filteredSells, dateRange) {
        derivedStateOf {
            val ranged = dateRange?.let { range -> filteredSells.filter { it.date in range } } ?: filteredSells
            ranged.sortedBy { it.date }
        }
    }

    val searchQuery by addSellsViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by addSellsViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = SellSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(SellSearchCategory.entries).toMap()
    }

    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(sells: Sells): Boolean {
        return longSelectedIds.contains(sells.sellId)
    }

    fun toggleLongSelection(sells: Sells) {
        if (longSelectedIds.contains(sells.sellId)) longSelectedIds.remove(sells.sellId)
        else longSelectedIds.add(sells.sellId)
    }

    val mContext = LocalContext.current

    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        addSellsViewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> { snackBarController.showSnackbar(event.text) }
                is UiEvent.Error -> { snackBarController.showSnackbar("Error: ${event.reason}") }
            }
        }
    }


    if (sellInRange.isEmpty() && searchQuery.isEmpty()) {
        EmptyItems1(stringResource(id = R.string.empty_sells_list, ""))
    } else {

        CustomSearchFieldStatusAware(
            searchQuery = searchQuery,
            onSearchQueryChange = addSellsViewModel::setSearchQuery,
            searchCategory = searchCategory.label(),
            onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(addSellsViewModel::setSearchCategory)},
            searchOptions = optionLabels,
            width = searchCategory.width,
            queryLabel = SellSearchCategory.Status.label(),
            placeholderText = stringResource(id = R.string.select_status),
            queryOptions = ALL_SELL_STATUS
        )

        if (longSelectedIds.size >= 2) {
            DeleteAllButton(
                title = if (longSelectedIds.size == sellInRange.size) stringResource(id = R.string.delete_all_content_sells,"")
                else stringResource(id = R.string.delete_selected_sells,longSelectedIds.size,""),
                onClick = { showDialog = true }
            )
        }

        val headerTableTitlesWithWeight = listOf(
            Pair(stringResource(id = R.string.sells_date_header), 2f),
            Pair(stringResource(id = R.string.product_header), 2f),
            Pair(stringResource(id = R.string.code_header), 1f),
            Pair(stringResource(id = R.string.gabya_no_header), 2f),
            Pair(stringResource(id = R.string.customer_name_header), 2f),
            Pair(stringResource(id = R.string.quantity_header), 1f),
            Pair(stringResource(id = R.string.kg_header), 1.3f),
            Pair(stringResource(id = R.string.pure_kg_header), 1.3f),
            Pair(stringResource(id = R.string.price_header), 1.3f),
            Pair(stringResource(id = R.string.total_header), 1.5f),
            Pair(stringResource(id = R.string.status_header), 2.5f)
        )

        GroupedSellsTable(
            sells = sellInRange,
            headerTableTitlesWithWeight = headerTableTitlesWithWeight,
            isSelected = { addSellsViewModel.isSelected(it) },
            onRowClicked = { sell ->
                if (longSelectedIds.isNotEmpty() && !addSellsViewModel.isSelected(sell)) toggleLongSelection(sell)
                else addSellsViewModel.toggleSelection(sell)
            },
            onRowLongClicked = { sell ->
                if (!addSellsViewModel.isSelected(sell))
                    requireBiometricAuth(promptManager = promptManager, onUnlock = { toggleLongSelection(sell) } )
            },
            onEditClicked = { sell -> navController.navigate(Screen.EditSells(sell.sellId))},
            onDeleteClicked = { sell ->
                addSellsViewModel.deleteSells(sell)
                longSelectedIds.remove(sell.sellId)
            },
            showDelUpdIcon = { sell -> isLongSelected(sell) && longSelectedIds.size == 1},
            showCheckBox = { sell -> longSelectedIds.size >= 2 && !addSellsViewModel.isSelected(sell)},
            isLongSelected = { sell -> isLongSelected(sell) },
            statusList = SELL_STATUS,
            onStatusUpdated = { sell, newStatus ->
                addSellsViewModel.updateSellStatus(sell, newStatus)
                Toast.makeText(mContext, mContext.getString(R.string.status_updated), Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showDialog) {
        val selectedSells = sellInRange.filter { it.sellId in longSelectedIds }
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_multiple_sells,longSelectedIds.size),
            onDismiss = { showDialog = false },
            onConfirm = {
                addSellsViewModel.deleteMultipleSells(selectedSells)
                showDialog = false
                longSelectedIds.clear()
            }
        )
    }
}



@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupedSellsTable(
    sells: List<Sells>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (Sells) -> Boolean,
    onRowClicked: (Sells) -> Unit,
    onRowLongClicked: (Sells) -> Unit,
    onEditClicked: (Sells) -> Unit,
    onDeleteClicked: (Sells) -> Unit,
    showDelUpdIcon: (Sells) -> Boolean,
    showCheckBox: (Sells) -> Boolean,
    isLongSelected: (Sells) -> Boolean,
    statusList: List<String>,
    onStatusUpdated: (Sells, String) -> Unit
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

        val groupedByDate = sells.groupBy { it.date }

        groupedByDate.forEach { (date, sellsForDate) ->
            stickyHeader { CustomStickyHeader(date.toShortDateString()) }

            itemsIndexed(items = sellsForDate, key = { _, sell -> sell.sellId }) { index, sell ->

                val isEven = index % 2 == 0

                val baseColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
                val rowColor = if (isSelected(sell)) colorResource(id = R.color.Detail_Loan_Table_Row_Selected) else baseColor

                var showDialog by remember { mutableStateOf(false) }

                if (showDialog) {
                    CustomAlertDialog(
                        content = stringResource(id = R.string.delete_content_sell),
                        onDismiss = { showDialog = false },
                        onConfirm = {
                            onDeleteClicked(sell)
                            showDialog = false
                        }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .border(0.5.dp, Color.Black.copy(0.13f))
                        .background(
                            if (sell.quantity == 0 || isLongSelected(sell) || sell.kg == 0.0 || sell.pureKg == 0.0 || sell.price == 0.0 || sell.total == 0.0) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                            else rowColor
                        )
                        .combinedClickable(
                            onClick = { onRowClicked(sell) },
                            onLongClick = { onRowLongClicked(sell) }
                        )
                ) {
                    if (showDelUpdIcon(sell)) {
                        EditIcon(onEditClicked = { onEditClicked(sell) })
                    }

                    if (showCheckBox(sell)) {
                        androidx.compose.material3.IconButton(onClick = { onRowClicked(sell) }) {
                            Icon(
                                imageVector = if (isLongSelected(sell)) Icons.TwoTone.CheckBox else Icons.TwoTone.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (isLongSelected(sell)) Color.Black.copy(0.7f) else Color.Black
                            )
                        }
                    }

                    // Each cell in the row
                    TableCellContainer(sell.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                    TableCellContainer(sell.product, headerTableTitlesWithWeight[1].second)
                    TableCellContainer(sell.code, headerTableTitlesWithWeight[2].second)
                    TableCellContainerWIthList(sell.gabyaNumberAndIsCompleted, headerTableTitlesWithWeight[3].second)
                    TableCellContainer(sell.customerName, headerTableTitlesWithWeight[4].second)
                    TableCellContainer(sell.quantity.toFormattedString(), headerTableTitlesWithWeight[5].second)
                    TableCellContainer(sell.kg.toFormattedString(), headerTableTitlesWithWeight[6].second)
                    TableCellContainer(sell.pureKg.toFormattedString(), headerTableTitlesWithWeight[7].second)
                    TableCellContainer(sell.price.toFormattedString(), headerTableTitlesWithWeight[8].second, showSymbol = true)
                    TableCellContainer(sell.total.toFormattedString(), headerTableTitlesWithWeight[9].second, showSymbol = true)
                    TableCellContainerWithStatus(
                        value = sell.status,
                        onValueChanged = { newStatus -> onStatusUpdated(sell, newStatus) },
                        statusList = statusList,
                        backgroundColor = sell.status.statusBackgroundColor(),
                        weight = headerTableTitlesWithWeight[10].second
                    )

                    if (showDelUpdIcon(sell)) {
                        DeleteIcon(onDeleteClicked = { showDialog = true })
                    }
                }
            }
        }
        item {
            val sumOfQuantity = remember(sells) {  sells.sumOf { it.quantity } }
            val sumOfKg = remember(sells) { sells.sumOf { it.kg } }
            val sumOfPureKg = remember(sells) { sells.sumOf { it.pureKg } }
            val sumOfTotal = remember(sells) { sells.sumOf { it.total } }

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
                TableCellContainer(title = stringResource(id = R.string.grand_total_sell), fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[5].second)
                TableCellContainer(title = sumOfKg.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[6].second)
                TableCellContainer(title = sumOfPureKg.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[7].second)
                TableCellContainer(title = "", fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[8].second)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[9].second, showSymbol = true)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[10].second)
            }
        }
    }
}