package com.example.wedihagosbusinessmodel1.ui.dailySells.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.latePaidCustmers.LatePaidCustomerScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.latePaidCustmers.LatePaidCustomersViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.TodayReportScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.TodayReportViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.unPaidCustmers.UnpaidCustomerScreen
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.unPaidCustmers.UnpaidCustomersViewModel
import java.time.LocalDate

@Composable
fun ReportTabScreen(
    date: LocalDate,
    unpaidCustomersViewModel: UnpaidCustomersViewModel,
    latePaidCustomersViewModel: LatePaidCustomersViewModel,
    todayReportViewModel: TodayReportViewModel
) {
    val tabTitles = listOf(
        stringResource(id = R.string.unpaid_customers),
        stringResource(id = R.string.late_paid_customers),
        stringResource(id = R.string.today_report)
    )

    Column {
        TabRow(
            selectedTabIndex = unpaidCustomersViewModel.selectedTabIndex,
            containerColor = colorResource(id = R.color.white),
            contentColor = colorResource(id = R.color.Detail_Loan_Tab_background),
            modifier = Modifier.padding(end = 10.dp),
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[unpaidCustomersViewModel.selectedTabIndex])
                        .height(2.dp),
                    color = colorResource(id = R.color.Detail_Loan_Tab_background) // effectively hide
                )
            },
            divider = {
                val base = colorResource(id = R.color.Detail_Loan_Tab_background)
                HorizontalDivider(
                    thickness = 1.dp,
                    color = base.copy(alpha = 0.12f)
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = unpaidCustomersViewModel.selectedTabIndex == index,
                    onClick = { unpaidCustomersViewModel.selectedTabIndex = index },
                    text = { CustomText(title = title, fontSize = 18.sp) },
                    selectedContentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                    unselectedContentColor = colorResource(id = R.color.Detail_Loan_Tab_background),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(40.dp))
                        .background(
                            if (unpaidCustomersViewModel.selectedTabIndex == index) colorResource(id = R.color.Detail_Loan_Tab_background).copy(0.9f)
                            else colorResource(id = R.color.white)
                        )
                )
            }
        }
        when (unpaidCustomersViewModel.selectedTabIndex) {
            0 -> UnpaidCustomerScreen(date = date, unpaidCustomersViewModel = unpaidCustomersViewModel)
            1 -> LatePaidCustomerScreen(date = date, latePaidCustomersViewModel = latePaidCustomersViewModel)
            2 -> TodayReportScreen(date = date, todayReportViewModel = todayReportViewModel)
        }
    }
}
