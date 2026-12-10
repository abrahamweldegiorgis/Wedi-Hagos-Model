package com.example.wedihagosbusinessmodel1.ui.dailySells.code.homeCode

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchField
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddCodeViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.CodeSearchCategory
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun CodeScreen(
    generalTransportedId: Int,
    navController: NavController,
    addCodeViewModel: AddCodeViewModel,
    promptManager: BiometricPromptManager
) {

    LaunchedEffect(generalTransportedId) {
        addCodeViewModel.setCurrentGeneralTransportedId(generalTransportedId)
    }

    val generalTransportedWithCodesById by addCodeViewModel.generalTransportedWithCodes.collectAsStateWithLifecycle()
    val generalTransportedWithCodes = generalTransportedWithCodesById ?: return

    val filteredCodes by addCodeViewModel.filteredCodes.collectAsStateWithLifecycle()

    val searchQuery by addCodeViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by addCodeViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = CodeSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(CodeSearchCategory.entries).toMap()
    }

    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(code: Code) : Boolean {
        return longSelectedIds.contains(code.codeId)
    }

    fun toggleLongSelection(code: Code) {
        if (longSelectedIds.contains(code.codeId)) longSelectedIds.remove(code.codeId)
         else longSelectedIds.add(code.codeId)
    }

    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        addCodeViewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> {
                    snackBarController.showSnackbar(event.text)
                }
                is UiEvent.Error -> {
                    snackBarController.showSnackbar("Error: ${event.reason}")
                }
            }
        }
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost( snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_code_screen),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    addCodeViewModel.resetSearch()
                }
            )
        },
        floatingActionButton = {
            if (longSelectedIds.isEmpty()) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddCode(generalTransportedId)) },
                    modifier = Modifier
                        .padding(all = 0.dp)
                        .border(
                            1.dp,
                            color = colorResource(id = R.color.Deal_FloatingButton_background),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    containerColor = colorResource(id = R.color.Deal_FloatingButton_text),
                    contentColor = colorResource(id = R.color.Deal_FloatingButton_background),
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
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                CodeTopText(title = stringResource(id = R.string.date, generalTransportedWithCodes.generalTransported.date.toShortDateString()))
                CodeTopText(title = stringResource(id = R.string.car_type, generalTransportedWithCodes.generalTransported.carType))
                CodeTopText(title = stringResource(id = R.string.address, generalTransportedWithCodes.generalTransported.address))

                if (longSelectedIds.size >= 2) {
                    Button(
                        onClick = { showDialog = true },
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (longSelectedIds.size == generalTransportedWithCodes.codes.size) stringResource(id = R.string.delete_all_content_code)
                                else stringResource( R.string.delete_selected_code,longSelectedIds.size),
                                fontSize = 16.sp,
                                fontFamily = tigrinyaFontFamily
                            )
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.padding(10.dp))

            if (generalTransportedWithCodes.codes.isEmpty()) {
                EmptyItems(message = stringResource(id = R.string.empty_code_record_list))
            } else {
                CustomSearchField(
                    searchQuery = searchQuery,
                    onSearchQueryChange = addCodeViewModel::setSearchQuery,
                    searchCategory = searchCategory.label(),
                    onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel] ?.let(addCodeViewModel::setSearchCategory) },
                    searchOptions = optionLabels,
                    width = searchCategory.width
                )

                val headerTableTitlesWithWeight =
                    listOf(
                        Pair(stringResource(id = R.string.code_header), 1f),
                        Pair(stringResource(id = R.string.shared_farmer_name_header), 2f),
                        Pair(stringResource(id = R.string.farmer_name_header), 2f),
                        Pair(stringResource(id = R.string.product_header), 1.5f),
                        Pair(stringResource(id = R.string.quantity_header), 1.5f)
                    )

                CodeTable(
                    codes = filteredCodes,
                    headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                    isSelected = { addCodeViewModel.isSelected(it) },
                    onRowClicked = { code ->
                        if (longSelectedIds.isNotEmpty() && !addCodeViewModel.isSelected(code)) toggleLongSelection(code)
                            else addCodeViewModel.toggleSelection(code)
                    },
                    onRowLongClicked = { code ->
                        if (!addCodeViewModel.isSelected(code))
                                requireBiometricAuth(promptManager = promptManager, onUnlock = { toggleLongSelection(code) } )
                    },
                    onEditClicked = { code ->
                        val codeId = code.codeId
                        navController.navigate(Screen.EditCode(codeId))
                    },
                    onDeleteClicked = { code ->
                        addCodeViewModel.deleteCodeAndNormalizeFarmerPayments(
                            code = code,
                            date = generalTransportedWithCodes.generalTransported.date
                        )
                        longSelectedIds.remove(code.codeId)
                    },
                    showDelUpdIcon = { code -> isLongSelected(code) && longSelectedIds.size == 1},
                    showCheckBox = { code -> longSelectedIds.size >= 2 && !addCodeViewModel.isSelected(code)},
                    isLongSelected = { code -> isLongSelected(code) }
                )
            }
        }
    }

    if (showDialog) {
        val selectedCodes = generalTransportedWithCodes.codes.filter { it.codeId in longSelectedIds }
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_multiple_code,longSelectedIds.size),
            onDismiss = { showDialog = false },
            onConfirm = {
                addCodeViewModel.deleteMultipleCodeAndNormalizeFarmerPayments(
                    codes = selectedCodes,
                    date = generalTransportedWithCodes.generalTransported.date
                )
                showDialog = false
                longSelectedIds.clear()
            }
        )
    }
}

@Composable
fun CodeSearchCategory.label(): String = stringResource(labelRes)

val CodeSearchCategory.width: Dp get() = widthDp.dp


@Composable
private fun RowScope.CodeTopText(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontFamily = tigrinyaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = FontStyle.Italic,
        textAlign = TextAlign.Center,
        color = colorResource(id = R.color.Deal_card_content).copy(0.8f),
        modifier = Modifier.weight(1f)
    )
}
