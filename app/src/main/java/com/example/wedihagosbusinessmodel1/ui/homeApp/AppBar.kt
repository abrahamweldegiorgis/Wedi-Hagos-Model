package com.example.wedihagosbusinessmodel1.ui.homeApp

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    textAlign: TextAlign = TextAlign.Start,
    backgroundRes: Color,
    onBackNavClicked: () -> Unit = {},
    actions: @Composable (() -> Unit)? = null
) {

    val navigationIcon: (@Composable () -> Unit) = {
        IconButton(onClick = onBackNavClicked) {
            Icon(
                imageVector = icon,
                tint = colorResource(id = R.color.Home_appbar_text),
                contentDescription = null
            )
        }
    }

    TopAppBar(
        title = {
            Text(
                text = title,
                fontSize = 22.sp,
                fontFamily = tigrinyaFontFamily,
                fontWeight = FontWeight.W500,
                textAlign = textAlign,
                color = colorResource(id = R.color.Home_appbar_text),
                modifier = modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp)
                    .heightIn(max = 40.dp)
            )
        },
        actions = { actions?.invoke() },
        colors = TopAppBarDefaults.topAppBarColors(backgroundRes),
        navigationIcon = navigationIcon,
    )

}


@Preview
@Composable
private fun AppBarPreview() {
    WediHagosBusinessModel1Theme {
        AppBar(
            title = "Title",
            backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background))
    }
}
