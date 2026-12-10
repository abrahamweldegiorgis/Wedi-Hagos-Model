package com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.twotone.CheckBox
import androidx.compose.material.icons.twotone.CheckBoxOutlineBlank
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.DeleteIcon
import com.example.wedihagosbusinessmodel1.components.EditIcon
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FarmerExpensesTable(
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
        itemsIndexed(farmerExpenses, key = { _, farmerExpense -> farmerExpense.farmerExpenseId }) { index, farmerExpense ->

            val isEven = index % 2 == 0

            val baseColor = if (isEven)  colorResource(id = R.color.Detail_Loan_Table_cell_background_even)  else  colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            val rowColor = if (isSelected(farmerExpense))  colorResource(id = R.color.Detail_Loan_Table_Row_Selected)  else baseColor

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
                            farmerExpense.total == 0.0 || isLongSelected(farmerExpense) || farmerExpense.total == 0.0 -> colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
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
                TableCellContainer(farmerExpense.takerName, headerTableTitlesWithWeight[0].second)
                TableCellContainer(farmerExpense.type, headerTableTitlesWithWeight[1].second)
                TableCellContainer(farmerExpense.quantity.toFormattedString(), headerTableTitlesWithWeight[2].second)
                TableCellContainer(priceFormatted, headerTableTitlesWithWeight[3].second)
                TableCellContainer(farmerExpense.total.toFormattedString(), headerTableTitlesWithWeight[4].second, showSymbol = true)
                TableCellContainer(farmerExpense.giverName, headerTableTitlesWithWeight[5].second)
                IconButton(
                    onClick = { infoExpense = farmerExpense },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(headerTableTitlesWithWeight[6].second)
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
        }

        item {

            val sumOfTotal = remember(farmerExpenses) {  farmerExpenses.sumOf { it.total } }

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
                TableCellContainer(title = stringResource(id = R.string.grand_total_farmer_expense_table) , fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfTotal.toFormattedString(), weight = headerTableTitlesWithWeight[4].second, fontWeight = FontWeight.Bold, showSymbol = true)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[5].second + headerTableTitlesWithWeight[6].second)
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

@Composable
fun FarmerExpenseInfoDialog(
    farmerExpense: FarmerExpense,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.farmer_name, farmerExpense.farmerName),fontFamily = tigrinyaFontFamily, fontSize = 20.sp)
                Text(text = stringResource(id = R.string.farmer_address, farmerExpense.address),fontFamily = tigrinyaFontFamily, fontSize = 20.sp)
            }
        },
        confirmButton = {TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(text = stringResource(id = R.string.done),fontFamily = tigrinyaFontFamily, fontSize = 18.sp) }}
    )
}
