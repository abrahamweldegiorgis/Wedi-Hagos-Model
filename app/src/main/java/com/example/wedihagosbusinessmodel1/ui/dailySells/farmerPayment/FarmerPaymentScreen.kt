package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment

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
import com.example.wedihagosbusinessmodel1.ImportantObjects.FARMER_PAYMENT_STATUS
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchFieldStatusAware
import java.time.LocalDate

@Composable
fun FarmerPaymentScreen(
    date: LocalDate,
    product: String,
    farmerPaymentViewModel: FarmerPaymentViewModel,
) {
    LaunchedEffect(date,product) {
        farmerPaymentViewModel.setFarmerPaymentQuery(date, product)
        farmerPaymentViewModel.resetSearch()
    }

    val farmerPayments by farmerPaymentViewModel.farmerPaymentForDateAndProduct.collectAsStateWithLifecycle()
    val filteredFarmerPayments by farmerPaymentViewModel.filteredFarmerPaymentsForDateAndProduct.collectAsStateWithLifecycle()

    val searchQuery by farmerPaymentViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by farmerPaymentViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = FarmerPaymentSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(FarmerPaymentSearchCategory.entries).toMap()
    }

    val freeTransportFarmerPayments by farmerPaymentViewModel.freeTransportPayments.collectAsStateWithLifecycle()


    Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, end = 8.dp)
        ) {
        if (farmerPayments.isEmpty()) {
            EmptyItems1(message = stringResource(id = R.string.empty_farmer_payment_list, product))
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
                queryOptions = FARMER_PAYMENT_STATUS
            )

            val headerTableTitlesWithWeight = listOf(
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

            FarmerPaymentTable(
                farmerPayments = filteredFarmerPayments,
                headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                isSelected = { farmerPaymentViewModel.isSelected(it) },
                onRowClicked = { farmerPayment ->
                    farmerPaymentViewModel.toggleSelection(farmerPayment)
                },
                statusList = FARMER_PAYMENT_STATUS,
                onStatusUpdated = { farmerPayment, newStatus ->
                    // Update the status of the farmer payment
                    val matchingFarmerPayments = farmerPayments.filter { it.code == farmerPayment.code }

                    matchingFarmerPayments.forEach { paymentToUpdate ->
                        farmerPaymentViewModel.updateFarmerPaymentStatus(
                            paymentToUpdate,
                            newStatus
                        )
                    }
                },
                freeTransportFarmerPayments = freeTransportFarmerPayments
            )
        }
    }
}

@Composable
fun FarmerPaymentSearchCategory.label(): String = stringResource( labelRes)

val FarmerPaymentSearchCategory.width: Dp get() = widthDp.dp