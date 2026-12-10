package com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.editSells

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.ImportantObjects.DEFAULT_KG_DEDUCTION_PER_GABYA
import com.example.wedihagosbusinessmodel1.ImportantObjects.MORTGAGE_PER_GABYA
import com.example.wedihagosbusinessmodel1.ImportantObjects.NOT_AVAILABLE
import com.example.wedihagosbusinessmodel1.ImportantObjects.SELL_STATUS
import com.example.wedihagosbusinessmodel1.ImportantObjects.roundTo2Decimals
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldL
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.StatusDropDown
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.CodeLockTopBarCard
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.DeductionDialog
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.DeductionMode
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.MoreInfoField
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.deductionSummary
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun EditSellsScreen(
    sellId: Int,
    navController: NavController,
    addSellsViewModel: AddSellsViewModel
) {

    val getSellById by addSellsViewModel.getSellById(sellId).collectAsStateWithLifecycle(initialValue = null)
    val sell = getSellById ?: return

    val date = sell.date
    val product = sell.product
    val oldGabyaNoList: List<Pair<String, Boolean>> = sell.gabyaNumberAndIsCompleted

    var codeToUpdate by rememberSaveable { mutableStateOf(sell.code) }
    var gabyaNoToUpdate by rememberSaveable { mutableStateOf(sell.gabyaNumberAndIsCompleted.joinToString(",") { it.first }) }
    var customerNameToUpdate by rememberSaveable { mutableStateOf( sell.customerName)}
    var quantityToUpdate by rememberSaveable { mutableStateOf(sell.quantity.toString())}
    var kgToUpdate by rememberSaveable { mutableStateOf(sell.kg.toString())}
    var priceToUpdate by rememberSaveable { mutableStateOf(sell.price.toString())}
    var thijaBabyaToUpdate by rememberSaveable { mutableStateOf(sell.thijaBabya.toString())}
    var currentStatusToUpdate by rememberSaveable { mutableStateOf(sell.status)}


    val allCodes by addSellsViewModel.allCodesForDate.collectAsStateWithLifecycle()

    val matchingCode by remember(codeToUpdate, product, allCodes) {
        derivedStateOf {
            allCodes.firstOrNull { it.first.codeName == codeToUpdate && it.first.product == product }
        }
    }

    val sharedFarmerName = matchingCode?.first?.sharedFarmerName ?: stringResource(id = R.string.not_found)
    val farmerName = matchingCode?.first?.farmerName ?: stringResource(id = R.string.not_found)

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    LaunchedEffect(sellId) {
        val inferred = if (sell.quantity > 0) ((sell.kg - sell.pureKg) / sell.quantity).coerceAtLeast(0.0) else 0.0

        when (inferred) {
            0.0 -> addSellsViewModel.setDeductionMode(DeductionMode.None)
            DEFAULT_KG_DEDUCTION_PER_GABYA -> addSellsViewModel.setDeductionMode(DeductionMode.Standard)
            else -> {
                addSellsViewModel.onCustomDeductionTextChange(inferred.toFormattedString())
                addSellsViewModel.setDeductionMode(DeductionMode.Custom)
            }
        }
    }

    val mode by addSellsViewModel.deductionMode.collectAsStateWithLifecycle()
    val customText by addSellsViewModel.customDeductionText.collectAsStateWithLifecycle()
    val perGabya by addSellsViewModel.perGabyaDeduction.collectAsStateWithLifecycle()


    val showGabyaSection = perGabya > 0.0

    val gabyaNoList : List<Pair<String, Boolean>> = if (!showGabyaSection) {
        listOf(Pair(NOT_AVAILABLE, false))
    } else {
        ImportantObjects.mergeGabyaStringToLists(oldGabyaNoList, gabyaNoToUpdate)
    }
    val quantity = quantityToUpdate.toIntOrNull() ?: 0
    val kg = kgToUpdate.toDoubleOrNull() ?: 0.0
    val price = priceToUpdate.toDoubleOrNull() ?: 0.0
    val thijaBabya = thijaBabyaToUpdate.toDoubleOrNull() ?: 0.0

    val pureKg = (kg - (quantity * perGabya)).coerceAtLeast(0.0)
    val total = (price * pureKg).coerceAtLeast(0.0) // Ensure total is non-negative
    val requiredGabyaMortgage = if (showGabyaSection) (quantity * MORTGAGE_PER_GABYA).coerceAtLeast(0.0) else 0.0

    val minKg = quantity * perGabya

    LaunchedEffect(Unit) {
        addSellsViewModel.events.collect { event ->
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
    var showInfo by remember { mutableStateOf(false) }
    var showDeductionDialog by remember { mutableStateOf(false) }

    BackHandler {
        navController.navigateUp()
        addSellsViewModel.resetDeduction()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_sell_update),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    addSellsViewModel.resetDeduction()
                },
                actions = {
                    val isChanged = sell.code != codeToUpdate || sell.gabyaNumberAndIsCompleted.joinToString(",") { it.first } != gabyaNoToUpdate ||
                            sell.customerName != customerNameToUpdate || sell.quantity.toString() != quantityToUpdate || sell.kg.toString() != kgToUpdate ||
                            sell.price.toString() != priceToUpdate || sell.thijaBabya.toString() != thijaBabyaToUpdate || sell.status != currentStatusToUpdate ||
                            sell.pureKg != pureKg // NEW: allow save on deduction-only changes

                    if (isChanged) {
                        TopBarIcon(
                            icon = Icons.Rounded.Done,
                            onClick = {
                                if (codeToUpdate.isEmpty() || gabyaNoToUpdate.isEmpty() || customerNameToUpdate.isEmpty() ||
                                    quantity == 0 || kg == 0.0 || priceToUpdate.isEmpty()
                                ) {
                                    snackBarController.showSnackbar(mContext.getString(R.string.empty_field_message))
                                    return@TopBarIcon
                                }

                                // Validate code based on locked or not option
                                if (matchingCode == null && addSellsViewModel.isCodeLocked) {
                                    snackBarController.showSnackbar(message = mContext.getString(R.string.code_not_found_message))
                                    return@TopBarIcon
                                }

                                if (showGabyaSection && minKg >= kg) {
                                    snackBarController.showSnackbar(message = mContext.getString(
                                            R.string.quantity_error_message,
                                            product,
                                            minKg.toFormattedString()
                                        ))
                                    return@TopBarIcon
                                }

                                val newSell = Sells(
                                    sellId = sellId,
                                    code = codeToUpdate,
                                    gabyaNumberAndIsCompleted = gabyaNoList,
                                    customerName = customerNameToUpdate,
                                    quantity = quantity,
                                    kg = kg,
                                    pureKg = pureKg,
                                    price = price.roundTo2Decimals(),
                                    total = total.roundTo2Decimals(),
                                    status = currentStatusToUpdate,
                                    thijaBabya = thijaBabya,
                                    product = product,
                                    date = date,
                                    paymentDate = date
                                )

                                addSellsViewModel.updateSellsAndFarmerPayments(sell = newSell, oldCode = sell.code)
                                navController.navigateUp()
                                addSellsViewModel.resetDeduction()
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorResource(id = R.color.Deal_card_background))
                    .padding(vertical = 10.dp)
            ) {
                CustomText(title = stringResource(id = R.string.date, date.toShortDateString()), fontSize = 26.sp, modifier = Modifier.weight(1f))
                CustomText(title = stringResource(id = R.string.product, product), fontSize = 26.sp, modifier = Modifier.weight(1f))
                ElevatedButton(
                    onClick = { showDeductionDialog = true },
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                ) {
                    Text(text = deductionSummary(mode = mode, perGabya = perGabya), fontFamily = tigrinyaFontFamily)
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
//                        .background(colorResource(id = R.color.Deal_card_background))

            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(2.3f)
                ) {

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.code_header),
                        value = codeToUpdate,
                        onValueChanged = { newCode -> codeToUpdate = newCode.filterNot { it.isWhitespace() } },
                        leadingIcon = Icons.Filled.QrCode,
                        trailingContent = {
                            IconButton(onClick = {
                                addSellsViewModel.isCodeLocked = !addSellsViewModel.isCodeLocked
                                showInfo = !showInfo
                            }) {
                                Icon(
                                    imageVector =if (addSellsViewModel.isCodeLocked) Icons.Filled.Lock else Icons.Rounded.LockOpen,
                                    contentDescription = null,
                                    tint = if (addSellsViewModel.isCodeLocked) Color(0xFF0072F5) else Color(0xFF00A651)
                                )
                            }

                            DropdownMenu(
                                expanded = showInfo,
                                onDismissRequest = { showInfo = false },
                                containerColor = Color.Transparent,
                            ) {
                                CodeLockTopBarCard(
                                    isLocked = addSellsViewModel.isCodeLocked,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }
                    )

                    if (showGabyaSection) {
                        CustomOutlinedTextFieldL(
                            label = stringResource(id = R.string.gabya_no_header),
                            value = gabyaNoToUpdate,
                            onValueChanged = { gabyaNoToUpdate = it },
                            leadingIcon = Icons.Filled.AutoAwesomeMotion
                        )
                    }

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.customer_name_header),
                        value = customerNameToUpdate,
                        onValueChanged = { customerNameToUpdate = it },
                        leadingIcon = Icons.Filled.PersonAdd
                    )

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.quantity_header),
                        value = quantityToUpdate,
                        onValueChanged = { newValue ->
                            if (newValue.matches(Regex("^\\d*$"))) { // Only allow digits
                                quantityToUpdate = newValue
                            } else {
                                snackBarController.showSnackbar(message = mContext.getString(R.string.quantity_validation_message))
                            }
                        },
                        leadingIcon = Icons.Filled.Tag,
                        keyboardType = KeyboardType.Number
                    )

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.kg_header),
                        value = kgToUpdate,
                        onValueChanged = { kgToUpdate = it },
                        leadingIcon = Icons.Filled.LineWeight,
                        keyboardType = KeyboardType.Number
                    )

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.price_header),
                        value = priceToUpdate,
                        onValueChanged = { priceToUpdate = it },
                        leadingIcon = Icons.Filled.MonetizationOn,
                        keyboardType = KeyboardType.Number
                    )
                }

                Spacer(modifier = Modifier.padding(8.dp))

                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(2f)
                        .padding(top = 8.dp)
                ) {
                    MoreInfoField(
                        title = stringResource(id = R.string.shared_farmer_name, sharedFarmerName),
                        background = colorResource(id = R.color.Deal_card_background).copy(0.9f)
                    )

                    MoreInfoField(
                        title = stringResource(id = R.string.farmer_name, farmerName),
                        background = colorResource(id = R.color.Deal_card_background).copy(0.9f)
                    )

                    MoreInfoField(
                        title = stringResource(id = R.string.total_amount, total.toFormattedString()),
                        background = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                    )

                    if (showGabyaSection) {
                        MoreInfoField(
                            title = stringResource(id = R.string.required_gabya_mortgage, requiredGabyaMortgage),
                            background = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                        )
                    }

                    if (showGabyaSection)
                        CustomOutlinedTextFieldL(
                            label = stringResource(id = R.string.gabya_mortgage),
                            value = thijaBabyaToUpdate,
                            onValueChanged = { thijaBabyaToUpdate = it },
                            leadingIcon = Icons.Filled.AttachMoney,
                            imeAction = ImeAction.Next,
                            keyboardType = KeyboardType.Number
                        )
                    Spacer(modifier = Modifier.padding(4.dp))

                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Transparent.copy(0.1f))
//                                    .background(colorResource(id = R.color.Deal_card_background).copy(0.2f))
                            .padding(10.dp)
                    ) {
                        CustomText(title = stringResource(id = R.string.payment_status), fontSize = 19.sp)
                        Spacer(modifier = Modifier.padding(2.dp))
                        StatusDropDown(
                            value = currentStatusToUpdate,
                            onValueChanged = { currentStatusToUpdate = it },
                            statusList = SELL_STATUS
                        )
                    }
                }
            }
        }
    }
    if (showDeductionDialog) {
        DeductionDialog(
            mode = mode,
            onModeSelected = { addSellsViewModel.setDeductionMode(it) },
            customText = customText,
            onCustomText = { addSellsViewModel.onCustomDeductionTextChange(it) },
            onDismiss = { showDeductionDialog = false },
            onConfirm = { showDeductionDialog = false }
        )
    }
}