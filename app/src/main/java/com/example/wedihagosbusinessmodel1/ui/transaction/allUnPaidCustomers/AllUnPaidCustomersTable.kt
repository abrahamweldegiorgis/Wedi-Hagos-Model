package com.example.wedihagosbusinessmodel1.ui.transaction.allUnPaidCustomers

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.LATE_PAYMENT
import com.example.wedihagosbusinessmodel1.ImportantObjects.PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@Composable
fun AllUnPaidCustomersTable(
    unpaidSells: List<Sells> = emptyList(),
    headerTableTitlesWithWeight: List<Pair<String, Float>> = emptyList(),
    allUnPaidCustomersViewModel: AllUnPaidCustomersViewModel
) {

    Row(
        modifier = Modifier
            .padding(end = 8.dp)
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .border(1.dp, Color.White.copy(0.3f))
            .background(colorResource(id = R.color.Detail_Loan_Table_Header_background1))

    ) {
        headerTableTitlesWithWeight.forEach { (title, weight) ->
            Box(
                modifier = Modifier
                    .weight(weight)
                    .fillMaxHeight()
                    .border(1.dp, Color.White.copy(0.13f))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontFamily = tigrinyaFontFamily,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = colorResource(id = R.color.Detail_Loan_Table_Header_text1)
                )
            }
        }
    }

    // Table Rows
    LazyColumn(
        modifier = Modifier
            .padding(end = 8.dp)
            .fillMaxWidth()
    ) {
        itemsIndexed(items = unpaidSells, key = { _, sell -> sell.sellId }
        ) { index, sell ->

            val isEven = index % 2 == 0
            val baseColor = if (isEven) { colorResource(id = R.color.Detail_Loan_Table_cell_background_even) } else { colorResource(id = R.color.Detail_Loan_Table_cell_background_odd) }
            val rowColor = if (allUnPaidCustomersViewModel.isSelected(sell)) { colorResource(id = R.color.Detail_Loan_Table_Row_Selected) } else baseColor

            val status = if (sell.paymentDate == LocalDate.now()) PAID else LATE_PAYMENT

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(
                        if (sell.quantity == 0 || sell.total == 0.0) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                        else rowColor
                    )
                    .selectable(
                        selected = allUnPaidCustomersViewModel.isSelected(sell),
                        onClick = { allUnPaidCustomersViewModel.toggleSelection(sell) })

            ) {
                // Each cell in the row
                TableCellContainer(sell.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                TableCellContainer(sell.customerName, headerTableTitlesWithWeight[1].second)
                TableCellContainer(sell.product, headerTableTitlesWithWeight[2].second)
                TableCellContainer(sell.quantity.toFormattedString(), headerTableTitlesWithWeight[3].second)
                TableCellContainer(sell.total.toFormattedString(), headerTableTitlesWithWeight[4].second, showSymbol = true)
                TableCellContainerWithButton(
                    title = stringResource(id = R.string.pay_button_all_unpaid_customers_table),
                    weight = headerTableTitlesWithWeight[5].second,
                    onPayButtonClicked = { allUnPaidCustomersViewModel.updateSellsStatusAndPaymentDate(sell, status) },
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.W600,
                    fontSize = 17.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }
        item {

            val sumOfTotal = remember(unpaidSells) {  unpaidSells.sumOf { it.total } }
            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble() + headerTableTitlesWithWeight[2].second.toDouble() + headerTableTitlesWithWeight[3].second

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
                TableCellContainer(
                    title = stringResource(id = R.string.grand_total_all_unpaid_customers_table),
                    fontWeight = FontWeight.Bold,
                    weight = grandTotalWeights.toFloat()
                )
                TableCellContainer(
                    title = sumOfTotal.toFormattedString(),
                    fontWeight = FontWeight.Bold,
                    weight = headerTableTitlesWithWeight[4].second,
                    showSymbol = true
                )
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[5].second)
            }
        }
    }
}

@Composable
private fun RowScope.TableCellContainerWithButton(
    title: String,
    weight: Float = 1f,
    onPayButtonClicked: () -> Unit,
    fontFamily: FontFamily = tigrinyaFontFamily,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSize: TextUnit = 16.sp,
    fontStyle: FontStyle = FontStyle.Normal

) {
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .weight(weight)
            .border(0.7.dp, Color.Black.copy(0.07f))
            .fillMaxHeight()
            .background(
                if (title.toDoubleOrNull() == 0.0) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.8f)
                else Color.Transparent
            ),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = { showDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(id = R.color.Deal_FloatingButton_background).copy(0.8f),
                contentColor = Color.Transparent
            )
        ) {
            Text(
                text = title,
                fontSize = fontSize,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontStyle = fontStyle,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
                color = colorResource(id = R.color.Detail_Loan_Table_Total_cell_text),
            )
        }
    }

    if (showDialog) {
        CustomAlertDialog(
            title = stringResource(id = R.string.payment_title_all_unpaid_customers),
            content = stringResource(id = R.string.payment_content_all_unpaid_customers),
            onDismiss = { showDialog = false },
            onConfirm = {
                onPayButtonClicked.invoke()
                showDialog = false
            }
        )
    }
}
