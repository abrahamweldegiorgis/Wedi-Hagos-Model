package com.example.wedihagosbusinessmodel1.ui.transaction.allUnPaidCustomers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchField

@Composable
fun AllUnPaidCustomersScreen(
    allUnPaidCustomersViewModel: AllUnPaidCustomersViewModel
) {

    val unpaidCustomersList by allUnPaidCustomersViewModel.allUnpaidSells.collectAsStateWithLifecycle()
    val filteredUnpaidCustomersList by allUnPaidCustomersViewModel.filteredUnpaidSells.collectAsStateWithLifecycle()

    // States for search
    val searchQuery by allUnPaidCustomersViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by allUnPaidCustomersViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = AllUnPaidSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(AllUnPaidSearchCategory.entries).toMap()
    }

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(10.dp)
        ) {
            if (unpaidCustomersList.isEmpty()) {
                EmptyItems(stringResource(id = R.string.empty_all_unpaid_customers_list))
            } else {
                CustomSearchField(
                    searchQuery = searchQuery,
                    onSearchQueryChange = allUnPaidCustomersViewModel::setSearchQuery,
                    searchCategory = searchCategory.label(),
                    onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel] ?.let(allUnPaidCustomersViewModel::setSearchCategory) },
                    searchOptions = optionLabels,
                    width = searchCategory.width
                )

                val headerTableTitlesWithWeight = listOf(
                    Pair(stringResource(id = R.string.sells_date_header), 2f),
                    Pair(stringResource(id = R.string.customer_name_header), 3f),
                    Pair(stringResource(id = R.string.product_header), 2f),
                    Pair(stringResource(id = R.string.quantity_header), 1.3f),
                    Pair(stringResource(id = R.string.total_header), 2f),
                    Pair(stringResource(id = R.string.pay_header), 2f),
                )

                AllUnPaidCustomersTable(
                    unpaidSells = filteredUnpaidCustomersList,
                    headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                    allUnPaidCustomersViewModel = allUnPaidCustomersViewModel,
                )
            }
        }
    }
}

@Composable
fun AllUnPaidSearchCategory.label(): String = stringResource(labelRes)

val AllUnPaidSearchCategory.width: Dp get() = widthDp.dp
