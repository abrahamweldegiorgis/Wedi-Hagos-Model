package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wedihagosbusinessmodel1.ImportantObjects.HALF_PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.PEPPER
import com.example.wedihagosbusinessmodel1.ImportantObjects.PER_KG
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment

@Composable
fun FarmerFacturTable(
    farmerPayments: List<FarmerPayment>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>
) {

    val bgr = colorResource(id = R.color.Detail_Loan_Tab_background)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .border(1.dp, Color.White.copy(0.3f))
            .background(
                bgr.copy(0.15f)
                    .compositeOver(colorResource(id = R.color.Detail_Loan_Table_Header_background1))
            )
    ) {
        headerTableTitlesWithWeight.forEach { (title, weight) ->
            TableHeaderCell(title = title, weight = weight)
        }
    }

    //Group by farmerSells and add the quantity, farmerKg and total
    val rows = remember(farmerPayments) {
        farmerPayments.groupBy { it.farmerSells }
            .map { (farmerSells, farmerPayments) ->
                val quantity = farmerPayments.sumOf { it.quantity }
                val farmerKg = farmerPayments.sumOf { it.farmerKg }
                val productTransport = farmerPayments.sumOf { it.productTransport }
                val total = farmerPayments.sumOf { it.total }
                FarmerPaymentRow(
                    key = "${farmerPayments.first().code}|$farmerSells",
                    quantity = quantity,
                    farmerKg = farmerKg,
                    farmerSells = farmerSells,
                    productTransportType = farmerPayments.first().productTransportType,
                    productTransport = productTransport,
                    total = total,
                    status = farmerPayments.first().status
                )
            }.sortedByDescending { it.farmerSells }
    }

    // Table Rows
    LazyColumn(modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 500.dp)) {
        itemsIndexed(rows, key = { _, row -> row.key }) { index, farmerPayment ->

            val isEven = index % 2 == 0
            val rowColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)

            val farmerSellsNet = if (farmerPayment.productTransportType == PER_KG && farmerPayment.farmerKg != 0.0) { farmerPayment.farmerSells - (farmerPayment.productTransport / farmerPayment.farmerKg) }
            else farmerPayment.farmerSells

            val totalNet = if (farmerPayment.productTransportType == PER_KG) farmerPayment.total
            else { farmerPayment.total + farmerPayment.productTransport }


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(bgr.copy(0.15f).compositeOver(rowColor))
            ) {
                // Each cell in the row
                TableCellContainer(farmerPayment.quantity.toFormattedString(), headerTableTitlesWithWeight[0].second)
                TableCellContainer(farmerPayment.farmerKg.toFormattedString(), headerTableTitlesWithWeight[1].second)
                TableCellContainer(farmerSellsNet.toFormattedString(), headerTableTitlesWithWeight[2].second,showSymbol = true)
                TableCellContainer(totalNet.toFormattedString(), headerTableTitlesWithWeight[3].second,showSymbol = true)
            }
        }

        item {
            val sumOfQuantity = remember(farmerPayments) { farmerPayments.sumOf { it.quantity } }
            val sumOfProductTransport = remember(farmerPayments) { farmerPayments.sumOf { it.productTransport } }
            val sumOfTotalWithTransport = remember(farmerPayments) { farmerPayments.sumOf { it.total + it.productTransport } }
            val sumOfTotal = remember(farmerPayments) { farmerPayments.sumOf { it.total } }

            val eachProductTransport = sumOfProductTransport/sumOfQuantity
            val halfOfTotal = sumOfTotal/2

            val totalProductTransportWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble() + headerTableTitlesWithWeight[2].second.toDouble()
            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble()

            val gabyaString = if (farmerPayments.first().product == PEPPER) stringResource(id = R.string.kisha) else stringResource(id = R.string.gabya)

            val textColor = colorResource(id = R.color.white).copy(0.7f)

            if (farmerPayments.first().productTransportType == PER_KG){
                Row(modifier = Modifier.facturCellModifier(bgr)) {
                    TableCellContainer(title = stringResource(id = R.string.grand_total_farmer_payment), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[0].second + headerTableTitlesWithWeight[1].second, textColor = textColor)
                    TableCellContainer(title = "${sumOfQuantity.toFormattedString()} $gabyaString ", fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[2].second, textColor = textColor)
                    TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[3].second, textColor = textColor, showSymbol = true)
                }
            } else {
                Row(modifier = Modifier.facturCellModifier(bgr)) {
                    TableCellContainer(title = stringResource(id = R.string.total_header), fontWeight = FontWeight.SemiBold, weight = grandTotalWeights.toFloat(), textColor = textColor)
                    TableCellContainer(title = "${sumOfQuantity.toFormattedString()}  $gabyaString", fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[2].second, textColor = textColor)
                    TableCellContainer(title = sumOfTotalWithTransport.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[3].second, textColor = textColor, showSymbol = true)
                }

                Row(modifier = Modifier.facturCellModifier(bgr)) {
                    TableCellContainer(title = stringResource(id = R.string.transportation_cost, ":") , fontWeight = FontWeight.SemiBold, weight = (headerTableTitlesWithWeight[0].second + headerTableTitlesWithWeight[1].second), textColor = textColor)
                    TableCellContainer(title = " ${sumOfQuantity.toFormattedString()} x ${eachProductTransport.toFormattedString()}", fontWeight = FontWeight.SemiBold, weight = (headerTableTitlesWithWeight[2].second), textColor = textColor)
                    TableCellContainer(title = sumOfProductTransport.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[3].second, textColor = textColor, showSymbol = true, showNegativeSymbol = true)
                }

                Row(modifier = Modifier.facturCellModifier(bgr)) {
                    TableCellContainer(title = stringResource(id = R.string.grand_total_farmer_payment), fontWeight = FontWeight.SemiBold, weight = totalProductTransportWeights.toFloat(), textColor = textColor)
                    TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[3].second, textColor = textColor, showSymbol = true)
                }
            }

            if (farmerPayments.first().status == HALF_PAID){
                Row(modifier = Modifier.facturCellModifier(colorResource(id = R.color.Deal_FloatingButton_background).copy(0.39f))) {
                    TableCellContainer(title = stringResource(id = R.string.half_total_farmer_payment), fontWeight = FontWeight.SemiBold, weight = totalProductTransportWeights.toFloat(), textColor = textColor)
                    TableCellContainer(title = halfOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[3].second, textColor = textColor, showSymbol = true)
                }
            }
        }
    }
}

data class FarmerPaymentRow(
    val key: String,
    val quantity: Int,
    val farmerKg: Double,
    val farmerSells: Double,
    val productTransport: Double,
    val total: Double,
    val productTransportType: String,
    val status: String
)

@Composable
private fun Modifier.facturCellModifier(bgr: Color = colorResource(id = R.color.Detail_Loan_Tab_background).copy(alpha = 0.9f)): Modifier {
    return this
        .fillMaxWidth()
        .height(IntrinsicSize.Max)
        .border(0.5.dp, Color.Black.copy(alpha = 0.13f))
        .background(bgr)
}