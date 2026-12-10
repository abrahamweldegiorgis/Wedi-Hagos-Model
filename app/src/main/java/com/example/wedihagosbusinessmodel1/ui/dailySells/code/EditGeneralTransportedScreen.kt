package com.example.wedihagosbusinessmodel1.ui.dailySells.code

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.twotone.CheckBox
import androidx.compose.material.icons.twotone.CheckBoxOutlineBlank
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.ImportantObjects.toLongDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomBasicTextFields
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.CustomTextField
import com.example.wedihagosbusinessmodel1.components.DeleteAllButton
import com.example.wedihagosbusinessmodel1.components.ExposedDropdownInteractiveOutlinedTf
import com.example.wedihagosbusinessmodel1.components.ProductDropDown
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddGeneralTransportedViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.CustomProdQtyGtText
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalMaterialApi::class, ExperimentalLayoutApi::class)
@Composable
fun EditGeneralTransportedScreen(
    generalTransportedId: Int,
    navController: NavController,
    addGeneralTransportedViewModel: AddGeneralTransportedViewModel
) {

    val getGeneralTransportById by addGeneralTransportedViewModel.getCodesByGeneralTransportedById(generalTransportedId).collectAsStateWithLifecycle(initialValue = null)
    val generalTransportedWithCodes = getGeneralTransportById ?: return
    val generalTransported = generalTransportedWithCodes.generalTransported
    val codes = generalTransportedWithCodes.codes

    var addressToUpdate by rememberSaveable { mutableStateOf(generalTransported.address) }
    var codeToUpdate by rememberSaveable { mutableStateOf(generalTransported.code) }
    var driverNameToUpdate by rememberSaveable { mutableStateOf(generalTransported.driver) }
    var carTypeToUpdate by rememberSaveable { mutableStateOf(generalTransported.carType) }
    val productWithQuantityListToUpdate = remember { mutableStateListOf<Pair<String, Int>>().apply { addAll(generalTransported.productWithQuantity) } }

    val productNameListToUpdate = remember { ImportantObjects.DEFAULT_PRODUCTS.toMutableStateList().apply { removeAll(generalTransported.productWithQuantity.map { it.first }) } }

    var quantityEditState by rememberSaveable { mutableStateOf("") }
    var currentProductEditState by rememberSaveable { mutableStateOf("") }

    // check if the generalTransported is containing any list of codes or not
    val hasCodes = codes.isNotEmpty()
    // filter all the products that used in the code list
    val usedProductsInCode = codes.map { it.product }.distinct()

    val date = generalTransported.date

    // filter address
    val addressList by addGeneralTransportedViewModel.addressList.collectAsStateWithLifecycle()

    val longSelectedProducts = remember { mutableStateListOf<String>() }

    fun isLongSelected(product: String) : Boolean {
        return longSelectedProducts.contains(product)
    }

    fun toggleLongSelection(product: String){
        if (longSelectedProducts.contains(product)) {
            longSelectedProducts.remove(product)
        } else {
            longSelectedProducts.add(product)
        }
    }

    var editTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var deleteTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val productAlreadyUsed = stringResource(id = R.string.product_already_used)


    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    // State for autocomplete suggestions
    val interactionSource = remember { MutableInteractionSource() }

    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        val commonProducts = usedProductsInCode.intersect(longSelectedProducts.toSet())
        val isProductUsed = commonProducts.isNotEmpty()
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_multiple_product,longSelectedProducts.size),
            onDismiss = { showDialog = false },
            onConfirm = {
                if (isProductUsed) snackBarController.showSnackbar(message = "$productAlreadyUsed - $commonProducts", actionLabel = "Close")
                else {
                    longSelectedProducts.forEach { name ->
                        val idx = productWithQuantityListToUpdate.indexOfFirst { it.first == name }
                        if (idx >= 0) {
                            productWithQuantityListToUpdate.removeAt(idx)
                            if (!productNameListToUpdate.contains(name)) productNameListToUpdate.add(name)
                        }
                    }
                    longSelectedProducts.clear()
                }
                showDialog = false
            }
        )
    }

    BackHandler { navController.navigateUp() }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.update_general_transported),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = { navController.navigateUp() },
                actions = {
                    val iscChanged = generalTransported.address != addressToUpdate || generalTransported.code != codeToUpdate || generalTransported.driver != driverNameToUpdate ||
                            generalTransported.carType != carTypeToUpdate || generalTransported.productWithQuantity != productWithQuantityListToUpdate

                    TopBarIcon(
                        icon = Icons.Default.Done,
                        enabled = iscChanged,
                        onClick = {
                            if (addressToUpdate.isEmpty() || codeToUpdate.isEmpty() || driverNameToUpdate.isEmpty() || carTypeToUpdate.isEmpty() || productWithQuantityListToUpdate.isEmpty()) {
                                snackBarController.showSnackbar(message = mContext.getString(R.string.empty_field_message), actionLabel = "Close")
                                return@TopBarIcon
                            }
                            if (addressToUpdate !in addressList) {
                                snackBarController.showSnackbar(message = mContext.getString(R.string.invalid_address), actionLabel = "Close")
                                return@TopBarIcon
                            }
                            addGeneralTransportedViewModel.updateGeneralTransported(
                                GeneralTransported(
                                    generalTransportedId = generalTransported.generalTransportedId,
                                    address = addressToUpdate,
                                    code = codeToUpdate,
                                    driver = driverNameToUpdate,
                                    carType = carTypeToUpdate,
                                    date = date,
                                    productWithQuantity = productWithQuantityListToUpdate.toList(),
                                    totalQuantity = productWithQuantityListToUpdate.sumOf { it.second }
                                )
                            )
                            navController.navigateUp()
                        }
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp, vertical = 10.dp)

        ) {
            CustomText(title = stringResource(id = R.string.date, date.toLongDateString()), fontSize = 24.sp)
            Spacer(modifier = Modifier.padding(10.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(2f)
                        .padding(horizontal = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center

                    ) {
                        CustomText(title = stringResource(id = R.string.address, ""))

                        if (hasCodes) {
                            ReadOnlyInfoField(
                                value = addressToUpdate,
                                onInfoClicked = { snackBarController.showSnackbar(message = mContext.getString(R.string.address_already_used), actionLabel = "ok") }
                            )
                        } else {
                            ExposedDropdownInteractiveOutlinedTf(
                                value = addressToUpdate,
                                onValueChanged = { addressToUpdate = it },
                                list = addressList,
                                interactionSource = interactionSource,
                                leadingIcon = Icons.Filled.Place
                            )
                        }
                    }
                    Spacer(modifier = Modifier.padding(10.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CustomText(title = stringResource(id = R.string.code, ""))
                        CustomBasicTextFields(
                            value = codeToUpdate,
                            onValueChanged = { codeToUpdate = it }
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(2f)
                        .padding(horizontal = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CustomText(title = stringResource(id = R.string.driver_name, ""))
                        CustomBasicTextFields(
                            value = driverNameToUpdate,
                            onValueChanged = { driverNameToUpdate = it }
                        )
                    }
                    Spacer(modifier = Modifier.padding(10.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CustomText(title = stringResource(id = R.string.car_type, ""))
                        CustomBasicTextFields(
                            value = carTypeToUpdate,
                            onValueChanged = { carTypeToUpdate = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.padding(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                colorResource(id = R.color.Add_Loan_Date_Picker_Date),
                                colorResource(id = R.color.Detail_Loan_Table_Row_Selected1),
                                colorResource(id = R.color.Add_Loan_Date_Picker_Date1)
                            )
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(2f)
                        .padding(horizontal = 16.dp)
                ) {
                    CustomText(title = stringResource(id = R.string.selected_product))
                    Spacer(modifier = Modifier.padding(4.dp))
                    ProductDropDown(
                        value = currentProductEditState,
                        onValueChanged = { currentProductEditState = it },
                        productList = productNameListToUpdate
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1.5f)
                        .padding(horizontal = 16.dp)
                ) {
                    CustomText(title = stringResource(id = R.string.quantity, ""))
                    CustomTextField(
                        value = quantityEditState,
                        onValueChanged = { newQty ->
                            quantityEditState = newQty.filter { it.isDigit() }
                        }
                    )
                }

                Button(
                    onClick = {
                        val qty = quantityEditState.toIntOrNull()
                        if (currentProductEditState.isNotEmpty() && qty != null && qty > 0) {
                            productWithQuantityListToUpdate.add(currentProductEditState to qty)

                            productNameListToUpdate.remove(currentProductEditState)
                            currentProductEditState = ""
                            quantityEditState = ""
                        } else {
                            val msg = if (currentProductEditState.isEmpty()) R.string.select_product else R.string.enter_quantity
                            snackBarController.showSnackbar(mContext.getString(msg))
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        color = colorResource(id = R.color.Deal_addFarmer_button_border)
                    ),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                        containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.add),
                        fontSize = 22.sp,
                        fontFamily = tigrinyaFontFamily
                    )
                }
            }
            Spacer(modifier = Modifier.padding(20.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                CustomText(
                    title = stringResource(id = R.string.product_list_title),
                    fontSize = 23.sp,
                    textDecoration = TextDecoration.Underline
                )
                if (longSelectedProducts.size >= 2) {
                    DeleteAllButton(
                        title = if (longSelectedProducts.size == productWithQuantityListToUpdate.size) stringResource(id = R.string.delete_all_product)
                        else stringResource(id = R.string.delete_selected_Product, longSelectedProducts.size),
                        onClick = { showDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.padding(2.dp))

            if (productWithQuantityListToUpdate.isNotEmpty()) {
                FlowRow(
                    maxItemsInEachRow = 2,
                    verticalArrangement = Arrangement.Center
                ) {
                    productWithQuantityListToUpdate.forEach { pair ->
                        ProductQuantityItem(
                            pair = pair,
                            isLongSelected = isLongSelected(pair.first),
                            onClick = { if (longSelectedProducts.isNotEmpty()) toggleLongSelection(pair.first) },
                            onLongClicked = { toggleLongSelection(pair.first) },
                            onEditClick = { editTarget = pair },
                            onDeleteClick = { deleteTarget = pair },
                            showDelUpdIcon = isLongSelected(pair.first) && longSelectedProducts.size == 1,
                            showCheckBox = longSelectedProducts.size >= 2
                        )
                    }
                }

                if (editTarget != null) {
                    val (prodName, qty) = editTarget!!
                    EditProductQuantityDialog(
                        productName = prodName,
                        currentQuantity = qty,
                        onDismiss = { editTarget = null },
                        onConfirm = { newQuantity ->
                            val quantity = newQuantity.toIntOrNull()
                            if (quantity != null && quantity > 0) {
                                val idx = productWithQuantityListToUpdate.indexOfFirst { it.first == prodName }
                                if (idx >= 0) productWithQuantityListToUpdate[idx] = prodName to quantity
                                longSelectedProducts.clear()
                                editTarget = null
                            } else
                                snackBarController.showSnackbar(message = mContext.getString(R.string.enter_quantity))
                        }
                    )
                }

                if (deleteTarget != null) {
                    val (prodName, _) = deleteTarget!!
                    val isProductUsed = usedProductsInCode.contains(prodName)
                    CustomAlertDialog(
                        content = stringResource(id = R.string.delete_content_product),
                        onDismiss = { deleteTarget = null },
                        onConfirm = {
                            if (isProductUsed) {
                                snackBarController.showSnackbar(message = productAlreadyUsed, actionLabel = "Close")
                            } else {
                                // delete the selected pair from the productWithQuantityListToUpdate
                                val idx = productWithQuantityListToUpdate.indexOfFirst { it.first == prodName }
                                if (idx >= 0) {
                                    productWithQuantityListToUpdate.removeAt(idx)
                                    if (!productNameListToUpdate.contains(prodName)) productNameListToUpdate.add(prodName)
                                }
                                longSelectedProducts.clear()
                            }
                            deleteTarget = null
                        }
                    )
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(color = Color.LightGray)
                        .padding(10.dp)
                ) {
                    CustomText(
                        title = stringResource(id = R.string.empty_product_and_transportation_deal_list),
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProductQuantityItem(
    pair: Pair<String, Int>,
    isLongSelected: Boolean,
    onClick: () -> Unit,
    onLongClicked: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    showDelUpdIcon: Boolean,
    showCheckBox: Boolean
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth(0.45f)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isLongSelected) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.6f)
                else Color.Transparent
            )
            .border(0.7.dp, Color.Black.copy(0.27f), RoundedCornerShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClicked)
            .padding(12.dp)
    ) {
        if (showDelUpdIcon) {
            IconButton(onClick = onEditClick, modifier = Modifier.size(22.dp)) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = null)
            }
        }

        if (showCheckBox) {
            IconButton(onClick = onClick, modifier = Modifier.size(22.dp)) {
                Icon(
                    imageVector = if (isLongSelected) Icons.TwoTone.CheckBox else Icons.TwoTone.CheckBoxOutlineBlank,
                    contentDescription = null,
                    tint = if (isLongSelected) Color.Black.copy(0.7f) else Color.Black
                )
            }
        }

        CustomProdQtyGtText( title = pair.first)
        CustomProdQtyGtText( title = pair.second.toString())

        if (showDelUpdIcon) {
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(22.dp)) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null)
            }
        }
    }
}


@Composable
private fun EditProductQuantityDialog (
    productName: String,
    currentQuantity: Int,
    onDismiss: () -> Unit = {},
    onConfirm: (newQuantity: String) -> Unit = {}
) {
    var quantity by rememberSaveable(productName) { mutableStateOf(currentQuantity.toString()) }

    Dialog(
        onDismissRequest = onDismiss,
        content = {
            LazyColumn(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(
                        1.dp,
                        colorResource(id = R.color.Deal_addFarmer_box_border),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(top = 5.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
            ) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(id = R.string.update_product_and_quantity),
                            textDecoration = TextDecoration.Underline,
                            fontSize = 20.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            color = colorResource(id = R.color.Detail_Deal_card_background)
                        )

                        IconButton(onClick = onDismiss ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.7f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colorResource(id = R.color.white))
                            .padding(10.dp)
                    ) {
                        TextField(
                            label = { Text(text = stringResource(id = R.string.product_header), fontFamily = tigrinyaFontFamily) },
                            value = productName,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(0.9f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent.copy(0.04f),
                                unfocusedContainerColor = Color.Transparent.copy(0.04f),
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            textStyle = TextStyle(
                                fontSize = 20.sp,
                                fontFamily = tigrinyaFontFamily
                            )
                        )

                        Spacer(modifier = Modifier.padding(4.dp))

                        TextField(
                            label = { Text(text = stringResource(id = R.string.quantity_header), fontFamily = tigrinyaFontFamily) },
                            value = quantity,
                            onValueChange = { new ->
                                quantity = new.filter { it.isDigit() } } ,
                            modifier = Modifier.fillMaxWidth(0.9f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent.copy(0.04f),
                                unfocusedContainerColor = Color.Transparent.copy(0.04f),
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            textStyle = TextStyle(
                                fontSize = 20.sp,
                                fontFamily = tigrinyaFontFamily
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            )
                        )
                        Spacer(modifier = Modifier.padding(8.dp))

                        Button(
                            onClick = { onConfirm(quantity) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.update),
                                fontSize = 18.sp,
                                fontFamily = tigrinyaFontFamily,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    )
}



@Composable
fun ReadOnlyInfoField(value: String, onInfoClicked: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Transparent)
            .padding(horizontal = 8.dp)
    ) {
        Text(
            text = value,
            modifier = Modifier.weight(1f).padding(12.dp),
            style = TextStyle(fontSize = 20.sp, fontFamily = tigrinyaFontFamily)
        )
        IconButton(onClick = onInfoClicked) {
            Icon(imageVector = Icons.Outlined.Info, contentDescription = null, tint = colorResource(id = R.color.Deal_addFarmer_button_border_onFocused))
        }
    }
}