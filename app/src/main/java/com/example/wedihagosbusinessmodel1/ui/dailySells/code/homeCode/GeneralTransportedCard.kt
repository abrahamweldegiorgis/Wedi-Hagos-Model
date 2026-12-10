package com.example.wedihagosbusinessmodel1.ui.dailySells.code.homeCode

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.DeleteIcon
import com.example.wedihagosbusinessmodel1.components.EditIcon
import com.example.wedihagosbusinessmodel1.data.entities.relation.GeneralTransportedWithCodes
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GeneralTransportedCard(
    generalTransported: GeneralTransported,
    isLongSelected: Boolean,
    onClicked: () -> Unit = {},
    onLongClicked: () -> Unit = {},
    onDeleteClicked: () -> Unit = {},
    onEditClicked: () -> Unit = {},
    generalTransportedWithCodes: GeneralTransportedWithCodes
) {

    val totalCodeEntered = generalTransportedWithCodes.codes.sumOf { it.quantity }
    val totalQuantityDifference = generalTransported.totalQuantity - totalCodeEntered

    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_selected_general_transported),
            onDismiss = { showDialog = false },
            onConfirm = {
                onDeleteClicked()
                showDialog = false
            }
        )
    }

    var showDialogValidate by remember { mutableStateOf(false) }

    if (showDialogValidate) {
        ValidateDialog(
            onDismiss = { showDialogValidate = false },
            warningMsg = stringResource(id = R.string.delete_general_transported_validation)
        )
    }


    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(contentColor = colorResource(id = R.color.Deal_card_content1)),
        modifier = Modifier
            .combinedClickable(onClick = onClicked, onLongClick = onLongClicked)
            .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 2.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isLongSelected) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                else colorResource(id = R.color.Deal_card_background))
                .heightIn(max = 110.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (isLongSelected) {
                EditIcon(onEditClicked = onEditClicked)
            }

            Column (
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1.8f)
            ){
                CodeText(title = stringResource(id = R.string.date,generalTransported.date.toShortDateString()))
                CodeText(title = stringResource(id = R.string.address,generalTransported.address))
                CodeText(title = stringResource(id = R.string.code,generalTransported.code))
            }
            Spacer(modifier = Modifier.padding(10.dp))

            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(2f)
            ) {
                CodeText(title = stringResource(id = R.string.car_type,generalTransported.carType))
                CodeText(title = stringResource(id = R.string.driver_name,generalTransported.driver))
                CodeText(title = stringResource(id = R.string.total_quantity,generalTransported.totalQuantity),title2 = totalQuantityDifference)
            }

            Spacer(modifier = Modifier.padding(10.dp))

            LazyColumn(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1.4f)
                    .clip(shape = RoundedCornerShape(10.dp))
                    .background(colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f))
                    .padding(10.dp)
            ) {
                itemsIndexed(generalTransported.productWithQuantity, key = { _, item -> item.first }) { index, item ->
                    Text(
                        text = "${index + 1}: ${item.first}  ${item.second.toFormattedString()}",
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 17.sp
                    )
                }
            }

            if (isLongSelected) {
                DeleteIcon(onDeleteClicked = {
                    if (generalTransportedWithCodes.codes.isEmpty()) showDialog = true
                    else showDialogValidate = true
                })
            }
        }
    }
}

@Composable
private fun ValidateDialog(
    onDismiss: () -> Unit,
    warningMsg: String
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(40.dp)
            )
        },
        text = {
            Text(
                text = warningMsg,
                fontFamily = tigrinyaFontFamily,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(text = stringResource(id = R.string.done),fontFamily = tigrinyaFontFamily, fontSize = 18.sp) }},
    )
}

@Composable
private fun ColumnScope.CodeText(
  title: String,
  title2: Int = 0
){

    val quantityIndicator = when {
        title2 > 0 -> stringResource(id = R.string.more,title2)
        title2 < 0 -> stringResource(id = R.string.less,title2)
        else -> ""
    }

   Text(
        text = buildAnnotatedString {
            withStyle(
                style = SpanStyle(
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontStyle = FontStyle.Italic,
                    color = Color.White.copy(0.95f)
                )
            ) {
                append(title)
            }
            append(" $quantityIndicator")
        },
       color = if (title2 >= 0) Color.Green else colorResource(id = R.color.Sells_Tab_Row_background1),
       fontSize = 12.sp,
       fontStyle = FontStyle.Italic,
       fontFamily = tigrinyaFontFamily,
       modifier = Modifier.weight(1f)
    )
}
