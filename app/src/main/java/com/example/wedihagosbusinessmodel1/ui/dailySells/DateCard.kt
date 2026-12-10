package com.example.wedihagosbusinessmodel1.ui.dailySells

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun DateCard(
    date: String,
    isSelected: Boolean,
    fontSize: TextUnit = 19.sp,
    fontWeight : FontWeight = FontWeight.Normal,
    fontFamily : FontFamily = tigrinyaFontFamily,
    onClickAction: () -> Unit = {}
) {

    val cardColor = if (isSelected) {
        colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.85f)
    } else {
        Color.Transparent.copy(0.3f)
    }

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(vertical = 3.dp, horizontal = 6.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = {})
            .border(
                1.dp,
                colorResource(id = R.color.Deal_addFarmer_button_border).copy(
                    0.7f
                ),
                RoundedCornerShape(10.dp)
            )
            .background(cardColor)
            .clickable { onClickAction() }
            .padding(12.dp)

    ) {
        Text(
            text = date,
            fontSize = fontSize,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            maxLines = 1,
            modifier = Modifier
                .wrapContentWidth(Alignment.CenterHorizontally),
            overflow = TextOverflow.Ellipsis,
            color = if (isSelected) {
                colorResource(id = R.color.Gabya_Card_Title_background2).copy(0.9f)
            } else {
                colorResource(id = R.color.Detail_Loan_Table_cell_text1)
            },
        )
    }
}