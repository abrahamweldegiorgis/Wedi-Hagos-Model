package com.example.wedihagosbusinessmodel1.ui.dailySells.report.latePaidCustmers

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
fun LatePaidCustomerScreen(
    date: LocalDate,
    latePaidCustomersViewModel: LatePaidCustomersViewModel
) {

    LaunchedEffect(date) {
        latePaidCustomersViewModel.setDate(date)
    }

    val latePaidSells by latePaidCustomersViewModel.latePaidSells.collectAsStateWithLifecycle()
    val filteredLatePaidSells by latePaidCustomersViewModel.filteredLatePaidSells.collectAsStateWithLifecycle()


    val searchQuery by latePaidCustomersViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by latePaidCustomersViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = LatePaidSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(LatePaidSearchCategory.entries).toMap()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, end = 8.dp)

    ) {
        if (latePaidSells.isEmpty()) {
            EmptyItems1(message = stringResource(id = R.string.empty_late_paid_customer_list))
        } else {
            CustomSearchField(
                searchQuery = searchQuery,
                onSearchQueryChange = latePaidCustomersViewModel::setSearchQuery,
                searchCategory = searchCategory.label(),
                onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(latePaidCustomersViewModel::setSearchCategory) },
                searchOptions = optionLabels,
                width = searchCategory.width
            )

            val headerTableTitlesWithWeight = listOf(
                Pair(stringResource(id = R.string.sells_date_header), 2f),
                Pair(stringResource(id = R.string.customer_name_header), 2.5f),
                Pair(stringResource(id = R.string.product_header), 2f),
                Pair(stringResource(id = R.string.quantity_header), 1.5f),
                Pair(stringResource(id = R.string.total_header), 2f),
            )

            LatePaymentTable(
                latePaidSells = filteredLatePaidSells,
                headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                isSelected = { latePaidCustomersViewModel.isSelected(it) },
                onRowClicked = { latePaidCustomersViewModel.toggleSelection(it) }
            )
        }
    }
}

@Composable
fun LatePaidSearchCategory.label(): String = stringResource(labelRes)

val LatePaidSearchCategory.width: Dp get() = widthDp.dp
