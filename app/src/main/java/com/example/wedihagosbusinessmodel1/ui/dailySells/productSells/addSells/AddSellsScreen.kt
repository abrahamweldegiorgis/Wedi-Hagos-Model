package com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.ImportantObjects.DEFAULT_KG_DEDUCTION_PER_GABYA
import com.example.wedihagosbusinessmodel1.ImportantObjects.MORTGAGE_PER_GABYA
import com.example.wedihagosbusinessmodel1.ImportantObjects.NOT_AVAILABLE
import com.example.wedihagosbusinessmodel1.ImportantObjects.PEPPER
import com.example.wedihagosbusinessmodel1.ImportantObjects.SELL_STATUS
import com.example.wedihagosbusinessmodel1.ImportantObjects.roundTo2Decimals
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldL
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldP
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.StatusDropDown
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@Composable
fun AddSellsScreen(
    dateString: String,
    product: String,
    navController: NavController,
    addSellsViewModel: AddSellsViewModel
) {

    val date = LocalDate.parse(dateString)

    val allCodes by addSellsViewModel.allCodesForDate.collectAsStateWithLifecycle()

    val matchingCode by remember(addSellsViewModel.codeState, product, allCodes) {
        derivedStateOf {
            allCodes.firstOrNull { it.first.codeName == addSellsViewModel.codeState && it.first.product == product }
        }
    }

    val sharedFarmerName = matchingCode?.first?.sharedFarmerName ?: stringResource(id = R.string.not_found)
    val farmerName = matchingCode?.first?.farmerName ?: stringResource(id = R.string.not_found)

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    val mode by addSellsViewModel.deductionMode.collectAsStateWithLifecycle()
    val customText by addSellsViewModel.customDeductionText.collectAsStateWithLifecycle()
    val perGabya by addSellsViewModel.perGabyaDeduction.collectAsStateWithLifecycle()

    val showGabyaSection = perGabya > 0.0

    val gabyaNoList : List<Pair<String, Boolean>> = if (!showGabyaSection) {
        listOf(Pair(NOT_AVAILABLE, false))
    } else {
        ImportantObjects.convertGabyaStringToList(addSellsViewModel.gabyaNoState)
    }
    val quantity = addSellsViewModel.quantityState.toIntOrNull() ?: 0
    val kg = addSellsViewModel.kgState.toDoubleOrNull() ?: 0.0
    val price = addSellsViewModel.priceState.toDoubleOrNull() ?: 0.0
    val thijaBabya = addSellsViewModel.thijaBabyaState.toDoubleOrNull() ?: 0.0

    val pureKg = (kg - (quantity * perGabya)).coerceAtLeast(0.0)
    val total = (price * pureKg).coerceAtLeast(0.0) // Ensure total is non-negative
    val requiredGabyaMortgage = if (showGabyaSection) (quantity * MORTGAGE_PER_GABYA).coerceAtLeast(0.0) else 0.0

    val minKg = quantity * perGabya

    LaunchedEffect(product) {
        if (product == PEPPER) {
            addSellsViewModel.setDeductionMode(DeductionMode.None)
        } else {
            addSellsViewModel.setDeductionMode(DeductionMode.Standard)
        }
    }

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
        addSellsViewModel.reset()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_sell_add),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    addSellsViewModel.reset()
                    navController.navigateUp()
                },
                actions = {
                    TopBarIcon(
                        icon = Icons.Rounded.Done,
                        onClick = {
                            if (addSellsViewModel.codeState.isEmpty() || (showGabyaSection && addSellsViewModel.gabyaNoState.isEmpty()) || addSellsViewModel.customerNameState.isEmpty() ||
                                quantity == 0 || kg == 0.0 || addSellsViewModel.priceState.isEmpty()
                            ) {
                                snackBarController.showSnackbar(message = mContext.getString(R.string.empty_field_message), actionLabel = "ok")
                                return@TopBarIcon
                            }

                            // Validate code based on locked or not option
                            if (matchingCode == null && addSellsViewModel.isCodeLocked){
                                snackBarController.showSnackbar(message = mContext.getString(R.string.code_not_found_message))
                                return@TopBarIcon
                            }

                            if (showGabyaSection && minKg >= kg) {
                                snackBarController.showSnackbar(message = mContext.getString(R.string.quantity_error_message,product,minKg.toFormattedString()), actionLabel = "ok")
                                return@TopBarIcon
                            }

                            val newSells = Sells(
                                code = addSellsViewModel.codeState,
                                gabyaNumberAndIsCompleted = gabyaNoList,
                                customerName = addSellsViewModel.customerNameState,
                                quantity = quantity,
                                kg = kg,
                                pureKg = pureKg,
                                price = price.roundTo2Decimals(),
                                total = total.roundTo2Decimals(),
                                status = addSellsViewModel.currentStatusState,
                                thijaBabya = thijaBabya,
                                product = product,
                                date = date,
                                paymentDate = date
                            )

                            addSellsViewModel.insertSellsAndFarmerPayments(sell = newSells)

                            navController.navigateUp()
                            addSellsViewModel.reset()
                        }
                    )

                }
            )
        },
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
//                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorResource(id = R.color.Deal_card_background))
                    .padding(10.dp)
            ) {
                CustomText(title = stringResource(id = R.string.date, date.toShortDateString()), fontSize = 26.sp, modifier = Modifier.weight(1f))
                CustomText(title = stringResource(id = R.string.product, product), fontSize = 26.sp, modifier = Modifier.weight(1f))
                ElevatedButton(
                    onClick = { showDeductionDialog = true },
                    shape = shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                ) {
                    Text(text = deductionSummary(mode = mode, perGabya = perGabya),fontFamily = tigrinyaFontFamily)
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
                        value = addSellsViewModel.codeState,
                        onValueChanged = { newCode -> addSellsViewModel.codeState = newCode.filterNot { it.isWhitespace() } },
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
                            value = addSellsViewModel.gabyaNoState,
                            onValueChanged = { addSellsViewModel.gabyaNoState = it },
                            leadingIcon = Icons.Filled.AutoAwesomeMotion
                        )
                    }

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.customer_name_header),
                        value = addSellsViewModel.customerNameState,
                        onValueChanged = { addSellsViewModel.customerNameState = it },
                        leadingIcon = Icons.Filled.PersonAdd
                    )

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.quantity_header),
                        value = addSellsViewModel.quantityState,
                        onValueChanged = { newValue ->
                            if (newValue.matches(Regex("^\\d*$"))) { // Only allow digits
                                addSellsViewModel.quantityState = newValue
                            } else {
                                snackBarController.showSnackbar(message = mContext.getString(R.string.quantity_validation_message))
                            }
                        },
                        leadingIcon = Icons.Filled.Tag,
                        keyboardType = KeyboardType.Number
                    )

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.kg_header),
                        value = addSellsViewModel.kgState,
                        onValueChanged = { addSellsViewModel.kgState = it },
                        leadingIcon = Icons.Filled.LineWeight,
                        keyboardType = KeyboardType.Number
                    )

                    CustomOutlinedTextFieldL(
                        label = stringResource(id = R.string.price_header),
                        value = addSellsViewModel.priceState,
                        onValueChanged = { addSellsViewModel.priceState = it },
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
                            value = addSellsViewModel.thijaBabyaState,
                            onValueChanged = { addSellsViewModel.thijaBabyaState = it },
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
                            value = addSellsViewModel.currentStatusState,
                            onValueChanged = { addSellsViewModel.currentStatusState = it },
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
            onCustomText = { txt -> addSellsViewModel.onCustomDeductionTextChange(txt) },
            onDismiss = { showDeductionDialog = false },
            onConfirm = { showDeductionDialog = false }
        )
    }
}

@Composable
fun MoreInfoField (title: String, background: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .padding(10.dp)
    ) {
        CustomText(title = title)
    }
}

@Composable
fun CodeLockTopBarCard(
    isLocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.padding(start = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {

            Icon(
                imageVector = if (isLocked) Icons.Filled.Lock else Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = if (isLocked) Color(0xFF0072F5) else Color(0xFF00A651),
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = if (isLocked) stringResource(R.string.codelist_only_locked_title) else stringResource(R.string.free_code_input_unlocked_title),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 16.sp,
                    )
                )

                Text(
                    text = if (isLocked) stringResource(R.string.codelist_only_locked_content)
                    else stringResource(R.string.free_code_input_unlocked_content),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.Gray,
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 14.sp,
                    )
                )
            }
        }
    }
}
@Composable
fun deductionSummary(mode: DeductionMode, perGabya: Double): String {
    return when (mode) {
        DeductionMode.Standard -> stringResource(R.string.gabya_deduction, DEFAULT_KG_DEDUCTION_PER_GABYA)
        DeductionMode.None -> stringResource(R.string.with_kisha)
        DeductionMode.Custom -> stringResource(R.string.gabya_deduction,perGabya.toFormattedString())
    }
}

@Composable
fun DeductionDialog(
    mode: DeductionMode,
    onModeSelected: (DeductionMode) -> Unit,
    customText: String,
    onCustomText: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val customValue = customText.toDoubleOrNull()?.takeIf { it >= 0.0 }
    val isCustomModeInvalid = mode == DeductionMode.Custom && (customValue == null)

    AlertDialog(
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
        shape = shapes.medium,
        containerColor = Color.White,
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(id = R.string.kg_deduction_label),
                fontFamily = tigrinyaFontFamily,
                fontSize = 22.sp,
                color = Color.DarkGray
            )
        },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                // Standard / None
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = mode == DeductionMode.Standard,
                            onClick = { onModeSelected(DeductionMode.Standard) },
                            role = Role.RadioButton
                        )
                ) {
                    RadioButton(selected = mode == DeductionMode.Standard, onClick = { onModeSelected(DeductionMode.Standard) })
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.with_gabya),
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 16.sp,
                        color = Color.DarkGray
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = mode == DeductionMode.None,
                            onClick = { onModeSelected(DeductionMode.None) },
                            role = Role.RadioButton
                        )
                ) {
                    RadioButton(selected = mode == DeductionMode.None, onClick = { onModeSelected(DeductionMode.None) })
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.with_kisha),
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 16.sp,
                        color = Color.DarkGray
                    )
                }

                Spacer(Modifier.height(10.dp))
                // Custom row with radio
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = mode == DeductionMode.Custom,
                            onClick = { onModeSelected(DeductionMode.Custom) },
                            role = Role.RadioButton
                        )
                ) {
                    RadioButton(
                        selected = mode == DeductionMode.Custom,
                        onClick = { onModeSelected(DeductionMode.Custom) } // NOW selects Custom mode
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.custom_gabya),
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 16.sp,
                        color = Color.DarkGray
                    )
                }
                Spacer(Modifier.height(6.dp))

                // Show the TextField ONLY when Custom is selected
                if (mode == DeductionMode.Custom) {
                    CustomOutlinedTextFieldP(
                        value = customText,
                        onValueChanged = onCustomText,
                        placeholder = stringResource(id = R.string.kg_deduction_per_gabya),
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                        icon = Icons.Default.LineWeight
                    )

                    if (isCustomModeInvalid) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = R.string.kg_deduction_custom_required),
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Red),
                            fontFamily = tigrinyaFontFamily
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isCustomModeInvalid,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.done), fontFamily = tigrinyaFontFamily, color = Color.Black)
            }
        }
    )
}