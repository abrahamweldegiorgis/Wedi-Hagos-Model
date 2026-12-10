package com.example.wedihagosbusinessmodel1.ui.gabyaManagment

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.components.searchField.CustomSearchFieldStatusAware
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GabyaScreen(
    navController: NavController,
    gabyaViewModel: GabyaViewModel,
) {
    val sellsList by gabyaViewModel.allSells.collectAsStateWithLifecycle()
    val filteredSellsList by gabyaViewModel.filteredGabyaSells.collectAsStateWithLifecycle()
    val latestRepeatedGabyas by gabyaViewModel.latestRepeatedGabyasWithDate.collectAsStateWithLifecycle()
    val updateIds by gabyaViewModel.updatingSellIds.collectAsStateWithLifecycle()


    // States for search
    val searchQuery by gabyaViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchCategory by gabyaViewModel.searchCategory.collectAsStateWithLifecycle()

    val optionLabels = GabyaFilterCategory.entries.map { it.label() }
    val labelToCategory = remember(optionLabels) {
        optionLabels.zip(GabyaFilterCategory.entries).toMap()
    }

    val isReturnedOptions = listOf(
        stringResource(id = R.string.returned),
        stringResource(id = R.string.not_returned)
    )


    // NEW: flagged lists for badge + dialog
    val flagged by gabyaViewModel.flaggedGabyas.collectAsStateWithLifecycle()
    val grouped by gabyaViewModel.flaggedGabyasGrouped.collectAsStateWithLifecycle()
    val flaggedCount = flagged.size
    val showBadge = flaggedCount > 0

    var showFlaggedDialog by remember { mutableStateOf(false) }

    val windowInfo = rememberWindowInfo()

    Scaffold(
        containerColor = colorResource(id = R.color.black).copy(1f),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_gabya_screen),
                backgroundRes = colorResource(id = R.color.deal_screen_appbar_background).copy(0.5f),
                onBackNavClicked = {
                    navController.navigateUp()
                    gabyaViewModel.resetSearch()
                },
                actions = {
                    AnimatedVisibility(
                        visible = showBadge,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut()
                    ){
                        BadgedBox(
                            badge = { Badge{ Text(text = flaggedCount.toString()) } },
                            modifier = Modifier.padding(end = 10.dp)
                        ){
                            IconButton(onClick = { showFlaggedDialog = true } ) {
                                Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 4.dp, end = 4.dp)
        ) {
            if (sellsList.isEmpty()) {
                EmptyItems(
                    message = stringResource(id = R.string.empty_gabya_list),
                    backgroundColor = Color.Transparent,
                    textColor = colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
                )
            } else {
                CustomSearchFieldStatusAware(
                    searchQuery = searchQuery,
                    onSearchQueryChange = gabyaViewModel::setSearchQuery,
                    searchCategory = searchCategory.label(),
                    onSearchCategoryChange = { selectedLabel ->
                        labelToCategory[selectedLabel]?.let {
                            gabyaViewModel.setSearchCategory(it)
                            gabyaViewModel.setSearchQuery("")
                        }
                    },
                    searchOptions = optionLabels,
                    width = searchCategory.width,
                    queryLabel = GabyaFilterCategory.GabyaIsCompleted.label(),
                    queryOptions = isReturnedOptions,
                    placeholderText = stringResource(id = R.string.select_gabya_status),
                    placeholderColor = Color.Cyan,
                    textColor = Color.Cyan,
                    cursorColor = Color.Cyan,
                    modifier = Modifier
                        .padding(start = 6.dp, end = 6.dp, top = 6.dp)
                        .fillMaxWidth()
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


                val columnCount = if (windowInfo.screenWidthInfo is WindowInfo.WindowType.Compact) 1 else 2
                val isCompact = windowInfo.screenWidthInfo is WindowInfo.WindowType.Compact


                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredSellsList, key = { it.sellId }) { sell ->
                        GabyaCard(
                            sell = sell,
                            gabyaViewModel = gabyaViewModel,
                            isCompact = isCompact,
                            latestRepeatedGabyas = latestRepeatedGabyas
                        )
                    }
                }
            }
        }
    }

    if (showFlaggedDialog){
        FlaggedGabyaDialog(
            grouped = grouped,
            onDismiss = { showFlaggedDialog = false },
            onUpdateGabya = { flagged ->
                // Find the sell this flagged item belongs to
                val sell = sellsList.firstOrNull { it.sellId == flagged.id }
                if (sell != null) {
                    // Mark the matching gabya number as completed (true)
                    val updated = sell.gabyaNumberAndIsCompleted.map { pair ->
                        if (pair.first == flagged.number) pair.first to true else pair
                    }
                    gabyaViewModel.updateSellsGabyNumberList(sell, updated)
                }
            },
            updateIds = updateIds
        )
    }
}

@Composable
fun GabyaFilterCategory.label(): String = stringResource(labelRes)

val GabyaFilterCategory.width: Dp get() = widthDp.dp

@Composable
private fun FlaggedGabyaDialog(
    grouped: Map<String, List<FlaggedGabya>>,
    onDismiss: () -> Unit,
    onUpdateGabya: (FlaggedGabya) -> Unit,
    updateIds: Set<Int>,
) {

    val totalItems = grouped.values.sumOf { it.size }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxSize(0.8f),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 1.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        icon = null,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.gabya_attention_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = tigrinyaFontFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).wrapContentWidth(Alignment.CenterHorizontally)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "$totalItems",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        },
        text = {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 8 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 8 }),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(),
                ) {
                    // Sort by number for stable display
                    grouped.toSortedMap().forEach { (number, itemsForNumber) ->
                        // Start of group box (header)
                        item(key = "header_$number") {
                            Surface(
                                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                                tonalElevation = 2.dp,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, start = 0.dp, end = 0.dp)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
                                    )
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "# $number",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = itemsForNumber.size.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Group rows (still lazy items)
                        items(items = itemsForNumber /* add a key */) { flagged ->
                            // Put a surface behind rows to visually connect them
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                val isUpdating = updateIds.contains(flagged.id)

                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {

                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.weight(4f)
                                    ) {
                                        Text(
                                            text = flagged.customerName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )


                                        Text(
                                            text = flagged.date.toShortDateString(),
                                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary)
                                        )
                                    }

                                    Box(
                                        contentAlignment = Alignment.CenterEnd,
                                        modifier = Modifier
                                            .weight(1f)
                                    ) {
                                        if (isUpdating) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        } else {
                                            Text(
                                                text = stringResource(id = R.string.mark_returned),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                                fontFamily = tigrinyaFontFamily,
                                                modifier = Modifier
                                                    .wrapContentWidth(Alignment.End)
                                                    .clickable(onClick = { onUpdateGabya(flagged) })
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(MaterialTheme.colorScheme.onTertiaryContainer)
                                                    .padding(2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // End of group box (footer with rounded bottom)
                        item(key = "footer_$number") {
                            Surface(
                                shape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
                                tonalElevation = 2.dp,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(
                                            bottomStart = 14.dp,
                                            bottomEnd = 14.dp
                                        )
                                    )
                            ) {
                                Spacer(Modifier.height(1.dp)) // just to render the bottom rounded shape
                            }
                            Spacer(Modifier.height(8.dp)) // space between groups
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}
