package com.example.wedihagosbusinessmodel1.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.statusBackgroundColor
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun CustomText(
    title: String,
    fontSize: TextUnit = 20.sp,
    color: Color = Color.Unspecified,
    textDecoration: TextDecoration = TextDecoration.None,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        fontSize = fontSize,
        fontFamily = tigrinyaFontFamily,
        fontStyle = FontStyle.Italic,
        textAlign = TextAlign.Center,
        color = color,
        textDecoration = textDecoration,
        modifier = modifier
    )
}


@Composable
fun RowScope.CustomTextField(
    value: String,
    weight: Float = 1f,
    onValueChanged: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Done
) {

    TextField(
        value = value,
        onValueChange = onValueChanged,
        modifier = Modifier
            .weight(weight)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.LightGray),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),

        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.LightGray,
            unfocusedContainerColor = Color.LightGray,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedIndicatorColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
            unfocusedIndicatorColor = Color.Transparent.copy(0.3f),
            cursorColor = Color.Red,
            focusedLabelColor = Color.Red,
            unfocusedLabelColor = Color.Black
        ),
        textStyle = TextStyle(fontSize = 20.sp, fontFamily = tigrinyaFontFamily),
        singleLine = true,
    )
}
@Composable
fun CustomOutlinedTextFieldL(
    label: String,
    value: String,
    onValueChanged: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Next,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: ImageVector = Icons.Default.Category,
    trailingContent: @Composable () -> Unit = {}
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        label = {
            Text(
                text = label,
                color = Color.DarkGray,
                fontSize = 16.sp,
                fontFamily = tigrinyaFontFamily,
                fontWeight = FontWeight.Medium
            )
        },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Red.copy(0.35f),
            unfocusedIndicatorColor = Color.Black,
            cursorColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedLabelColor = Color.Red,
            unfocusedLabelColor = Color.Black,
            focusedLeadingIconColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
            focusedTrailingIconColor = Color.Red
        ),
        leadingIcon = { Icon(imageVector = leadingIcon, contentDescription = null) },
        trailingIcon = trailingContent,
        textStyle = TextStyle(fontSize = 20.sp, fontFamily = tigrinyaFontFamily),
        singleLine = true,
    )
}

@Composable
fun CustomOutlinedTextFieldP(
    placeholder: String,
    value: String,
    onValueChanged: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Next,
    keyboardType: KeyboardType = KeyboardType.Text,
    icon: ImageVector = Icons.Default.Category
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        placeholder = {
            Text(
                text = placeholder,
                color = Color.DarkGray,
                fontSize = 16.sp,
                fontFamily = tigrinyaFontFamily,
                fontWeight = FontWeight.Medium
            )
        },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Red.copy(0.35f),
            unfocusedIndicatorColor = Color.Black,
            cursorColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedLabelColor = Color.Red,
            unfocusedLabelColor = Color.Black,
            focusedLeadingIconColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
            focusedTrailingIconColor = Color.Red
        ),
        leadingIcon = { Icon(imageVector = icon, contentDescription = null) },
        textStyle = TextStyle(fontSize = 20.sp, fontFamily = tigrinyaFontFamily),
        singleLine = true,
    )
}


@Composable
fun CustomBasicTextFields(
    value: String,
    onValueChanged: (String) -> Unit,
    fontSize: TextUnit = 20.sp,
    fontFamily: FontFamily = tigrinyaFontFamily,
    fontWeight: FontWeight = FontWeight.Normal,
    imeAction: ImeAction = ImeAction.Next
) {

    var isFocused by remember { mutableStateOf(false) }

    // Use TextFieldValue to manage text and selection (cursor)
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


    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter // Align content to the bottom center
    ) {
        Column(
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Wrap BasicTextField and Icon in a Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = textFieldValueState.value, // Use TextFieldValue here
                    onValueChange = { newValue ->
                        textFieldValueState.value = newValue // Update TextFieldValue

                        // Only call onValueChanged when the text actually changes
                        onValueChanged(newValue.text)
                    },
                    singleLine = true,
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
                        onClick = {
                            textFieldValueState.value = TextFieldValue("")
                            onValueChanged("")
                        },
                        modifier = Modifier.size(20.dp),
                        colors = IconButtonColors(
                            contentColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f),
                            containerColor = Color.Transparent,
                            disabledContentColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent
                        )
                    ) {
                        Icon(imageVector = Icons.Filled.Cancel, contentDescription = null)
                    }
                }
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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDropDown(
    value: String,
    onValueChanged: (String) -> Unit,
    productList: List<String>,
    containerColor: Color = Color.LightGray,
    textColor: Color = Color.Black,
    modifier: Modifier = Modifier
) {

    var expanded by rememberSaveable { mutableStateOf(false) }
    val mContext = LocalContext.current

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        TextField(
            value = value,
            onValueChange = {},
            modifier = modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor,
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedIndicatorColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                unfocusedIndicatorColor = Color.Transparent.copy(0.3f),
                focusedTrailingIconColor = Color.Black,
                unfocusedTrailingIconColor = Color.Black
            ),
            textStyle = TextStyle.Default.copy(
                fontSize = 20.sp,
                fontFamily = tigrinyaFontFamily
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
            containerColor = Color.White
        ) {
            productList.forEach { product ->
                DropdownMenuItem(
                    onClick = {
                        onValueChanged(product)
                        expanded = false
                        Toast.makeText(mContext, product, Toast.LENGTH_SHORT).show()
                    },
                    text = {
                        Text(
                            text = product,
                            fontSize = 20.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            color = Color.Black
                        )
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExposedDropdownInteractiveOutlinedTf(
    value: String,
    onValueChanged: (String) -> Unit,
    list: Set<String>,
    interactionSource: MutableInteractionSource,
    label: String = "",
    placeholder: String = "",
    leadingIcon: ImageVector,
    focusBgColor: Color = Color.Transparent,
    unfocusBgColor: Color = Color.Transparent
) {

    var expanded by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { expanded = false }
                )
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            value = value,
            onValueChange = {
                onValueChanged(it)
                expanded = true     // Keep dropdown open while typing
            },
            label = {
                Text(
                    text = label,
                    color = Color.DarkGray,
                    fontSize = 16.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.Medium
                )
            },
            placeholder = {
                Text(
                    text = placeholder,
                    color = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                    fontSize = 16.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.Medium
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = focusBgColor,
                unfocusedContainerColor = unfocusBgColor,
                focusedIndicatorColor = Color.Red.copy(0.35f),
                unfocusedIndicatorColor = Color.Black,
                cursorColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color.Red,
                unfocusedLabelColor = Color.Black,
                focusedLeadingIconColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                focusedTrailingIconColor = Color.Black,
                unfocusedTrailingIconColor = Color.Black
            ),
            textStyle = TextStyle(
                color = Color.Black,
                fontSize = 20.sp,
                fontFamily = tigrinyaFontFamily,
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
                // hide keyboard when dropdown is expanded
                if (expanded && value.isEmpty()) focus.clearFocus()
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
            containerColor = Color.White
        ) {
            val filteredList by remember(list, value) {
                derivedStateOf {
                    if (value.isNotEmpty()) list.filter { it.lowercase().contains(value.lowercase()) }
                    else list
                }
            }

            filteredList.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = item,
                            fontSize = 19.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            color = Color.Black
                        )
                    },
                    onClick = {
                        onValueChanged(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExposedDropdownOutlinedTf(
    value: String,
    onValueChanged: (String) -> Unit,
    list: List<String>,
    placeholder: String = "",
    leadingIcon: ImageVector,
    containerColor: Color = Color.Transparent,
) {

    var expanded by rememberSaveable { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = false }
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            value = value,
            onValueChange = {},
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color.DarkGray,
                    fontSize = 16.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.Medium
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor,
                focusedIndicatorColor = Color.Red.copy(0.35f),
                unfocusedIndicatorColor = Color.Black,
                cursorColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color.Red,
                unfocusedLabelColor = Color.Black,
                focusedLeadingIconColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                focusedTrailingIconColor = Color.Black,
                unfocusedTrailingIconColor = Color.Black
            ),
            textStyle = TextStyle(
                color = Color.Black,
                fontSize = 20.sp,
                fontFamily = tigrinyaFontFamily,
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            readOnly = true,
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
            containerColor = Color.White
        ) {

            list.forEach { item ->
                DropdownMenuItem(
                    onClick = {
                        onValueChanged(item)
                        expanded = false
                    },
                    text = {
                        Text(
                            text = item,
                            fontSize = 19.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            color = Color.Black
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun RowScope.TableHeaderCell(
    title: String,
    weight: Float,
    fontSize: TextUnit = 16.sp
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .border(1.dp, Color.White.copy(0.13f))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = fontSize,
            fontFamily = tigrinyaFontFamily,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = colorResource(id = R.color.Detail_Loan_Table_Header_text1)
        )
    }
}


@Composable
fun RowScope.TableCellContainer(
    title: String,
    weight: Float = 1f,
    showSymbol: Boolean = false,
    showNegativeSymbol: Boolean = false,
    isErrorBag: Boolean = title.toDoubleOrNull() == 0.0,
    backgroundColor: Color = if (isErrorBag) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.8f) else Color.Transparent,
    fontFamily: FontFamily = tigrinyaFontFamily,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSize: TextUnit = 16.sp,
    textColor: Color = colorResource(id = R.color.Detail_Loan_Table_cell_text1)
) {
    val symbol = stringResource(id = R.string.currency_us)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .weight(weight)
            .border(0.7.dp, Color.Black.copy(0.07f))
            .fillMaxHeight()
            .background(backgroundColor)
            .padding(8.dp)
    ) {
        if (showSymbol) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                CellText(if (showNegativeSymbol) "-$symbol" else symbol,fontSize, FontFamily.Default, fontWeight, textColor)
                CellText(title, fontSize, fontFamily, fontWeight, textColor)
            }
        } else {
            CellText(title, fontSize,fontFamily, fontWeight, textColor)
        }
    }
}

@Composable
fun RowScope.NoBorderTableCellContainer(
    title: String,
    weight: Float = 1f,
    showSymbol: Boolean = false,
    showNegativeSymbol: Boolean = false,
    backgroundColor: Color = Color.Transparent,
    fontFamily: FontFamily = tigrinyaFontFamily,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSize: TextUnit = 18.sp,
    textColor: Color = colorResource(id = R.color.Detail_Loan_Table_cell_text1)
) {
    val symbol = stringResource(id = R.string.currency_us)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .background(backgroundColor)
            .padding(8.dp)
    ) {
        if (showSymbol) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                CellText(if (showNegativeSymbol) "-$symbol" else symbol,fontSize, FontFamily.Default, fontWeight, textColor)
                CellText(title, fontSize, fontFamily, fontWeight, textColor)
            }
        } else {
            CellText(title, fontSize,fontFamily, fontWeight, textColor)
        }
    }
}

@Composable
private fun CellText(
    title: String,
    fontSize: TextUnit,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    color: Color
){
    Text(
        text = title,
        fontSize = fontSize,
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        maxLines = 2,
        textAlign = TextAlign.Center,
        overflow = TextOverflow.Ellipsis,
        color = color
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusDropDown(
    value: String,
    onValueChanged: (String) -> Unit,
    statusList: List<String>,
) {

    var expanded by rememberSaveable { mutableStateOf(false) }
    val backgroundColor = value.statusBackgroundColor()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        TextField(
            value = value,
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            readOnly = true,
            singleLine = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = backgroundColor,
                unfocusedContainerColor = backgroundColor,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTrailingIconColor = Color.Black,
                unfocusedTrailingIconColor = Color.Black
            ),
            textStyle = TextStyle.Default.copy(
                fontSize = 20.sp,
                fontFamily = tigrinyaFontFamily
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
            containerColor = Color.White
        ) {
            statusList.forEach { product ->
                DropdownMenuItem(
                    onClick = {
                        onValueChanged(product)
                        expanded = false
                    },
                    text = {
                        Text(
                            text = product,
                            fontSize = 20.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            color = Color.Black
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun CustomStickyHeader(title: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.onSurface)
            .padding(vertical = 6.dp, horizontal = 12.dp)
    ) {
        androidx.compose.material.Text(
            text = title,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSecondary
        )
    }
}