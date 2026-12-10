package com.example.wedihagosbusinessmodel1.ui.gabyaManagment

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GabyaCard(
    sell: Sells,
    gabyaViewModel: GabyaViewModel,
    isCompact: Boolean,
    latestRepeatedGabyas: List<Pair<String, LocalDate>>,
) {

    val allGabyasReturned = sell.gabyaNumberAndIsCompleted.all { it.second }
    var showDialog by remember { mutableStateOf(false) }

    val product = ProductColor.fromName(LocalContext.current, sell.product)
    val borderColor = product?.color ?: Color.Gray

    val targetBg = if (allGabyasReturned) Color(0xFF8B0000).copy(0.3f) else Color.Transparent.copy(0.1f)
    val targetText = if (allGabyasReturned) Color.Gray else MaterialTheme.colorScheme.onSurface
    val targetBorderStops = if (allGabyasReturned) arrayOf(0.0f to Color(0xFF8B0000), 1.0f to Color(0xFF8B0000))
    else arrayOf(0.0f to Color.Yellow, 0.9f to Color.Yellow, 1.0f to borderColor)


    val animatedBg by animateColorAsState(targetBg, label = "cardBg")
    val animatedText by animateColorAsState(targetText, label = "cardText")


    Column(
        modifier = Modifier
            .then(
                if (isCompact) {
                    Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                } else {
                    Modifier
                        .fillMaxWidth(0.5f)
                        .padding(6.dp)
                }
            )
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = { showDialog = true })
            .border(
                1.dp,
                Brush.horizontalGradient(colorStops = targetBorderStops),
                RoundedCornerShape(10.dp)
            )
            .background(animatedBg)
            .padding(12.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .border(
                    1.dp,
                    colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.7f),
                    RoundedCornerShape(10.dp)
                )
                .background(
                    if (allGabyasReturned)
                        Color(0xFF8B0000).copy(0.3f)
                    else
                        Color.Transparent.copy(0.3f)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            GabyaText(title = "${stringResource(id = R.string.customer_name_header)}: ${sell.customerName} ",textColor = animatedText)
            GabyaText(title = "${stringResource(id = R.string.sells_date_header)}: ${sell.date.toShortDateString()}",textColor = animatedText)
            GabyaText(title = "${stringResource(id = R.string.thija_gabya_header)}:  $ ${sell.thijaBabya} ",textColor = animatedText)
        }

        Spacer(modifier = Modifier.padding(6.dp))

        FlowRow(
            maxItemsInEachRow = 3,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
//            .padding(horizontal = 10.dp)

        ) {
            sell.gabyaNumberAndIsCompleted.forEach { gabya ->
                val isNotReturned = isMatchedGabyaNumber(latestRepeatedGabyas, gabya.first, sell) && !gabya.second

                GabyaContainer(
                    gabya = gabya,
                    fontFamily = tigrinyaFontFamily,
                    isNotReturned = isNotReturned,
                    allGabyasReturned = allGabyasReturned
                )
            }
        }
    }

    if (showDialog) {
        GabyaDetailsDialog(
            sell = sell,
            gabyaViewModel = gabyaViewModel,
            isCompact = isCompact,
            onDismiss = { showDialog = false }
        )
    }
}

private fun isMatchedGabyaNumber(repeatedGabyasWithDates: List<Pair<String, LocalDate>>, gabyaNumber: String, sell: Sells) : Boolean {
    return if (repeatedGabyasWithDates.any { it.first == gabyaNumber }) {
        Pair(gabyaNumber, sell.date) !in repeatedGabyasWithDates
    } else {
        false
    }
}


@Composable
private fun GabyaContainer(
    gabya: Pair<String, Boolean>,
    fontFamily: FontFamily = FontFamily.Default,
    isNotReturned: Boolean,
    allGabyasReturned: Boolean
) {

    val baseBackground = if (allGabyasReturned) Color(0xFF8B0000).copy(0.3f) else Color.White.copy(alpha = 0.8f).compositeOver(Color.Yellow)
    val textColor = if (gabya.second) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused) else Color.Black
    val highlightTarget = if (isNotReturned) Color.Green else Color.Transparent
    val highlight by animateColorAsState(highlightTarget, label = "chipHighlight")


    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth(0.325f)
            .clip(RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .background(baseBackground)
            .padding(vertical = 1.dp)
    ) {
        Text(
            text = "  ${gabya.first}  ",
            fontSize = 18.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            textDecoration = if (gabya.second) TextDecoration.LineThrough else TextDecoration.None,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .wrapContentWidth(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(Int.MAX_VALUE.dp))
                .background(highlight)
            ,
            overflow = TextOverflow.Ellipsis,
            color = textColor ,
        )

    }
}

@Composable
private fun GabyaText(
    title: String,
    textColor: Color = colorResource(id = R.color.white)
) {
    Text(
        text = title,
        fontSize = 16.sp,
        color = textColor,
        fontStyle = FontStyle.Italic,
        fontFamily = tigrinyaFontFamily
    )
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GabyaDetailsDialog(
    sell: Sells,
    gabyaViewModel: GabyaViewModel,
    isCompact: Boolean,
    onDismiss: () -> Unit,
) {
    // Local states are kept internal to the dialog
    var showConfirmDialog by remember { mutableStateOf(false) }
    var selectedGabya by remember { mutableStateOf<Pair<String, Boolean>?>(null) }


    val gabyaState = remember(sell.sellId, sell.gabyaNumberAndIsCompleted) {
        sell.gabyaNumberAndIsCompleted.toMutableStateList()
    }

    val isUpdatingIds by gabyaViewModel.updatingSellIds.collectAsStateWithLifecycle()
    val isUpdating = isUpdatingIds.contains(sell.sellId)

    var updatingIndex by remember { mutableStateOf<Int?>(null) }

// When the VM finishes (sellId removed from updating set), clear the local flag
    LaunchedEffect(isUpdating) {
        if (!isUpdating) updatingIndex = null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(0.8f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(
                    1.dp,
                    colorResource(id = R.color.Deal_addFarmer_box_border),
                    RoundedCornerShape(20.dp)
                )
                .verticalScroll(rememberScrollState())
                .padding(top = 5.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(id = R.string.gabya_details, sell.customerName),
                    textDecoration = TextDecoration.Underline,
                    fontSize = 22.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontStyle = FontStyle.Italic,
                    color = colorResource(id = R.color.Detail_Deal_card_background)
                )

                Button(onClick = { /* You can add an action here if needed */ }) {
                    Text(
                        text = "${stringResource(id = R.string.thija_gabya_header)}:  ${sell.thijaBabya} ${stringResource(id = R.string.currency_eri)} ",
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic,
                        fontFamily = tigrinyaFontFamily
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = null,
                        tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.7f)
                    )
                }
            }

            FlowRow(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(10.dp)
            ) {
                gabyaState.forEachIndexed { index, gabya ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(2.dp)
                            .then(
                                if (isCompact) Modifier.fillMaxWidth() else Modifier.fillMaxWidth(
                                    0.325f
                                )
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                color = Color.Red.copy(0.1f).compositeOver(Color.Transparent.copy(0.2f)))
                            .clickable(enabled = !isUpdating) {
                                if (!gabya.second) {
                                    // Mark as returned
                                    gabyaState[index] = gabya.first to true
                                    updatingIndex = index
                                    gabyaViewModel.updateSellsGabyNumberList(sell, gabyaState.toList())
                                } else {
                                    // Ask for confirmation to revert to incomplete
                                    selectedGabya = gabya
                                    showConfirmDialog = true
                                }
                            }
                            .padding(10.dp)
                    ) {
                        Text(
                            text = " ${gabya.first} ",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = tigrinyaFontFamily,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                .padding(vertical = 1.dp)
                                .wrapContentWidth(Alignment.CenterHorizontally),
                            overflow = TextOverflow.Ellipsis,
                            color = if (gabya.second) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused) else Color.Black.copy(0.8f),
                            textDecoration = if (gabya.second) TextDecoration.LineThrough else TextDecoration.None
                        )

                        Box(
                            modifier = Modifier
                                .weight(0.3f)
                                .size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val showSpinner = isUpdating && updatingIndex == index

                            AnimatedContent(
                                targetState = showSpinner,
                                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                                label = "gabyaIconProgress"
                            ) { spinning ->
                                if (spinning) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (gabya.second) Icons.Default.CheckCircleOutline else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (gabya.second) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused) else Color.Black.copy(0.8f)
                                    )
                                }
                            }
                        }
                    }

                }
            }
        }
    }

    // Confirmation dialog for reverting a completed gabya
    if (showConfirmDialog && selectedGabya != null) {
        CustomAlertDialog(
            content = stringResource(id = R.string.confirm_mark_incomplete, selectedGabya!!.first),
            onDismiss = { showConfirmDialog = false },
            onConfirm = {
                val indexToUpdate = gabyaState.indexOf(selectedGabya)
                if (indexToUpdate != -1) {
                    gabyaState[indexToUpdate] = selectedGabya!!.first to !selectedGabya!!.second
                    updatingIndex = indexToUpdate
                    gabyaViewModel.updateSellsGabyNumberList(sell, gabyaState.toList())
                }
                showConfirmDialog = false
            },
            titleColor = Color.White,
            contentColor = Color.LightGray,
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}