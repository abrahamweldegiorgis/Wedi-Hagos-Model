package com.example.wedihagosbusinessmodel1.ui.workFlow.dashboardDepositWithdrawal

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily


@Composable
fun RowScope.ReportCard(
    category: String,
    value: Double,
    backgroundColor: Color
) {

    val animatedValue by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "AnimatedValue"
    )

    val formattedValue = remember(animatedValue,value) {
        val isFinished = animatedValue == value.toFloat()
        val displayValue = if (isFinished) value else animatedValue.toInt().toDouble()
        displayValue.toFormattedString()
    }

    val symbol = stringResource(id = R.string.currency_us)

    Card(
        colors = CardDefaults.cardColors(backgroundColor),
        modifier = Modifier
            .padding(6.dp)
            .weight(1f),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp)
        ) {
            Text(
                text = category,
                color = Color(0xFFECECEC), // Soft white
                fontWeight = FontWeight.Medium,
                fontFamily = tigrinyaFontFamily,
                fontSize = 17.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$symbol $formattedValue",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}
