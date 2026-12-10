package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomTabs
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import java.time.LocalDate

@Composable
fun FarmerPaymentTabScreen(
    date: LocalDate,
    farmerPaymentViewModel: FarmerPaymentViewModel
) {

    LaunchedEffect(date) {
        farmerPaymentViewModel.setDate(date)
    }

    val allProducts by farmerPaymentViewModel.allProducts.collectAsStateWithLifecycle()
    val badgeCounts by farmerPaymentViewModel.badgeCountsByProduct.collectAsStateWithLifecycle()


    if (allProducts.isEmpty()) {
        EmptyItems1(message = stringResource(id = R.string.empty_farmer_payment_day_record))
    } else {

        val safeIndex = farmerPaymentViewModel.selectedTabIndex.coerceIn(0, allProducts.lastIndex)

        Column(modifier = Modifier.fillMaxSize()) {
            CustomTabs(
                allProducts = allProducts,
                selectedIndex = safeIndex,
                badgeCounts = badgeCounts,
                onTabSelected = { farmerPaymentViewModel.selectedTabIndex = it }
            )
            FarmerPaymentScreen(
                date = date,
                product = allProducts[safeIndex],
                farmerPaymentViewModel = farmerPaymentViewModel,
            )
        }
    }
}