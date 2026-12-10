package com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.twotone.CheckBox
import androidx.compose.material.icons.twotone.CheckBoxOutlineBlank
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomDatePicker
import com.example.wedihagosbusinessmodel1.components.EditAllButton
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AllFacturListTable(
    groupedFarmerPayments: List<GroupedFarmerPayment>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    allFacturListViewModel: AllFacturListViewModel,
    snackBarController: SnackbarController
) {

    val selectedPaymentKeys = remember { mutableStateListOf<PaymentKey>() }

    fun isSelected(item: GroupedFarmerPayment): Boolean {
        return selectedPaymentKeys.contains(item.key)
    }

    fun toggleSelection(item: GroupedFarmerPayment) {
        if (selectedPaymentKeys.contains(item.key)) selectedPaymentKeys.remove(item.key)
        else selectedPaymentKeys.add(item.key)
    }

    val mContext = LocalContext.current

    CustomDatePicker(
        showDatePicker = allFacturListViewModel.showDatePicker,
        onDoneClick = {
            allFacturListViewModel.tokenDateState = it
            allFacturListViewModel.showDatePicker = false
        },
        onDismiss = { allFacturListViewModel.showDatePicker = false }
    )

    var showDialogUpdate by remember { mutableStateOf(false) }

    if(selectedPaymentKeys.isNotEmpty()) {
        EditAllButton(
            title = stringResource(id = R.string.edit_button_all_factur_list_table,selectedPaymentKeys.size),
            onClick = { showDialogUpdate = true }
        )
    }

    if (showDialogUpdate) {
        Dialog(
            onDismissRequest = { showDialogUpdate = false },
            content = {
                LazyColumn(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(
                            1.dp,
                            colorResource(id = R.color.Deal_addFarmer_box_border),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(top = 5.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
                ) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(id = R.string.edit_title_all_factur_list),
                                textDecoration = TextDecoration.Underline,
                                fontSize = 20.sp,
                                fontFamily = tigrinyaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontStyle = FontStyle.Italic,
                                color = colorResource(id = R.color.Detail_Deal_card_background)
                            )

                            IconButton(onClick = { showDialogUpdate = false }) {
                                Icon(
                                    imageVector = Icons.Default.Cancel,
                                    contentDescription = null,
                                    tint = colorResource(
                                        id = R.color.Deal_addFarmer_button_border_onFocused
                                    ).copy(0.7f)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colorResource(id = R.color.white))
                                .padding(10.dp)
                        ) {
                            TextField(
                                label = { Text(text = stringResource(id = R.string.taker_name_header), fontFamily = tigrinyaFontFamily,color = MaterialTheme.colorScheme.onSecondary) },
                                value = allFacturListViewModel.takerNameState,
                                onValueChange = { allFacturListViewModel.takerNameState = it },
                                modifier = Modifier.fillMaxWidth(0.9f),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor =  Color.Transparent.copy(0.04f),
                                    unfocusedContainerColor =  Color.Transparent.copy(0.04f)
                                ),
                                textStyle = TextStyle(
                                    fontSize = 20.sp,
                                    fontFamily = tigrinyaFontFamily,
                                    color = colorResource(id = R.color.Add_Loan_Date_Picker_Title).copy(0.9f)
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.padding(4.dp))

                            TextField(
                                label = { Text(text = stringResource(id = R.string.token_date_header), fontFamily = tigrinyaFontFamily,color = MaterialTheme.colorScheme.onSecondary) },
                                value = allFacturListViewModel.tokenDateState?.toShortDateString() ?: "",
                                onValueChange = { },
                                modifier = Modifier.fillMaxWidth(0.9f),
                                readOnly = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor =  Color.Transparent.copy(0.04f),
                                    unfocusedContainerColor =  Color.Transparent.copy(0.04f)
                                ),
                                textStyle = TextStyle(
                                    fontSize = 20.sp,
                                    fontFamily = tigrinyaFontFamily,
                                    color = colorResource(id = R.color.Add_Loan_Date_Picker_Title).copy(0.9f)
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                trailingIcon = {
                                    Row {
                                        if (allFacturListViewModel.tokenDateState != null) {
                                            IconButton(onClick = {
                                                allFacturListViewModel.tokenDateState = null
                                            }) {
                                                Icon(
                                                    imageVector = Icons.Filled.Cancel,
                                                    contentDescription = "Clear date",
                                                    tint = colorResource(id = R.color.Add_Loan_Date_Picker_Title).copy(0.7f)
                                                )
                                            }
                                        }

                                        IconButton(onClick = {
                                            allFacturListViewModel.showDatePicker = true
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = "Pick date",
                                                tint = colorResource(id = R.color.Add_Loan_Date_Picker_Title).copy(0.6f)
                                            )
                                        }
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.padding(8.dp))

                            Row {
                                Button(
                                    onClick = {
                                        val takerName = allFacturListViewModel.takerNameState.trim()
                                        val tokenDate = allFacturListViewModel.tokenDateState

                                        if (takerName.isNotEmpty() && tokenDate != null) {
                                            // For multiple selected rows
                                            allFacturListViewModel.upsertTokenFactur(
                                                paymentKey = selectedPaymentKeys.toList(),
                                                takerName = takerName,
                                                tokenDate = tokenDate
                                            )
                                            selectedPaymentKeys.clear()
                                            allFacturListViewModel.takerNameState = ""
                                            allFacturListViewModel.tokenDateState = null
                                            showDialogUpdate = false

                                        } else {
                                            snackBarController.showSnackbar(message = mContext.getString( R.string.empty_field_message))
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.update),
                                        fontSize = 18.sp,
                                        fontFamily = tigrinyaFontFamily
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
            .border(1.dp, Color.White.copy(0.3f))
            .background(colorResource(id = R.color.Detail_Loan_Table_Header_background1))
            .background(colorResource(id = R.color.Add_Loan_Date_Picker_background).copy(0.15f))
    ) {
        headerTableTitlesWithWeight.forEach { (title, weight) ->
            TableHeaderCell(title = title, weight = weight)
        }
    }

    // Table Rows
    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 700.dp)) {
        itemsIndexed(groupedFarmerPayments,key = { _, groupedFarmerPayment -> groupedFarmerPayment.key.toBundleKey() }) { index, farmerPayment ->

            val rowColor = if (index % 2 == 0) colorResource(id = R.color.Detail_Loan_Table_cell_background_even)
            else  colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)


            val tokenDateFormatted = if (farmerPayment.tokenDate != null)  farmerPayment.tokenDate.toShortDateString()  else ""

            val rowColorSelected = if (!isSelected(farmerPayment)) {
                colorResource(id = R.color.Add_Loan_Date_Picker_background).copy(0.12f)
            } else {
                colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
            }

            val notFoundString = stringResource(id = R.string.not_found)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(rowColor)
                    .background(
                        if (farmerPayment.farmerName == notFoundString || farmerPayment.total == 0.0) Color.Red.copy(0.8f)
                        else rowColorSelected
                    )
                    .combinedClickable(
                        onClick = {
                            if (selectedPaymentKeys.isNotEmpty() && farmerPayment.farmerName != notFoundString) {
                                toggleSelection(farmerPayment)
                            }
                        },
                        onLongClick = {
                            if (farmerPayment.farmerName != notFoundString)
                                toggleSelection(farmerPayment)
                        }
                    )
            ) {
                if (selectedPaymentKeys.isNotEmpty() && farmerPayment.farmerName != notFoundString) {
                    IconButton(onClick = { toggleSelection(farmerPayment) }) {
                        Icon(
                            imageVector = if (isSelected(farmerPayment)) Icons.TwoTone.CheckBox else Icons.TwoTone.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = if (isSelected(farmerPayment)) Color.Black.copy(0.7f) else Color.Black
                        )
                    }
                }

                // Each cell in the row
                TableCellContainer(farmerPayment.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                TableCellContainer(farmerPayment.sharedFarmerName, headerTableTitlesWithWeight[1].second)
                TableCellContainer(farmerPayment.farmerName, headerTableTitlesWithWeight[2].second)
                TableCellContainer(farmerPayment.product, headerTableTitlesWithWeight[3].second)
                TableCellContainer(farmerPayment.quantity.toFormattedString(), headerTableTitlesWithWeight[4].second)
                TableCellContainer(farmerPayment.total.toFormattedString(), headerTableTitlesWithWeight[5].second, showSymbol = true)
                TableCellContainer(farmerPayment.status, headerTableTitlesWithWeight[6].second)
                TableCellContainer(farmerPayment.takerName, headerTableTitlesWithWeight[7].second)
                TableCellContainer(tokenDateFormatted, headerTableTitlesWithWeight[8].second)
            }
        }

        item {
            val sumOfQuantity = remember(groupedFarmerPayments) {  groupedFarmerPayments.sumOf { it.quantity } }
            val sumOfTotal = remember(groupedFarmerPayments) { groupedFarmerPayments.sumOf { it.total } }

            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble() +
                        headerTableTitlesWithWeight[2].second.toDouble() + headerTableTitlesWithWeight[3].second.toDouble()

            val grandTotalWeights2 = headerTableTitlesWithWeight[6].second.toDouble() + headerTableTitlesWithWeight[7].second.toDouble() +
                        headerTableTitlesWithWeight[8].second.toDouble()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .border(0.5.dp, Color.Black.copy(0.13f))
                    .background(colorResource(id = R.color.Detail_Loan_Tab_background).copy(0.9f))
            ) {
                TableCellContainer(title = stringResource(id = R.string.grand_total_all_factur_list_table), fontWeight = FontWeight.Bold, weight = grandTotalWeights.toFloat())
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[4].second)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[5].second, showSymbol = true)
                TableCellContainer(title = "", weight = grandTotalWeights2.toFloat())
            }
        }
    }
}

data class PaymentKey(
    val date: LocalDate,
    val farmerName: String,
    val sharedFarmerName: String,
    val product: String
)

// Convert PaymentKey to a unique string representation
fun PaymentKey.toBundleKey(): String =
    "${date.toEpochDay()}|$farmerName|$sharedFarmerName|$product"

data class GroupedFarmerPayment(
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
    val address: String,
    val takerName: String = "",
    val tokenDate: LocalDate? = null
)