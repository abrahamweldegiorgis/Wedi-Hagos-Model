package com.example.wedihagosbusinessmodel1.ui.homeApp

import com.example.wedihagosbusinessmodel1.R


data class HomeCategories (
    val icon: Int,
    val title: Int
)



val homeCategoriesList = listOf(
    HomeCategories(R.drawable.daily_sells, R.string.daily_sells),
    HomeCategories(R.drawable.box,R.string.gabya_management),
    HomeCategories(R.drawable.transaction,R.string.transactions),
    HomeCategories(R.drawable.loan,R.string.loans),
    HomeCategories(R.drawable.deal,R.string.deal),
    HomeCategories(R.drawable.note,R.string.note),
    HomeCategories(R.drawable.work_flow,R.string.work_flow)
)
