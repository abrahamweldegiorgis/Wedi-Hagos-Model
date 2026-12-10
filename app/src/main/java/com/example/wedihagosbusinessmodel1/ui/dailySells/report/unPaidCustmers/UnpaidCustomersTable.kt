package com.example.wedihagosbusinessmodel1.ui.dailySells.report.unPaidCustmers

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells

@Composable
fun UnpaidCustomersTable(
    unpaidSells: List<Sells>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (Sells) -> Boolean,
    onRowClicked: (Sells) -> Unit,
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
        itemsIndexed(unpaidSells, key = { _, sell -> sell.sellId }) { index,sell ->

            val isEven = index % 2 == 0

            val baseColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            val rowColor = if (isSelected(sell)) colorResource(id = R.color.Detail_Loan_Table_Row_Selected) else baseColor

            val paymentDate = if (sell.paymentDate == sell.date) " " else sell.paymentDate.toShortDateString()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(
                        if (sell.quantity == 0 || sell.total == 0.0) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                        else rowColor
                    )
                    .clickable { onRowClicked(sell) }
            ) {
                // Each cell in the row
                TableCellContainer(sell.customerName, headerTableTitlesWithWeight[0].second)
                TableCellContainer(sell.product, headerTableTitlesWithWeight[1].second)
                TableCellContainer(sell.quantity.toFormattedString(), headerTableTitlesWithWeight[2].second)
                TableCellContainer(sell.total.toFormattedString(), headerTableTitlesWithWeight[3].second, showSymbol = true)
                TableCellContainer(paymentDate, headerTableTitlesWithWeight[4].second)
            }
        }

        item {

            val sumOfQuantity = remember(unpaidSells) { unpaidSells.sumOf { it.quantity } }
            val sumOfTotal = remember(unpaidSells) { unpaidSells.sumOf { it.total } }

            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble()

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
                TableCellContainer(title = stringResource(id = R.string.grand_total_unpaid_sells_table), fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[2].second)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[3].second, showSymbol = true)
                TableCellContainer(title = " ", weight = headerTableTitlesWithWeight[4].second)
            }
        }
    }
}