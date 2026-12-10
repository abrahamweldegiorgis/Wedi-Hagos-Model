package com.example.wedihagosbusinessmodel1.ui.farmerDeal.homeDeal


import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchField
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.DealCreationViewModel
import com.example.wedihagosbusinessmodel1.ui.farmerDeal.addDeal.FarmerDealFilterCategory
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme

@Composable
fun FarmerDealScreen(
    navigateToAddFarmer: () -> Unit,
    navController: NavController,
    dealCreationViewModel: DealCreationViewModel
) {
    val allFarmers by dealCreationViewModel.allFarmersList.collectAsStateWithLifecycle()
    val filteredFarmers by dealCreationViewModel.filteredFarmers.collectAsStateWithLifecycle()

    // States for search
    val searchQuery by dealCreationViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by dealCreationViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = FarmerDealFilterCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(FarmerDealFilterCategory.entries).toMap()
    }

    BackHandler(dealCreationViewModel.isRevealed) {
        dealCreationViewModel.isRevealed = false
        dealCreationViewModel.resetSearch()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.Gabya_background2),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_farmer_deal_screen),
                backgroundRes = colorResource(id = R.color.Loan_screen_background1).copy(0.2f),
                onBackNavClicked = {
                    navController.navigateUp()
                    dealCreationViewModel.isRevealed = false
                    dealCreationViewModel.resetSearch()
                },
                actions = {
                    TopBarIcon(
                        icon = if (dealCreationViewModel.isRevealed) Icons.Outlined.LockOpen else Icons.Rounded.Lock,
                        onClick = { dealCreationViewModel.isRevealed = !dealCreationViewModel.isRevealed },
                        tint = if (dealCreationViewModel.isRevealed) Color.Green else Color.White
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navigateToAddFarmer.invoke() },
                modifier = Modifier
                    .padding(10.dp)
                    .border(
                        1.dp,
                        color = colorResource(id = R.color.Deal_FloatingButton_background),
                        shape = RoundedCornerShape(16.dp)
                    ),
                containerColor = colorResource(id = R.color.Deal_FloatingButton_text),
                contentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                content = { Icon(imageVector = Icons.Default.Add, contentDescription = null) }
            )
        }
    ) {innerPadding ->

        if (allFarmers.isEmpty()) {
            EmptyItems(
                message = stringResource(id = R.string.empty_farmer_deal_list),
                backgroundColor = Color.Transparent,
                textColor = colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            )
        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(color = colorResource(id = R.color.Loan_screen_background1).copy(0.2f))
                    .padding(bottom = 16.dp, top = 4.dp)
            ) {
                item {

                    CustomSearchField(
                        searchQuery = searchQuery,
                        onSearchQueryChange = dealCreationViewModel::setSearchQuery,
                        searchCategory = searchCategory.label(),
                        onSearchCategoryChange = { selectedLabel -> labelToCategory[selectedLabel]?.let { dealCreationViewModel.setSearchCategory(it) } },
                        searchOptions = optionLabels,
                        width = searchCategory.width,
                        placeholderColor = Color.Cyan,
                        textColor = Color.Cyan,
                        cursorColor = Color.Cyan,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                0.3.dp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Cyan.copy(0.4f),
                                        colorResource(id = R.color.Detail_Loan_Table_Header_text13).copy(0.8f)
                                    )
                                ),
                                RoundedCornerShape(10.dp)
                            )
                            .background(Color.Transparent.copy(0.3f))
                    )
                }

                itemsIndexed(items = filteredFarmers, key = { _, farmer -> farmer.farmerId }) { index, farmer ->
                    DealCard(
                        index = index + 1,
                        farmer = farmer,
                        onDeleteClicked = { dealCreationViewModel.deleteFarmer( it) },
                        onNavDetailClicked = { navController.navigate(Screen.DetailDeal(farmer.farmerId)) },
                        isRevealed = dealCreationViewModel.isRevealed,
                    )
                }
            }
        }
    }
}


@Composable
fun FarmerDealFilterCategory.label(): String = stringResource(labelRes)

val FarmerDealFilterCategory.width: Dp get() = widthDp.dp


@Preview
@Composable
private fun FarmerDealScreenPreview() {
    WediHagosBusinessModel1Theme {
        FarmerDealScreen(
            navigateToAddFarmer = {},
            navController = rememberNavController(),
            dealCreationViewModel = DealCreationViewModel()
        )
    }
}