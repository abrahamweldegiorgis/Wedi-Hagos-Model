package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment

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
import com.example.wedihagosbusinessmodel1.ImportantObjects.statusBackgroundColor
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells.TableCellContainerWithStatus

@Composable
fun FarmerPaymentTable(
    farmerPayments: List<FarmerPayment>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (FarmerPayment) -> Boolean,
    onRowClicked: (FarmerPayment) -> Unit,
    statusList: List<String>,
    onStatusUpdated: (FarmerPayment, String) -> Unit,
    freeTransportFarmerPayments: List<FarmerPayment>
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
        itemsIndexed(farmerPayments, key = { _, farmerPayment -> farmerPayment.farmerPaymentId }) { index, farmerPayment ->

            val isEven = index % 2 == 0

            val baseColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            val rowColor = if (isSelected(farmerPayment)) colorResource(id = R.color.Detail_Loan_Table_Row_Selected) else baseColor

            val isTransportCostError = if (farmerPayment in freeTransportFarmerPayments) false else farmerPayment.productTransport == 0.0
            val zeroCommission =  farmerPayment.price == farmerPayment.farmerSells

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(
                        if (farmerPayment.quantity == 0 || farmerPayment.pureKg == 0.0 || farmerPayment.price == 0.0 || isTransportCostError)
                            colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                        else rowColor
                    )
                    .clickable { onRowClicked(farmerPayment) }
            ) {

                // Each cell in the row
                TableCellContainer(farmerPayment.code, headerTableTitlesWithWeight[0].second)
                TableCellContainer(farmerPayment.sharedFarmerName, headerTableTitlesWithWeight[1].second)
                TableCellContainer(farmerPayment.farmerName, headerTableTitlesWithWeight[2].second)
                TableCellContainer(farmerPayment.quantity.toFormattedString(), headerTableTitlesWithWeight[3].second)
                TableCellContainer(farmerPayment.pureKg.toFormattedString(), headerTableTitlesWithWeight[4].second)
                TableCellContainer(farmerPayment.farmerKg.toFormattedString(), headerTableTitlesWithWeight[5].second)
                TableCellContainer(farmerPayment.price.toFormattedString(), headerTableTitlesWithWeight[6].second, showSymbol = true, isErrorBag = farmerPayment.price == 0.0 || zeroCommission)
                TableCellContainer(farmerPayment.farmerSells.toFormattedString(), headerTableTitlesWithWeight[7].second,  showSymbol = true,isErrorBag = farmerPayment.farmerSells == 0.0 || zeroCommission)
                TableCellContainer(farmerPayment.productTransport.toFormattedString(), headerTableTitlesWithWeight[8].second, showSymbol = true, showNegativeSymbol = true, isErrorBag = isTransportCostError)
                TableCellContainer(farmerPayment.total.toFormattedString(), headerTableTitlesWithWeight[9].second, showSymbol = true, isErrorBag = farmerPayment.total <= 0.0)
                TableCellContainerWithStatus(
                    value = farmerPayment.status,
                    onValueChanged = { newStatus -> onStatusUpdated(farmerPayment, newStatus) },
                    statusList = statusList,
                    backgroundColor = farmerPayment.status.statusBackgroundColor(),
                    weight = headerTableTitlesWithWeight[10].second
                )
            }
        }

        item {
            val sumOfQuantity = remember(farmerPayments) {  farmerPayments.sumOf { it.quantity } }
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
                TableCellContainer(title = stringResource(id = R.string.grand_total_farmer_payment_table), fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[3].second)
                TableCellContainer(title = sumOfPureKg.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[4].second)
                TableCellContainer(title = sumOfFarmerKg.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[5].second)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[6].second)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[7].second)
                TableCellContainer(title = sumOfProductTransport.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[8].second, showSymbol = true, showNegativeSymbol = true)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[9].second, showSymbol = true)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[10].second)
            }
        }
    }
}