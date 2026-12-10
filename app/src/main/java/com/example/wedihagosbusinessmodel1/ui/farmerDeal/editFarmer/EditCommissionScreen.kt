package com.example.wedihagosbusinessmodel1.ui.farmerDeal.editFarmer

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.twotone.CheckBox
import androidx.compose.material.icons.twotone.CheckBoxOutlineBlank
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.CustomText
import com.example.wedihagosbusinessmodel1.components.DeleteAllButton
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Commission
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.UiEvent
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.CommissionText
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealCreationViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealOutlinedTextField
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun EditCommissionScreen(
    productId: Int,
    farmerName: String,
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel
) {

    val getProductsWithCommissionsById by dealCreationViewModel.getProductWithCommissionsById(productId).collectAsStateWithLifecycle(initialValue = null)
    val productWithCommissions = getProductsWithCommissionsById ?: return

    val sellRangeList = remember(productWithCommissions.commissions) { productWithCommissions.commissions.map { it.sellsAbove } }

    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(commission: Commission) : Boolean {
        return longSelectedIds.contains(commission.commissionId)
    }

    fun toggleLongSelection(commission: Commission) {
        if (longSelectedIds.contains(commission.commissionId)) longSelectedIds.remove(commission.commissionId)
        else longSelectedIds.add(commission.commissionId)
    }

    var editTarget by remember { mutableStateOf<Commission?>(null) }
    var deleteTarget by remember { mutableStateOf<Commission?>(null) }

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        dealCreationViewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> {
                    snackBarController.showSnackbar(event.text)
                }
                is UiEvent.Error -> {
                    snackBarController.showSnackbar("Error: ${event.reason}")
                }
            }
        }
    }

    BackHandler {
        navController.navigateUp()
        dealCreationViewModel.resetCommissionEdit()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_commission_deal_update),
                backgroundRes = colorResource(id = R.color.Deal_addFarmer_appbar_background).copy(0.9f),
                onBackNavClicked = {
                    navController.navigateUp()
                    dealCreationViewModel.resetCommissionEdit()
                },
                actions = {
                    TopBarIcon(
                        icon = Icons.Rounded.Done,
                        onClick = {
                            Toast.makeText(mContext, R.string.commission_updated_successfully, Toast.LENGTH_SHORT).show()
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
                .padding(10.dp)
        ) {
            Text(
                text = stringResource(id = R.string.farmer_name, farmerName),
                fontSize = 26.sp,
                fontFamily = tigrinyaFontFamily,
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline
            )

            Spacer(modifier = Modifier.padding(10.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .border(
                        1.dp, colorResource(id = R.color.Deal_addFarmer_box_border),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(16.dp)
            ) {
                CustomText(title = stringResource(id = R.string.product, productWithCommissions.product.productName), fontSize = 22.sp)
            }

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .border(
                        1.dp,
                        colorResource(id = R.color.Deal_addFarmer_box_border),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(16.dp)
            ) {
                CustomText(title = stringResource(id = R.string.sells_range), fontSize = 22.sp)
                Spacer(modifier = Modifier.width(12.dp))
                DealOutlinedTextField(
                    value = dealCreationViewModel.sellsRangeState,
                    onValueChanged = { dealCreationViewModel.sellsRangeState = it }
                )
            }

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .border(
                        1.dp, colorResource(id = R.color.Deal_addFarmer_box_border),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(16.dp)

            ) {
                CustomText(title = stringResource(id = R.string.sells_commission), fontSize = 22.sp)
                Spacer(modifier = Modifier.width(12.dp))
                DealOutlinedTextField(
                    value = dealCreationViewModel.sellsCommissionState,
                    onValueChanged = { dealCreationViewModel.sellsCommissionState = it },
                    imeAction = ImeAction.Done
                )
            }

            Spacer(modifier = Modifier.padding(10.dp))

            val sellsRange = dealCreationViewModel.sellsRangeState.toDoubleOrNull()
            val sellsCommission = dealCreationViewModel.sellsCommissionState.toDoubleOrNull()

            Button(
                onClick = {
                    if (sellsRange in sellRangeList) {
                        snackBarController.showSnackbar(mContext.getString(R.string.conflict_sell_range))
                        return@Button
                    }

                    dealCreationViewModel.addCommission(
                        Commission(
                            sellsAbove = sellsRange!!,
                            commissionSells = sellsCommission!!,
                            productIdFk = productWithCommissions.product.productId
                        )
                    )

                    dealCreationViewModel.resetCommissionEdit()
                    Toast.makeText(mContext, R.string.commission_added_successfully, Toast.LENGTH_SHORT).show()
                },
                enabled = sellsRange != null && sellsRange >= 0 && sellsCommission != null && sellsCommission >= 0,
                modifier = Modifier.fillMaxWidth(0.6f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color = colorResource(id = R.color.Deal_addFarmer_button_border)),
                colors = ButtonDefaults.buttonColors(
                    contentColor = colorResource(id = R.color.Deal_addFarmer_button_text_background),
                    containerColor = colorResource(id = R.color.Deal_addFarmer_button_background)
                )
            ) {
                Text(
                    text = stringResource(id = R.string.update_commission),
                    fontSize = 20.sp,
                    fontFamily = tigrinyaFontFamily,
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.padding(20.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                CustomText(
                    title = stringResource(id = R.string.commission_list_of, productWithCommissions.product.productName),
                    fontSize = 23.sp,
                    textDecoration = TextDecoration.Underline
                )

                if (longSelectedIds.size >= 2) {
                    DeleteAllButton(
                        title = if (longSelectedIds.size == productWithCommissions.commissions.size) stringResource(id = R.string.delete_all_commission)
                        else stringResource(id = R.string.delete_selected_commission, longSelectedIds.size),
                        onClick = { showDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (productWithCommissions.commissions.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(color = Color.LightGray)
                        .padding(10.dp)
                ) {
                    CustomText(title = stringResource(id = R.string.empty_commission_list, productWithCommissions.product.productName))
                }
            } else {

                val sortedCommission = remember(productWithCommissions) { productWithCommissions.commissions.sortedBy { it.sellsAbove } }

                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    modifier = Modifier.heightIn(max = 600.dp)
                ) {
                    items(sortedCommission, key = { commission -> commission.commissionId }) { commission ->
                        SellsRangeAndCommissionContainer(
                            commission = commission,
                            isLongSelected = isLongSelected(commission),
                            onClick = { if (longSelectedIds.isNotEmpty()) toggleLongSelection(commission) },
                            onLongClicked = { toggleLongSelection(commission) },
                            onEditClick = { editTarget = commission },
                            onDeleteClick = { deleteTarget = commission },
                            showDelUpdIcon = isLongSelected(commission) && longSelectedIds.size == 1,
                            showCheckBox = longSelectedIds.size >= 2
                        )
                    }
                }

                if (editTarget != null) {
                    val commission = editTarget!!
                    EditCommissionDialog(
                        commission = commission,
                        onDismiss = { editTarget = null },
                        onConfirm = { newCommission ->
                            val isSellRangeExist = newCommission.sellsAbove in sellRangeList.filterNot { it == commission.sellsAbove }

                            if (isSellRangeExist) {
                                snackBarController.showSnackbar(mContext.getString(R.string.conflict_sell_range))
                                return@EditCommissionDialog
                            }

                            dealCreationViewModel.updateCommission(newCommission)

                            Toast.makeText(mContext, R.string.commission_updated_successfully, Toast.LENGTH_SHORT).show()
                            longSelectedIds.clear()
                            editTarget = null
                        }
                    )
                }

                if (deleteTarget != null) {
                    val commission = deleteTarget!!
                    CustomAlertDialog(
                        content = stringResource(id = R.string.delete_content_commission),
                        onDismiss = { deleteTarget = null },
                        onConfirm = {
                            dealCreationViewModel.deleteCommission(commission)
                            longSelectedIds.remove(commission.commissionId)
                            deleteTarget = null
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.padding(10.dp))
        }
    }

    if (showDialog) {
        val selectedCommissions = productWithCommissions.commissions.filter { it.commissionId in longSelectedIds }
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_multiple_commission,longSelectedIds.size),
            onDismiss = { showDialog = false },
            onConfirm = {
                dealCreationViewModel.deleteMultipleCommissions(selectedCommissions)
                showDialog = false
                longSelectedIds.clear()
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SellsRangeAndCommissionContainer(
    commission: Commission,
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
            .padding(2.dp)
            .fillMaxWidth(0.49f)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isLongSelected) colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(
                    0.5f
                )
                else (Color.Transparent)
            )
            .border(0.7.dp, Color.Black.copy(0.27f), RoundedCornerShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClicked)
            .padding(12.dp)
    ) {
        if (showDelUpdIcon) {
            IconButton(onClick = onEditClick, modifier = Modifier.size(22.dp)) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null
                )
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

        CommissionText( title = stringResource(id = R.string.sells_above,commission.sellsAbove))
        CommissionText( title = stringResource(id = R.string.commission,": ${commission.commissionSells}"))

        if (showDelUpdIcon) {
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(22.dp)) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = null
                )
            }
        }
    }
}


@Composable
fun EditCommissionDialog(
    commission: Commission,
    onDismiss: () -> Unit,
    onConfirm: (Commission) -> Unit,
) {

    var sellRangeToUpdate by rememberSaveable(commission) { mutableStateOf(commission.sellsAbove.toString()) }
    var sellCommissionToUpdate by rememberSaveable(commission) { mutableStateOf(commission.commissionSells.toString()) }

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
                            text = stringResource(id = R.string.update_commission),
                            textDecoration = TextDecoration.Underline,
                            fontSize = 20.sp,
                            fontFamily = tigrinyaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            color = colorResource(id = R.color.Detail_Deal_card_background)
                        )

                        IconButton(onClick = onDismiss) {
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
                            label = { Text(text = stringResource(id = R.string.sells_range), fontFamily = tigrinyaFontFamily) },
                            value = sellRangeToUpdate,
                            onValueChange = { sellRangeToUpdate = it },
                            modifier = Modifier.fillMaxWidth(0.9f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent.copy(0.04f),
                                unfocusedContainerColor = Color.Transparent.copy(0.04f),
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            textStyle = TextStyle(
                                fontSize = 20.sp,
                                fontFamily = tigrinyaFontFamily
                            )
                        )

                        Spacer(modifier = Modifier.padding(4.dp))

                        TextField(
                            label = { Text(text = stringResource(id = R.string.sells_commission),
                                fontFamily = tigrinyaFontFamily) },
                            value = sellCommissionToUpdate,
                            onValueChange = { sellCommissionToUpdate = it } ,
                            modifier = Modifier.fillMaxWidth(0.9f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent.copy(0.04f),
                                unfocusedContainerColor = Color.Transparent.copy(0.04f),
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            textStyle = TextStyle(
                                fontSize = 20.sp,
                                fontFamily = tigrinyaFontFamily),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            )
                        )
                        Spacer(modifier = Modifier.padding(8.dp))

                        val sellRange = sellRangeToUpdate.toDoubleOrNull()
                        val sellCommission = sellCommissionToUpdate.toDoubleOrNull()

                        val isChanged = sellRange != commission.sellsAbove || sellCommission != commission.commissionSells

                        Button(
                            onClick = { onConfirm(Commission(commission.commissionId, sellRange!!, sellCommission!!, commission.productIdFk)) },
                            enabled = isChanged && sellRange != null && sellRange >= 0 && sellCommission != null && sellCommission >= 0 ,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.update_commission),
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