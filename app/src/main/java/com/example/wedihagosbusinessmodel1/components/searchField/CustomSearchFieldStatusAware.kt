package com.example.wedihagosbusinessmodel1.components.searchField

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun  CustomSearchFieldStatusAware(
    modifier: Modifier = Modifier,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchCategory: String,
    onSearchCategoryChange: (String) -> Unit,
    searchOptions: List<String>,
    width: Dp,
    queryLabel: String,
    queryOptions: List<String>,
    placeholderText: String,
    placeholderColor: Color = Color.DarkGray,
    textColor: Color = Color.Black,
    cursorColor: Color = colorResource(id = R.color.Gabya_background)
) {

    val focusManager = LocalFocusManager.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .border(
                0.3.dp,
                colorResource(id = R.color.black).copy(0.8f),
                RoundedCornerShape(10.dp)
            )
            .background(colorResource(id = R.color.black).copy(0.1f))
    ) {
        if (searchCategory == queryLabel) {
            var expandedStatus by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = expandedStatus,
                onExpandedChange = { expandedStatus = !expandedStatus },
                modifier = Modifier
                    .weight(1f),
            ) {
                TextField(
                    readOnly = true,
                    value = searchQuery, // Show selected status as the query
                    onValueChange = { },
                    placeholder = { Text(placeholderText,
                        fontSize = 16.sp,
                        fontFamily = tigrinyaFontFamily,
                        color = placeholderColor
                    ) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = placeholderColor )
                    },
                    textStyle = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = tigrinyaFontFamily,
                        color = textColor
                    ),
                )
                ExposedDropdownMenu(
                    expanded = expandedStatus,
                    onDismissRequest = { expandedStatus = false },
                    containerColor = Color.White
                ) {
                    queryOptions.forEach { status ->
                        DropdownMenuItem(
                            text = {
                                Text(text = status,
                                    fontSize = 18.sp,
                                    fontFamily = tigrinyaFontFamily,
                                    color = Color.Black
                                )
                            },
                            onClick = {
                                onSearchQueryChange(status)
                                expandedStatus = false
                            }
                        )
                    }
                }
            }
        } else {

            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        stringResource(id = R.string.search),
                        fontSize = 16.sp,
                        fontFamily = tigrinyaFontFamily,
                        color = placeholderColor
                    )
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    cursorColor = cursorColor
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = textColor
                    )
                },
                textStyle = TextStyle(fontSize = 18.sp, fontFamily = tigrinyaFontFamily)
            )
        }


        // Search Category Dropdown
        var expanded by remember { mutableStateOf(false) }
        val rotate by animateFloatAsState( if (expanded) 180f else 0f)


        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            TextField(
                value = searchCategory,
                onValueChange = { },
                readOnly = true,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .width(width)
                    .clip(RoundedCornerShape(20.dp))
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    focusedTextColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                    unfocusedTextColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                    unfocusedIndicatorColor = Color.Transparent
                ),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                        modifier = Modifier.rotate(rotate)
                    )
                },
                textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.W700, fontFamily = tigrinyaFontFamily),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.exposedDropdownSize(matchAnchorWidth = true),
                containerColor = Color.White
            ) {
                searchOptions.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(text = category, fontSize = 18.sp, color = Color.Black, fontFamily = tigrinyaFontFamily) },
                        onClick = {
                            onSearchCategoryChange(category)
                            expanded = false
                        }
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(8.dp))
}