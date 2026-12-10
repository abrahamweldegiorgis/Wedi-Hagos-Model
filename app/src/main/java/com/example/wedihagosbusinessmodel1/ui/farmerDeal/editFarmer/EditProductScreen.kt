package com.example.wedihagosbusinessmodel1.ui.farmerDeal.editFarmer

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.ProductDropDown
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealCreationViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealOutlinedTextField
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun EditProductScreen(
    productId: Int,
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel
) {

    val getProductsWithCommissionsById by dealCreationViewModel.getProductWithCommissionsById(productId).collectAsStateWithLifecycle(initialValue = null)
    val productWithCommissions = getProductsWithCommissionsById ?: return

    val getFarmerWithProductsById by dealCreationViewModel.getFarmerWithProductsById(productWithCommissions.product.farmerIdFk).collectAsStateWithLifecycle(initialValue = null)
    val farmerWithProducts = getFarmerWithProductsById ?: return

    var currentProductToUpdate by rememberSaveable { mutableStateOf(productWithCommissions.product.productName) }
    var selectedTransportToUpdate by rememberSaveable { mutableStateOf(productWithCommissions.product.selectedTransportDeal) }
    var transportationCostToUpdate by rememberSaveable { mutableStateOf(productWithCommissions.product.productTransportation.toString()) }
    var kgCommissionToUpdate by rememberSaveable { mutableStateOf(productWithCommissions.product.kgCommission.toString()) }


    val productNameListToUpdate = remember {
        ImportantObjects.DEFAULT_PRODUCTS
            .filter { product ->
                // Keep the current product + remove products farmer already has
                product == currentProductToUpdate || farmerWithProducts.products.none { it.productName == product }
            }
            .toMutableStateList()
    }

    val mContext = LocalContext.current

    BackHandler { navController.navigateUp() }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_product_and_transportation_deal_update),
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(), // Takes available space
                contentAlignment = Alignment.Center // Centers the content
            ) {
                Text(
                    text = stringResource(id = R.string.farmer_name, farmerWithProducts.farmer.farmerName),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = tigrinyaFontFamily,
                    textDecoration = TextDecoration.Underline
                )
            }

            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(10.dp))
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    CustomText(title = stringResource(id = R.string.selected_product), fontSize = 22.sp)
                    Spacer(modifier = Modifier.padding(8.dp))
                    ProductDropDown(
                        value = currentProductToUpdate,
                        onValueChanged = { currentProductToUpdate = it },
                        productList = productNameListToUpdate,
                        containerColor = Color.Unspecified,
                        textColor = Color.Unspecified,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(vertical = 20.dp)
                    .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(10.dp))
            ) {
                Column {
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(color = colorResource(id = R.color.Loan_screen_background1).copy(0.2f))
                            .padding(8.dp)
                    ) {
                        CustomText(title = stringResource(id = R.string.transportation_details, currentProductToUpdate))
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        dealCreationViewModel.transportList.forEach { transportCategory ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .height(60.dp)
                                    .width(160.dp)
                                    .selectable(
                                        selected = selectedTransportToUpdate == transportCategory,
                                        onClick = { selectedTransportToUpdate = transportCategory })
                            ) {
                                RadioButton(
                                    selected = selectedTransportToUpdate == transportCategory,
                                    onClick = { selectedTransportToUpdate = transportCategory },
                                    colors = RadioButtonDefaults.colors(colorResource(id = R.color.Deal_addFarmer_radio_button))
                                )

                                Text(
                                    text = transportCategory,
                                    fontSize = 20.sp,
                                    fontFamily = tigrinyaFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    ) {
                        CustomText(title = stringResource(id = R.string.transportation_cost, ":"), fontSize = 22.sp)
                        Spacer(modifier = Modifier.padding(12.dp))
                        DealOutlinedTextField(
                            value = transportationCostToUpdate,
                            onValueChanged = { transportationCostToUpdate = it }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .border(1.dp, colorResource(id = R.color.Deal_addFarmer_box_border), RoundedCornerShape(10.dp))
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp, horizontal = 16.dp)
                ) {
                    CustomText(title = stringResource(id = R.string.commission_kg_per_gabya), fontSize = 22.sp)
                    Spacer(modifier = Modifier.padding(12.dp))
                    DealOutlinedTextField(
                        value = kgCommissionToUpdate,
                        onValueChanged = { kgCommissionToUpdate = it },
                        imeAction = ImeAction.Done
                    )
                }
            }

            Spacer(modifier = Modifier.padding(10.dp))

            val transportCost = transportationCostToUpdate.toDoubleOrNull()
            val kgCommission = kgCommissionToUpdate.toDoubleOrNull()

            val isChanged = currentProductToUpdate != productWithCommissions.product.productName || selectedTransportToUpdate != productWithCommissions.product.selectedTransportDeal
                    || transportationCostToUpdate != productWithCommissions.product.productTransportation.toString() || kgCommissionToUpdate != productWithCommissions.product.kgCommission.toString()

            Button(
                onClick = {

                    dealCreationViewModel.updateProduct(
                        Product(
                            productId,
                            currentProductToUpdate,
                            selectedTransportToUpdate,
                            transportCost!!,
                            kgCommission!!,
                            productWithCommissions.product.farmerIdFk
                        )
                    )
                    Toast.makeText(mContext, R.string.product_updated_successfully, Toast.LENGTH_SHORT).show()
                    navController.navigateUp()
                },
                enabled = isChanged && transportCost != null && transportCost >= 0 && kgCommission != null && kgCommission >= 0 && currentProductToUpdate.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                colors = ButtonDefaults.buttonColors(
                    contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                    containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.update_product),
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    color = Color.Black
                )
            }
        }
    }
}