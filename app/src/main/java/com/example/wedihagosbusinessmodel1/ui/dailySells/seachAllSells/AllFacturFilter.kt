package com.example.wedihagosbusinessmodel1.ui.dailySells.seachAllSells

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.ImportantObjects.ALL_FARMER_PAYMENT_STATUS
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchFieldStatusAware
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.FacturSearchCategory
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.FarmerFacturCard
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.FarmerFacturViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.label
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.width
import java.time.LocalDate

@Composable
fun AllFacturFilter(
    dateRange: ClosedRange<LocalDate>?,
    farmerFacturViewModel: FarmerFacturViewModel
) {

    val filteredFarmerFactur by farmerFacturViewModel.filteredFacturs.collectAsStateWithLifecycle()
    val allFarmerFacturs by farmerFacturViewModel.allFarmerPayments.collectAsStateWithLifecycle()

    val factursInRange by remember(filteredFarmerFactur, dateRange) {
        derivedStateOf {
            val ranged = dateRange?.let { range -> filteredFarmerFactur.filter { it.date in range } } ?: filteredFarmerFactur
            ranged.sortedBy { it.date }
        }
    }

    val allFactursInRange by remember(allFarmerFacturs, dateRange) {
        derivedStateOf {
            val ranged = dateRange?.let { range -> allFarmerFacturs.filter { it.date in range } } ?: allFarmerFacturs
            ranged.sortedBy { it.date }
        }
    }

    val searchQuery by farmerFacturViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by farmerFacturViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = FacturSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(FacturSearchCategory.entries).toMap()
    }

    val windowInfo = rememberWindowInfo()

    if (allFactursInRange.isEmpty()) {
        EmptyItems1(message = stringResource(id = R.string.empty_farmer_factur_list, ""))
    } else {
        if (factursInRange.isEmpty() && searchQuery.isEmpty()) {
            EmptyItems1(message = stringResource(id = R.string.pending_farmer_factur_list, ""))
        } else {
            CustomSearchFieldStatusAware(
                searchQuery = searchQuery,
                onSearchQueryChange = farmerFacturViewModel::setSearchQuery,
                searchCategory = searchCategory.label(),
                onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(farmerFacturViewModel::setSearchCategory) },
                searchOptions = optionLabels,
                width = searchCategory.width,
                queryLabel = FacturSearchCategory.Status.label(),
                placeholderText = stringResource(id = R.string.select_status),
                queryOptions = ALL_FARMER_PAYMENT_STATUS
            )

            val groupAllFarmerPaymentsByCodeAndDate = remember(allFactursInRange) {  allFactursInRange.groupBy { CodeDateKey(it.code, it.date) } }
            val groupFilteredByCodeAndDate = remember(factursInRange) { factursInRange.groupBy { CodeDateKey(it.code, it.date) } }

            val columnCount by remember(windowInfo) {
                derivedStateOf { if (windowInfo.screenWidthInfo is WindowInfo.WindowType.Expanded) 2 else 1 }
            }

            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(columnCount),
                modifier = Modifier.fillMaxSize()
            ) {
                items(groupFilteredByCodeAndDate.toList(), key = { (key, _) -> key.toBundleKey() }) { (key, payments) ->
                    FarmerFacturCard(
                        code = key.code,
                        farmerPayments = payments,
                        allFarmerPayments = groupAllFarmerPaymentsByCodeAndDate[key] ?: emptyList()
                    )
                }
            }
        }
    }
}

data class CodeDateKey(
    val code: String,
    val date: LocalDate
)

private fun CodeDateKey.toBundleKey(): String =
    "$code|${date.toEpochDay()}"
