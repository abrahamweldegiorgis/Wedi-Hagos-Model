package com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.finalLoan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.HALF_PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNPAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists.PaymentKey
import com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists.toBundleKey
import java.time.LocalDate

@Composable
fun UnpaidFarmerFacturTable(
    groupedFacturs: List<GroupedLoanFactur>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>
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
    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 2400.dp)) {
        itemsIndexed(groupedFacturs, key = { _, farmerPayment -> farmerPayment.key.toBundleKey() }) { index, farmerPayment ->

            val isEven = index % 2 == 0
            val rowColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)

            val total = if(farmerPayment.status == UNPAID) farmerPayment.total else (farmerPayment.total/2)
            val totalOfHalfPaidFactur = farmerPayment.total.toFormattedString()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(rowColor)
            ) {
                // Each cell in the row
                TableCellContainer(farmerPayment.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                TableCellContainer(farmerPayment.sharedFarmerName, headerTableTitlesWithWeight[1].second)
                TableCellContainer(farmerPayment.farmerName, headerTableTitlesWithWeight[2].second)
                TableCellContainer(farmerPayment.product, headerTableTitlesWithWeight[3].second)
                TableCellContainer(farmerPayment.quantity.toFormattedString(), headerTableTitlesWithWeight[4].second)
                if (farmerPayment.status == HALF_PAID) TableCellContainerHalfPaidWithSymbol(total.toFormattedString(),totalOfHalfPaidFactur, headerTableTitlesWithWeight[5].second)
                else TableCellContainer(total.toFormattedString(), headerTableTitlesWithWeight[5].second, showSymbol = true)
                TableCellContainer(farmerPayment.status, headerTableTitlesWithWeight[6].second)
            }
        }

        item {
            val unPaidFacturs = remember(groupedFacturs) {  groupedFacturs.filter { it.status == UNPAID }.sumOf { it.total } }
            val halfPaidFacturs = remember(groupedFacturs) { groupedFacturs.filter { it.status == HALF_PAID }.sumOf { it.total } }

            val sumOfQuantity = groupedFacturs.sumOf { it.quantity }
            val sumOfTotal = unPaidFacturs + halfPaidFacturs/2

            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble() +
                        headerTableTitlesWithWeight[2].second.toDouble() + headerTableTitlesWithWeight[3].second.toDouble()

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
                TableCellContainer(title = stringResource(id = R.string.grand_total_farmer_payment), fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[4].second)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[5].second, showSymbol = true)
                TableCellContainer(title = " ", weight = headerTableTitlesWithWeight[6].second)
            }
        }
    }
}

data class GroupedLoanFactur(
    val key: PaymentKey,
    val farmerPaymentId: Int,
    val code: String,
    val sharedFarmerName: String,
    val farmerName: String,
    val quantity: Int,
    val pureKg: Double,
    val farmerKg: Double,
    val price: Double,
    val farmerSells: Double,
    val productTransportType: String,
    val productTransport: Double,
    val total: Double,
    val status: String,
    val date: LocalDate,
    val product: String,
    val address: String
)

@Composable
private fun RowScope.TableCellContainerHalfPaidWithSymbol(
    title: String,
    title1: String,
    weight: Float = 1f,
    fontFamily: FontFamily = tigrinyaFontFamily,
    fontWeight: FontWeight = FontWeight.Normal,
    textColor: Color = colorResource(id = R.color.Detail_Loan_Table_cell_text1)
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .border(0.7.dp, Color.Black.copy(0.07f))
            .fillMaxHeight()        ,
        contentAlignment = Alignment.Center
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.currency_us),
                    maxLines = 2,
                    fontWeight = fontWeight,
                    fontSize = 16.sp,
                    overflow = TextOverflow.Ellipsis,
                    color = textColor
                )

                Text(
                    text = title,
                    fontFamily = fontFamily,
                    fontWeight = fontWeight,
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = textColor
                )
            }

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(
                                colorResource(id = R.color.white),
                                colorResource(id = R.color.Sells_Tab_Row_background)
                            )
                        )
                    )
                    .padding(end = 4.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.half_highlight_farmer_payment,title1) ,
                    fontSize = 13.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}