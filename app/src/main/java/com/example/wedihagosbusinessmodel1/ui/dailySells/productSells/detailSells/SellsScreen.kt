package com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.detailSells

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.SELL_STATUS
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.DeleteAllButton
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.AuthenticationState
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchFieldStatusAware
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.SellSearchCategory
import java.time.LocalDate

@Composable
fun SellsScreen(
    date: LocalDate,
    product: String,
    navController: NavController,
    addSellsViewModel: AddSellsViewModel,
    promptManager: BiometricPromptManager,
    authenticationState: AuthenticationState,
    onAuthenticationSuccess: () -> Unit = {}
) {
    LaunchedEffect(date,product) {
        addSellsViewModel.setSellsQuery(date, product)
        addSellsViewModel.resetSearch()
    }

    val sells by addSellsViewModel.sellsForDateAndProduct.collectAsStateWithLifecycle()
    val filteredSells by addSellsViewModel.filteredSellsForDateAndProduct.collectAsStateWithLifecycle()

    val searchQuery by addSellsViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by addSellsViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = SellSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(SellSearchCategory.entries).toMap()
    }

    val longSelectedIds = remember(product) { mutableStateListOf<Int>() }

    fun isLongSelected(sells: Sells): Boolean {
        return longSelectedIds.contains(sells.sellId)
    }

    fun toggleLongSelection(sells: Sells) {
        if (longSelectedIds.contains(sells.sellId)) longSelectedIds.remove(sells.sellId)
         else longSelectedIds.add(sells.sellId)
    }

    LaunchedEffect(authenticationState) {
        if (authenticationState == AuthenticationState.Locked) longSelectedIds.clear()
    }

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        addSellsViewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> { snackBarController.showSnackbar(event.text) }
                is UiEvent.Error -> { snackBarController.showSnackbar("Error: ${event.reason}") }
            }
        }
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        floatingActionButton = {
            if (longSelectedIds.isEmpty()) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddSells("$date",product)) },
                    modifier = Modifier
                        .padding(all = 10.dp)
                        .border(
                            1.dp,
                            color = colorResource(id = R.color.Deal_FloatingButton_background),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    containerColor = colorResource(id = R.color.Deal_FloatingButton_text).copy(0.75f),
                    contentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp),
                    content = { Icon(imageVector = Icons.Default.Add, contentDescription = null) }
                )
            }
        }
    ) { innerPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(top = 8.dp, end = 8.dp)
        ) {
            if (sells.isEmpty()) {
                EmptyItems1(stringResource(id = R.string.empty_sells_list, product))
            } else {

                CustomSearchFieldStatusAware(
                    searchQuery = searchQuery,
                    onSearchQueryChange = addSellsViewModel::setSearchQuery,
                    searchCategory = searchCategory.label(),
                    onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(addSellsViewModel::setSearchCategory)},
                    searchOptions = optionLabels,
                    width = searchCategory.width,
                    queryLabel = SellSearchCategory.Status.label(),
                    placeholderText = stringResource(id = R.string.select_status),
                    queryOptions = SELL_STATUS
                )

                if (longSelectedIds.size >= 2) {
                    DeleteAllButton(
                        title = if (longSelectedIds.size == sells.size) stringResource(id = R.string.delete_all_content_sells,product)
                        else stringResource(id = R.string.delete_selected_sells,longSelectedIds.size,product),
                        onClick = { showDialog = true }
                    )
                }

                val showGabyaSection = sells.any { it.pureKg < it.kg }

                val headerTableTitlesWithWeight = listOf(
                        Pair(stringResource(id = R.string.code_header), 1f),
                        if (showGabyaSection) Pair(stringResource(id = R.string.gabya_no_header), 2f) else Pair("", 0.000001f),
                        Pair(stringResource(id = R.string.customer_name_header), 2f),
                        Pair(stringResource(id = R.string.quantity_header), 1f),
                        Pair(stringResource(id = R.string.kg_header), 1.3f),
                        if (showGabyaSection)Pair(stringResource(id = R.string.pure_kg_header), 1.3f) else Pair("", 0.000001f),
                        Pair(stringResource(id = R.string.price_header), 1.3f),
                        Pair(stringResource(id = R.string.total_header), 1.5f),
                        Pair(stringResource(id = R.string.status_header), 2.5f)
                    )

                SellsTable(
                    sells = filteredSells,
                    headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                    isSelected = { addSellsViewModel.isSelected(it) },
                    onRowClicked = { sell ->
                        if (longSelectedIds.isNotEmpty() && !addSellsViewModel.isSelected(sell)) toggleLongSelection(sell)
                        else addSellsViewModel.toggleSelection(sell)
                    },
                    onRowLongClicked = { sell ->
                        if (!addSellsViewModel.isSelected(sell) && authenticationState == AuthenticationState.Unlocked) toggleLongSelection(sell)
                        else if (!addSellsViewModel.isSelected(sell))
                            requireBiometricAuth(
                                promptManager = promptManager,
                                onUnlock = {
                                    toggleLongSelection(sell)
                                    onAuthenticationSuccess()
                                }
                            )
                    },
                    onEditClicked = { sell -> navController.navigate(Screen.EditSells(sell.sellId)) },
                    onDeleteClicked = { sell ->
                        addSellsViewModel.deleteSells(sell)
                        longSelectedIds.remove(sell.sellId)
                    },
                    showDelUpdIcon = { sell -> isLongSelected(sell) && longSelectedIds.size == 1},
                    showCheckBox = { sell -> longSelectedIds.size >= 2 && !addSellsViewModel.isSelected(sell)},
                    isLongSelected = { sell -> isLongSelected(sell) },
                    statusList = SELL_STATUS,
                    onStatusUpdated = { sell, newStatus ->
                        addSellsViewModel.updateSellStatus(sell, newStatus)
                        Toast.makeText(mContext, mContext.getString(R.string.status_updated), Toast.LENGTH_SHORT).show()
                    },
                    showGabyaSection = showGabyaSection
                )
            }
        }
    }

    if (showDialog) {
        val selectedSells = sells.filter { it.sellId in longSelectedIds }
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_multiple_sells,longSelectedIds.size),
            onDismiss = { showDialog = false },
            onConfirm = {
                addSellsViewModel.deleteMultipleSells(selectedSells)
                showDialog = false
                longSelectedIds.clear()
            }
        )
    }
}


@Composable
fun SellSearchCategory.label(): String = stringResource(id = labelRes)

val SellSearchCategory.width: Dp get() = widthDp.dp