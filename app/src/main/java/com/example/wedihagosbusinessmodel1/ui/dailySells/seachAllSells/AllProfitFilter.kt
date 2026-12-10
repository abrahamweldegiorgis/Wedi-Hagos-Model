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
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomStickyHeader
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchField
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.ProfitSearchCategory
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.ProfitViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.label
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.width
import java.time.LocalDate

@Composable
fun AllProfitFilter(
    dateRange: ClosedRange<LocalDate>?,
    profitViewModel: ProfitViewModel,
) {

    val filteredFarmerPayments by profitViewModel.filteredFarmerPayments.collectAsStateWithLifecycle()

    val farmerPaymentsInRange by remember(filteredFarmerPayments, dateRange) {
        derivedStateOf {
            val ranged = dateRange?.let { range -> filteredFarmerPayments.filter { it.date in range } } ?: filteredFarmerPayments
            ranged.sortedBy { it.date }
        }
    }


    val searchQuery by profitViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by profitViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = ProfitSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(ProfitSearchCategory.entries).toMap()
    }

    if (farmerPaymentsInRange.isEmpty() && searchQuery.isEmpty()) {
        EmptyItems1(message = stringResource(id = R.string.empty_profit_list, ""))
    } else {

        CustomSearchField(
            searchQuery = searchQuery,
            onSearchQueryChange = profitViewModel::setSearchQuery,
            searchCategory = searchCategory.label(),
            onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(profitViewModel::setSearchCategory) },
            searchOptions = optionLabels,
            width = searchCategory.width
        )

        val headerTableTitlesWithWeight = listOf(
            Pair(stringResource(id = R.string.sells_date_header), 2f),
            Pair(stringResource(id = R.string.product_header), 1.5f),
            Pair(stringResource(id = R.string.code_header), 1.2f),
            Pair(stringResource(id = R.string.quantity_header), 1f),
            Pair(stringResource(id = R.string.kg_reduction_header), 1f),
            Pair(stringResource(id = R.string.price_header), 1.3f),
            Pair(stringResource(id = R.string.total_kg_commission_header), 1.5f),
            Pair(stringResource(id = R.string.farmer_kg_header), 1.3f),
            Pair(stringResource(id = R.string.commission_sells_header), 1.3f),
            Pair(stringResource(id = R.string.total_sells_commission_header), 1.5f),
            Pair(stringResource(id = R.string.product_transport_header), 1.5f),
            Pair(stringResource(id = R.string.total_header), 1.5f)
        )

        GroupedProfitTable(
            farmerPayments = farmerPaymentsInRange,
            headerTableTitlesWithWeight = headerTableTitlesWithWeight,
            isSelected = { profitViewModel.isSelected(it) },
            onRowClick = { farmerPayment ->
                profitViewModel.toggleLoanSelection(farmerPayment)
            }
        )
    }
}




@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupedProfitTable(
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
        val groupedByDate = farmerPayments.groupBy { it.date }

        groupedByDate.forEach { (date, farmerPaymentsForDate) ->
            stickyHeader { CustomStickyHeader(date.toShortDateString()) }

            itemsIndexed(items = farmerPaymentsForDate, key = { _, farmerPayment -> farmerPayment.farmerPaymentId }) { index, farmerPayment ->

                val isEven = index % 2 == 0

                val baseColor = if (isEven) colorResource(id = R.color.Detail_Loan_Table_cell_background_even) else colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
                val rowColor = if (isSelected(farmerPayment)) colorResource(id = R.color.Detail_Loan_Table_Row_Selected) else baseColor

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
                    TableCellContainer(farmerPayment.date.toShortDateString(), headerTableTitlesWithWeight[0].second)
                    TableCellContainer(farmerPayment.product, headerTableTitlesWithWeight[1].second)
                    TableCellContainer(farmerPayment.code, headerTableTitlesWithWeight[2].second)
                    TableCellContainer(farmerPayment.quantity.toFormattedString(), headerTableTitlesWithWeight[3].second)
                    TableCellContainer(kgCommission.toFormattedString(), headerTableTitlesWithWeight[4].second)
                    TableCellContainer(farmerPayment.price.toFormattedString(), headerTableTitlesWithWeight[5].second, showSymbol = true)
                    TableCellContainer(totalKgCommission.toFormattedString(), headerTableTitlesWithWeight[6].second, showSymbol = true, backgroundColor = totalBag)
                    TableCellContainer(farmerPayment.farmerKg.toFormattedString(), headerTableTitlesWithWeight[7].second)
                    TableCellContainer(sellsCommission.toFormattedString(), headerTableTitlesWithWeight[8].second, showSymbol = true)
                    TableCellContainer(totalSellsCommission.toFormattedString(), headerTableTitlesWithWeight[9].second, showSymbol = true, backgroundColor = totalBag)
                    TableCellContainer(farmerPayment.productTransport.toFormattedString(), headerTableTitlesWithWeight[10].second, showSymbol = true, backgroundColor = totalBag)
                    TableCellContainer(totalProfit.toFormattedString(), headerTableTitlesWithWeight[11].second, showSymbol = true, backgroundColor = profitBag)
                }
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
                TableCellContainer(title = stringResource(id = R.string.total_header), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[0].second + headerTableTitlesWithWeight[1].second + headerTableTitlesWithWeight[2].second)
                TableCellContainer(title = sumOfQuantity.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[3].second)
                TableCellContainer(title = "", weight = (headerTableTitlesWithWeight[4].second + headerTableTitlesWithWeight[5].second))
                TableCellContainer(title = sumOfTotalKgCommission.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[6].second, showSymbol = true)
                TableCellContainer(title = "", weight = (headerTableTitlesWithWeight[7].second + headerTableTitlesWithWeight[8].second))
                TableCellContainer(title = sumOfTotalSellsCommission.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[9].second, showSymbol = true)
                TableCellContainer(title = sumOfTotalProductTransport.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[10].second, showSymbol = true)
                TableCellContainer(title = sumOfTotal.toFormattedString(), fontWeight = FontWeight.SemiBold, weight = headerTableTitlesWithWeight[11].second, showSymbol = true)
            }
        }
    }
}
