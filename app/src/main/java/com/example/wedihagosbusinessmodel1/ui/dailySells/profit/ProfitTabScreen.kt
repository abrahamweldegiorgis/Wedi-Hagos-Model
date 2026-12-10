package com.example.wedihagosbusinessmodel1.ui.dailySells.profit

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
fun ProfitTabScreen(
    date: LocalDate,
    profitViewModel: ProfitViewModel
) {

    LaunchedEffect(date) {
        profitViewModel.setDate(date)
    }

    val allProducts by profitViewModel.allProducts.collectAsStateWithLifecycle()


    if (allProducts.isEmpty()) {
        EmptyItems1(message = stringResource(id = R.string.empty_profit_day_record))
    } else {

        val safeIndex = profitViewModel.selectedTabIndex.coerceIn(0, allProducts.lastIndex)

        Column(modifier = Modifier.fillMaxSize()) {
            CustomTabs(
                allProducts = allProducts,
                selectedIndex = safeIndex,
                badgeCounts = emptyMap(),
                onTabSelected = { profitViewModel.selectedTabIndex = it }
            )
            ProfitScreen(
                date = date,
                product = allProducts[safeIndex],
                profitViewModel = profitViewModel
            )
        }
    }
}