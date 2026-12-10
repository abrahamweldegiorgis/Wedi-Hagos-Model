package com.example.wedihagosbusinessmodel1.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun  EmptyItems(
    message: String,
    fontSize: TextUnit = 22.sp,
    backgroundColor: Color = colorResource(id = R.color.deal_screen_background1).copy(0.2f),
    textColor: Color = colorResource(id = R.color.deal_screen_background1).copy(0.8f)
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxSize()
            .clip(shape = RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .padding(8.dp)
    ) {
        Text(
            text = message,
            fontSize = fontSize,
            fontFamily = tigrinyaFontFamily,
            fontStyle = FontStyle.Italic,
            color = textColor
        )
    }
}

@Composable
fun EmptyItems1(
    message: String,
    fontSize: TextUnit = 19.sp,
    containerBackground: Color = Color.Transparent,   // Color.LightGray.copy(0.3f)
    textBackground: Color = MaterialTheme.colorScheme.surfaceVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(containerBackground)
    ) {
        Text(
            text = message,
            fontSize = fontSize,
            fontStyle = FontStyle.Italic,
            fontFamily = tigrinyaFontFamily,
            color = textColor,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(textBackground)
                .padding(vertical = 10.dp, horizontal = 60.dp)
        )
    }
}



@Composable
fun EmptyItems2(
    annotatedMessage: AnnotatedString,
    fontSize: TextUnit = 19.sp,
    containerBackground: Color = Color.Transparent,
    textBackground: Color = MaterialTheme.colorScheme.surfaceVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(containerBackground)
    ) {
        Text(
            text = annotatedMessage,
            fontSize = fontSize,
            fontStyle = FontStyle.Italic,
            fontFamily = tigrinyaFontFamily,
            color = textColor,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(textBackground)
                .padding(vertical = 10.dp, horizontal = 60.dp)
        )
    }
}