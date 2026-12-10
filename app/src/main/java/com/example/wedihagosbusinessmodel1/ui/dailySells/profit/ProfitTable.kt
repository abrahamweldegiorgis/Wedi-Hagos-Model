package com.example.wedihagosbusinessmodel1.ui.dailySells.profit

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment

@Composable
fun ProfitTable(
    farmerPayments: List<FarmerPayment>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (FarmerPayment) -> Boolean,
    onRowClick: (FarmerPayment) -> Unit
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
        itemsIndexed(items = farmerPayments, key = { _, farmerPayment -> farmerPayment.farmerPaymentId }) { index, farmerPayment ->

            val isEven = index % 2 == 0

            val baseColor = if (isEven)  colorResource(id = R.color.Detail_Loan_Table_cell_background_even)  else  colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            val rowColor = if (isSelected(farmerPayment))  colorResource(id = R.color.Detail_Loan_Table_Row_Selected)  else baseColor

            val totalBag = colorResource(id = R.color.Deal_addFarmer_button_background).copy(0.25f)
            val profitBag = colorResource(id = R.color.Deal_addFarmer_button_background).copy(0.7f)

            val kgCommission = farmerPayment.pureKg - farmerPayment.farmerKg
            val totalKgCommission = (farmerPayment.pureKg - farmerPayment.farmerKg) * farmerPayment.price
            val sellsCommission = farmerPayment.price - farmerPayment.farmerSells
            val totalSellsCommission = (farmerPayment.price - farmerPayment.farmerSells) * farmerPayment.farmerKg
            val totalProfit = totalKgCommission + totalSellsCommission + farmerPayment.productTransport

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(rowColor)
                    .clickable { onRowClick(farmerPayment) }

            ) {
                // Each cell in the row
                TableCellContainer(farmerPayment.code, headerTableTitlesWithWeight[0].second)
                TableCellContainer(farmerPayment.quantity.toFormattedString(), headerTableTitlesWithWeight[1].second)
                TableCellContainer(kgCommission.toFormattedString(), headerTableTitlesWithWeight[2].second)
                TableCellContainer(farmerPayment.price.toFormattedString(), headerTableTitlesWithWeight[3].second, showSymbol = true)
                TableCellContainer(totalKgCommission.toFormattedString(), headerTableTitlesWithWeight[4].second, showSymbol = true, backgroundColor = totalBag)
                TableCellContainer(farmerPayment.farmerKg.toFormattedString(), headerTableTitlesWithWeight[5].second)
                TableCellContainer(sellsCommission.toFormattedString(), headerTableTitlesWithWeight[6].second, showSymbol = true)
                TableCellContainer(totalSellsCommission.toFormattedString(), headerTableTitlesWithWeight[7].second, showSymbol = true, backgroundColor = totalBag)
                TableCellContainer(farmerPayment.productTransport.toFormattedString(), headerTableTitlesWithWeight[8].second, showSymbol = true, backgroundColor = totalBag)
                TableCellContainer(totalProfit.toFormattedString(), headerTableTitlesWithWeight[9].second, showSymbol = true, backgroundColor = profitBag)
            }
        }

        item {
            val sumOfQuantity = farmerPayments.sumOf { it.quantity }
            val sumOfTotalKgCommission = farmerPayments.sumOf { (it.pureKg - it.farmerKg) * it.price  }
            val sumOfTotalSellsCommission = farmerPayments.sumOf { (it.price - it.farmerSells) * it.farmerKg }
            val sumOfTotalProductTransport = farmerPayments.sumOf { it.productTransport }
            val sumOfTotal = sumOfTotalKgCommission + sumOfTotalSellsCommission + sumOfTotalProductTransport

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
                TableCellContainer(title = stringResource(id = R.string.total_header), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[0].second)
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[1].second)
                TableCellContainer(title = "", weight = (headerTableTitlesWithWeight[2].second + headerTableTitlesWithWeight[3].second))
                TableCellContainer(title = sumOfTotalKgCommission.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[4].second, showSymbol = true)
                TableCellContainer(title = "", weight = (headerTableTitlesWithWeight[5].second + headerTableTitlesWithWeight[6].second))
                TableCellContainer(title = sumOfTotalSellsCommission.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[7].second, showSymbol = true)
                TableCellContainer(title = sumOfTotalProductTransport.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[8].second, showSymbol = true)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[9].second, showSymbol = true)
            }
        }
    }
}