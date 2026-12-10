package com.example.wedihagosbusinessmodel1.ui.dailySells.farmerFactur

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wedihagosbusinessmodel1.ImportantObjects.FARMER_PAYMENT_STATUS
import com.example.wedihagosbusinessmodel1.ImportantObjects.IN_PROGRESS
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator.FarmerFacturPdfDocument
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchFieldStatusAware
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

@Composable
fun FarmerFacturScreen(
    date: LocalDate,
    product: String,
    farmerFacturViewModel: FarmerFacturViewModel
) {

    LaunchedEffect(date, product) {
        farmerFacturViewModel.setFacturQuery(date, product)
        farmerFacturViewModel.resetSearch()
    }

    val farmerPayments by farmerFacturViewModel.farmerPaymentForDateAndProduct.collectAsStateWithLifecycle()
    val filteredFarmerPayments by farmerFacturViewModel.filteredFactursByDateAndProduct.collectAsStateWithLifecycle()

    val searchQuery by farmerFacturViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by farmerFacturViewModel.searchCategory.collectAsStateWithLifecycle()

    //getFarmerPaymentList by date for pdf document
    val farmerPaymentsByDateForPdf by farmerFacturViewModel.farmerPaymentsByDate.collectAsStateWithLifecycle()

    val optionLabels = FacturSearchCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(FacturSearchCategory.entries).toMap()
    }

    val windowInfo = rememberWindowInfo()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val pdfDocumentGenerator = remember(ctx) {  FarmerFacturPdfDocument(ctx) }
    val isRenderingPdf = rememberSaveable { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, end = 8.dp)
    ) {
        if (farmerPayments.isEmpty()) {
            EmptyItems1(message = stringResource(id = R.string.empty_farmer_factur_list, product))
        } else {
            if (farmerPayments.filterNot { it.status == IN_PROGRESS }.isEmpty()) {
                EmptyItems1(message = stringResource(id = R.string.pending_farmer_factur_list, product))
            } else {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    CustomSearchFieldStatusAware(
                        searchQuery = searchQuery,
                        onSearchQueryChange = farmerFacturViewModel::setSearchQuery,
                        searchCategory = searchCategory.label(),
                        onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let(farmerFacturViewModel::setSearchCategory) },
                        searchOptions = optionLabels,
                        width = searchCategory.width,
                        queryLabel = FacturSearchCategory.Status.label(),
                        placeholderText = stringResource(id = R.string.select_status),
                        queryOptions = FARMER_PAYMENT_STATUS,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(onClick = {
                        scope.launch {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                if (!Environment.isExternalStorageManager()) {
                                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                    intent.data = Uri.fromParts("package", ctx.packageName, null)
                                    ctx.startActivity(intent)
                                    return@launch
                                }
                            }

                            // save to custom directory (requires WRITE_EXTERNAL_STORAGE permission)
                            val customDir = File(Environment.getExternalStorageDirectory(), "WediHagos214L")

                            isRenderingPdf.value = true

                            try {
                                 withContext(Dispatchers.IO) {
                                    pdfDocumentGenerator.generateFarmerFacturPdf(farmerPaymentsByDateForPdf, customDir.toString(),  false)
                                    pdfDocumentGenerator.generateFarmerFacturPdf(farmerPaymentsByDateForPdf, customDir.toString(),  true)
                                }
                            } catch (t: Throwable){
                                Toast.makeText(ctx, "Failed to generate pdf", Toast.LENGTH_SHORT).show()
                            } finally {
                                isRenderingPdf.value = false
                            }
                        }
                    },
                        enabled = !isRenderingPdf.value
                    ) {
                        if (!isRenderingPdf.value) {
                            Icon(imageVector = Icons.Rounded.Print, contentDescription = null,tint = Color.Black)
                        } else {
                            CircularProgressIndicator(
                                color = colorResource(id = R.color.Add_Loan_Date_Picker_Date),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                val groupFarmerPaymentsByCode = remember(farmerPayments) {  farmerPayments.groupBy { it.code } }
                val groupFilteredFarmerPaymentsByCode = remember(filteredFarmerPayments) { filteredFarmerPayments.groupBy { it.code } }

                val columnCount by remember(windowInfo) {
                    derivedStateOf { if (windowInfo.screenWidthInfo is WindowInfo.WindowType.Expanded) 2 else 1 }
                }

                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(groupFilteredFarmerPaymentsByCode.toList(), key = { (code, _) -> code }) { (code, payments) ->
                        FarmerFacturCard(
                            code = code,
                            farmerPayments = payments,
                            allFarmerPayments = groupFarmerPaymentsByCode[code] ?: emptyList()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FacturSearchCategory.label(): String = stringResource(labelRes)

val FacturSearchCategory.width: Dp get() = widthDp.dp
