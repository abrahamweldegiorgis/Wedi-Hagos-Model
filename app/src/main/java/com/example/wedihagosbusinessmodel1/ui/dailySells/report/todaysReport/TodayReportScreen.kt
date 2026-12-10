package com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.ImportantObjects.EXCESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.LOSS
import com.example.wedihagosbusinessmodel1.ImportantObjects.LOSS_EXCESS_LIST
import com.example.wedihagosbusinessmodel1.ImportantObjects.ZERO_VARIANCE
import com.example.wedihagosbusinessmodel1.ImportantObjects.roundTo2Decimals
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomBasicTextFields
import com.example.wedihagosbusinessmodel1.components.CustomOutlinedTextFieldP
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.ExposedDropdownOutlinedTf
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Report
import com.example.wedihagosbusinessmodel1.ui.dailySells.report.todaysReport.reportSignatureCanvas.ReportCaptureSignature
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodayReportScreen(
    date: LocalDate,
    todayReportViewModel: TodayReportViewModel
) {

    LaunchedEffect(date) {
        todayReportViewModel.setDate(date)
    }

    val reportSummaryState by todayReportViewModel.reportSummaryState.collectAsStateWithLifecycle()
    val getVariancesList by todayReportViewModel.variancesFlow.collectAsStateWithLifecycle()
    val getReportSubmission by todayReportViewModel.reportSubmissionFlow.collectAsStateWithLifecycle()

    val total = reportSummaryState.totals

    var isSelected by remember { mutableStateOf(false) }
    var varianceState by remember { mutableStateOf<Report?>(null) }

    // Effect to insert or delete report submission
    LaunchedEffect(reportSummaryState.isEmpty) {
        if (reportSummaryState.isEmpty) {
            todayReportViewModel.deleteReportSubmissionIfEmptyForCurrentDate()
        } else {
            todayReportViewModel.upsertReportSubmissionForCurrentDate()
        }
    }

    val (icon, tint) = when(todayReportViewModel.currentLossExcessState) {
        LOSS -> Icons.AutoMirrored.Rounded.TrendingDown to Color.Red.copy(0.6f)
        EXCESS -> Icons.AutoMirrored.Rounded.TrendingUp to Color.Green.copy(0.7f)
        else -> Icons.Rounded.HorizontalRule to Color.Transparent
    }

    var showDialog by rememberSaveable { mutableStateOf(false) }

    if (showDialog) {
        Dialog(
            onDismissRequest = { showDialog = false },
            content = {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(
                            1.dp,
                            colorResource(id = R.color.Deal_addFarmer_box_border),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(top = 5.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(id = R.string.loss_or_excess_details),
                            textDecoration = TextDecoration.Underline,
                            fontSize = 22.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontStyle = FontStyle.Italic,
                            color = colorResource(id = R.color.Detail_Deal_card_background)
                        )

                        IconButton(
                            onClick = {
                                showDialog = false
                                todayReportViewModel.reset()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.7f)
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        ExposedDropdownOutlinedTf(
                            value = todayReportViewModel.currentLossExcessState,
                            onValueChanged = { todayReportViewModel.currentLossExcessState = it },
                            list = LOSS_EXCESS_LIST,
                            placeholder = stringResource(id = R.string.loss_or_excess),
                            leadingIcon = icon,
                            containerColor = tint
                        )

                        Spacer(modifier = Modifier.padding(4.dp))

                        CustomOutlinedTextFieldP(
                            placeholder = stringResource(id = R.string.loss_or_excess_amount,todayReportViewModel.currentLossExcessState),
                            value = todayReportViewModel.amountState,
                            onValueChanged = { todayReportViewModel.amountState = it },
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                            icon = Icons.Filled.MonetizationOn
                        )

                        Spacer(modifier = Modifier.padding(8.dp))

                        val amount = todayReportViewModel.amountState.toDoubleOrNull() ?: 0.0

                        Button(
                            onClick = {
                                todayReportViewModel.insertVariances(
                                    Report(
                                        date = date,
                                        variance = todayReportViewModel.currentLossExcessState,
                                        amount = amount.roundTo2Decimals()
                                    )
                                )

                                todayReportViewModel.reset()
                                showDialog = false
                            },
                            enabled = todayReportViewModel.currentLossExcessState.isNotEmpty() && amount > 0,
                            border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_background)),
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.save),
                                fontSize = 18.sp,
                                fontFamily = tigrinyaFontFamily,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        )
    }

    var showDialogDelete by rememberSaveable { mutableStateOf(false) }

    if (showDialogDelete) {
        CustomAlertDialog(
            content =  stringResource(id = R.string.delete_content_variance),
            onDismiss = { showDialogDelete = false },
            onConfirm = {
                varianceState?.let { variance -> todayReportViewModel.deleteVariances(variance) }
                isSelected = false
                showDialogDelete = false
            }
        )
    }

    CompositionLocalProvider(LocalContentColor provides Color.Black) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp, end = 8.dp)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        if (reportSummaryState.isEmpty) {
            EmptyItems1(message = stringResource(id = R.string.empty_today_report_list))
        } else {

            ReportCardContainer(
                title = "${stringResource(id = R.string.total_sells)} (${total.totalGabyas} ${stringResource(id = R.string.gabya)})",
                amount = total.totalSells
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                ReportCardContainer(
                    title = stringResource(id = R.string.total_factur),
                    amount = total.totalFarmerPayment,
                    modifier = Modifier.weight(1f)
                )
                ReportCardContainer(
                    title = stringResource(id = R.string.total_income),
                    amount = total.totalSells - total.totalFarmerPayment,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                ReportCardContainer(
                    title = stringResource(id = R.string.paid_factur),
                    amount = total.totalPaidFarmerPayment,
                    modifier = Modifier.weight(1f)
                )
                ReportCardContainer(
                    title = stringResource(id = R.string.kg_commission, ""),
                    amount = total.totalKgCommission,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                ReportCardContainer(
                    title = stringResource(id = R.string.half_paid_factur),
                    amount = total.totalHalfPaidFarmerPayment,
                    modifier = Modifier.weight(1f)
                )
                ReportCardContainer(
                    title = stringResource(id = R.string.commission, ""),
                    amount = total.totalSellsCommission,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                ReportCardContainer(
                    title = stringResource(id = R.string.unpaid_factur),
                    amount = total.totalUnPaidFarmerPayment,
                    modifier = Modifier.weight(1f)
                )
                ReportCardContainer(
                    title = stringResource(id = R.string.transportation_cost, ""),
                    amount = total.totalProductTransportCost,
                    modifier = Modifier.weight(1f)
                )
            }

            ReportCardContainer(
                title = stringResource(id = R.string.expenses),
                amount = total.totalExpense,
                showNegativeSymbol = true
            )

            ReportCardContainer(
                title = stringResource(id = R.string.farmer_expenses),
                amount = total.totalFarmerExpense,
                showNegativeSymbol = true
            )

            ReportCardContainer(
                title = stringResource(id = R.string.unpaid_customer_sells),
                amount = total.totalUnPaidCustomerSells,
                showNegativeSymbol = true
            )

            ReportCardContainer(
                title = stringResource(id = R.string.late_payment),
                amount = total.totalLatePayment
            )

            ReportCardContainer(
                title = stringResource(id = R.string.total_balance),
                amount = abs(total.totalBalance),
                showNegativeSymbol = if (total.totalBalance < 0) true else false
            )

            Spacer(modifier = Modifier.padding(10.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .padding(horizontal = 70.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
                    .background(colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.1f))
                    .padding(4.dp)
            ) {
                if (getVariancesList.isEmpty()) {
                    ExcessLossDetailInfo(
                        onExcessLossClick = { showDialog = true },
                        onZeroVarianceClick = { todayReportViewModel.insertVariances(Report(date = date, variance = ZERO_VARIANCE, amount = 0.0)) }
                    )
                } else {
                    getVariancesList.forEach { variance ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .combinedClickable(
                                        onClick = {
                                            if (isSelected) {
                                                isSelected = false
                                                varianceState = null
                                            }
                                        },
                                        onLongClick = {
                                            isSelected = !isSelected
                                            varianceState = variance
                                        }
                                    )
                                    .background(
                                        if (isSelected) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.8f)
                                        else {
                                            when (variance.variance) {
                                                LOSS -> colorResource(id = R.color.Sells_Tab_Row_background).copy(0.5f)
                                                EXCESS -> Color.Green.copy(0.7f)
                                                ZERO_VARIANCE -> Color.Cyan.copy(0.7f)
                                                else -> Color.White
                                            }
                                        }
                                    )
                                    .padding(vertical = 4.dp, horizontal = 46.dp)
                            ) {
                                Text(
                                    text = "${variance.variance} :",
                                    fontFamily = tigrinyaFontFamily,
                                    fontSize = 20.sp
                                )
                                Spacer(modifier = Modifier.padding(16.dp))

                                val symbol = stringResource(id = R.string.currency_us)

                                Text(
                                    text = if (variance.variance == LOSS) "-$symbol  ${variance.amount}" else "$symbol  ${variance.amount}",
                                    fontFamily = tigrinyaFontFamily,
                                    fontSize = 20.sp
                                )
                            }

                            Row {
                                if (isSelected) {
                                    Spacer(modifier = Modifier.padding(horizontal = 20.dp))
                                    IconButton(onClick = { showDialogDelete = true }, Modifier.size(24.dp)) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.padding(6.dp))

            val variance = getVariancesList.firstOrNull { it.variance == LOSS || it.variance == EXCESS }

            if (variance != null) {
                val amount = if (variance.variance == LOSS) -variance.amount else variance.amount

                ReportCardContainer(
                    title = stringResource(id = R.string.total_balance_after_loss_or_excess, variance.variance),
                    amount = abs(total.totalBalance + amount),
                    showNegativeSymbol = if ((total.totalBalance + amount) < 0) true else false,
                    background = if (variance.variance == LOSS) colorResource(id = R.color.Deal_addFarmer_button_background)
                    else colorResource(id = R.color.Address_Farmer_card_border1),
                    textColor = colorResource(id = R.color.Gabya_Card_Title_background2)
                )
            }

            Spacer(modifier = Modifier.padding(30.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                getReportSubmission?.let { reportSubmissionData ->

                    Column(modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            CustomText(title = stringResource(id = R.string.reported_by))
                            CustomBasicTextFields(
                                value = reportSubmissionData.reporterName,
                                onValueChanged = { todayReportViewModel.updateReporterName(reportSubmissionData, it) }
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CustomText(title = stringResource(id = R.string.reporter_signature))
                            ReportCaptureSignature(
                                reportSubmission = reportSubmissionData,
                                isReporter = true,
                                todayReportViewModel = todayReportViewModel
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(0.2f))

                    Column(modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom) {
                            CustomText(title = stringResource(id = R.string.reviewed_by))
                            CustomBasicTextFields(
                                value = reportSubmissionData.reviewerName,
                                onValueChanged = {
                                    todayReportViewModel.updateReviewerName(reportSubmissionData, it)
                                }
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CustomText(title = stringResource(id = R.string.reviewer_signature))
                            ReportCaptureSignature(
                                reportSubmission = reportSubmissionData,
                                isReporter = false,
                                todayReportViewModel = todayReportViewModel
                            )
                        }
                    }
                }
            }
        }
    }}
}

@Composable
fun ExcessLossDetailInfo (
    onExcessLossClick: () -> Unit,
    onZeroVarianceClick: () -> Unit,
) {

    Icon(imageVector = Icons.Default.Warning, contentDescription = null)
    Text(
        text = stringResource(id = R.string.variance_info),
        fontFamily = tigrinyaFontFamily,
        fontSize = 18.sp,
        color = Color.Black.copy(0.8f),
        modifier = Modifier.padding(8.dp)
    )

    Row {
        Button(
            onClick = onExcessLossClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6200EE)
            )
        ) {
            Text(
                text = stringResource(id = R.string.loss_or_excess_add),
                fontFamily = tigrinyaFontFamily,
                fontSize = 16.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.padding(10.dp))

        Button(
            onClick = onZeroVarianceClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
        ) {
            Text(
                text = ZERO_VARIANCE,
                fontFamily = tigrinyaFontFamily,
                fontSize = 16.sp,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ReportCardContainer(
    title: String,
    amount: Double,
    showNegativeSymbol: Boolean = false,
    background: Color = colorResource(id = R.color.Deal_addFarmer_button_border),
    textColor: Color = colorResource(id = R.color.Gabya_Card_Title_background2).copy(0.85f),
    modifier: Modifier = Modifier.fillMaxWidth()
) {

    val symbol = stringResource(id = R.string.currency_us)

    val animatedValue by animateFloatAsState(
        targetValue = amount.toFloat(),
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "amount"
    )

    val displayedAmount = remember(animatedValue, amount) {
        val isFinished = animatedValue == amount.toFloat()
        val showValue = if (isFinished) amount else animatedValue.toInt().toDouble()
        showValue.toFormattedString()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
            .background(background)
            .padding(4.dp)
    ) {
        Text(
            text = title,
            fontFamily = tigrinyaFontFamily,
            fontSize = 22.sp,
            color = textColor,
            modifier = Modifier.padding(2.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(2.dp)
        ) {
            Text(
                text = if (showNegativeSymbol) "-$symbol" else symbol,
                fontSize = 17.sp,
                fontStyle = FontStyle.Italic,
                color = colorResource(id = R.color.Gabya_Card_Title_background2).copy(0.8f)
            )

            Text(
                text = displayedAmount,
                fontFamily = tigrinyaFontFamily,
                fontSize = 20.sp,
                fontStyle = FontStyle.Italic,
                color = colorResource(id = R.color.Gabya_Card_Title_background2).copy(0.8f),
            )
        }
    }
}