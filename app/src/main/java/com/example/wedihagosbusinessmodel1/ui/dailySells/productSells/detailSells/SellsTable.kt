package com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.CheckBox
import androidx.compose.material.icons.twotone.CheckBoxOutlineBlank
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.statusBackgroundColor
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.DeleteIcon
import com.example.wedihagosbusinessmodel1.components.EditIcon
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SellsTable(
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
    onStatusUpdated: (Sells, String) -> Unit,
    showGabyaSection: Boolean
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
        itemsIndexed(items = sells, key = { _, sell -> sell.sellId }) { index, sell ->

            val isEven = index % 2 == 0

            val baseColor = if (isEven)  colorResource(id = R.color.Detail_Loan_Table_cell_background_even)  else  colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            val rowColor = if (isSelected(sell))  colorResource(id = R.color.Detail_Loan_Table_Row_Selected)  else baseColor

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
                        if (sell.quantity == 0 || sell.total == 0.0 || isLongSelected(sell)) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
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
                    IconButton(onClick = { onRowClicked(sell) }) {
                        Icon(
                            imageVector = if (isLongSelected(sell)) Icons.TwoTone.CheckBox else Icons.TwoTone.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (isLongSelected(sell)) Color.Black.copy(0.7f) else Color.Black
                        )
                    }
                }

                // Each cell in the row
                TableCellContainer(sell.code, headerTableTitlesWithWeight[0].second)
                if (showGabyaSection) {
                    TableCellContainerWIthList(sell.gabyaNumberAndIsCompleted, headerTableTitlesWithWeight[1].second)
                }
                TableCellContainer(sell.customerName, headerTableTitlesWithWeight[2].second)
                TableCellContainer(sell.quantity.toFormattedString(), headerTableTitlesWithWeight[3].second)
                TableCellContainer(sell.kg.toFormattedString(), headerTableTitlesWithWeight[4].second)
                if (showGabyaSection) {
                    TableCellContainer(sell.pureKg.toFormattedString(), headerTableTitlesWithWeight[5].second)
                }
                TableCellContainer(sell.price.toFormattedString(), headerTableTitlesWithWeight[6].second,showSymbol = true)
                TableCellContainer(sell.total.toFormattedString(), headerTableTitlesWithWeight[7].second,showSymbol = true)
                TableCellContainerWithStatus(
                    value = sell.status,
                    onValueChanged = { newStatus -> onStatusUpdated(sell, newStatus) },
                    statusList = statusList,
                    backgroundColor = sell.status.statusBackgroundColor(),
                    weight = headerTableTitlesWithWeight[8].second
                )

                if (showDelUpdIcon(sell)) {
                    DeleteIcon(onDeleteClicked = { showDialog = true })
                }
            }
        }
        item {
            val sumOfQuantity = remember(sells) {  sells.sumOf { it.quantity } }
            val sumOfKg = remember(sells) { sells.sumOf { it.kg } }
            val sumOfPureKg = remember(sells) { sells.sumOf { it.pureKg } }
            val sumOfTotal = remember(sells) { sells.sumOf { it.total } }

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
                TableCellContainer(title = stringResource(id = R.string.grand_total_sell), fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[3].second)
                TableCellContainer(title = sumOfKg.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[4].second)
                if (showGabyaSection) {
                    TableCellContainer(title = sumOfPureKg.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[5].second)
                }
                TableCellContainer(title = "", fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[6].second)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[7].second, showSymbol = true)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[8].second)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RowScope.TableCellContainerWIthList(
    gabyaNumberAndIsCompletedList: List<Pair<String, Boolean>>,
    weight: Float = 1f,
    fontFamily: FontFamily = tigrinyaFontFamily,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .border(0.7.dp, Color.Black.copy(0.07f))
            .fillMaxHeight()
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        FlowRow(
            maxItemsInEachRow = 3,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
        ) {
            gabyaNumberAndIsCompletedList.forEach { gabyaNumber ->
                Text(
                    // remove the coma for the last item
                    text = if (gabyaNumberAndIsCompletedList.last().first == gabyaNumber.first) " ${gabyaNumber.first} " else " ${gabyaNumber.first},",
                    fontSize = 16.sp,
                    fontFamily = fontFamily,
                    fontWeight = fontWeight,
                    maxLines = 3,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (gabyaNumber.second) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (gabyaNumber.second) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused) else colorResource(id = R.color.Detail_Loan_Table_cell_text1),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RowScope.TableCellContainerWithStatus(
    weight: Float,
    value: String,
    onValueChanged: (String) -> Unit,
    statusList: List<String>,
    backgroundColor: Color,
    fontFamily: FontFamily = tigrinyaFontFamily,
    fontWeight: FontWeight = FontWeight.Bold
) {

    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .padding(1.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(0.7.dp, Color.Black.copy(0.07f), RoundedCornerShape(4.dp))
            .background(backgroundColor)
    ) {
        TextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            maxLines = 1,
            textStyle = TextStyle.Default.copy(
                fontSize = 18.sp,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontStyle = FontStyle.Normal,
                color = Color.Black.copy(0.8f)
            ),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent
            ),
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
            containerColor = Color.White
        ) {
            statusList.forEach { status ->
                DropdownMenuItem(
                    onClick = {
                        onValueChanged(status)
                        expanded = false
                    },
                    text = {
                        Text(
                            text = status,
                            fontSize = 18.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Normal,
                            color = Color.Black
                        )
                    }
                )
            }
        }
    }
}
