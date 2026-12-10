package com.example.wedihagosbusinessmodel1.ui.farmerLoan.homeLoan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import java.time.LocalDate


@Composable
fun LoanCard(
    farmer: Farmer,
    index: Int,
    navigateToDetailLoan:() -> Unit = {}
) {

    val contactLabel = farmer.contact.ifEmpty { stringResource(id = R.string.not_found) }

    Card(
        onClick = navigateToDetailLoan,
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(contentColor = colorResource(id = R.color.Deal_card_content1)),
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(colorResource(id = R.color.Deal_card_background))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {

            Text(text = "$index.", fontWeight = FontWeight.SemiBold, fontFamily = tigrinyaFontFamily, fontSize = 17.sp)
            Spacer(modifier = Modifier.padding(4.dp))

            CustomLoanText(text = stringResource(id = R.string.farmer_name,farmer.farmerName), weight = 1.5f)
            CustomLoanText(text = stringResource(id = R.string.contact,contactLabel))
            CustomLoanText(text = stringResource(id = R.string.address,farmer.address), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun RowScope.CustomLoanText(
    text: String,
    weight: Float = 1f,
    textAlign: TextAlign = TextAlign.Unspecified
){
    Text(
        text = text,
        fontWeight = FontWeight.SemiBold,
        fontFamily = tigrinyaFontFamily,
        textAlign = textAlign,
        fontSize = 17.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(weight)
    )
}

@Preview
@Composable
private fun LoanCardPreview() {
    WediHagosBusinessModel1Theme {
        LoanCard(
            farmer = Farmer(farmerName = "", contact =  "", address =  "", dateCreated = LocalDate.now()),
            index = 1,
            navigateToDetailLoan = {}
        )
    }
}


