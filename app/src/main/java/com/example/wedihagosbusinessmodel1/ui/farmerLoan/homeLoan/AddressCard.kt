package com.example.wedihagosbusinessmodel1.ui.farmerLoan.homeLoan

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun AddressCard(
    farmerAddress: String,
    isSelected: Boolean,
    onClickAction: () -> Unit = {}
) {
    val transition = updateTransition(targetState = isSelected, label = "addressCardTransition")

    val backgroundColor by transition.animateColor(label = "bgColor") {
        if (it) colorResource(id = R.color.Loan_screen_background).copy(alpha = 0.9f)
        else colorResource(id = R.color.Loan_screen_background1).copy(alpha = 0.8f)
    }

    val contentColor by transition.animateColor(label = "textColor") {
        if (it) colorResource(id = R.color.teal_700)
        else colorResource(id = R.color.Address_Farmer_card_Text)
    }

    val shadowElevation by transition.animateDp(label = "elevation") {
        if (it) 12.dp else 6.dp
    }

    val glowColor by transition.animateColor(label = "glowColor") {
        if (it) colorResource(id = R.color.teal_700).copy(alpha = 0.25f)
        else Color.Transparent
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .shadow(
                elevation = shadowElevation,
                shape = RoundedCornerShape(14.dp),
                ambientColor = glowColor,
                spotColor = glowColor
            )
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor.copy(alpha = 0.3f)),
                onClick = onClickAction
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = if (isSelected) Icons.Default.LocationOn else Icons.Default.Place,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(26.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = farmerAddress,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                fontFamily = tigrinyaFontFamily,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            // Small accent indicator
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(contentColor, shape = CircleShape)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddressCardPreview() {
    WediHagosBusinessModel1Theme {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colorResource(id = R.color.Gabya_background2))
                .padding(8.dp)
        ) {
            AddressCard(farmerAddress = "Segenyti", isSelected = true)
            AddressCard(farmerAddress = "Adi Keyh - Zone 2 Agricultural Region", isSelected = false)
            AddressCard(farmerAddress = "Dekemhare", isSelected = false)
        }
    }
}
