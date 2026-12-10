package com.example.wedihagosbusinessmodel1.ui.dailySells.homeSell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun CategoryTextCard(
    category: String,
    isSelected: Boolean,
    onClickAction: () -> Unit = {}
) {
    val windowInfo = rememberWindowInfo()

    val cardColor = if (isSelected) colorResource(id = R.color.Deal_addFarmer_button_border) else Color.Transparent
    val isExpanded = windowInfo.screenWidthInfo is WindowInfo.WindowType.Expanded

    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 126.dp)
            .clip(shape = RoundedCornerShape(12.dp))
            .background(color = cardColor)
            .clickable { onClickAction.invoke() }
            .then(
                if (isExpanded) {
                    Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                } else{
                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                }
            )
    ) {
        Text(
            text = category,
            fontFamily = tigrinyaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontStyle = FontStyle.Italic,
            fontSize = if (isExpanded) 20.sp else 18.sp,
            color = if (isSelected) colorResource(id = R.color.Home_Sells_Categories_background) else colorResource(id =  R.color.Deal_addFarmer_button_border)
        )
    }
}


@Composable
fun CategoryIconCard(
    icon: Int,
    isSelected: Boolean,
    onClickAction: () -> Unit = {}
) {
    val windowInfo = rememberWindowInfo()

    val cardColor = if (isSelected) colorResource(id = R.color.Deal_addFarmer_button_border) else Color.Transparent
    val isExpanded = windowInfo.screenWidthInfo is WindowInfo.WindowType.Expanded

    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickAction.invoke() }
            .heightIn(max = 126.dp)
            .clip(shape = RoundedCornerShape(12.dp))
            .background(color = cardColor)
            .then(
                if (isExpanded) {
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                } else{
                    Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                }
            )
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.weight(1f),
            tint = colorResource(if (isSelected)  R.color.Home_Sells_Categories_background else R.color.Deal_addFarmer_button_border
            )
        )
    }
}


@Preview
@Composable
private fun CategoryTextCardPreview() {
    WediHagosBusinessModel1Theme {
        CategoryTextCard(category = "Code", isSelected = true)
    }
}

@Preview
@Composable
private fun CategoryIconCardPreview() {
    WediHagosBusinessModel1Theme {
        CategoryIconCard(icon = R.drawable.code, isSelected = true)
    }
}

