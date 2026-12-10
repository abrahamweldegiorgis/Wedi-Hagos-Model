package com.example.wedihagosbusinessmodel1.ui.farmerDeal.homeDeal

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.roundToInt


@Composable
fun DealCard(
    farmer: Farmer,
    onNavDetailClicked: () -> Unit = {},
    onDeleteClicked: (Farmer) -> Unit = {},
    isRevealed: Boolean = false,
    onExpanded: () -> Unit = {},
    onCollapsed: () -> Unit = {},
    index: Int
) {
    var contentMenuWidth by remember { mutableFloatStateOf(0f) }
    val offset = remember { Animatable(initialValue = 0f) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(isRevealed) {
        if (!isRevealed){ offset.animateTo(0f) }
    }

    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_farmer_deal),
            onDismiss = { showDialog = false },
            onConfirm = {
                onDeleteClicked(farmer)
                showDialog = false
            }
        )
    }

    Card(
        onClick = onNavDetailClicked,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(contentColor = colorResource(id = R.color.Deal_card_content1)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .fillMaxHeight()
                    .onSizeChanged { contentMenuWidth = it.width.toFloat() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                ActionIcon(
                    onClick = { showDialog = true },
                    icon = Icons.Default.Delete,
                    modifier = Modifier
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Red)
                )
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .offset { IntOffset(offset.value.roundToInt(), 0) }
                    .pointerInput(isRevealed, contentMenuWidth) {
                        if (isRevealed) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { _, dragAmount ->
                                    scope.launch {
                                        val newOffset = (offset.value + dragAmount).coerceIn(0f, contentMenuWidth)
                                        offset.snapTo(newOffset)
                                    }
                                },
                                onDragEnd = {
                                    if (offset.value >= contentMenuWidth / 2) {
                                        scope.launch {
                                            offset.animateTo(contentMenuWidth)
                                            onExpanded()
                                        }
                                    } else {
                                        scope.launch {
                                            offset.animateTo(0f)
                                            onCollapsed()
                                        }
                                    }
                                }
                            )
                        }
                    }
                    .background(colorResource(id = R.color.Deal_card_background))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {

                val contactLabel = farmer.contact.ifEmpty { stringResource(id = R.string.not_found) }

                Text(text = "$index.", fontWeight = FontWeight.SemiBold, fontFamily = tigrinyaFontFamily, fontSize = 16.sp)
                Spacer(modifier = Modifier.padding(6.dp))

                CustomFarmerText(text = stringResource(id = R.string.farmer_name,farmer.farmerName), weight = 1.5f)
                CustomFarmerText(text = stringResource(id = R.string.contact,contactLabel))
                CustomFarmerText(text = stringResource(id = R.string.address, farmer.address), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun RowScope.CustomFarmerText(
    text: String,
    weight: Float = 1f,
    textAlign: TextAlign = TextAlign.Unspecified
) {
    Text(
        text = text,
        fontWeight = FontWeight.SemiBold,
        fontFamily = tigrinyaFontFamily,
        textAlign = textAlign,
        fontSize = 18.sp,
        modifier = Modifier.weight(weight)
    )
}


@Preview(showBackground = true)
@Composable
private fun DealCardPreview() {
    WediHagosBusinessModel1Theme {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colorResource(id = R.color.Gabya_background2))
                .padding(8.dp)
        ) {
            DealCard(
                index = 1,
                farmer = Farmer(
                    farmerName = "Mikele Kidane",
                    contact = "073484574",
                    address = "Nairobi",
                    dateCreated = LocalDate.now()
                ),
                onNavDetailClicked = {},
                onDeleteClicked = {},
                isRevealed = false,
//            actions = {},
                onExpanded = {},
                onCollapsed = {},
            )

            DealCard(
                index = 2,
                farmer = Farmer(
                    farmerName = "Nahom Peter",
                    contact = "0746348343",
                    address = "Kampala",
                    dateCreated = LocalDate.now()
                ),
                onNavDetailClicked = {},
                onDeleteClicked = {},
                isRevealed = true,
//            actions = {},
                onExpanded = {},
                onCollapsed = {},
            )
        }
    }
}