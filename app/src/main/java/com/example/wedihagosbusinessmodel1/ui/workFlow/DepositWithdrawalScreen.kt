package com.example.wedihagosbusinessmodel1.ui.workFlow

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.wedihagosbusinessmodel1.ImportantObjects.CASH_FLOW_LIST
import com.example.wedihagosbusinessmodel1.ImportantObjects.DEPOSIT
import com.example.wedihagosbusinessmodel1.ImportantObjects.WITHDRAWAL
import com.example.wedihagosbusinessmodel1.ImportantObjects.roundTo2Decimals
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomDatePicker
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldL
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.ExposedDropdownOutlinedTf
import com.example.wedihagosbusinessmodel1.components.NoBorderTableCellContainer
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.data.entities.workFlowEntity.Budget
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DepositWithdrawalScreen(
    sellsByDate: Map<LocalDate, Double>,
    unpaidByDate: Map<LocalDate, Double>,
    expenseByDate: Map<LocalDate, Double>,
    farmerExpenseByDate: Map<LocalDate, Double>,
    latePaymentByDate: Map<LocalDate, Double>,
    excessVarianceByDate: Map<LocalDate, Double>,
    lossVarianceByDate: Map<LocalDate, Double>,
    budgetList: List<Budget>,
    workFlowViewModel: WorkFlowViewModel,
    monthlyBudgets: List<BudgetToAdd>,
) {

    val mContext = LocalContext.current
    val focusManager = LocalFocusManager.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    var showAddBudgetDialog by rememberSaveable { mutableStateOf(false) }

    if (showAddBudgetDialog) {
        val amount = workFlowViewModel.amountState.toDoubleOrNull() ?: 0.0

        AddEditBudget(
            dateValue = workFlowViewModel.dateState,
            onDateChanged = {
                workFlowViewModel.dateState = it
                workFlowViewModel.setFromDate(it)
            },
            descriptionValue = workFlowViewModel.descriptionState,
            onDescriptionChanged = { workFlowViewModel.descriptionState = it },
            currentCategoryValue = workFlowViewModel.currentCategoryState,
            onCurrentCategoryChanged = { workFlowViewModel.currentCategoryState = it },
            amountValue = workFlowViewModel.amountState,
            onAmountChanged = { workFlowViewModel.amountState = it },
            onDismiss = {
                showAddBudgetDialog = false
                workFlowViewModel.reset()
            },
            onConfirm = {
                workFlowViewModel.addBudget(
                    Budget(
                        date = workFlowViewModel.dateState,
                        description = workFlowViewModel.descriptionState,
                        category = workFlowViewModel.currentCategoryState,
                        amount = amount.roundTo2Decimals()
                    )
                )
                // Ensure sidebar reflects the saved item’s date (in case dateState changed just before)
                workFlowViewModel.setFromDate(workFlowViewModel.dateState)

                snackBarController.showSnackbar(mContext.getString(R.string.budget_added))
                showAddBudgetDialog = false
                workFlowViewModel.reset()
            },
            buttonEnabled = workFlowViewModel.descriptionState.isNotEmpty() && workFlowViewModel.currentCategoryState.isNotEmpty() && amount > 0,
            buttonLabel = stringResource(id = R.string.save)
        )
    }


    var updatingOrDeletingBudget by remember { mutableStateOf<Budget?>(null) }

    var budgetIdToUpdate by rememberSaveable { mutableIntStateOf(0) }

    var originalBudget by remember { mutableStateOf<Budget?>(null) }
    var showUpdateBudgetDialog by remember { mutableStateOf(false) }


    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_deposit_withdrawal),
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                updatingOrDeletingBudget?.let {
                    workFlowViewModel.deleteBudget(it)
                    workFlowViewModel.selectedBudgetKey = null
                }
                showDeleteDialog = false
            }
        )
    }

    val headerTableTitlesWithWeight = listOf(
        Pair(stringResource(id = R.string.number_header), 0.3f),
        Pair(stringResource(id = R.string.date_header), 1f),
        Pair(stringResource(id = R.string.description_header), 1f),
        Pair(stringResource(id = R.string.category), 1f),
        Pair(stringResource(id = R.string.amount_header), 1f)
    )

    var expandedRow by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(monthlyBudgets) {
        expandedRow = null
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        floatingActionButton = {
            if (workFlowViewModel.selectedBudgetKey == null){
                FloatingActionButton(
                    onClick = { showAddBudgetDialog = true },
                    content = { Icon(Icons.Default.Add, contentDescription = null) }
                )
            }
        }
    ) { innerPadding ->

        Column(modifier = Modifier.padding(innerPadding)) {
            // Table header
            Row(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.85f))
                    .padding(end = 20.dp)
            ) {
                headerTableTitlesWithWeight.forEach { (title, weight) ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(weight)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = title,
                            fontFamily = tigrinyaFontFamily,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colorResource(id = R.color.Detail_Loan_Table_Header_text1)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.padding(1.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), thickness = 0.5.dp)

            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                itemsIndexed(monthlyBudgets, key = { _, budget -> budget.id }) { index, budget ->

                    val isManual = budget.source == BudgetSource.MANUAL

                    val rowColor = if (!isManual ) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.2f) else Color.Transparent
                    val textColor = if (budget.category == DEPOSIT) colorResource(id = R.color.Deposit_TextField_background1)
                        else colorResource(id = R.color.Deal_addFarmer_button_border_onFocused)

                    val totalSells = sellsByDate[budget.date] ?: 0.0
                    val totalUnPaid = unpaidByDate[budget.date] ?: 0.0
                    val totalExpenses = expenseByDate[budget.date] ?: 0.0
                    val totalFarmerExpenses = farmerExpenseByDate[budget.date] ?: 0.0
                    val totalLatePayments = latePaymentByDate[budget.date] ?: 0.0
                    val totalVarianceAmount = (excessVarianceByDate[budget.date] ?: 0.0) - (lossVarianceByDate[budget.date] ?: 0.0)

                    val varianceLabel = when {
                        totalVarianceAmount > 0.0 -> stringResource(id = R.string.excess)
                        totalVarianceAmount < 0.0 -> stringResource(id = R.string.loss)
                        else -> stringResource(id = R.string.total_variance)
                    }

                    val isSelected = workFlowViewModel.selectedBudgetKey == budget.id
                    val isExpanded = expandedRow == budget.id

                    val rotationAngle by animateFloatAsState(
                        targetValue = if (isExpanded) 180f else 0f,
                        label = "Arrow Rotation"
                    )
                    Column(
                        modifier = Modifier
                            .padding(vertical = 1.dp, horizontal = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                                else rowColor
                            )
                            .animateContentSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = {
                                        if (isManual && workFlowViewModel.selectedBudgetKey != null) {
                                            workFlowViewModel.selectedBudgetKey = if (isSelected) null else budget.id
                                        }
                                    },
                                    onLongClick = { if (isManual) workFlowViewModel.selectedBudgetKey = if (isSelected) null else budget.id }
                                )
                        ) {
                            if (isSelected && isManual){
                                IconButton(onClick = {
                                    showUpdateBudgetDialog = true
                                    //find the budget
                                    val budgetToUpdate  = budgetList.find { it.budgetId == budget.budgetId }
                                    budgetToUpdate?.let {
                                        budgetIdToUpdate = it.budgetId
                                        workFlowViewModel.dateState = it.date
                                        workFlowViewModel.descriptionState = it.description
                                        workFlowViewModel.currentCategoryState = it.category
                                        workFlowViewModel.amountState = it.amount.toString()

                                        originalBudget = it
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null
                                    )
                                }
                            }

                            // Each cell in the row
                            NoBorderTableCellContainer((index + 1).toString(),0.3f)
                            NoBorderTableCellContainer(budget.date.toShortDateString())
                            NoBorderTableCellContainer(budget.description)
                            NoBorderTableCellContainer(budget.category)
                            NoBorderTableCellContainer(budget.amount.toFormattedString(), showSymbol = true, showNegativeSymbol = budget.category == WITHDRAWAL, textColor = textColor)

                            if (!isManual) {
                                IconButton(
                                    onClick = { expandedRow = if (isExpanded) null else budget.id },
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(20.dp)
                                        .align(Alignment.CenterVertically)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ExpandMore,
                                        contentDescription = "Expand",
                                        modifier = Modifier
                                            .rotate(rotationAngle)
                                            .align(Alignment.CenterVertically)
                                    )
                                }
                            } else {
                                Spacer(Modifier.size(20.dp))
                            }

                            if (isSelected && isManual) {
                                IconButton(
                                    onClick = {
                                        showDeleteDialog = true
                                        //find the budget
                                        updatingOrDeletingBudget =
                                            budgetList.find { it.budgetId == budget.budgetId }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null
                                    )
                                }
                            }
                        }

                        if (isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .padding(horizontal = 20.dp, vertical = 4.dp)
                            ) {
                                InfoRow(stringResource(id = R.string.total_sells), totalSells,  true)
                                InfoRow(stringResource(id = R.string.total_unpaid_sells), totalUnPaid)
                                InfoRow(stringResource(id = R.string.total_expense), totalExpenses)
                                InfoRow(stringResource(id = R.string.total_farmer_expense), totalFarmerExpenses)
                                InfoRow(stringResource(id = R.string.total_late_payments), totalLatePayments, true)
                                InfoRow(varianceLabel, abs(totalVarianceAmount), isPositive = totalVarianceAmount >= 0.0 )
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), thickness = 0.25.dp)
                }

                item {
                    val totalMonthlyDeposit = remember(monthlyBudgets) {  monthlyBudgets.filter { it.category == DEPOSIT }.sumOf { it.amount } }
                    val totalMonthlyWithdrawal = remember(monthlyBudgets) { monthlyBudgets.filter { it.category == WITHDRAWAL }.sumOf { it.amount } }
                    val totalBudget = totalMonthlyDeposit - totalMonthlyWithdrawal

                    Row (
                        modifier = Modifier
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(0.3f), RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(colorResource(id = R.color.Add_Sells_Total_Amout_background).copy(0.7f))
                            .padding(end = 20.dp)
                    ){
                        NoBorderTableCellContainer(stringResource(id = R.string.total_header),fontWeight = FontWeight.SemiBold, weight = 3.3f)
                        NoBorderTableCellContainer(abs(totalBudget).toFormattedString(),fontWeight = FontWeight.SemiBold, showSymbol = true, showNegativeSymbol = totalBudget < 0)
                    }
                }
            }
        }
    }

    if (showUpdateBudgetDialog){
        val amount = workFlowViewModel.amountState.toDoubleOrNull() ?: 0.0

        val hasChanged = originalBudget?.let { original ->
            original.date != workFlowViewModel.dateState ||
                    original.description != workFlowViewModel.descriptionState ||
                    original.category != workFlowViewModel.currentCategoryState ||
                    original.amount != amount
        } ?: false

        AddEditBudget(
            dateValue = workFlowViewModel.dateState,
            onDateChanged = { workFlowViewModel.dateState = it },
            descriptionValue = workFlowViewModel.descriptionState,
            onDescriptionChanged = { workFlowViewModel.descriptionState = it },
            currentCategoryValue = workFlowViewModel.currentCategoryState,
            onCurrentCategoryChanged = { workFlowViewModel.currentCategoryState = it },
            amountValue = workFlowViewModel.amountState,
            onAmountChanged = { workFlowViewModel.amountState = it },
            onDismiss = {
                showUpdateBudgetDialog = false
                workFlowViewModel.reset()
            },
            onConfirm = {
                workFlowViewModel.updateBudget(
                    Budget(
                        budgetId = budgetIdToUpdate,
                        date = workFlowViewModel.dateState,
                        description = workFlowViewModel.descriptionState,
                        category = workFlowViewModel.currentCategoryState,
                        amount = amount.roundTo2Decimals()
                    )
                )

                workFlowViewModel.setFromDate(workFlowViewModel.dateState)

                snackBarController.showSnackbar(mContext.getString(R.string.budget_updated))
                showUpdateBudgetDialog = false
                workFlowViewModel.reset()
                focusManager.clearFocus()
                workFlowViewModel.selectedBudgetKey = null
            },
            startDate = workFlowViewModel.dateState,
            buttonEnabled = hasChanged && workFlowViewModel.descriptionState.isNotEmpty() && workFlowViewModel.currentCategoryState.isNotEmpty() && amount > 0,
            buttonLabel = stringResource(id = R.string.update)
        )
    }
}

@Composable
private fun AddEditBudget(
    dateValue: LocalDate,
    onDateChanged: (LocalDate) -> Unit,
    descriptionValue: String,
    onDescriptionChanged: (String) -> Unit,
    currentCategoryValue: String,
    onCurrentCategoryChanged: (String) -> Unit,
    amountValue: String,
    onAmountChanged: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    startDate: LocalDate = LocalDate.now(),
    buttonEnabled: Boolean,
    buttonLabel: String
) {

    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    CustomDatePicker(
        showDatePicker = showDatePicker,
        startDate = startDate,
        onDoneClick = {
            onDateChanged(it)
            showDatePicker = false
        },
        onDismiss = { showDatePicker = false }
    )

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false),
        content = {
            BackHandler { onDismiss() }
            LazyColumn(
                modifier = Modifier
                    .padding(vertical = 12.dp, horizontal = 40.dp)
                    .fillMaxSize(0.7f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(
                        1.dp,
                        colorResource(id = R.color.Deal_addFarmer_box_border),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(vertical = 10.dp, horizontal = 20.dp)
            ) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(id = R.string.deposit_withdrawal_details),
                            textDecoration = TextDecoration.Underline,
                            fontSize = 22.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontStyle = FontStyle.Italic,
                            color = colorResource(id = R.color.Detail_Deal_card_background)
                        )

                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.7f)
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colorResource(id = R.color.white))
                            .padding(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = { showDatePicker = true })
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
                                .background(
                                    brush = Brush.horizontalGradient(
                                        listOf(
                                            colorResource(id = R.color.Add_Loan_Date_Picker_background1).copy(0.9f),
                                            colorResource(id = R.color.Add_Loan_Date_Picker_background).copy(0.9f)
                                        )
                                    )
                                )
                                .padding(10.dp)
                        ) {
                            Text(
                                text = dateValue.toLongDateString(),
                                fontSize = 22.sp,
                                color = Color.Black,
                                fontFamily = tigrinyaFontFamily,
                                modifier = Modifier.padding(10.dp)
                            )

                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null
                                )
                            }
                        }
                        CustomOutlinedTextFieldL(
                            label = stringResource(id = R.string.description_header),
                            value = descriptionValue,
                            onValueChanged = onDescriptionChanged,
                            leadingIcon = Icons.Rounded.Description
                        )
                        ExposedDropdownOutlinedTf(
                            value = currentCategoryValue,
                            onValueChanged = onCurrentCategoryChanged,
                            list = CASH_FLOW_LIST,
                            placeholder = stringResource(id = R.string.category),
                            leadingIcon = Icons.Rounded.Category
                        )
                        CustomOutlinedTextFieldL(
                            label = stringResource(id = R.string.amount_header),
                            value = amountValue,
                            onValueChanged = onAmountChanged,
                            leadingIcon = Icons.Rounded.AttachMoney,
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        )

                        Button(
                            onClick = onConfirm,
                            enabled = buttonEnabled,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = buttonLabel,
                                fontSize = 20.sp,
                                fontFamily = tigrinyaFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun InfoRow(
    label: String,
    value: Double,
    isPositive: Boolean = false
) {

    val symbol = stringResource(id = R.string.currency_us)
    val sign = if (isPositive) symbol else "-$symbol"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = tigrinyaFontFamily,
            fontSize = 16.sp,
            fontStyle = FontStyle.Italic,
            color = Color.Black.copy(0.7f),
            modifier = Modifier.weight(1f)
        )
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text ="$sign  ",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp,
                color = Color.Black.copy(0.8f)
            )
            Text(
                text = value.toFormattedString(),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp,
                color = Color.Black.copy(0.9f),
                fontFamily = tigrinyaFontFamily,
            )
        }
    }
}
enum class BudgetSource { AUTO, MANUAL }

data class BudgetToAdd(
    val id: String,
    val date: LocalDate,
    val description: String,
    val category: String,
    val amount: Double,
    val source: BudgetSource,     // Tells us if it’s computed or user-entered
    val budgetId: Int? = null     // Present only for MANUAL items (from DB)
)