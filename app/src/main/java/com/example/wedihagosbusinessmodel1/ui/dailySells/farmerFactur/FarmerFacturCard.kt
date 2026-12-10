package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.wedihagosbusinessmodel1.ImportantObjects.IN_PROGRESS
import com.example.wedihagosbusinessmodel1.ImportantObjects.statusBackgroundColor
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun FarmerFacturCard(
    code: String,
    farmerPayments: List<FarmerPayment>,
    allFarmerPayments: List<FarmerPayment>
) {
    val farmerPayment = farmerPayments.first()
    val statusSet = remember(allFarmerPayments) { allFarmerPayments.map { it.status }.toSet() }

    val windowInfo = rememberWindowInfo()
    val bgr = colorResource(id = R.color.Add_Loan_Date_Picker_background)

    Box(
        modifier = Modifier
            .then(
                if (windowInfo.screenWidthInfo is WindowInfo.WindowType.Expanded)
                    Modifier
                        .padding(bottom = 8.dp, end = 8.dp)
                        .fillMaxWidth(0.5f)
                else Modifier
                    .padding(bottom = 8.dp)
                    .fillMaxWidth()
            )
            .border(1.dp, bgr, RoundedCornerShape(10.dp))
            .clip(shape = RoundedCornerShape(10.dp))
    ) {

        Card(
            onClick = {},
            modifier = Modifier.padding(6.dp),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(contentColor = bgr),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgr.copy(0.15f).compositeOver(colorResource(id = R.color.white)))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.wedi_hagos),
                    fontSize = 26.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.SemiBold
                )

                 // More than one unique status = inconsistency
                 AnimatedVisibility(statusSet.size > 1) {
                    BlinkingIcon(allFarmerPayments)
                 }

                Column(horizontalAlignment = Alignment.End) {
                    CustomText(stringResource(id = R.string.date,farmerPayment.date.toShortDateString()),16.sp)
                    CustomText(stringResource(id = R.string.product,farmerPayment.product),16.sp)
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgr.copy(0.27f).compositeOver(colorResource(id = R.color.Add_Sells_Total_Amout_background)))
                    .padding(start = 12.dp, end = 12.dp, top = 6.dp)
            ) {
                Column {
                    FacturText(title = stringResource(id = R.string.shared_farmer_name ,farmerPayment.sharedFarmerName))
                    FacturText(title = stringResource(id = R.string.farmer_name ,farmerPayment.farmerName))
                }
                Column(horizontalAlignment = Alignment.End) {
                    FacturText(title = stringResource(id = R.string.code ,code),fontSize = 16.sp,color = colorResource(id = R.color.Add_Loan_Date_Picker_Date))
                    FacturText(title = stringResource(id = R.string.address ,farmerPayment.address), fontSize = 16.sp, color = colorResource(id = R.color.purple_200))
                }
            }

            val headerTableTitlesWithWeight = listOf(
                    Pair( stringResource(id = R.string.quantity_header), 1f),
                    Pair(stringResource(id = R.string.farmer_kg_header), 1.3f),
                    Pair(stringResource(id = R.string.farmer_sells_header), 1.3f),
                    Pair(stringResource(id = R.string.total_header), 1.5f)
            )

            FarmerFacturTable(
                farmerPayments = farmerPayments,
                headerTableTitlesWithWeight = headerTableTitlesWithWeight
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgr.copy(0.15f).compositeOver(colorResource(id = R.color.white)))
                    .padding(vertical = 14.dp, horizontal = 12.dp),
            ) {
                FacturText(
                    title = stringResource(id = R.string.farmer_payment_status,farmerPayment.status),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(id = R.color.Gabya_background).copy(0.9f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(farmerPayment.status.statusBackgroundColor())
                        .padding(vertical = 10.dp, horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
fun BlinkingIcon(allFarmerPayments: List<FarmerPayment>) {

    var showDialog by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "")

    val farmerPayment = allFarmerPayments.firstOrNull()

    if (farmerPayment != null) {
        // Animate the alpha based on visibility state
        val alpha by transition.animateFloat(
            initialValue = 0f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(animation = tween(1000), repeatMode = RepeatMode.Reverse),
            label = ""
        )

        IconButton(onClick = { showDialog = true }) {
            Icon(
                imageVector = Icons.Default.Warning,
                tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                contentDescription = null,
                modifier = Modifier.alpha(alpha) // Apply alpha animation
            )
        }

        if (showDialog) {
            Dialog(
                onDismissRequest = { showDialog = false },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
                content = {
                    LazyColumn(
                        modifier = Modifier
                            .padding(vertical = 12.dp, horizontal = 40.dp)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(20.dp))
                            .padding(top = 5.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
                    ) {
                        item {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FacturText(
                                    title = stringResource(id = R.string.factur_warning,farmerPayment.sharedFarmerName.uppercase()),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = TextDecoration.Underline,
                                    color = colorResource(id = R.color.Detail_Deal_card_background)
                                )
                                IconButton(onClick = { showDialog = false }) {
                                    Icon(
                                        imageVector = Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.7f))
                                }
                            }
                            val pendingPayments = remember(allFarmerPayments) {  allFarmerPayments.filter { it.status == IN_PROGRESS } }
                            val numberOfPendingPayments = pendingPayments.size

                            Column(
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colorResource(id = R.color.Address_Farmer_card_border).copy(0.35f))
                                    .padding(10.dp)
                            ) {
                                FacturText(
                                    title = stringResource(id = R.string.warning_content,farmerPayment.sharedFarmerName,numberOfPendingPayments),
                                    color = Color.Unspecified
                                )
                                Spacer(modifier = Modifier.heightIn(10.dp))

                                val headerTableTitlesWithWeight = listOf(
                                        Pair(stringResource(id = R.string.code_header), 1f),
                                        Pair(stringResource(id = R.string.shared_farmer_name_header), 2f),
                                        Pair(stringResource(id = R.string.farmer_name_header), 2f),
                                        Pair(stringResource(id = R.string.quantity_header), 1f),
                                        Pair(stringResource(id = R.string.pure_kg_header), 1.3f),
                                        Pair(stringResource(id = R.string.farmer_kg_header), 1.3f),
                                        Pair(stringResource(id = R.string.price_header), 1.3f),
                                        Pair(stringResource(id = R.string.farmer_sells_header), 1.3f),
                                        Pair(stringResource(id = R.string.product_transport_header), 1.3f),
                                        Pair(stringResource(id = R.string.total_header), 1.8f),
                                        Pair(stringResource(id = R.string.status_header), 1.7f)
                                    )

                                WarningTable(
                                    farmerPayments = allFarmerPayments,
                                    headerTableTitlesWithWeight = headerTableTitlesWithWeight
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun FacturText(
    title: String,
    fontSize: TextUnit = 18.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = colorResource(id = R.color.white).copy(0.95f),
    textDecoration: TextDecoration = TextDecoration.None,
    modifier: Modifier = Modifier
) {
    Text(
        text = title ,
        fontSize = fontSize,
        fontFamily = tigrinyaFontFamily,
        fontStyle = FontStyle.Italic,
        fontWeight = fontWeight,
        color = color,
        textDecoration = textDecoration,
        modifier = modifier
    )
}
