package com.example.wedihagosbusinessmodel1.ui.farmerDeal.detailDeal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily


@Composable
fun DetailProductCardCompact(
    product: Product,
    onClickAction: () -> Unit = {}
) {
    Card(
        onClick = onClickAction,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(contentColor = colorResource(id = R.color.Deal_card_content1)),
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 126.dp)
                .background(colorResource(id = R.color.Detail_Deal_card_background))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            CardText(title = product.productName)
            CardText(title = product.selectedTransportDeal)
            CardText(title = product.productTransportation.toString())
            CardText(title = product.kgCommission.toString())
        }
    }
}

@Composable
private fun RowScope.CardText (
    title: String,
    weight: Float = 1f
) {
    Text(
        text = title,
        fontWeight = FontWeight.SemiBold,
        fontFamily = tigrinyaFontFamily,
        fontSize = 18.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(weight)
    )
}

@Preview
@Composable
private fun DealCardPreview() {
    WediHagosBusinessModel1Theme {
        DetailProductCardCompact(
            product = Product(
                productName = "Tomato",
                selectedTransportDeal = "KG",
                productTransportation = 0.0,
                kgCommission = 0.0,
                farmerIdFk = 0
            )
        )
    }
}


@Composable
fun ProductCard(
    productName: String,
    isSelected : Boolean,
    onClickAction: () -> Unit = {}
) {

    val cardColor = if (isSelected) colorResource(id = R.color.Deal_Detail_Product_card_onSelected)
    else colorResource(id = R.color.Deal_Detail_Product_card_unSelected)

    Card(
        onClick = onClickAction,
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(cardColor),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(10.dp))
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 126.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = productName,
                fontWeight = FontWeight.SemiBold,
                fontFamily = tigrinyaFontFamily,
                fontSize = 18.sp
            )
        }
    }
}

@Preview
@Composable
private fun DetailProductPreview() {
    WediHagosBusinessModel1Theme {
        ProductCard(productName = "Orange",isSelected = false)
    }
}
