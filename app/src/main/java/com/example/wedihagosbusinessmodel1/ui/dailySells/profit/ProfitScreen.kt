package com.example.wedihagosbusinessmodel1.ui.dailySells.profit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchField
import java.time.LocalDate

@Composable
fun ProfitScreen(
    date: LocalDate,
    product: String,
    profitViewModel: ProfitViewModel
) {

    LaunchedEffect(date, product) {
        profitViewModel.setProfitQuery(date, product)
    }

    val farmerPayments by profitViewModel.farmerPaymentForDateAndProduct.collectAsStateWithLifecycle()
    val filteredFarmerPayments by profitViewModel.filteredFarmerPaymentsForDateAndProduct.collectAsStateWithLifecycle()

    val searchQuery by profitViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by profitViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = ProfitSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(ProfitSearchCategory.entries).toMap()
    }


    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, end = 8.dp)
    ) {
        if (farmerPayments.isEmpty()) {
            EmptyItems1(message = stringResource(id = R.string.empty_profit_list, product))
        } else {

            CustomSearchField(
                searchQuery = searchQuery,
                onSearchQueryChange = profitViewModel::setSearchQuery,
                searchCategory = searchCategory.label(),
                onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(profitViewModel::setSearchCategory) },
                searchOptions = optionLabels,
                width = searchCategory.width
            )

            val headerTableTitlesWithWeight =
                listOf(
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

            ProfitTable(
                farmerPayments = filteredFarmerPayments,
                headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                isSelected = { profitViewModel.isSelected(it) },
                onRowClick = { farmerPayment ->
                    profitViewModel.toggleLoanSelection(farmerPayment)
                }
            )
        }
    }
}

@Composable
fun ProfitSearchCategory.label(): String = stringResource(labelRes)

val ProfitSearchCategory.width: Dp get() = widthDp.dp