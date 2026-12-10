package com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomTabs
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.AuthenticationState
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsViewModel
import java.time.LocalDate

@Composable
fun SellsTabScreen(
    date: LocalDate,
    navController: NavController,
    addSellsViewModel: AddSellsViewModel,
    promptManager: BiometricPromptManager,
    authenticationState: AuthenticationState,
    onAuthenticationSuccess: () -> Unit = {}
) {

    LaunchedEffect(date) {
        addSellsViewModel.setDate(date)
    }

    val allProducts by addSellsViewModel.allProducts.collectAsStateWithLifecycle()
    val badgeCounts by addSellsViewModel.badgeCountsByProduct.collectAsStateWithLifecycle()


    if (allProducts.isEmpty()) {
        EmptyItems1(message = stringResource(id = R.string.empty_sells_day_record))
    } else {

        val safeIndex = addSellsViewModel.selectedTabIndex.coerceIn(0, allProducts.lastIndex)

        Column(modifier = Modifier.fillMaxSize()) {
            CustomTabs(
                allProducts = allProducts,
                selectedIndex = safeIndex,
                badgeCounts = badgeCounts,
                onTabSelected = { addSellsViewModel.selectedTabIndex = it }
            )
            SellsScreen(
                navController = navController,
                date = date,
                product = allProducts[safeIndex],
                addSellsViewModel = addSellsViewModel,
                promptManager = promptManager,
                authenticationState = authenticationState,
                onAuthenticationSuccess = onAuthenticationSuccess
            )
        }
    }
}
