package com.example.wedihagosbusinessmodel1.ui.dailySells.report.unPaidCustmers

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
fun UnpaidCustomerScreen(
    date: LocalDate,
    unpaidCustomersViewModel: UnpaidCustomersViewModel
) {

    LaunchedEffect(date) {
        unpaidCustomersViewModel.setDate(date)
    }

    val unPaidCustomers by unpaidCustomersViewModel.unpaidSells.collectAsStateWithLifecycle()
    val filteredUnPaidCustomers by unpaidCustomersViewModel.filteredUnpaidSells.collectAsStateWithLifecycle()

    val searchQuery by unpaidCustomersViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by unpaidCustomersViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = UnPaidSellsSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(UnPaidSellsSearchCategory.entries).toMap()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, end = 8.dp)
    ) {
        if (unPaidCustomers.isEmpty()) {
            EmptyItems1(message = stringResource(id = R.string.empty_unpaid_customer_list))
        } else {
            CustomSearchField(
                searchQuery = searchQuery,
                onSearchQueryChange = unpaidCustomersViewModel::setSearchQuery,
                searchCategory = searchCategory.label(),
                onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(unpaidCustomersViewModel::setSearchCategory) },
                searchOptions = optionLabels,
                width = searchCategory.width
            )

            val headerTableTitlesWithWeight = listOf(
                Pair(stringResource(id = R.string.customer_name_header), 2f),
                Pair(stringResource(id = R.string.product_header), 1f),
                Pair(stringResource(id = R.string.quantity_header), 1f),
                Pair(stringResource(id = R.string.total_header), 1.5f),
                Pair(stringResource(id = R.string.payment_date_header), 2.5f)
            )

            UnpaidCustomersTable(
                unpaidSells = filteredUnPaidCustomers,
                headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                isSelected = { unpaidCustomersViewModel.isSelected(it) },
                onRowClicked = { unpaidCustomersViewModel.toggleLoanSelection(it) }
            )
        }
    }
}

@Composable
fun UnPaidSellsSearchCategory.label(): String = stringResource(labelRes)

val UnPaidSellsSearchCategory.width: Dp get() = widthDp.dp