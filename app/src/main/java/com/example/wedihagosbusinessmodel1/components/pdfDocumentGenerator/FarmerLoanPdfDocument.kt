package com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.ImportantObjects.HALF_PAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNPAID
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.FinalLoanSubmission
import com.example.wedihagosbusinessmodel1.data.entities.relation.FarmerWithLoan
import com.example.wedihagosbusinessmodel1.ui.farmerLoan.detail.finalLoan.GroupedLoanFactur
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.io.source.ByteArrayOutputStream
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.canvas.draw.DashedLine
import com.itextpdf.layout.Document
import com.itextpdf.layout.Style
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.element.LineSeparator
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.HorizontalAlignment
import com.itextpdf.layout.properties.Leading
import com.itextpdf.layout.properties.Property
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import com.itextpdf.layout.properties.VerticalAlignment
import java.io.File
import java.time.LocalDate

class FarmerLoanPdfDocument(
    private val context: Context,
) {

    fun generateFarmerLoanPdf(
        farmerWithLoan: FarmerWithLoan,
        groupedFacturs: List<GroupedLoanFactur>,
        finalLoanSubmission: FinalLoanSubmission,
        customDirPath: String
    ) {

        // Create custom directory structure
        val rootDir = File(customDirPath).also { it.mkdirs() }
        val loanEndedDir = File(rootDir, "Farmer_Loan_Finalized").also { it.mkdirs() }
        val addressDir = File(loanEndedDir, farmerWithLoan.farmer.address).also { it.mkdirs() }
        val farmerNameDir = File(addressDir, farmerWithLoan.farmer.farmerName).also { it.mkdirs() }

        val pdfName = "${farmerWithLoan.farmer.farmerName}_Loan_Finalized_${LocalDate.now().year}_${LocalDate.now().monthValue}_${LocalDate.now().dayOfMonth}.pdf"
        val outPutFile = File(farmerNameDir, pdfName)

        val pdfWriter = PdfWriter(outPutFile)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument, PageSize(595f, 842f)).apply {
            setMargins(15f, 15f, 15f, 15f)
            setProperty(Property.LEADING, Leading(Leading.MULTIPLIED, 1f))

        }

        var success = false
        try {
            val page = pdfDocument.addNewPage()

            val typefaceStream = context.assets.open("fonts/cormorant_garamond_bold_italic.ttf")
            val byteArrayOutputStream = ByteArrayOutputStream()
            typefaceStream.copyTo(byteArrayOutputStream)
            val font = PdfFontFactory.createFont(
                byteArrayOutputStream.toByteArray(),
                PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED
            )

            val fontStream = context.assets.open("fonts/abyssinica_regular.ttf")
            val fontBytes = fontStream.readBytes()
            val font1 = PdfFontFactory.createFont(fontBytes, "Identity-H")

            //farmer Name
            val farmerName = Paragraph("ስም ሓረስታይ: ${farmerWithLoan.farmer.farmerName}")
                .setFont(font1)
                .setFontSize(20f)
                .setUnderline()
                .setTextAlignment(TextAlignment.CENTER)
                .setPaddingTop(10f)

            //address
            val address = Paragraph("ቦታ ሕርሻ: ${farmerWithLoan.farmer.address}")
                .setFont(font1)
                .setFontSize(14f)
                .setTextAlignment(TextAlignment.RIGHT)
                .setFontColor(DeviceRgb(166, 166, 166))


            val farmerNameCell = Cell(1, 2).add(farmerName).setBorder(null)
            val addressCell = Cell(1, 2).add(address).setBorder(null)

            //farmer Detail
            val topSection = Table(2)
                .setMarginLeft(15f)
                .setMarginRight(15f)
                .setWidth(page.pageSize.width - 30f - 30f)
                .addCell(farmerNameCell)
                .addCell(addressCell)

            //farmer Loan Table name
            val farmerLoanTableName = Paragraph("ዝርዝር ለቓሕ ሓረስታይ")
                .setFont(font1)
                .setUnderline()
                .setFontSize(14f)
                .setTextAlignment(TextAlignment.LEFT)
                .setFontColor(DeviceRgb(146, 146, 146))

            val farmerLoanCell = Cell(1, 1).add(farmerLoanTableName).setBorder(null)

            // farmerLoanTable
            val farmerLoanTable = Table(7)
                .setMarginTop(5f)
                .setFont(font1)
                .setWidth(page.pageSize.width - 30f)
                .setBorder(SolidBorder(DeviceRgb(50, 50, 50), 0.6f))
                .addCell(createHeaderCell("ዕለት"))
                .addCell(createHeaderCell("ስም ወሳ"))
                .addCell(createHeaderCell("ዓይነት"))
                .addCell(createHeaderCell("ብዝሒ"))
                .addCell(createHeaderCell("ዋጋ"))
                .addCell(createHeaderCell("ድምር"))
                .addCell(createHeaderCell("ስም ወሃቢ"))

            farmerWithLoan.loans.forEach { loan ->

                val priceFormatted =
                    if (!loan.type.lowercase().contains("ገንዘብ", ignoreCase = true)) {
                        ImportantObjects.formatWithCommas(loan.price)
                    } else {
                        "-"
                    }

                farmerLoanTable.addCell(createContentCell(loan.date.toShortDateString()))
                farmerLoanTable.addCell(createContentCell(loan.taker))
                farmerLoanTable.addCell(createContentCell(loan.type))
                farmerLoanTable.addCell(createContentCell(loan.quantity.toString()))
                farmerLoanTable.addCell(createContentCell(priceFormatted))
                farmerLoanTable.addCell(createContentCell(ImportantObjects.formatWithCommas(loan.total)))
                farmerLoanTable.addCell(createContentCell(loan.giver))

            }

            val grandTotalLoanCell = createHeaderCell("ጠቕላላ ድምር ለቓሕ", 1, 5, DeviceRgb(81, 81, 81))
            val grandTotalLoanValueCell = createHeaderCell(
                ImportantObjects.formatWithCommas(farmerWithLoan.loans.sumOf { it.total }),
                backgroundColor = DeviceRgb(81, 81, 81)
            )
            val remainingTotalLoanCell =
                createHeaderCell("", backgroundColor = DeviceRgb(81, 81, 81))

            farmerLoanTable.addCell(grandTotalLoanCell)
            farmerLoanTable.addCell(grandTotalLoanValueCell)
            farmerLoanTable.addCell(remainingTotalLoanCell)

            //Line Separator
            val line = LineSeparator(
                DashedLine().apply {
                    color = DeviceRgb(166, 166, 166)
                }
            ).setMarginTop(20f).setMarginBottom(10f)

            //farmer Factur Table name
            val farmerFacturTableName = Paragraph("ዝርዝር ፋክቱር ሓረስታይ")
                .setFont(font1)
                .setUnderline()
                .setFontSize(14f)
                .setTextAlignment(TextAlignment.LEFT)
                .setFontColor(DeviceRgb(146, 146, 146))

            val farmerFacturCell = Cell(1, 1).add(farmerFacturTableName).setBorder(null)


            // unpaidAndHalfPaidFacturTable
            val unpaidFacturTable = Table(7)
                .setMarginTop(5f)
                .setFont(font1)
                .setWidth(page.pageSize.width - 30f)
                .setBorder(SolidBorder(DeviceRgb(50, 50, 50), 0.6f))
                .addCell(createHeaderCell("ዕለት መሸጣ"))
                .addCell(createHeaderCell("መፋርቅቲ ሓረስታይ"))
                .addCell(createHeaderCell("ስም ሓረስታይ"))
                .addCell(createHeaderCell("ፍርያት"))
                .addCell(createHeaderCell("ብዝሒ"))
                .addCell(createHeaderCell("ድምር"))
                .addCell(createHeaderCell("ክፍሊት"))


            groupedFacturs.forEach { farmerPayment ->
                val totalPayment = if (farmerPayment.status == "ኣይተኸፍለን") {
                    ImportantObjects.formatWithCommas(farmerPayment.total)
                } else {
                    ImportantObjects.formatWithCommas(farmerPayment.total / 2)
                }

                unpaidFacturTable.addCell(createContentCell(farmerPayment.date.toShortDateString()))
                unpaidFacturTable.addCell(createContentCell(farmerPayment.sharedFarmerName))
                unpaidFacturTable.addCell(createContentCell(farmerPayment.farmerName))
                unpaidFacturTable.addCell(createContentCell(farmerPayment.product))
                unpaidFacturTable.addCell(createContentCell(farmerPayment.quantity.toString()))
                unpaidFacturTable.addCell(createContentCell(totalPayment))
                unpaidFacturTable.addCell(createContentCell(farmerPayment.status))
            }

            val unPaidFacturs = groupedFacturs.filter { it.status == UNPAID }.sumOf { it.total }
            val halfPaidFacturs =
                groupedFacturs.filter { it.status == HALF_PAID }.sumOf { it.total }

            val sumOfQuantity = groupedFacturs.sumOf { it.quantity }
            val sumOfTotal = unPaidFacturs + halfPaidFacturs / 2


            val grandTotalPaymentCell =
                createHeaderCell("ጠቕላላ ሓረስታይ ፋክቱር", 1, 4, backgroundColor = DeviceRgb(81, 81, 81))
            val grandTotalGabyaValueCell = createHeaderCell(
                sumOfQuantity.toFormattedString(),
                backgroundColor = DeviceRgb(81, 81, 81)
            )
            val grandTotalPaymentValueCell = createHeaderCell(
                ImportantObjects.formatWithCommas(sumOfTotal),
                backgroundColor = DeviceRgb(81, 81, 81)
            )
            val remainingTotalFactuCell =
                createHeaderCell("", backgroundColor = DeviceRgb(81, 81, 81))

            unpaidFacturTable.addCell(grandTotalPaymentCell)
            unpaidFacturTable.addCell(grandTotalGabyaValueCell)
            unpaidFacturTable.addCell(grandTotalPaymentValueCell)
            unpaidFacturTable.addCell(remainingTotalFactuCell)

            //Balance Table name
            val balanceTableName = Paragraph("ጠቕላላ ሕሳብ")
                .setFont(font)
                .setUnderline()
                .setFontSize(14f)
                .setTextAlignment(TextAlignment.LEFT)
                .setFontColor(DeviceRgb(146, 146, 146))

            val grandBalanceCell = Cell(1, 1).add(balanceTableName).setBorder(null)

            //Grand Balance Table
            val balanceTable = Table(3)
                .setMarginTop(10f)
                .setMarginBottom(20f)
                .setFont(font1)
                .setWidth(page.pageSize.width - 30f)
                .addCell(
                    createHeaderCell(
                        "ጠቕላላ ዘይተኸፍለ ፋክቱር",
                        backgroundColor = DeviceRgb(2, 62, 125)
                    )
                )
                .addCell(createHeaderCell("ጠቕላላ ለቓሕ", backgroundColor = DeviceRgb(2, 62, 125)))
                .addCell(createHeaderCell("ጠቕላላ ሕሳብ", backgroundColor = DeviceRgb(2, 62, 125)))
                .addCell(createContentCell(ImportantObjects.formatWithCommas(sumOfTotal)))
                .addCell(createContentCell(ImportantObjects.formatWithCommas(farmerWithLoan.loans.sumOf { it.total })))
                .addCell(createContentCell(ImportantObjects.formatWithCommas(sumOfTotal - farmerWithLoan.loans.sumOf { it.total })))


            //farmer balance result
            val farmerBalanceValue = sumOfTotal - farmerWithLoan.loans.sumOf { it.total }
            val balanceResultDescription = if (farmerBalanceValue > 0) {
                "${farmerWithLoan.farmer.farmerName} ተረፍ ሕሳብ ፋክቱር: $ ${
                    ImportantObjects.formatWithCommas(
                        farmerBalanceValue
                    )
                }"
            } else {
                "${farmerWithLoan.farmer.farmerName} ተረፍ ሕሳብ ለቓሕ: -$ ${
                    ImportantObjects.formatWithCommas(
                        -farmerBalanceValue
                    )
                }"
            }

            val balanceResult = Paragraph(balanceResultDescription)
                .setFontSize(14f)
                .setTextAlignment(TextAlignment.CENTER)

            val balanceResultCell = Cell(1, 1).add(balanceResult).setBorder(null).setPadding(5f)

            val balanceResultTable = Table(1)
                .setWidth(page.pageSize.width - 110f)
                .setMarginLeft(40f)
                .setFont(font1)
                .setMarginRight(40f)
                .setBackgroundColor(
                    if (farmerBalanceValue > 0) DeviceRgb(
                        2,
                        62,
                        125
                    ) else DeviceRgb(204, 19, 60)
                )
                .setFontColor(
                    if (farmerBalanceValue > 0) DeviceRgb(255, 255, 255) else DeviceRgb(
                        0,
                        0,
                        0
                    )
                )
                .addCell(balanceResultCell)

            //descriptionBox
            val lines =
                finalLoanSubmission.description.split("\n") // Or use custom word-wrapping logic

            val descriptionTable = Table(UnitValue.createPercentArray(floatArrayOf(1f)))
                .setWidth(page.pageSize.width - 30f)
                .setMarginTop(20f)
                .setFont(font1)

            for (boxLine in lines) {
                val paragraph = Paragraph(boxLine)
                    .setFontSize(12f)
                    .setTextAlignment(TextAlignment.JUSTIFIED)
                    .setPaddingLeft(3f)
                    .setMarginTop(2f)

                val lineCell = Cell().add(paragraph)
                    .setBorder(null)
                    .setBorderBottom(SolidBorder(DeviceRgb(166, 166, 166), 0.5f))

                descriptionTable.addCell(lineCell).setPaddingBottom(15f)
            }

            //lowerSection
            val investorDate = if (finalLoanSubmission.investorDate != null) finalLoanSubmission.investorDate.toShortDateString() else  ""
            val farmerDate = if (finalLoanSubmission.farmerDate != null) finalLoanSubmission.farmerDate.toShortDateString() else  ""

            val backgroundColor = DeviceRgb(157, 157, 157)
            val fontColor = DeviceRgb(104, 104, 104)
            val bottomPadding = 15f


            val lowerSection = Table(UnitValue.createPercentArray(floatArrayOf(2f, 2f, 2f, 2f, 2f, 2f, 2f, 2f, 2f, 2f, 2f, 2f)))
                .setMarginTop(20f)
                .setFont(font1)
                .setWidth(page.pageSize.width - 30f)
                .addCell(createLowerSectionCell(investorDate, backgroundColor))
                .addCell(createLowerSectionCell(""))
                .addCell(createLowerSectionCell(farmerDate, backgroundColor))
                .addCell(
                    createLowerSectionCell(
                        "ዕለት ኣውፋሪ",
                        fontColor = fontColor,
                        bottomPadding = bottomPadding
                    )
                )
                .addCell(createLowerSectionCell("", bottomPadding = bottomPadding))
                .addCell(
                    createLowerSectionCell(
                        "ዕለት ሓረስታይ",
                        fontColor = fontColor,
                        bottomPadding = bottomPadding
                    )
                )

                .addCell(createLowerSectionCell(finalLoanSubmission.investorName, backgroundColor))
                .addCell(createLowerSectionCell(""))
                .addCell(createLowerSectionCell(finalLoanSubmission.farmerName, backgroundColor))
                .addCell(
                    createLowerSectionCell(
                        "ስም ኣውፋሪ",
                        fontColor = fontColor,
                        bottomPadding = bottomPadding
                    )
                )
                .addCell(createLowerSectionCell("", bottomPadding = bottomPadding))
                .addCell(
                    createLowerSectionCell(
                        "ስም ሓረስታይ",
                        fontColor = fontColor,
                        bottomPadding = bottomPadding
                    )
                )

                .addCell(createSignatureImageCell(finalLoanSubmission.investorSignature))
                .addCell(createLowerSectionCell(""))
                .addCell(createSignatureImageCell(finalLoanSubmission.farmerSignature))
                .addCell(createLowerSectionCell("ክታም ኣውፋሪ", fontColor = fontColor))
                .addCell(createLowerSectionCell(""))
                .addCell(createLowerSectionCell("ክታም ሓረስታይ", fontColor = fontColor))


            document.add(topSection)
            document.add(farmerLoanCell)
            document.add(farmerLoanTable)
            document.add(line)
            document.add(farmerFacturCell)
            document.add(unpaidFacturTable)
            document.add(line)
            document.add(grandBalanceCell)
            document.add(balanceTable)
            document.add(balanceResultTable)
            document.add(descriptionTable)
            document.add(lowerSection)
            document.close()

            ImportantObjects.printPdf(context, outPutFile, "FarmerLoan")

            success = true
        } finally {
            runCatching { pdfDocument.close() }
                .onFailure { success = false }
        }

        // Show success toast on the main thread only if generation truly succeeded
        if (success) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    context,
                    "PDF saved: ${outPutFile.absolutePath}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun createHeaderCell(text: String, numbRow: Int = 0, numCol: Int = 0, backgroundColor: DeviceRgb = DeviceRgb(51,51,61)): Cell {

        val borderColor = DeviceRgb(207, 207, 207) // Simulates Color.Black.copy(0.07f)
        val borderWidth = 0.7f // Matches 0.7.dp
        val borderLine = SolidBorder(borderColor, borderWidth)

        val headerTextStyle = Style().apply {
            setFontSize(12f)
            setPadding(2f)
            setFontColor(DeviceRgb(255,255,255))
            setTextAlignment(TextAlignment.CENTER)
        }

        val paragraph = Paragraph(text).addStyle(headerTextStyle)

        return Cell(numbRow,numCol).add(paragraph).apply {
            setBorder(null)
            setBorderTop(borderLine)
            setBorderBottom(borderLine)
            setBorderLeft(borderLine)
            setBorderRight(borderLine)
            setBackgroundColor(backgroundColor)
        }
    }

    private fun createContentCell(text: String): Cell {

        val cellBackground = if (text == "0" || text == "Not Found" || text == "Pending") {
            DeviceRgb(164,19,60)
        }else{
            DeviceRgb(255,255,255)
        }

        val borderColor = DeviceRgb(207, 207, 207) // Simulates Color.Black.copy(0.07f)
        val borderWidth = 0.7f // Matches 0.7.dp
        val borderLine = SolidBorder(borderColor, borderWidth)

        val headerTextStyle = Style().apply {
            setFontSize(11f)
            setPadding(2f)
            setTextAlignment(TextAlignment.CENTER)
        }

        val paragraph = Paragraph(text).addStyle(headerTextStyle)

        return Cell().add(paragraph).apply {
            setBorder(null)
            setBorderTop(borderLine)
            setBorderBottom(borderLine)
            setBorderLeft(borderLine)
            setBorderRight(borderLine)
            setBackgroundColor(cellBackground)
        }
    }

    private fun createLowerSectionCell(text: String,borderColor: DeviceRgb = DeviceRgb(255, 255, 255), fontColor: DeviceRgb = DeviceRgb(0, 0, 0), bottomPadding: Float = 0f): Cell {

        val borderWidth = 0.7f // Matches 0.7.dp
        val borderLine = SolidBorder(borderColor, borderWidth)

        val headerTextStyle = Style().apply {
            setFontSize(12f)
            if (text == "Investor Date" || text == "Farmer Date" || text == "Investor Name" || text == "Farmer Name" || text == "Investor Signature" || text == "Farmer Signature"){
                simulateItalic()
            }
            setPadding(2f)
            setPaddingBottom(bottomPadding)
            setFontColor(fontColor)
            setTextAlignment(TextAlignment.CENTER)
        }

        val paragraph = Paragraph(text).addStyle(headerTextStyle)

        return Cell(1,4).add(paragraph).apply {
            setBorder(null)
            setBorderBottom(borderLine)
        }
    }

    private fun createSignatureImageCell(signatureBytes: ByteArray?): Cell {
        return if (signatureBytes != null) {
            // Convert byte array to iText Image
            val imageData = ImageDataFactory.create(signatureBytes)
            val image = Image(imageData)
//                .setAutoScale(true) // optional: scales the image within the cell
                .setHeight(50f) // control size as needed
                .setWidth(150f)
                .setHorizontalAlignment(HorizontalAlignment.CENTER)

            Cell(1, 4)
                .add(image)
                .setBorder(null)
                .setBorderBottom(SolidBorder(DeviceRgb(157, 157, 157), 0.7f))
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
        } else {
            // Placeholder if no signature exists
            Cell(1, 4)
                .add(Paragraph("").setFontSize(10f).simulateItalic())
                .setBorder(null)
                .setBorderBottom(SolidBorder(DeviceRgb(157, 157, 157), 0.7f))
                .setTextAlignment(TextAlignment.CENTER)
        }
    }
}