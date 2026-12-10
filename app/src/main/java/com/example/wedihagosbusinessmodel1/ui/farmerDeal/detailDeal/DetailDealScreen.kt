package com.example.wedihagosbusinessmodel1.ui.farmerDeal.detailDeal


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.wedihagosbusinessmodel1.ImportantObjects.PEPPER
import com.example.wedihagosbusinessmodel1.ImportantObjects.PER_GABYA
import com.example.wedihagosbusinessmodel1.ImportantObjects.PER_KISHA
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealCreationViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.detailLoan.FarmerTopText
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun DetailDealScreen(
    farmerId: Int,
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel
) {

    val farmerWithProductsById by dealCreationViewModel.getFarmerWithProductsById(farmerId).collectAsStateWithLifecycle(initialValue = null)
    val farmerWithProducts = farmerWithProductsById ?: return

    var showEditIcon by remember { mutableStateOf(false) }

    val windowInfo = rememberWindowInfo()

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_farmer_deal_detail),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = { navController.navigateUp() },
                actions = {
                    TopBarMenu(
                        onAddDealClicked = { navController.navigate(Screen.AddMoreProduct(farmerId)) },
                        onEditDealClicked = { showEditIcon = !showEditIcon },
                        showEditIcon = showEditIcon
                    )
                }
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.farmer_name, farmerWithProducts.farmer.farmerName),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = tigrinyaFontFamily,
                    textDecoration = TextDecoration.Underline,
                    color = colorResource(id = R.color.Deal_card_content).copy(0.8f),
                    modifier = Modifier
                        .weight(1f)
                        .wrapContentWidth()
                )

                if (showEditIcon) {
                    IconButton(
                        onClick = { navController.navigate(Screen.EditFarmer(farmerId)) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.8f)
                        )
                    }
                }
            }

            val contactLabel = farmerWithProducts.farmer.contact.ifEmpty { stringResource(id = R.string.not_found) }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                FarmerTopText(text = stringResource(id = R.string.address, farmerWithProducts.farmer.address),textAlign = TextAlign.Start)
                FarmerTopText(text = stringResource(id = R.string.contact, contactLabel))
                FarmerTopText(text = stringResource(id = R.string.date_created, farmerWithProducts.farmer.dateCreated.toShortDateString()),textAlign = TextAlign.End)
            }

            Spacer(modifier = Modifier.padding(4.dp))

            if (farmerWithProducts.products.isEmpty()) {
                EmptyItems(message = stringResource(id = R.string.empty_product_deal_detail_list))
            } else {

                if (windowInfo.screenWidthInfo is WindowInfo.WindowType.Compact) {

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(color = colorResource(id = R.color.deal_screen_background1).copy(0.5f))
                            .padding(bottom = 16.dp, top = 12.dp)
                    ) {
                        items(farmerWithProducts.products) { product ->
                            DetailProductCardCompact(
                                product = product,
                                onClickAction = {
                                    navController.navigate(Screen.DetailDeal2(  product.productId,  farmerWithProducts.farmer.farmerName))
                                }
                            )
                        }
                    }
                } else {

                    var selectedProduct by remember { mutableStateOf(farmerWithProducts.products.firstOrNull()) }

                    // Retrieve the commissions of the selected product
                    val commissionsOfProduct = selectedProduct?.let { product ->
                        dealCreationViewModel.getProductWithCommissionsById(product.productId).collectAsStateWithLifecycle(initialValue = null)
                    }

                    Row(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f)
                                .clip(shape = RoundedCornerShape(10.dp))
                                .background(color = colorResource(id = R.color.deal_screen_background1).copy(0.5f))
                                .padding(vertical = 12.dp)
                        ) {
                            items(farmerWithProducts.products, key = { it.productId }) { product ->
                                ProductCard(
                                    productName = product.productName,
                                    isSelected = selectedProduct == product,
                                    onClickAction = { selectedProduct = product }
                                )
                            }
                        }

                        commissionsOfProduct?.value?.let { productData ->

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(3.5f)
                                    .padding(horizontal = 10.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                        .background(color = colorResource(id = R.color.deal_screen_background1).copy(0.2f))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.product_name, productData.product.productName),
                                        fontSize = 22.sp,
                                        fontFamily = tigrinyaFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        textDecoration = TextDecoration.Underline,
                                        color = colorResource(id = R.color.Deal_card_content).copy(0.8f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .wrapContentWidth()
                                    )

                                    if (showEditIcon) {
                                        IconButton(
                                            onClick = { navController.navigate(Screen.EditProduct(productData.product.productId)) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = null
                                            )
                                        }
                                    }
                                }

                                val selectedTransportDealLabel = if (productData.product.productName == PEPPER && productData.product.selectedTransportDeal == PER_GABYA){
                                    PER_KISHA
                                } else {
                                    productData.product.selectedTransportDeal
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(shape = RoundedCornerShape(bottomEnd = 10.dp, bottomStart = 10.dp))
                                        .background(color = colorResource(id = R.color.deal_screen_background1).copy(0.2f))
                                        .padding(8.dp)
                                ) {
                                    ProductText(title = stringResource(id = R.string.transportation_deal, selectedTransportDealLabel))
                                    ProductText(title = stringResource(id = R.string.transportation_cost, ": ${productData.product.productTransportation}"))
                                    ProductText(title = stringResource(id = R.string.kg_commission, ": ${productData.product.kgCommission}"))
                                }

                                Spacer(modifier = Modifier.padding(2.dp))

                                if (productData.commissions.isEmpty()) {
                                    EmptyCommissionSection(onAddCommission = { navController.navigate(Screen.EditCommission(productData.product.productId,farmerWithProducts.farmer.farmerName)) })
                                } else {
                                    LazyColumn(
                                        horizontalAlignment = Alignment.End,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(shape = RoundedCornerShape(10.dp))
                                            .background(color = colorResource(id = R.color.deal_screen_background1).copy(0.4f))
                                            .padding(vertical = 6.dp)
                                    ) {
                                        if (showEditIcon) {
                                            item {
                                                IconButton(
                                                    onClick = { navController.navigate(Screen.EditCommission(productData.product.productId,farmerWithProducts.farmer.farmerName)) },
                                                    modifier = Modifier
                                                        .padding(end = 10.dp)
                                                        .size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Edit,
                                                        contentDescription = null,
                                                        tint = colorResource(id = R.color.Deal_addFarmer_button_border).copy(0.8f)
                                                    )
                                                }
                                            }
                                        }
                                        items(productData.commissions.sortedBy { it.sellsAbove }) { commission ->
                                            CommissionCard(commission = commission)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBarMenu(
    onAddDealClicked: () -> Unit,
    onEditDealClicked: () -> Unit,
    showEditIcon: Boolean
) {

    var showMenu by remember { mutableStateOf(false) }

    IconButton(onClick = { showMenu = !showMenu }) {
        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Menu", tint = colorResource(id = R.color.Home_appbar_text))
    }

    DropdownMenu(
        expanded = showMenu,
        onDismissRequest = { showMenu = false },
        modifier = Modifier.padding(horizontal = 2.dp)
    ) {
        DropdownMenuItem(
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                    Spacer(modifier = Modifier.padding(8.dp))
                    Text(text = stringResource(id = R.string.add_deal), fontFamily = tigrinyaFontFamily)
                }
            },
            onClick = {
                onAddDealClicked()
                showMenu = false
            }
        )

        DropdownMenuItem(
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Icon(imageVector = Icons.Outlined.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.padding(8.dp))
                    Text(text = if (!showEditIcon) stringResource(id = R.string.show_edit_deal) else stringResource(id = R.string.hide_edit_deal), fontFamily = tigrinyaFontFamily)
                }
            },
            onClick = {
                onEditDealClicked()
                showMenu = false
            }
        )
    }
}

@Composable
fun EmptyCommissionSection(
    onAddCommission: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(colorResource(id = R.color.deal_screen_background1).copy(0.2f))
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.empty_commission_deal_detail_list),
            fontSize = 22.sp,
            fontFamily = tigrinyaFontFamily,
            fontStyle = FontStyle.Italic,
            color = colorResource(id = R.color.deal_screen_background1).copy(0.8f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onAddCommission,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused),
                contentColor = Color.LightGray
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(id = R.string.add_commission),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = tigrinyaFontFamily
            )
        }
    }
}
