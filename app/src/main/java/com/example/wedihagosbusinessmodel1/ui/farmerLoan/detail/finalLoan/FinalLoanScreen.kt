package com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.finalLoan

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.ImportantObjects.HALF_PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNPAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomBasicTextFields
import com.example.wedihagosbusinessmodel1.components.CustomDatePicker
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.TableCellContainer
import com.example.wedihagosbusinessmodel1.components.TableHeaderCell
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.charts.LoanProgressDonut
import com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator.FarmerLoanPdfDocument
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.FinalLoanSubmission
import com.example.wedihagosbusinessmodel1.data.entities.relation.FarmerWithLoan
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.DateField
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.DetailLoanTabViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.detailLoan.FarmerTopText
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.finalLoan.finalLoanSignatureCanvas.FinalLoanCaptureSignature
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

@Composable
fun FinalLoanScreen(
    farmerId: Int,
    detailLoanViewModel: DetailLoanTabViewModel,
    promptManager: BiometricPromptManager
) {

    LaunchedEffect(farmerId) {
        detailLoanViewModel.setCurrentFarmerId(farmerId)
        detailLoanViewModel.ensureFinalLoanSubmissionExists(farmerId)
    }
    val farmerWithLoansById by detailLoanViewModel.farmerWithLoans.collectAsStateWithLifecycle()
    val farmerWithLoans = farmerWithLoansById ?: return

    val submissionById by detailLoanViewModel.finalLoanSubmissionByFarmerId.collectAsStateWithLifecycle()
    val submission = submissionById ?: return

    LaunchedEffect(farmerWithLoans.farmer) {
        detailLoanViewModel.setAddressAndFarmerName(farmerWithLoans.farmer.address, farmerWithLoans.farmer.farmerName)
    }

    val groupedUnPaidAndHalfPaidFacturs by detailLoanViewModel.groupedUnPaidAndHalfPaidFacturs.collectAsStateWithLifecycle()

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .animateContentSize()
            .padding(10.dp)
    ) {
        item {
            HeaderSection(
                farmerWithLoans = farmerWithLoans,
                groupedUnPaidAndHalfPaidFacturs = groupedUnPaidAndHalfPaidFacturs,
                submission = submission,
                promptManager = promptManager,
                onClearClicked = {
                    //delete all loans and mark all facturs as payment closed
                    detailLoanViewModel.deleteLoansAndUpdateFactursForFarmer(
                        farmerWithLoans.farmer.address,
                        farmerWithLoans.farmer.farmerName,
                        farmerId
                    )

                    //clear final loan submissions
                    detailLoanViewModel.updateAllFinalLoanSubmission(submission)
                }
            )
        }

        item {
            if (farmerWithLoans.loans.isEmpty()) {
                EmptyItems1(message = stringResource(id = R.string.empty_loan_record_list))
            } else {
                val headerLoanTableTitlesWithWeight =
                    listOf(
                        Pair(stringResource(id = R.string.date_header), 1.5f),
                        Pair(stringResource(id = R.string.taker_name_header), 2f),
                        Pair(stringResource(id = R.string.type_header), 1.5f),
                        Pair(stringResource(id = R.string.quantity_header), 1f),
                        Pair(stringResource(id = R.string.price_header), 1.5f),
                        Pair(stringResource(id = R.string.total_header), 2f),
                        Pair(stringResource(id = R.string.giver_name_header), 1.5f)
                    )

                FinalLoanTable(
                    loans = farmerWithLoans.loans,
                    headerTableTitlesWithWeight = headerLoanTableTitlesWithWeight,
                    isSelected = { detailLoanViewModel.isSelected(it) }
                )
            }

            Spacer(modifier = Modifier.padding(10.dp))
        }

        item {
            if (groupedUnPaidAndHalfPaidFacturs.isEmpty()) {
                EmptyItems1(message = stringResource(id = R.string.empty_factur_record_list))
            } else {

                val headerUnPaidFactureTableTitlesWithWeight = listOf(
                        Pair(stringResource(id = R.string.date_header), 2f),
                        Pair(stringResource(id = R.string.shared_farmer_name_header), 2.5f),
                        Pair(stringResource(id = R.string.farmer_name_header), 2f),
                        Pair(stringResource(id = R.string.product_header), 1.5f),
                        Pair(stringResource(id = R.string.quantity_header), 1.3f),
                        Pair(stringResource(id = R.string.total_header), 2f),
                        Pair(stringResource(id = R.string.status_header), 2f)
                    )

                UnpaidFarmerFacturTable(
                    groupedFacturs = groupedUnPaidAndHalfPaidFacturs,
                    headerTableTitlesWithWeight = headerUnPaidFactureTableTitlesWithWeight
                )
            }
            Spacer(modifier = Modifier.padding(10.dp))
        }

        item {

            val unPaidFacturs = remember(groupedUnPaidAndHalfPaidFacturs) {  groupedUnPaidAndHalfPaidFacturs.filter { it.status == UNPAID }.sumOf { it.total } }
            val halfPaidFacturs = remember(groupedUnPaidAndHalfPaidFacturs) { groupedUnPaidAndHalfPaidFacturs.filter { it.status == HALF_PAID }.sumOf { it.total } }

            val sumOfTotalLoan = remember(farmerWithLoans) {  farmerWithLoans.loans.sumOf { it.total } }
            val sumOfTotalUnPaidFacturs = unPaidFacturs + halfPaidFacturs/2

            val headerBalanceTitlesWithWeight = listOf(
                Pair(stringResource(id = R.string.total_unpaid_factur), 1f),
                Pair(stringResource(id = R.string.total_loan), 1f),
                Pair(stringResource(id = R.string.total_balance), 1f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(0.3f))
                    .background(colorResource(id = R.color.Final_Loan_Total_Balance_Header_text))
            ) {
                headerBalanceTitlesWithWeight.forEach { (title, weight) ->
                    TableHeaderCell(title = title, weight = weight)
                }
            }

            Row {
                TableCellContainer(sumOfTotalUnPaidFacturs.toFormattedString(), 1f)
                TableCellContainer(sumOfTotalLoan.toFormattedString(), 1f)
                TableCellContainer((sumOfTotalUnPaidFacturs - sumOfTotalLoan).toFormattedString(), 1f)
            }

            Spacer(modifier = Modifier.padding(20.dp))

            LoanProgressDonut(
                donutSize = 200.dp,
                strokeWidth = 60f,
                totalLoan = sumOfTotalLoan,
                amountPaid = sumOfTotalUnPaidFacturs
            )

            Spacer(modifier = Modifier.padding(20.dp))
        }

        item {
            SignatureSection(
                submission = submission,
                detailLoanViewModel = detailLoanViewModel
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeaderSection(
    farmerWithLoans: FarmerWithLoan,
    groupedUnPaidAndHalfPaidFacturs: List<GroupedLoanFactur>,
    submission: FinalLoanSubmission,
    promptManager: BiometricPromptManager,
    onClearClicked: () -> Unit = {}
) {

    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val pdfDocumentGenerator = remember(ctx) { FarmerLoanPdfDocument(ctx) }
    val isRenderingPdf = remember { mutableStateOf(false) }

    var isDeleteVisible by remember { mutableStateOf(false) }
    var showDialogDelete by remember { mutableStateOf(false) }

    if (showDialogDelete) {
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_final_loan_settlement_message),
            onDismiss = { showDialogDelete = false },
            onConfirm = {
                onClearClicked()
                showDialogDelete = false
                isDeleteVisible = false
            }
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(id = R.string.farmer_name, farmerWithLoans.farmer.farmerName),
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = tigrinyaFontFamily,
            textDecoration = TextDecoration.Underline,
            color = colorResource(id = R.color.Deal_card_content).copy(0.8f),
            modifier = Modifier
                .weight(1f)
                .wrapContentWidth(Alignment.CenterHorizontally)
                .combinedClickable(
                    onClick = { if (isDeleteVisible) isDeleteVisible = false },
                    onLongClick = {
                        requireBiometricAuth(
                            promptManager = promptManager,
                            onUnlock = { isDeleteVisible = !isDeleteVisible })
                    }
                )
        )

        if (isDeleteVisible) {
            IconButton(onClick = { showDialogDelete = true }) {
                Icon(
                    imageVector = Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    tint = colorResource(id = R.color.Add_Sells_Status_TextField_background)
                )
            }
        }

        IconButton(onClick = {
            scope.launch {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    if (!Environment.isExternalStorageManager()) {
                        val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                        intent.data = Uri.fromParts("package", ctx.packageName, null)
                        ctx.startActivity(intent)
                        return@launch
                    }
                }

                // save to custom directory (requires WRITE_EXTERNAL_STORAGE permission)
                val customDir = File(Environment.getExternalStorageDirectory(), "WediHagos214L")

                isRenderingPdf.value = true

                try {
                    withContext(Dispatchers.IO) {
                        pdfDocumentGenerator.generateFarmerLoanPdf(
                            farmerWithLoans,
                            groupedUnPaidAndHalfPaidFacturs,
                            submission,
                            customDir.toString()
                        )
                    }
                } catch (t: Throwable){
                    Toast.makeText(ctx, "Failed to generate pdf", Toast.LENGTH_SHORT).show()
                } finally {
                    isRenderingPdf.value = false
                }
            }
        }) {
            if (!isRenderingPdf.value) {
                Icon(
                    imageVector = Icons.Rounded.Print,
                    contentDescription = null
                )
            } else {
                CircularProgressIndicator(
                    color = colorResource(id = R.color.Add_Loan_Date_Picker_Date),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }

    val contactLabel = farmerWithLoans.farmer.contact.ifEmpty { stringResource(id = R.string.not_found) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(16.dp)
    ) {
        FarmerTopText(text = stringResource(id = R.string.address, farmerWithLoans.farmer.address), textAlign = TextAlign.Start)
        FarmerTopText(text = stringResource(id = R.string.contact, contactLabel))
        FarmerTopText(text = stringResource(R.string.date_created, farmerWithLoans.farmer.dateCreated.toShortDateString()), textAlign = TextAlign.End)
    }
}


@Composable
private fun SignatureSection (
    submission: FinalLoanSubmission,
    detailLoanViewModel: DetailLoanTabViewModel
) {

    CustomDatePicker(
        showDatePicker = detailLoanViewModel.showDatePicker,
        onDoneClick = {
            if (detailLoanViewModel.openDateFor == DateField.Investor) {
                detailLoanViewModel.updateInvestorDate(submission, it)
            } else {
                detailLoanViewModel.updateFarmerDate(submission, it)
            }
            detailLoanViewModel.openDateFor = null
            detailLoanViewModel.showDatePicker = false
        },
        onDismiss = {
            detailLoanViewModel.openDateFor = null
            detailLoanViewModel.showDatePicker = false
        }
    )

    FinalLoanDescriptionBox(
        value = submission.description,
        onValueChanged = { detailLoanViewModel.updateDescription(submission, it) }
    )
    Spacer(modifier = Modifier.padding(20.dp))

    Row {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {

            val investorDate = if (submission.investorDate != null) submission.investorDate.toShortDateString() else ""

            DateBasicTextFields(
                value = investorDate,
                onValueChanged = {
                    val parseDate = runCatching { LocalDate.parse(it) }.getOrNull()
                    detailLoanViewModel.updateInvestorDate(submission, parseDate)
                },
                onDateIconClicked = {
                    detailLoanViewModel.showDatePicker = true
                    detailLoanViewModel.openDateFor = DateField.Investor
                }
            )

            CustomText(title = stringResource(id = R.string.date_header), fontSize = 18.sp, color = colorResource(id = R.color.Deal_card_content).copy(0.8f))

            Spacer(modifier = Modifier.padding(16.dp))

            CustomBasicTextFields(
                value = submission.investorName,
                onValueChanged = { detailLoanViewModel.updateInvestorName(submission, it) }
            )
            CustomText(
                title = stringResource(id = R.string.investor_name_submission),
                fontSize = 18.sp,
                color = colorResource(id = R.color.Deal_card_content).copy(0.8f)
            )

            Spacer(modifier = Modifier.padding(16.dp))

            FinalLoanCaptureSignature(
                finalLoanSubmission = submission,
                isInvestor = true,
                detailLoanTabViewModel = detailLoanViewModel
            )
        }

        Spacer(modifier = Modifier.weight(0.7f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f),
        ) {

            val farmerDate = if (submission.farmerDate != null) submission.farmerDate.toShortDateString() else ""

            DateBasicTextFields(
                value = farmerDate,
                onValueChanged = {
                    val parseDate = runCatching { LocalDate.parse(it) }.getOrNull()
                    detailLoanViewModel.updateFarmerDate(submission, parseDate)
                },
                onDateIconClicked = {
                    detailLoanViewModel.showDatePicker = true
                    detailLoanViewModel.openDateFor = DateField.Farmer
                }
            )
            CustomText(
                title = stringResource(id = R.string.date_header),
                fontSize = 18.sp,
                color = colorResource(id = R.color.Deal_card_content).copy(0.8f)
            )

            Spacer(modifier = Modifier.padding(16.dp))

            CustomBasicTextFields(
                value = submission.farmerName,
                onValueChanged = { detailLoanViewModel.updateFarmerName(submission, it) }
            )
            CustomText(title = stringResource(id = R.string.farmer_name_submission), fontSize = 18.sp,color = colorResource(id = R.color.Deal_card_content).copy(0.8f))

            Spacer(modifier = Modifier.padding(16.dp))

            FinalLoanCaptureSignature(
                finalLoanSubmission = submission,
                isInvestor = false,
                detailLoanTabViewModel = detailLoanViewModel
            )
        }
    }
}


@Composable
private fun FinalLoanDescriptionBox(
    value: String,
    onValueChanged: (String) -> Unit
) {

    val textFieldValueState = remember {
        mutableStateOf(
            TextFieldValue(
                text = value,
                selection = TextRange(value.length, value.length)
            )
        )
    }

    // Keep TextFieldValue in sync with external value
    LaunchedEffect(value) {
        if (textFieldValueState.value.text != value) {
            textFieldValueState.value = TextFieldValue(
                text = value,
                selection = TextRange(value.length, value.length)
            )
        }
    }

    BasicTextField(
        value = textFieldValueState.value, // Use TextFieldValue here
        onValueChange = { newValue ->
            textFieldValueState.value = newValue // Update TextFieldValue

            // Only call onValueChanged when the text actually changes
            onValueChanged(newValue.text)
        },
        textStyle = TextStyle.Default.copy(
            fontSize = 18.sp,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.Normal
        ),
        modifier = Modifier.clip(RoundedCornerShape(10.dp)),
        maxLines = 4,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colorResource(id = R.color.Final_Loan_Description_background_text).copy(0.4f))
                    .padding(16.dp),
            ) {
                if (textFieldValueState.value.text.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.box_placeholder_final_loan),
                        fontSize = 18.sp,
                        fontFamily = tigrinyaFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontStyle = FontStyle.Italic,
                        color = colorResource(id = R.color.Gabya_background).copy(0.8f)
                    )
                }
                innerTextField()
            }
        }
    )

}


@Composable
private fun DateBasicTextFields(
    value: String,
    onValueChanged: (String) -> Unit,
    onDateIconClicked: () -> Unit = {},
    fontSize: TextUnit = 20.sp,
    fontFamily: FontFamily = tigrinyaFontFamily,
    fontWeight: FontWeight = FontWeight.Normal,
    imeAction: ImeAction = ImeAction.Next
) {

    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter // Align content to the bottom center
    ) {
        Column(
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Wrap BasicTextField and Icon in a Row
            Row( verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChanged,
                    singleLine = true,
                    readOnly = true,
                    modifier = Modifier
                        .weight(1f) // Take up remaining space
                        .padding(horizontal = 10.dp)
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                        },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = imeAction
                    ),
                    textStyle = TextStyle.Default.copy(
                        fontSize = fontSize,
                        fontFamily = fontFamily,
                        fontWeight = fontWeight,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                    decorationBox = { innerTextField ->
                        innerTextField() // Display the inner text field
                    }
                )

                if (isFocused && value.isNotBlank()) {
                    IconButton(
                        onClick = { onValueChanged("") },
                        modifier = Modifier
                            .size(20.dp),
                        colors = IconButtonColors(
                            contentColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(
                                0.5f
                            ),
                            containerColor = Color.Transparent,
                            disabledContentColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent
                        )
                    ) {
                        Icon(imageVector = Icons.Filled.Cancel, contentDescription = null)
                    }
                }

                Spacer(modifier = Modifier.padding(4.dp))

                Icon(
                    imageVector = Icons.Filled.DateRange,
                    contentDescription = "Date Picker",
                    tint = colorResource(id = R.color.Gabya_background).copy(0.7f),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clickable { onDateIconClicked() }
                )
            }
            // Underline
            Box(
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(if (isFocused) Color.Red else Color.Gray) // Color of the underline
            )
        }
    }
}