package com.example.wedihagosbusinessmodel1.ui.dailySells.code.homeCode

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
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CodeTable(
    codes: List<Code> = emptyList(),
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (Code) -> Boolean,
    onRowClicked: (Code) -> Unit,
    onRowLongClicked: (Code) -> Unit,
    onEditClicked: (Code) -> Unit,
    onDeleteClicked: (Code) -> Unit,
    showDelUpdIcon: (Code) -> Boolean,
    showCheckBox: (Code) -> Boolean,
    isLongSelected: (Code) -> Boolean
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
        itemsIndexed(items = codes, key = { _, code -> code.codeId }) { index, code ->

            val isEven = index % 2 == 0

            val baseColor = if (isEven)  colorResource(id = R.color.Detail_Loan_Table_cell_background_even)  else  colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            val rowColor = if (isSelected(code))  colorResource(id = R.color.Detail_Loan_Table_Row_Selected)  else baseColor

            var showDialog by remember { mutableStateOf(false) }

            if (showDialog) {
                CustomAlertDialog(
                    content = stringResource(id = R.string.delete_content_code),
                    onDismiss = { showDialog = false },
                    onConfirm = {
                        onDeleteClicked(code)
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
                        if (code.quantity == 0 || isLongSelected(code)) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                        else (rowColor)
                    )
                    .combinedClickable(
                        onClick = { onRowClicked(code) },
                        onLongClick = { onRowLongClicked(code) }
                    )
            ) {
                if (showDelUpdIcon(code)) {
                    EditIcon(onEditClicked = { onEditClicked(code) })
                }

                if (showCheckBox(code)) {
                    IconButton(onClick = { onRowClicked(code) }) {
                        Icon(
                            imageVector = if (isLongSelected(code)) Icons.TwoTone.CheckBox else Icons.TwoTone.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (isLongSelected(code)) Color.Black.copy(0.7f) else Color.Black
                        )
                    }
                }

                // Each cell in the row
                TableCellContainer(code.codeName, headerTableTitlesWithWeight[0].second)
                TableCellContainer(code.sharedFarmerName, headerTableTitlesWithWeight[1].second)
                TableCellContainer(code.farmerName, headerTableTitlesWithWeight[2].second)
                TableCellContainer(code.product, headerTableTitlesWithWeight[3].second)
                TableCellContainer(code.quantity.toFormattedString(), headerTableTitlesWithWeight[4].second)

                if (showDelUpdIcon(code)) {
                    DeleteIcon(onDeleteClicked = { showDialog = true })
                }
            }
        }
        item {
            val sumOfQuantity = remember(codes) {  codes.sumOf { it.quantity } }
            val sumOfGrandTotalWeights = headerTableTitlesWithWeight.sumOf { it.second.toDouble() } - headerTableTitlesWithWeight[4].second.toDouble()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(
                                colorResource(id = R.color.Add_Loan_Date_Picker_background).copy(0.5f),
                                colorResource(id = R.color.Add_Loan_Date_Picker_background1).copy(0.6f)
                            )
                        )
                    )
            ) {
                TableCellContainer(
                    title = stringResource(id = R.string.grand_total_code_table),
                    fontWeight = FontWeight.Bold,
                    weight = sumOfGrandTotalWeights.toFloat()
                )
                TableCellContainer(
                    title = sumOfQuantity.toString(),
                    fontWeight = FontWeight.SemiBold,
                    weight = headerTableTitlesWithWeight[4].second
                )
            }
        }
    }
}
