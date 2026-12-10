package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.IN_PROGRESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment

@Composable
fun WarningTable(
    farmerPayments: List<FarmerPayment>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .border(1.dp, Color.White.copy(0.3f))
            .background(colorResource(id = R.color.Detail_Loan_Table_Header_background1))
    ) {
        headerTableTitlesWithWeight.forEach { (title, weight) ->
            TableHeaderCell(title = title, weight = weight, fontSize = 14.sp)
        }
    }

    // Table Rows
    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
        items(farmerPayments, key = { farmerPayment -> farmerPayment.farmerPaymentId }) { farmerPayment ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(
                        if (farmerPayment.status == IN_PROGRESS)  colorResource(id = R.color.Deal_card_background).copy(0.5f)
                         else  colorResource(id = R.color.Detail_Loan_Table_cell_background_even)
                    )
            ) {
                // Each cell in the row
                TableCellContainer(farmerPayment.code, headerTableTitlesWithWeight[0].second, fontSize = 14.sp)
                TableCellContainer(farmerPayment.sharedFarmerName, headerTableTitlesWithWeight[1].second, fontSize = 14.sp)
                TableCellContainer(farmerPayment.farmerName, headerTableTitlesWithWeight[2].second, fontSize = 14.sp)
                TableCellContainer(farmerPayment.quantity.toFormattedString(), headerTableTitlesWithWeight[3].second, fontSize = 14.sp)
                TableCellContainer(farmerPayment.pureKg.toFormattedString(), headerTableTitlesWithWeight[4].second, fontSize = 14.sp)
                TableCellContainer(farmerPayment.farmerKg.toFormattedString(), headerTableTitlesWithWeight[5].second, fontSize = 14.sp)
                TableCellContainer(farmerPayment.price.toFormattedString(), headerTableTitlesWithWeight[6].second, showSymbol = true, fontSize = 14.sp)
                TableCellContainer(farmerPayment.farmerSells.toFormattedString(), headerTableTitlesWithWeight[7].second, showSymbol = true, fontSize = 14.sp)
                TableCellContainer(farmerPayment.productTransport.toFormattedString(), headerTableTitlesWithWeight[8].second, showSymbol = true, showNegativeSymbol = true, fontSize = 14.sp)
                TableCellContainer(farmerPayment.total.toFormattedString(), headerTableTitlesWithWeight[9].second, showSymbol = true, fontSize = 14.sp)
                TableCellContainer(farmerPayment.status, headerTableTitlesWithWeight[10].second, isErrorBag = farmerPayment.status == IN_PROGRESS, fontSize = 14.sp)
            }
        }

        item {
            val sumOfQuantity = remember(farmerPayments) { farmerPayments.sumOf { it.quantity } }
            val sumOfPureKg = remember(farmerPayments) { farmerPayments.sumOf { it.pureKg } }
            val sumOfFarmerKg = remember(farmerPayments) { farmerPayments.sumOf { it.farmerKg } }
            val sumOfProductTransport = remember(farmerPayments) { farmerPayments.sumOf { it.productTransport } }
            val sumOfTotal = remember(farmerPayments) { farmerPayments.sumOf { it.total } }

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
                TableCellContainer(title = stringResource(id = R.string.grand_total_warning_table, farmerPayments.first().sharedFarmerName), fontWeight = FontWeight.Bold, fontSize = 14.sp, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.Bold, fontSize = 14.sp, weight = headerTableTitlesWithWeight[3].second)
                TableCellContainer(title = sumOfPureKg.toFormattedString(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, weight = headerTableTitlesWithWeight[4].second)
                TableCellContainer(title = sumOfFarmerKg.toFormattedString(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, weight = headerTableTitlesWithWeight[5].second)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[6].second + headerTableTitlesWithWeight[7].second)
                TableCellContainer(title = sumOfProductTransport.toFormattedString(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, weight = headerTableTitlesWithWeight[8].second, showSymbol = true, showNegativeSymbol = true)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, weight = headerTableTitlesWithWeight[9].second, showSymbol = true)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[10].second)
            }
        }
    }
}