package com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator.FarmerPaymentsPdfDocument
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchFieldStatusAware
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun AllFacturListScreen(
    allFacturListViewModel: AllFacturListViewModel
) {

    val groupedFarmerPayments by allFacturListViewModel.groupedFarmerPayments.collectAsStateWithLifecycle()
    val filteredGroupedFarmerPayments by allFacturListViewModel.filteredGroupedFarmerPayments.collectAsStateWithLifecycle()

    val searchQuery by allFacturListViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by allFacturListViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = AllFacturSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(AllFacturSearchCategory.entries).toMap()
    }
    val statusOptions = listOf(
        stringResource(id = R.string.pending),
        stringResource(id = R.string.paid),
        stringResource(id = R.string.half_paid),
        stringResource(id = R.string.unpaid)
    )

    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    val pdfDocumentGenerator = remember(ctx) { FarmerPaymentsPdfDocument(ctx) }
    val isRenderingPdf = remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { CustomSnackbarHost(snackBarHostState) }
    ){ innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(10.dp)
        ) {
            if (groupedFarmerPayments.isEmpty()) {
                EmptyItems(stringResource(id = R.string.empty_all_factur_list))
            } else {

                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    CustomSearchFieldStatusAware(
                        searchQuery = searchQuery,
                        onSearchQueryChange =  allFacturListViewModel::setSearchQuery ,
                        searchCategory = searchCategory.label(),
                        onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(allFacturListViewModel::setSearchCategory) },
                        searchOptions = optionLabels,
                        width = searchCategory.width,
                        queryLabel = AllFacturSearchCategory.Status.label(),
                        placeholderText = stringResource(id = R.string.select_status),
                        queryOptions = statusOptions,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(onClick = {
                        scope.launch {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                if (!Environment.isExternalStorageManager()) {
                                    val intent =
                                        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                    intent.data =
                                        Uri.fromParts("package", ctx.packageName, null)
                                    ctx.startActivity(intent)
                                    return@launch
                                }
                            }

                            // save to custom directory (requires WRITE_EXTERNAL_STORAGE permission)
                            val customDir = File(Environment.getExternalStorageDirectory(), "WediHagos214L")

                            isRenderingPdf.value = true

                            try {
                                withContext(Dispatchers.IO) {
                                    pdfDocumentGenerator.generateFarmerPaymentPdf(
                                        groupedFarmerPayments.sortedBy { it.date },
                                        customDir.toString()
                                    )
                                }
                            } catch (t: Throwable){
                                snackBarController.showSnackbar("Failed to generate pdf")
                            } finally {
                                isRenderingPdf.value = false
                            }
                        }
                    }) {
                        if (!isRenderingPdf.value) {
                            Icon(imageVector = Icons.Rounded.Print, contentDescription = null,tint = Color.Black)
                        }else{
                            CircularProgressIndicator(
                                color = colorResource(id = R.color.Add_Loan_Date_Picker_Date),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                val headerTableTitlesWithWeight =
                    listOf(
                        Pair(stringResource(id = R.string.date_header), 2f),
                        Pair(stringResource(id = R.string.shared_farmer_name_header), 2.2f),
                        Pair(stringResource(id = R.string.farmer_name_header), 2.2f),
                        Pair(stringResource(id = R.string.product_header), 1.5f),
                        Pair(stringResource(id = R.string.quantity_header), 1.3f),
                        Pair(stringResource(id = R.string.total_header), 2f),
                        Pair(stringResource(id = R.string.status_header), 2f),
                        Pair(stringResource(id = R.string.taker_name_header), 2f),
                        Pair(stringResource(id = R.string.token_date_header), 2f)
                    )

                AllFacturListTable(
                    groupedFarmerPayments = filteredGroupedFarmerPayments,
                    headerTableTitlesWithWeight = headerTableTitlesWithWeight,
                    allFacturListViewModel = allFacturListViewModel,
                    snackBarController = snackBarController
                )
            }
        }
    }
}

@Composable
fun AllFacturSearchCategory.label(): String = stringResource(labelRes)

val AllFacturSearchCategory.width: Dp get() = widthDp.dp
