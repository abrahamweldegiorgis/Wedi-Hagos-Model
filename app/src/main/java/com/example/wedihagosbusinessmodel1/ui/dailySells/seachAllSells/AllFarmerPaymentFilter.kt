package com.example.wedihagosbusinessmodel1.ui.dailySells.seachAllSells

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.ImportantObjects.ALL_FARMER_PAYMENT_STATUS
import com.example.wedihagosbusinessmodel1.ImportantObjects.FARMER_PAYMENT_STATUS
import com.example.wedihagosbusinessmodel1.ImportantObjects.statusBackgroundColor
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomStickyHeader
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchFieldStatusAware
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.FarmerPaymentSearchCategory
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.FarmerPaymentViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.label
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.width
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells.TableCellContainerWithStatus
import java.time.LocalDate

@Composable
fun  AllFarmerPaymentFilter(
    dateRange: ClosedRange<LocalDate>?,
    farmerPaymentViewModel: FarmerPaymentViewModel
) {

    val filteredFarmerPayments by farmerPaymentViewModel.filteredFarmerPayments.collectAsStateWithLifecycle()

    val farmerPaymentsInRange by remember(filteredFarmerPayments, dateRange) {
        derivedStateOf {
            val ranged = dateRange?.let { range -> filteredFarmerPayments.filter { it.date in range } } ?: filteredFarmerPayments
            ranged.sortedBy { it.date }
        }
    }

    val searchQuery by farmerPaymentViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by farmerPaymentViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = FarmerPaymentSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(FarmerPaymentSearchCategory.entries).toMap()
    }

    if (farmerPaymentsInRange.isEmpty() && searchQuery.isEmpty()) {
        EmptyItems1(message = stringResource(id = R.string.empty_farmer_payment_list, ""))
    } else {

        CustomSearchFieldStatusAware(
            searchQuery = searchQuery,
            onSearchQueryChange = farmerPaymentViewModel::setSearchQuery,
            searchCategory = searchCategory.label(),
            onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(farmerPaymentViewModel::setSearchCategory) },
            searchOptions = optionLabels,
            width = searchCategory.width,
            queryLabel = FarmerPaymentSearchCategory.Status.label(),
            placeholderText = stringResource(id = R.string.select_status),
            queryOptions = ALL_FARMER_PAYMENT_STATUS
        )

        val headerTableTitlesWithWeight = listOf(
            Pair(stringResource(id = R.string.sells_date_header), 2f),
            Pair(stringResource(id = R.string.product_header), 1.5f),
            Pair(stringResource(id = R.string.code_header), 1f),
            Pair(stringResource(id = R.string.shared_farmer_name_header), 2.2f),
            Pair(stringResource(id = R.string.farmer_name_header), 2.2f),
            Pair(stringResource(id = R.string.quantity_header), 1f),
            Pair(stringResource(id = R.string.pure_kg_header), 1.3f),
            Pair(stringResource(id = R.string.farmer_kg_header), 1.3f),
            Pair(stringResource(id = R.string.price_header), 1.3f),
            Pair(stringResource(id = R.string.farmer_sells_header), 1.3f),
            Pair(stringResource(id = R.string.product_transport_header), 1.3f),
            Pair(stringResource(id = R.string.total_header), 1.5f),
            Pair(stringResource(id = R.string.status_header), 2.3f)
        )

        GroupedFarmerPaymentTable(
            farmerPayments = farmerPaymentsInRange,
            headerTableTitlesWithWeight = headerTableTitlesWithWeight,
            isSelected = { farmerPaymentViewModel.isSelected(it) },
            onRowClicked = { farmerPayment -> farmerPaymentViewModel.toggleSelection(farmerPayment) },
            statusList = FARMER_PAYMENT_STATUS,
            onStatusUpdated = { farmerPayment, newStatus ->
                // Update the status of the farmer payment
                val matchingFarmerPayments = farmerPaymentsInRange.filter { it.code == farmerPayment.code && it.date == farmerPayment.date }

                matchingFarmerPayments.forEach { paymentToUpdate ->
                    farmerPaymentViewModel.updateFarmerPaymentStatus(paymentToUpdate, newStatus)
                }
            }
        )
    }
}



@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupedFarmerPaymentTable(
    farmerPayments: List<FarmerPayment>,
    headerTableTitlesWithWeight: List<Pair<String, Float>>,
    isSelected: (FarmerPayment) -> Boolean,
    onRowClicked: (FarmerPayment) -> Unit,
    statusList: List<String>,
    onStatusUpdated: (FarmerPayment, String) -> Unit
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

        val groupedByDate = farmerPayments.groupBy { it.date }

        groupedByDate.forEach { (date, farmerPaymentsForDate) ->
            stickyHeader { CustomStickyHeader(date.toShortDateString()) }

            itemsIndexed(farmerPaymentsForDate, key = { _, farmerPayment -> farmerPayment.farmerPaymentId }) { index, farmerPayment ->

                val isEven = index % 2 == 0

                val baseColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
                val rowColor = if (isSelected(farmerPayment)) colorResource(id = R.color.Detail_Loan_Table_Row_Selected) else baseColor

                val zeroCommission = farmerPayment.price == farmerPayment.farmerSells

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .border(0.5.dp, Color.Black.copy(0.13f))
                        .background(
                            if (farmerPayment.quantity == 0 || farmerPayment.pureKg == 0.0 || farmerPayment.farmerKg == 0.0 || farmerPayment.price == 0.0 || farmerPayment.farmerSells == 0.0 || farmerPayment.productTransport == 0.0 || farmerPayment.total == 0.0 || farmerPayment.price == farmerPayment.farmerSells)
                                colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                            else rowColor
                        )
                        .clickable { onRowClicked(farmerPayment) }

                ) {
                    // Each cell in the row
                    TableCellContainer(farmerPayment.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                    TableCellContainer(farmerPayment.product, headerTableTitlesWithWeight[1].second)
                    TableCellContainer(farmerPayment.code, headerTableTitlesWithWeight[2].second)
                    TableCellContainer(farmerPayment.sharedFarmerName, headerTableTitlesWithWeight[3].second)
                    TableCellContainer(farmerPayment.farmerName, headerTableTitlesWithWeight[4].second)
                    TableCellContainer(farmerPayment.quantity.toFormattedString(), headerTableTitlesWithWeight[5].second)
                    TableCellContainer(farmerPayment.pureKg.toFormattedString(), headerTableTitlesWithWeight[6].second)
                    TableCellContainer(farmerPayment.farmerKg.toFormattedString(), headerTableTitlesWithWeight[7].second)
                    TableCellContainer(farmerPayment.price.toFormattedString(), headerTableTitlesWithWeight[8].second, showSymbol = true, isErrorBag = farmerPayment.price == 0.0 || zeroCommission)
                    TableCellContainer(farmerPayment.farmerSells.toFormattedString(), headerTableTitlesWithWeight[9].second, showSymbol = true, isErrorBag = farmerPayment.farmerSells == 0.0 || zeroCommission)
                    TableCellContainer(farmerPayment.productTransport.toFormattedString(), headerTableTitlesWithWeight[10].second, showSymbol = true, showNegativeSymbol = true)
                    TableCellContainer(farmerPayment.total.toFormattedString(), headerTableTitlesWithWeight[11].second, showSymbol = true)
                    TableCellContainerWithStatus(
                        value = farmerPayment.status,
                        onValueChanged = { newStatus -> onStatusUpdated(farmerPayment, newStatus) },
                        statusList = statusList,
                        backgroundColor = farmerPayment.status.statusBackgroundColor(),
                        weight = headerTableTitlesWithWeight[12].second
                    )
                }
            }
        }

        item {
            val sumOfQuantity = remember(farmerPayments) {  farmerPayments.sumOf { it.quantity } }
            val sumOfPureKg = remember(farmerPayments) { farmerPayments.sumOf { it.pureKg } }
            val sumOfFarmerKg = remember(farmerPayments) { farmerPayments.sumOf { it.farmerKg } }
            val sumOfProductTransport = remember(farmerPayments) { farmerPayments.sumOf { it.productTransport } }
            val sumOfTotal = remember(farmerPayments) { farmerPayments.sumOf { it.total } }

            val grandTotalWeights = headerTableTitlesWithWeight[0].second.toDouble() + headerTableTitlesWithWeight[1].second.toDouble() + headerTableTitlesWithWeight[2].second.toDouble() +
                    headerTableTitlesWithWeight[3].second.toDouble() + headerTableTitlesWithWeight[4].second.toDouble()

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
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.Bold, weight = headerTableTitlesWithWeight[5].second)
                TableCellContainer(title = sumOfPureKg.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[6].second)
                TableCellContainer(title = sumOfFarmerKg.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[7].second)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[8].second)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[9].second)
                TableCellContainer(title = sumOfProductTransport.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[10].second, showSymbol = true, showNegativeSymbol = true)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[11].second, showSymbol = true)
                TableCellContainer(title = "", weight = headerTableTitlesWithWeight[12].second)
            }
        }
    }
}