package com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.DeleteIcon
import com.example.wedihagosbusinessmodel1.components.EditIcon
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpenseTable(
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
        itemsIndexed(expenses, key = { _, expense -> expense.expenseId }) { index, expense ->

            val isEven = index % 2 == 0

            val baseColor = if (isEven)  colorResource(id = R.color.Detail_Loan_Table_cell_background_even)  else  colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            val rowColor = if (isSelected(expense))  colorResource(id = R.color.Detail_Loan_Table_Row_Selected)  else baseColor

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
                        if (expense.total == 0.0 || isLongSelected(expense) || expense.total == 0.0) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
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
                TableCellContainer(expense.description, headerTableTitlesWithWeight[0].second)
                TableCellContainer(expense.amount.toFormattedString(), headerTableTitlesWithWeight[1].second)
                TableCellContainer(expense.price.toFormattedString(), headerTableTitlesWithWeight[2].second)
                TableCellContainer(expense.total.toFormattedString(), headerTableTitlesWithWeight[3].second, showSymbol = true)

                if (showDelUpdIcon(expense)) {
                    DeleteIcon(onDeleteClicked = { showDialogDelete = true })
                }
            }
        }

        item {

            val sumOfTotal = remember(expenses) { expenses.sumOf { it.total } }

            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble() + headerTableTitlesWithWeight[2].second.toDouble()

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
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[3].second, showSymbol = true)
            }
        }
    }
}