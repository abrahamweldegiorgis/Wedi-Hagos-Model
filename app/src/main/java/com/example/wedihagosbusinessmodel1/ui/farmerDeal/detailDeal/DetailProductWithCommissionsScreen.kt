package com.example.wedihagosbusinessmodel1.ui.farmerDeal.detailDeal


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealCreationViewModel
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun DetailProductWithCommissionsScreen(
    productId: Int,
    farmerName: String,
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel
) {

    val productWithCommissionsById by dealCreationViewModel.getProductWithCommissionsById(productId).collectAsStateWithLifecycle(initialValue = null)
    val productWithCommissions = productWithCommissionsById ?: return

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_commission_deal_detail),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = { navController.navigateUp() }
            )
        }
    ) { innerPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(10.dp)
        ) {
            if (productWithCommissions.commissions.isEmpty()) {
                EmptyCommissionSection(onAddCommission = { navController.navigate(Screen.EditCommission(productId,farmerName)) })
            } else {
                Text(
                    text = stringResource(id = R.string.product_name, productWithCommissions.product.productName),
                    fontSize = 26.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    color = colorResource(id = R.color.Deal_card_content).copy(0.8f),
                )
                Spacer(modifier = Modifier.padding(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape = RoundedCornerShape(10.dp))
                        .background(color = colorResource(id = R.color.deal_screen_background1).copy(0.2f))
                        .padding(10.dp)
                ) {
                    ProductText(title = stringResource(id = R.string.transportation_deal, productWithCommissions.product.selectedTransportDeal))
                    ProductText(title = stringResource(id = R.string.transportation_deal, productWithCommissions.product.selectedTransportDeal))
                    ProductText(title = stringResource(id = R.string.kg_commission, ": ${productWithCommissions.product.kgCommission}"))
                }

                Spacer(modifier = Modifier.padding(2.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape = RoundedCornerShape(10.dp))
                        .background(color = colorResource(id = R.color.deal_screen_background1).copy(0.4f))
                        .padding(bottom = 16.dp, top = 4.dp)
                ) {
                    items(productWithCommissions.commissions) { commission ->
                        CommissionCard(commission = commission)
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.ProductText(
    title: String,
    weight: Float = 1f
) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontFamily = tigrinyaFontFamily,
        fontStyle = FontStyle.Italic,
        textAlign = TextAlign.Center,
        color = colorResource(id = R.color.Deal_card_content).copy(0.8f),
        modifier = Modifier.weight(weight)
    )
}