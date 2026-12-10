package com.example.wedihagosbusinessmodel1.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.dailySells.productSells.addSells.BadgeCounts

@Composable
fun CustomTabs(
    allProducts: List<String>,
    selectedIndex: Int,
    badgeCounts: Map<String, BadgeCounts>,
    onTabSelected: (Int) -> Unit
) {
    val tabColor = colorResource(id = R.color.Detail_Loan_Tab_background)
    val white = colorResource(id = R.color.white)

    val tabRowContent: @Composable () -> Unit = {
        allProducts.forEachIndexed { index, product ->
            val counts = badgeCounts[product] ?: BadgeCounts(0, 0)

            Tab(
                text = {
                    ProductTabBadge(
                        product = product,
                        counts = counts
                    )
                },
                selected = selectedIndex == index,
                onClick = { onTabSelected(index) },
                selectedContentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                unselectedContentColor = tabColor,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(
                        if (selectedIndex == index) tabColor.copy(0.9f)
                        else white
                    )
            )
        }
    }

    val dividerColor = tabColor.copy(alpha = 0.12f)

    if (allProducts.size < 8) {
        SecondaryTabRow(
            selectedTabIndex = selectedIndex,
            containerColor = white,
            contentColor = tabColor,
            modifier = Modifier.padding(end = 10.dp),
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedIndex),
                    height = 2.dp,
                    color = tabColor
                )
            },
            divider = { HorizontalDivider(thickness = 1.dp, color = dividerColor) },
            tabs = tabRowContent
        )
    } else {
        SecondaryScrollableTabRow(
            selectedTabIndex = selectedIndex,
            containerColor = white,
            contentColor = tabColor,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedIndex),
                    height = 2.dp,
                    color = tabColor
                )
            },
            divider = { HorizontalDivider(thickness = 1.dp, color = dividerColor) },
            tabs = tabRowContent
        )
    }
}



@Composable
private fun ProductTabBadge(product: String, counts: BadgeCounts) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ){
        CustomText(title = product, fontSize = 18.sp)
        // Badges Row
        if (counts.errorCount > 0 || counts.inProgressCount > 0) {
            Row {
                if (counts.errorCount > 0) {
                    Badge(containerColor = colorResource(R.color.error_badge)) {
                        Text("${counts.errorCount}",color = colorResource(id = R.color.badge_text)) }
                }
                if (counts.inProgressCount > 0) {
                    Badge(containerColor = colorResource(R.color.progress_badge), modifier = Modifier.padding(start = 4.dp)) {
                        Text("${counts.inProgressCount}", color = colorResource(id = R.color.badge_text))
                    }
                }
            }
        }
    }
}
