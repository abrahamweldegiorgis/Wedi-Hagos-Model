package com.example.wedihagosbusinessmodel1.ui.homeApp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily


@Composable
fun HomeCard(
    icon: Int,
    title: Int,
    onClick:() -> Unit = {}
) {
    Button(
        onClick = { onClick.invoke() },
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = colorResource(id = R.color.Home_card_background2),
            contentColor = colorResource(id = R.color.Home_card_onClick).copy()
        ),
        border = BorderStroke(1.5.dp, color = colorResource(id = R.color.Home_card_border1).copy())
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
//                    .background(color = colorResource(id = R.color.Home_card_border2).copy(0.4f))

        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                colorResource(id = R.color.Home_card_content).copy(0.8f)
            )

            Spacer(modifier = Modifier.padding(10.dp))

            Text(
                text = stringResource(id = title),
                fontSize = 32.sp,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = tigrinyaFontFamily,
                color = colorResource(id = R.color.Home_card_content).copy(0.8f)
            )
        }
    }
}

@Preview
@Composable
private fun HomeCardPreview() {
    WediHagosBusinessModel1Theme {
        HomeCard(R.drawable.daily_sells, R.string.daily_sells)
    }
}