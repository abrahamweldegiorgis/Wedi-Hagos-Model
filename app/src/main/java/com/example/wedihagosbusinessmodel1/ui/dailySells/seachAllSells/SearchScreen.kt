package com.example.wedihagosbusinessmodel1.ui.dailySells.seachAllSells

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.ui.dailySells.FilterCategory
import com.example.wedihagosbusinessmodel1.ui.dailySells.FirstHomeDailySellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddGeneralTransportedViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.farmerExpense.FarmerExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.expense.generalExpense.ExpensesViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur.FarmerFacturViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.farmerPayment.FarmerPaymentViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.localizedName
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.AddSellsViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.profit.ProfitViewModel
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinLocalDate
import network.chaintech.kmp_date_time_picker.ui.date_range_picker.WheelDateRangePickerView
import network.chaintech.kmp_date_time_picker.utils.DateTimePickerView
import network.chaintech.kmp_date_time_picker.utils.WheelPickerDefaults
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavHostController,
    addGeneralTransportedViewModel: AddGeneralTransportedViewModel,
    addSellsViewModel: AddSellsViewModel,
    firstHomeDailySellsViewModel: FirstHomeDailySellsViewModel,
    farmerPaymentViewModel: FarmerPaymentViewModel,
    profitViewModel: ProfitViewModel,
    farmerFacturViewModel: FarmerFacturViewModel,
    expensesViewModel: ExpensesViewModel,
    farmerExpensesViewModel: FarmerExpensesViewModel,
    promptManager: BiometricPromptManager
) {

    var showDateRangePicker by rememberSaveable { mutableStateOf(false) }
    var selectedStartDate by rememberSaveable {   mutableStateOf<LocalDate?>(null) }
    var selectedEndDate by rememberSaveable {  mutableStateOf<LocalDate?>(null) }

    val yearRange = remember { 1920..(LocalDate.now().plusYears(10).year) }

    val dateRange: ClosedRange<LocalDate>? = remember(selectedStartDate, selectedEndDate) {
        val s = selectedStartDate
        val e = selectedEndDate
        if (s != null && e != null) minOf(s, e)..maxOf(s, e) else null
    }

    WheelDateRangePickerView(
        showDatePicker = showDateRangePicker,
        height = 250.dp,
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .padding(10.dp),
        dateTimePickerView = DateTimePickerView.DIALOG_VIEW,
        rowCount = 5,
        title = stringResource(id = R.string.select_date),
        doneLabel = stringResource(id = R.string.done),
        centerText = stringResource(id = R.string.to),
        initialFromDate = selectedStartDate?.toKotlinLocalDate(),
        initialToDate = selectedEndDate?.toKotlinLocalDate(),
        dateTextFormat = "dd-MM-yyyy",
        selectorProperties = WheelPickerDefaults.selectorProperties(),
        titleStyle = TextStyle(
            fontSize = 20.sp,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            color = colorResource(id = R.color.Add_Loan_Date_Picker_Title).copy(0.6f)
        ),
        doneLabelStyle = TextStyle(
            fontSize = 18.sp,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.Bold,
            color = colorResource(id = R.color.Add_Loan_Date_Picker_Done).copy(0.8f)
        ),
        selectedDateTextStyle = TextStyle(
            fontSize = 20.sp,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.Bold,
            color = colorResource(id = R.color.Add_Loan_Date_Picker_Date)
        ),
        defaultDateTextStyle = TextStyle(
            fontSize = 18.sp,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.Bold
        ),
        yearsRange = yearRange,
        onDoneClick = { fromDate, toDate ->
            selectedStartDate = fromDate.toJavaLocalDate()
            selectedEndDate = toDate.toJavaLocalDate()
            showDateRangePicker = false
        },
        onDismiss = { showDateRangePicker = false }
    )

    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackbarController = remember { SnackbarController(scope, snackBarHostState) }


    BackHandler {
        addSellsViewModel.resetSearch()
        farmerPaymentViewModel.resetSearch()
        profitViewModel.resetSearch()
        farmerFacturViewModel.resetSearch()
        expensesViewModel.resetSearch()
        farmerExpensesViewModel.resetSearch()

        navController.navigateUp()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_search_screen),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    addSellsViewModel.resetSearch()
                    farmerPaymentViewModel.resetSearch()
                    profitViewModel.resetSearch()
                    farmerFacturViewModel.resetSearch()
                    expensesViewModel.resetSearch()
                    farmerExpensesViewModel.resetSearch()

                    navController.navigateUp()
                },
                actions = {

                    CategoryDropdown(
                        selected = firstHomeDailySellsViewModel.selectedCategory,
                        onSelected = { cat ->
                            firstHomeDailySellsViewModel.selectedCategory = cat
                            addSellsViewModel.resetSearch()
                            farmerPaymentViewModel.resetSearch()
                            profitViewModel.resetSearch()
                            farmerFacturViewModel.resetSearch()
                            expensesViewModel.resetSearch()
                            farmerExpensesViewModel.resetSearch()
                        },
                        modifier = Modifier.padding(end = 6.dp)
                    )

                    DateRangeField(
                        range = dateRange,
                        onPick = { showDateRangePicker = true },
                        onClear = {
                            selectedStartDate = null
                            selectedEndDate = null
                        },
                        onPreset = { preset ->
                            val range = preset.toRange(
                                today = LocalDate.now(),
                                firstDayOfWeek = DayOfWeek.MONDAY
                            )
                            selectedStartDate = range.start
                            selectedEndDate = range.endInclusive
                        },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            )
        }
    ) { innerPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(8.dp)
        ) {

            when (firstHomeDailySellsViewModel.selectedCategory) {

                FilterCategory.GENERAL_TRANSPORTED -> AllGeneralTransportedFilter(
                    dateRange = dateRange,
                    addGeneralTransportedViewModel = addGeneralTransportedViewModel,
                    navController = navController,
                    promptManager = promptManager
                )

                FilterCategory.SELLS -> AllSellsFilter(
                    dateRange = dateRange,
                    addSellsViewModel = addSellsViewModel,
                    navController = navController,
                    promptManager = promptManager,
                    snackBarController = snackbarController,
                )

                FilterCategory.FARMER_PAYMENT -> AllFarmerPaymentFilter(
                    dateRange = dateRange,
                    farmerPaymentViewModel = farmerPaymentViewModel
                )

                FilterCategory.PROFIT -> AllProfitFilter(
                    dateRange = dateRange,
                    profitViewModel = profitViewModel
                )

                FilterCategory.FACTUR -> AllFacturFilter(
                    dateRange = dateRange,
                    farmerFacturViewModel = farmerFacturViewModel
                )

                FilterCategory.EXPENSE -> AllExpenseFilter(
                    dateRange = dateRange,
                    expensesViewModel = expensesViewModel,
                    promptManager = promptManager,
                    snackBarController = snackbarController
                )

                FilterCategory.FARMER_EXPENSE -> AllFarmerExpenseFilter(
                    dateRange = dateRange,
                    farmerExpensesViewModel = farmerExpensesViewModel,
                    promptManager = promptManager,
                    snackBarController = snackbarController

                )

                else -> { Text(text = "Nothing To Show Here") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    selected: FilterCategory?,
    onSelected: (FilterCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val categories = remember { FilterCategory.entries }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected?.localizedName() ?: stringResource(R.string.select_category),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.FilterList,
                    contentDescription = stringResource(R.string.category)
                )
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = MaterialTheme.shapes.extraLarge,
            textStyle = TextStyle(fontSize = 16.sp, fontFamily = tigrinyaFontFamily),
            colors = ExposedDropdownMenuDefaults.textFieldColors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                focusedIndicatorColor = MaterialTheme.colorScheme.outline,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .widthIn(min = 140.dp, max = 240.dp)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            categories.forEach { cat ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = cat.localizedName(),
                            fontSize = 16.sp,
                            fontFamily = tigrinyaFontFamily
                        )
                    },
                    onClick = {
                        expanded = false
                        if (selected != cat) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelected(cat)
                        }
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRangeField(
    range: ClosedRange<LocalDate>?,
    onPick: () -> Unit,
    onClear: () -> Unit,
    onPreset: (Preset) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPresets by rememberSaveable { mutableStateOf(false) }
    var selectedPreset by rememberSaveable { mutableStateOf<Preset?>(null) }

    ExposedDropdownMenuBox(
        expanded = showPresets,
        onExpandedChange = { showPresets = !showPresets },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = range?.let { "${it.start.toShortDateString()} - ${it.endInclusive.toShortDateString()}" } ?: stringResource(R.string.select_date),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            leadingIcon = {
                IconButton(
                    onClick = {
                        onPick()
                        showPresets = false
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = showPresets)

                    if (range != null) {
                        IconButton(
                            onClick = {
                                onClear()
                                showPresets = false
                                selectedPreset = null
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.clear),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            },
            shape = MaterialTheme.shapes.extraLarge,
            colors = ExposedDropdownMenuDefaults.textFieldColors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                focusedIndicatorColor = MaterialTheme.colorScheme.outline,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
            ),
            textStyle = TextStyle(fontSize = 16.sp, fontFamily = tigrinyaFontFamily),
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )

        ExposedDropdownMenu(
            expanded = showPresets,
            onDismissRequest = { showPresets = false },
            modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true)
        ) {
            Preset.entries.forEach { preset ->
                val isSelected = preset == selectedPreset
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(preset.labelRes),
                            fontSize = 16.sp,
                            fontFamily = tigrinyaFontFamily,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else null,
                    onClick = {
                        selectedPreset = preset
                        showPresets = false
                        onPreset(preset)
                    },
                    modifier = Modifier.background(if (isSelected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f) else Color.Transparent)
                )
            }
        }
    }
}

enum class Preset(@StringRes val labelRes: Int) {
    Today(R.string.preset_today),
    Yesterday(R.string.preset_yesterday),
    Last7(R.string.preset_last_7_days),
    Last14(R.string.preset_last_14_days),
    Last30(R.string.preset_last_30_days),
    Last90(R.string.preset_last_90_days),

    ThisWeek(R.string.preset_this_week),
    LastWeek(R.string.preset_last_week),

    ThisMonth(R.string.preset_this_month),
    LastMonth(R.string.preset_last_month),

    ThisQuarter(R.string.preset_this_quarter),
    LastQuarter(R.string.preset_last_quarter),

    ThisHalfYear(R.string.preset_this_half_year),
    LastHalfYear(R.string.preset_last_half_year),

    ThisYear(R.string.preset_this_year),
    LastYear(R.string.preset_last_year);

    fun toRange(
        today: LocalDate = LocalDate.now(),
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY
    ): ClosedRange<LocalDate> {
        val startOfWeek = today.startOfWeek(firstDayOfWeek)

        return when (this) {
            Today -> today..today
            Yesterday -> today.minusDays(1)..today.minusDays(1)
            Last7 -> today.minusDays(6)..today
            Last14 -> today.minusDays(13)..today
            Last30 -> today.minusDays(29)..today
            Last90 -> today.minusDays(89)..today

            ThisWeek -> startOfWeek..today
            LastWeek -> {
                val lastWeekEnd = startOfWeek.minusDays(1)
                val lastWeekStart = lastWeekEnd.startOfWeek(firstDayOfWeek)
                lastWeekStart..lastWeekEnd
            }

            ThisMonth -> today.withDayOfMonth(1)..today
            LastMonth -> {
                val firstOfThisMonth = today.withDayOfMonth(1)
                val lastMonthEnd = firstOfThisMonth.minusDays(1)
                val lastMonthStart = lastMonthEnd.withDayOfMonth(1)
                lastMonthStart..lastMonthEnd
            }

            ThisQuarter -> {
                val qStart = today.startOfQuarter()
                qStart..today
            }
            LastQuarter -> {
                val lastQEnd = today.startOfQuarter().minusDays(1)
                val lastQStart = lastQEnd.startOfQuarter()
                lastQStart..lastQEnd
            }

            ThisHalfYear -> {
                val hStart = today.startOfHalfYear()
                hStart..today
            }
            LastHalfYear -> {
                val lastHEnd = today.startOfHalfYear().minusDays(1)
                val lastHStart = lastHEnd.startOfHalfYear()
                lastHStart..lastHEnd
            }

            ThisYear -> today.withDayOfYear(1)..today
            LastYear -> {
                val lastYearEnd = today.withDayOfYear(1).minusDays(1)
                val lastYearStart = lastYearEnd.withDayOfYear(1)
                lastYearStart..lastYearEnd
            }
        }
    }
}

private fun LocalDate.startOfWeek(firstDayOfWeek: DayOfWeek): LocalDate {
    var d = this
    while (d.dayOfWeek != firstDayOfWeek) d = d.minusDays(1)
    return d
}

private fun LocalDate.startOfQuarter(): LocalDate {
    val qStartMonth = when (this.month) {
        Month.JANUARY, Month.FEBRUARY, Month.MARCH -> Month.JANUARY
        Month.APRIL, Month.MAY, Month.JUNE -> Month.APRIL
        Month.JULY, Month.AUGUST, Month.SEPTEMBER -> Month.JULY
        else -> Month.OCTOBER
    }
    return LocalDate.of(this.year, qStartMonth, 1)
}

private fun LocalDate.startOfHalfYear(): LocalDate {
    val hStartMonth = if (this.month.value <= 6) Month.JANUARY else Month.JULY
    return LocalDate.of(this.year, hStartMonth, 1)
}