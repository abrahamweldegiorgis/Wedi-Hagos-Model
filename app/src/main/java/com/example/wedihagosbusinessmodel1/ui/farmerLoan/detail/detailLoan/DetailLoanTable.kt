package com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.detailLoan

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
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.DeleteIcon
import com.example.wedihagosbusinessmodel1.components.EditIcon
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetailLoanTable(
    loans: List<Loan>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (Loan) -> Boolean,
    onRowClicked: (Loan) -> Unit,
    onRowLongClicked: (Loan) -> Unit,
    onEditClicked: (Loan) -> Unit,
    onDeleteClicked: (Loan) -> Unit,
    showDelUpdIcon: (Loan) -> Boolean,
    showCheckBox: (Loan) -> Boolean,
    isLongSelected: (Loan) -> Boolean
) {

    val cashString = stringResource(id = R.string.cash)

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
        itemsIndexed(items = loans, key = { _, loans -> loans.loanId }) { index, loan ->

            val isEven = index % 2 == 0

            val baseColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            val rowColor = if (isSelected(loan)) colorResource(id = R.color.Detail_Loan_Table_Row_Selected) else baseColor

            var showDialog by remember { mutableStateOf(false) }

            if (showDialog) {
                CustomAlertDialog(
                    content = stringResource(id = R.string.delete_content_loan),
                    onDismiss = { showDialog = false },
                    onConfirm = {
                        onDeleteClicked(loan)
                        showDialog = false
                    }
                )
            }

            val priceFormatted = if (!loan.type.contains(cashString, ignoreCase = true)) loan.price.toFormattedString() else "-"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(
                        if (loan.total == 0.0 || isLongSelected(loan)) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                        else rowColor
                    )
                    .combinedClickable(
                        onClick = { onRowClicked(loan) },
                        onLongClick = { onRowLongClicked(loan) }
                    )
            ) {
                if (showDelUpdIcon(loan)) {
                    EditIcon(onEditClicked = { onEditClicked(loan) })
                }

                if (showCheckBox(loan)) {
                    IconButton(onClick = { onRowClicked(loan) }) {
                        Icon(
                            imageVector = if (isLongSelected(loan)) Icons.TwoTone.CheckBox else Icons.TwoTone.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (isLongSelected(loan)) Color.Black.copy(0.7f) else Color.Black
                        )
                    }
                }

                // Each cell in the row
                TableCellContainer(loan.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                TableCellContainer(loan.taker, headerTableTitlesWithWeight[1].second)
                TableCellContainer(loan.type, headerTableTitlesWithWeight[2].second)
                TableCellContainer(loan.quantity.toFormattedString(), headerTableTitlesWithWeight[3].second)
                TableCellContainer(priceFormatted, headerTableTitlesWithWeight[4].second, showSymbol = true)
                TableCellContainer(loan.total.toFormattedString(), headerTableTitlesWithWeight[5].second, showSymbol = true)
                TableCellContainer(loan.giver, headerTableTitlesWithWeight[6].second)

                if (showDelUpdIcon(loan)) {
                    DeleteIcon(onDeleteClicked = { showDialog = true })
                }
            }
        }
        item {
            val sumOfTotal = remember(loans) { loans.sumOf { it.total } }
            val sumOfGrandTotalWeights = headerTableTitlesWithWeight.sumOf { it.second.toDouble() } - headerTableTitlesWithWeight[5].second.toDouble() - headerTableTitlesWithWeight[6].second.toDouble()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                TableCellContainer(
                    title = stringResource(id = R.string.grand_total_loan_table),
                    fontWeight = FontWeight.SemiBold,
                    weight = sumOfGrandTotalWeights.toFloat()
                )
                TableCellContainer(
                    title = sumOfTotal.toFormattedString(),
                    fontWeight = FontWeight.SemiBold,
                    weight = headerTableTitlesWithWeight[5].second,
                    showSymbol = true
                )
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[6].second)
            }
        }
    }
}