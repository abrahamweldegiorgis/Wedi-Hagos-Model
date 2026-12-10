package com.example.wedihagosbusinessmodel1.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinLocalDate
import network.chaintech.kmp_date_time_picker.ui.datepicker.WheelDatePickerView
import network.chaintech.kmp_date_time_picker.utils.DateTimePickerView
import network.chaintech.kmp_date_time_picker.utils.WheelPickerDefaults
import java.time.LocalDate

@Composable
fun  CustomDatePicker(
    showDatePicker: Boolean,
    startDate: LocalDate = LocalDate.now(),
    onDoneClick: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {

    val screenSize = rememberWindowInfo()
    val ratioFraction = if (screenSize.screenWidthInfo is WindowInfo.WindowType.Compact) 1f else 0.75f

    WheelDatePickerView(
        showDatePicker = showDatePicker,
        startDate = startDate.toKotlinLocalDate(),
        height = 230.dp,
        modifier = Modifier
            .fillMaxWidth(ratioFraction)
            .padding(top = 10.dp),
        dateTimePickerView = DateTimePickerView.DIALOG_VIEW,
        rowCount = 5,
        title = stringResource(id = R.string.select_date),
        doneLabel = stringResource(id = R.string.done),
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
        yearsRange = 1920..LocalDate.now().plusYears(10).year,
        onDoneClick = { onDoneClick(it.toJavaLocalDate()) },
        onDismiss = onDismiss
    )
}