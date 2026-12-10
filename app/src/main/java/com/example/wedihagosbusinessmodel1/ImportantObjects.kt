package com.example.wedihagosbusinessmodel1

import android.content.Context
import android.graphics.Bitmap
import android.print.PrintAttributes
import android.print.PrintManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator.PdfDocumentAdapter
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.NumberFormat
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

object ImportantObjects {

    fun requireBiometricAuth(promptManager: BiometricPromptManager, onUnlock: () -> Unit){
        promptManager.showBiometricPrompt(
            title = "Biometric Authentication",
            description = "Please authenticate to continue",
            onSucceeded = { _ -> onUnlock() }
        )
    }

    fun Double.roundTo2Decimals(): Double {
        return (this * 100.0).roundToInt() / 100.0
    }


    fun Double.toFormattedString(): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
        return formatter.format(this)
    }

    fun Int.toFormattedString(): String {
        val formatter = NumberFormat.getIntegerInstance(Locale.US)
        return formatter.format(this)
    }

    fun formatWithCommas(amount: Double): String {
        val formatter = NumberFormat.getInstance(Locale.US)
        return formatter.format(amount)
    }

    fun LocalDate.toLongDateString(): String {
        val formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")
        return this.format(formatter)
    }

    fun LocalDate.toShortDateString(): String {
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        return this.format(formatter)
    }

    fun convertGabyaStringToList(gabyaString: String): List<Pair<String, Boolean>> {
        return gabyaString.split(",|\\s+".toRegex()) // Split the string by commas or space
            .map { it.trim() } // Trim whitespace from each gabya number
            .filter { it.isNotEmpty() } // Filter out empty strings
            .map { it to false } // Create a Pair with the gabya number and false
    }

    fun mergeGabyaStringToLists(oldList: List<Pair<String, Boolean>>, newString: String): List<Pair<String, Boolean>> {
        // Create lookup map from old list
        val existingValues = oldList.associate { it.first to it.second }

        return newString.split(",|\\s+".toRegex()) // Split the string by commas or space
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { gabyaNumber ->
                gabyaNumber to existingValues.getOrDefault(gabyaNumber, false)
            }
    }

     fun bitmapToByteArray(bitmap: Bitmap): ByteArray {
        ByteArrayOutputStream().use { bos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos)
            return bos.toByteArray()
        }
    }

    fun printPdf(context: Context, file: File,printName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val printAdapter = PdfDocumentAdapter(context, file)
        printManager.print(printName, printAdapter, PrintAttributes.Builder().build())
    }


    fun shortenMonth(month: Month): Int{
        return when(month){
            Month.JANUARY -> R.string.jan
            Month.FEBRUARY -> R.string.feb
            Month.MARCH -> R.string.mar
            Month.APRIL -> R.string.apr
            Month.MAY -> R.string.may
            Month.JUNE -> R.string.jun
            Month.JULY -> R.string.jul
            Month.AUGUST -> R.string.aug
            Month.SEPTEMBER -> R.string.sep
            Month.OCTOBER -> R.string.oct
            Month.NOVEMBER -> R.string.nov
            Month.DECEMBER -> R.string.dec
        }
    }

    val DEFAULT_PRODUCTS = listOf(
        "ኣራንሺ", "ኮሚደረ", "ፓፓዮ", "ጉዕ", "ዘይትቡን", "ማንጉስ", "ለሚን", "ሽጉርቲ", "ድንሽ","ባናና",
        "ማንዳሪን", "ፐፐሮኒ", "ዙኪኒ", "ካሮት", "ካውሎ", "ዱባ", "ሳላጣ", "ጻዕዳ ሽጉርቲ",
        "ቐይሕ ሱር", "ኣሕምልቲ", "ቱፋሕ", "ኣናንያስ", "ብርቺቕ", "ጅርጅር", "ባሚያ"
    )


    const val PEPPER = "ጉዕ"
    const val PER_KISHA = "ብ ኪሻ"
    const val NOT_AVAILABLE = "ከሻ (ጋብያ የለን)"

    const val PER_KG = "ብ ኪሎ"
    const val PER_GABYA = "ብ ጋብያ"

    const val NOT_FOUND: String = "ኣይተረኽበን"

    const val PENDING: String = "ዘይተወሰነ"
    const val PAID: String = "ተኸፊሉ"
    const val UNPAID: String = "ኣይተኸፍለን"
    const val HALF_PAID: String = "ፍርቒ ተኸፊሉ"
    const val IN_PROGRESS: String = "ኣይተሰርሐን"
    const val LATE_PAYMENT = "ድሒሩ ዝተኸፍለ"
    const val PAYMENT_CLOSED = "ሕሳብ ተዓጽዩ"

    const val DEFAULT_KG_DEDUCTION_PER_GABYA = 10.0
    const val MORTGAGE_PER_GABYA = 200.0

    const val EXCESS = "ዝያዳ"
    const val LOSS = "ጎደሎ"
    const val ZERO_VARIANCE = "ዜሮ ፍልልይ"

    const val UNRETURNED_GABYA = "ዘይተመልሰ ጋብያ"
    const val RETURNED_GABYA = "ዝተመልሰ ጋብያ"

    const val DEPOSIT = "ዝተቐመጠ ገንዘብ"
    const val WITHDRAWAL = "ዝወጸ ገንዘብ"

    // Sell status list
    val SELL_STATUS = listOf(
        PENDING,
        PAID,
        UNPAID
    )

    val ALL_SELL_STATUS = listOf(
        PENDING,
        PAID,
        UNPAID,
        LATE_PAYMENT
    )


    // Farmer payment status list
    val FARMER_PAYMENT_STATUS = listOf(
        IN_PROGRESS,
        PAID,
        UNPAID,
        HALF_PAID
    )

    val ALL_FARMER_PAYMENT_STATUS = listOf(
        IN_PROGRESS,
        PAID,
        UNPAID,
        HALF_PAID,
        PAYMENT_CLOSED
    )

    val TRANSPORT_LIST = listOf(
        PER_KG,
        PER_GABYA
    )

    val LOSS_EXCESS_LIST = listOf(
        EXCESS,
        LOSS
    )

    val CASH_FLOW_LIST = listOf(
        DEPOSIT,
        WITHDRAWAL
    )


    @Composable
    fun String.statusBackgroundColor(): Color {
        return when (this) {
            PAID -> colorResource(id = R.color.Address_Farmer_card_border1)
            HALF_PAID -> colorResource(id = R.color.Deal_FloatingButton_background)
            UNPAID -> colorResource(id = R.color.Add_Sells_TextField_background)
            PAYMENT_CLOSED, LATE_PAYMENT -> colorResource(id = R.color.Add_Loan_Date_Picker_Date1).copy(0.9f)
            else -> colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
        }
    }
}