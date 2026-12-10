package com.example.wedihagosbusinessmodel1.ui.dailySells

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomDatePicker
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FirstHomeDailySellsScreen(
    navController: NavController,
    firstHomeDailySellsViewModel: FirstHomeDailySellsViewModel
) {

    val allDates by firstHomeDailySellsViewModel.allDates.collectAsStateWithLifecycle()

    val visibleDates by firstHomeDailySellsViewModel.visibleDates.collectAsStateWithLifecycle()

    val availableYears by firstHomeDailySellsViewModel.availableYears.collectAsStateWithLifecycle()
    val availableMonths by firstHomeDailySellsViewModel.availableMonths.collectAsStateWithLifecycle()
    val availableDays by firstHomeDailySellsViewModel.availableDays.collectAsStateWithLifecycle()

    val selectedTab by firstHomeDailySellsViewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedYear by firstHomeDailySellsViewModel.selectedYear.collectAsStateWithLifecycle()
    val selectedMonth by firstHomeDailySellsViewModel.selectedMonth.collectAsStateWithLifecycle()

    val dayOfWeekList = listOf(
        stringResource(id = R.string.monday), stringResource(id = R.string.tuesday),
        stringResource(id = R.string.wednesday), stringResource(id = R.string.thursday),
        stringResource(id = R.string.friday), stringResource(id = R.string.saturday),
        stringResource(id = R.string.sunday)
    )

    val shorterDayOfTheWeek = shortenDayOfWeek(DayOfWeek(LocalDate.now().dayOfWeek.value), dayOfWeekList)

    val selectedTabLabel = when (selectedTab) {
        DateTab.CurrentWeek -> stringResource(id = R.string.current_week)
        DateTab.CurrentMonth -> stringResource(id = R.string.current_month)
        DateTab.AllDates -> stringResource(id = R.string.all_dates)
    }

    val yearLabel = when (availableYears.size) {
        0 -> stringResource(id = R.string.no_dates_added_yet)
        1 -> availableYears.first().toString()
        else -> "${availableYears.first()} - ${availableYears.last()}"
    }

    val windowInfo = rememberWindowInfo()

    val columnNumber = if(selectedTab == DateTab.CurrentMonth) {
        when (windowInfo.screenWidthInfo) {
            is WindowInfo.WindowType.Compact -> 1
            is WindowInfo.WindowType.Medium -> 2
            is WindowInfo.WindowType.Expanded -> 3
        }
    }else 1


    CustomDatePicker(
        showDatePicker = firstHomeDailySellsViewModel.showDatePicker,
        onDoneClick = {
            navController.navigate(Screen.HomeSells("it"))
            firstHomeDailySellsViewModel.showDatePicker = false
        },
        onDismiss = { firstHomeDailySellsViewModel.showDatePicker = false }
    )


    var showSearchDialog by rememberSaveable { mutableStateOf(false) }
    if (showSearchDialog) {
        SearchDialog(
            selectedCategory = firstHomeDailySellsViewModel.selectedCategory,
            onCategorySelected = { category ->
                firstHomeDailySellsViewModel.selectedCategory = category
            },
            onConfirm = {
                navController.navigate(Screen.SearchScreen)
                showSearchDialog = false
            },
            onDismiss = {
                firstHomeDailySellsViewModel.selectedCategory = null
                showSearchDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            AppBar(title = stringResource(id = R.string.top_appbar_daily_sells_screen),
                backgroundRes = colorResource(id = R.color.deal_screen_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    firstHomeDailySellsViewModel.onTabSelected(DateTab.CurrentWeek)
                    firstHomeDailySellsViewModel.onMonthSelected(null)
                    firstHomeDailySellsViewModel.onYearSelected(null)
                },
                actions = {
                    TopBarIcon(
                        icon = Icons.Filled.Search,
                        onClick = { showSearchDialog = true }
                    )
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .background(Color.White)
                .padding(horizontal = 10.dp, vertical = 2.dp),
        ) {
            Row(modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
            ) {
                DateContainer(titleName = stringResource(id = R.string.today),
                    titleDate = " $shorterDayOfTheWeek, ${LocalDate.now().toShortDateString()}",
                    onClick = {
                        navController.navigate(Screen.HomeSells("${LocalDate.now()}"))
                        firstHomeDailySellsViewModel.onYearSelected(null)
                        firstHomeDailySellsViewModel.onMonthSelected(null)
                    }
                )

                DateContainer(titleName = stringResource(id = R.string.current_week),
                    titleDate = "${firstHomeDailySellsViewModel.currentWeekRange().first.toShortDateString()} - ${firstHomeDailySellsViewModel.currentWeekRange().second.toShortDateString()}",
                    isSelected = selectedTab == DateTab.CurrentWeek,
                    onClick = {
                        firstHomeDailySellsViewModel.onTabSelected(DateTab.CurrentWeek)
                        firstHomeDailySellsViewModel.onYearSelected(null)
                        firstHomeDailySellsViewModel.onMonthSelected(null)
                    }
                )

                val today = LocalDate.now()
                val currentMonth = longMonths(Month(today.monthValue))

                DateContainer(titleName = stringResource(id = R.string.current_month),
                    titleDate = "$currentMonth ${today.year}",
                    isSelected = selectedTab == DateTab.CurrentMonth,
                    onClick = {
                        firstHomeDailySellsViewModel.onTabSelected(DateTab.CurrentMonth)
                        firstHomeDailySellsViewModel.onYearSelected(null)
                        firstHomeDailySellsViewModel.onMonthSelected(null)
                    }
                )

                DateContainer(titleName = stringResource(id = R.string.all_dates),
                    titleDate = yearLabel,
                    isSelected = selectedTab == DateTab.AllDates,
                    onClick = { firstHomeDailySellsViewModel.onTabSelected(DateTab.AllDates) }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .clickable(onClick = { firstHomeDailySellsViewModel.showDatePicker = true })
                        .clip(RoundedCornerShape(60.dp))
                        .border(1.dp, Color.Black)
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    colorResource(id = R.color.Add_Loan_Date_Picker_background).copy(
                                        0.8f
                                    ),
                                    colorResource(id = R.color.Add_Loan_Date_Picker_background1).copy(
                                        0.8f
                                    )
                                )
                            )
                        )
                ) {
                    IconButton(onClick = { firstHomeDailySellsViewModel.showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null
                        )
                    }
                }
            }

            if (selectedTab != DateTab.AllDates) {
                if (visibleDates.isEmpty()) {
                    EmptyTabResults(message = stringResource(id = R.string.no_dates_added_yet_for, selectedTabLabel))
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnNumber),
                        modifier = Modifier
                            .customModifier()
                            .fillMaxWidth()
                            .animateContentSize()
                    ) {
                        items(visibleDates, key = { date -> date }) { date ->
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        1.dp,
                                        colorResource(id = R.color.Deal_addFarmer_button_border).copy(
                                            0.7f
                                        ),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .background(color = Color.Transparent.copy(0.3f))
                                    .clickable { navController.navigate(Screen.HomeSells("$date")) }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = if (selectedTab == DateTab.CurrentMonth) date.toShortDateString() else date.toLongDateString(),
                                    fontSize = 19.sp,
                                    fontFamily = tigrinyaFontFamily,
                                    maxLines = 1,
                                    modifier = Modifier.wrapContentWidth(Alignment.CenterHorizontally),
                                    overflow = TextOverflow.Ellipsis,
                                    color = colorResource(id = R.color.Detail_Loan_Table_cell_text1),
                                )
                            }
                        }
                    }
                }
            } else {
                if (allDates.isEmpty()) {
                    EmptyTabResults(message = stringResource(id = R.string.no_dates_added_yet))
                } else {
                    Row(modifier = Modifier.customModifier()) {
                        DateSelectorColumn(
                            headerLabel = stringResource(id = R.string.years),
                            items = availableYears,
                            onSelectedItem = firstHomeDailySellsViewModel.selectedYear.value,
                            onItemClick = { year ->
                                firstHomeDailySellsViewModel.onYearSelected(year)
                                firstHomeDailySellsViewModel.onMonthSelected(null)
                            }
                        )

                        if (selectedYear == null) {
                            EmptyDateColumn(stringResource(id = R.string.select_year_first))
                        } else {
                            DateSelectorColumn(
                                headerLabel = stringResource(id = R.string.months),
                                items = availableMonths,
                                onSelectedItem = firstHomeDailySellsViewModel.selectedMonth.value,
                                onItemClick = { month ->
                                    firstHomeDailySellsViewModel.onMonthSelected(month)
                                }
                            )
                        }
                        if (selectedMonth == null) {
                            EmptyDateColumn(stringResource(id = R.string.select_month_first))
                        } else {
                            DateSelectorColumn(
                                headerLabel = stringResource(id = R.string.days),
                                items = availableDays,
                                onSelectedItem = -1,
                                onItemClick = { day ->
                                    navController.navigate(Screen.HomeSells("${LocalDate.of(selectedYear!!, selectedMonth!!, day)}"))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun longMonths(month: Month): String {
    return when (month) {
        Month.JANUARY -> stringResource(id = R.string.january)
        Month.FEBRUARY -> stringResource(id = R.string.february)
        Month.MARCH -> stringResource(id = R.string.march)
        Month.APRIL -> stringResource(id = R.string.april)
        Month.MAY -> stringResource(id = R.string.mayM)
        Month.JUNE -> stringResource(id = R.string.june)
        Month.JULY -> stringResource(id = R.string.july)
        Month.AUGUST -> stringResource(id = R.string.august)
        Month.SEPTEMBER -> stringResource(id = R.string.september)
        Month.OCTOBER -> stringResource(id = R.string.october)
        Month.NOVEMBER -> stringResource(id = R.string.november)
        Month.DECEMBER -> stringResource(id = R.string.december)
    }
}


fun shortenDayOfWeek(dayOfWeek: DayOfWeek,daysList: List<String>): String {
    return when (dayOfWeek) {
        DayOfWeek.MONDAY -> daysList[0]
        DayOfWeek.TUESDAY -> daysList[1]
        DayOfWeek.WEDNESDAY -> daysList[2]
        DayOfWeek.THURSDAY -> daysList[3]
        DayOfWeek.FRIDAY -> daysList[4]
        DayOfWeek.SATURDAY -> daysList[5]
        DayOfWeek.SUNDAY -> daysList[6]
    }
}

@Composable
private fun EmptyTabResults(
    message: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .padding(top = 4.dp, bottom = 4.dp)
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(
                brush = Brush.horizontalGradient(
                    listOf(
                        colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.4f),
                        colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.5f)
                    )
                )
            )
    ) {
        Text(
            text = message,
            fontSize = 18.sp,
            fontStyle = FontStyle.Italic,
            fontFamily = tigrinyaFontFamily,
            color = Color.Black,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Transparent.copy(0.3f))
                .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
                .padding(vertical = 10.dp, horizontal = 60.dp)
        )
    }
}

@Composable
private fun RowScope.EmptyDateColumn(message: String) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxHeight()
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Transparent.copy(0.25f))
            .padding(6.dp)
    ) {
        Text(
            text = message,
            fontSize = 19.sp,
            fontStyle = FontStyle.Italic,
            fontFamily = tigrinyaFontFamily,
            color = Color.Black
        )
    }
}

@Composable
private fun RowScope.DateSelectorColumn(
    headerLabel: String,
    items: List<Int>,
    onSelectedItem: Int?,
    onItemClick: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Transparent.copy(0.25f))
            .padding(6.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.65f))
                .padding(1.dp)
        ) {
            Text(
                text = headerLabel,
                fontSize = 15.sp,
                fontStyle = FontStyle.Italic,
                fontFamily = tigrinyaFontFamily,
                fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.Gabya_Card_Title_background2).copy(0.7f)
            )
        }

        Spacer(modifier = Modifier.padding(1.dp))

        LazyColumn {
            items(items, key = { item -> item }) { item ->
                val isSelected = item == onSelectedItem
                val date = if(headerLabel == stringResource(id = R.string.months)) longMonths(Month(item)) else item.toString()
                DateCard(
                    date = date,
                    isSelected = isSelected,
                    onClickAction = { onItemClick(item) }
                )
            }
        }
    }
}

@Composable
private fun RowScope.DateContainer(
    titleName: String,
    titleDate: String,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    val cardColor = if (isSelected) {
        listOf(
            colorResource(id = R.color.Deal_addFarmer_button_border),
            colorResource(id = R.color.Deal_addFarmer_button_border),
        )
    } else {
        listOf(
            colorResource(id = R.color.Add_Loan_Date_Picker_background),
            colorResource(id = R.color.Add_Loan_Date_Picker_background1)
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(horizontal = 2.dp)
            .clickable(onClick = onClick)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, Color.Black)
            .background(brush = Brush.horizontalGradient(cardColor))
            .padding(4.dp)
    ) {
        Text(
            text = titleName,
            fontFamily = tigrinyaFontFamily,
            fontSize = 22.sp,
            color = if (isSelected) colorResource(id = R.color.Gabya_Card_Title_background2).copy(0.85f)
             else colorResource(id = R.color.Detail_Loan_Table_cell_text1),
            modifier = Modifier.padding(2.dp)
        )

        Text(
            text = titleDate,
            fontSize = 17.sp,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontStyle = FontStyle.Italic,
            color = if (isSelected) colorResource(id = R.color.Gabya_Card_Title_background2).copy(0.65f)
             else colorResource(id = R.color.Detail_Loan_Table_cell_text1),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(2.dp)
        )
    }
}



@Composable
private fun SearchDialog(
    selectedCategory: FilterCategory?,
    onCategorySelected: (FilterCategory) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(id = R.string.select_category),
                fontSize = 18.sp,
                fontFamily = tigrinyaFontFamily,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())) {
                FilterCategory.entries.forEach { category ->
                    val isSelected = category == selectedCategory

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onCategorySelected(category) }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = category.localizedName(),
                            fontSize = 16.sp,
                            fontFamily = tigrinyaFontFamily,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(id = R.string.done),
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = tigrinyaFontFamily
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(id = R.string.cancel),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, // or use error if you prefer stronger contrast
                    fontFamily = tigrinyaFontFamily
                )
            }
        }
    )
}

@Composable
fun FilterCategory.localizedName(): String {
    return when (this) {
        FilterCategory.GENERAL_TRANSPORTED -> stringResource(R.string.general_transported)
        FilterCategory.SELLS -> stringResource(R.string.sells)
        FilterCategory.FARMER_PAYMENT -> stringResource(R.string.farmer_payment)
        FilterCategory.PROFIT -> stringResource(R.string.profit)
        FilterCategory.FACTUR -> stringResource(R.string.factur)
        FilterCategory.EXPENSE -> stringResource(R.string.expenses)
        FilterCategory.FARMER_EXPENSE -> stringResource(R.string.farmer_expenses)
    }
}

@Composable
private fun Modifier.customModifier(): Modifier {
    return this
        .padding(top = 4.dp, bottom = 4.dp)
        .fillMaxHeight()
        .clip(RoundedCornerShape(8.dp))
        .background(
            brush = Brush.horizontalGradient(
                listOf(
                    colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.4f),
                    colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.5f)
                )
            )
        )
        .padding(10.dp)
}
