package com.example.wedihagosbusinessmodel1.ui.dailySells.homeSell

import androidx.annotation.DrawableRes
import com.example.wedihagosbusinessmodel1.R

data class SellsCategory(
    @DrawableRes val  icon: Int,
    val title: Int

)

val sellsCategoryList = listOf(
    SellsCategory(R.drawable.code, R.string.code_header),
    SellsCategory(R.drawable.sells, R.string.sells),
    SellsCategory(R.drawable.farmer_payment, R.string.farmer_payment),
    SellsCategory(R.drawable.profit1, R.string.profit),
    SellsCategory(R.drawable.factur, R.string.factur),
    SellsCategory(R.drawable.expenses2, R.string.expenses),
    SellsCategory(R.drawable.report, R.string.report)
)


