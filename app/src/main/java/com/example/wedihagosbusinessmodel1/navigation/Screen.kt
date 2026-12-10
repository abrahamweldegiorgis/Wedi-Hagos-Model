package com.example.wedihagosbusinessmodel1.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {

    // Root/Home Screen
    @Serializable
    data object HomeGraph : Screen

    // Daily Sells Screens
    @Serializable
    data object DailySellsGraph : Screen
    @Serializable
    data object FirstHomeDailySells : Screen
    @Serializable
    data object SearchScreen : Screen
    @Serializable
    data class HomeSells(val date: String) : Screen
    @Serializable
    data class AddGeneralTransported(val date: String) : Screen
    @Serializable
    data class EditGeneralTransported(val generalTransportedId: Int) : Screen
    @Serializable
    data class Code(val generalTransportedId: Int) : Screen
    @Serializable
    data class AddCode(val generalTransportedId: Int) : Screen
    @Serializable
    data class EditCode(val codeId: Int) : Screen
    @Serializable
    data class AddSells(val date: String, val product: String) : Screen
    @Serializable
    data class EditSells(val sellId: Int) : Screen

    // Gabya Screen
    @Serializable
    data object Gabya : Screen

    // Transaction Screens
    @Serializable
    data object Transaction : Screen

    // Loan Screens
    @Serializable
    data object LoanGraph : Screen
    @Serializable
    data object FarmerLoan : Screen
    @Serializable
    data class AddLoan(val farmerId: Int) : Screen
    @Serializable
    data class EditLoan(val loanId: Int) : Screen
    @Serializable
    data class DetailLoanTab(val farmerId: Int) : Screen

    // Farmer Deal Screens
    @Serializable
    data object FarmerDealGraph : Screen
    @Serializable
    data object FarmerDeal : Screen
    @Serializable
    data object AddFarmer : Screen
    @Serializable
    data class AddProduct(val farmerName: String) : Screen
    @Serializable
    data class AddCommission(val farmerName: String, val productName: String) : Screen
    @Serializable
    data class EditFarmer(val farmerId: Int) : Screen
    @Serializable
    data class EditProduct(val productId: Int) : Screen
    @Serializable
    data class EditCommission(val productId: Int, val farmerName: String) : Screen
    @Serializable
    data class DetailDeal(val farmerId: Int) : Screen
    @Serializable
    data class DetailDeal2(val productId: Int, val farmerName: String) : Screen
    @Serializable
    data class AddMoreProduct(val farmerId: Int) : Screen
    @Serializable
    data class AddMoreCommission(val productName: String, val farmerName: String) : Screen

    // Note Screens
    @Serializable
    data object NoteGraph : Screen
    @Serializable
    data object Note : Screen
    @Serializable
    data object AddNote : Screen
    @Serializable
    data class EditNote(val noteId: Int) : Screen

    // WorkFlow Screens
    @Serializable
    data object WorkFlow : Screen

}
