package com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.ui.transaction.allFacturLists.GroupedFarmerPayment
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.io.source.ByteArrayOutputStream
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine
import com.itextpdf.kernel.pdf.event.PdfDocumentEvent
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
import com.itextpdf.layout.properties.VerticalAlignment
import java.io.File


class FarmerPaymentsPdfDocument(
    private val context: Context,
) {

    fun generateFarmerPaymentPdf(
        groupedFarmerPayments: List<GroupedFarmerPayment>,
        customDirPath: String
    ) {

        // Create custom directory structure
        val rootDir = File(customDirPath).also { it.mkdirs() }
        val farmerPaymentsTable = File(rootDir, "Farmer_Payments_Table").also { it.mkdirs() }

        val pdfName = "farmer_payments_Table.pdf"
        val outPutFile = File(farmerPaymentsTable, pdfName)
        val pdfWriter = PdfWriter(outPutFile)
        val pdfDocument = PdfDocument(pdfWriter)
        pdfDocument.addEventHandler(PdfDocumentEvent.END_PAGE, PageNumberFooterHandler())
        val document = Document(pdfDocument, PageSize(842f, 595f)).apply {
            setMargins(15f, 15f, 15f, 15f)
            setProperty(
                Property.LEADING,
                Leading(Leading.MULTIPLIED, 1f)
            )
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

            //business Name
            val businessName = Paragraph("ወዲ ሓጎስ")
                .setFont(font1)
                .setFontSize(24f)
                .setTextAlignment(TextAlignment.CENTER)

            val assetManager = context.assets
            val inputStream = assetManager.open("logo/business_logo_1.png")
            val imageData = ImageDataFactory.create(inputStream.readBytes())
            val logo = Image(imageData)
                .setHeight(30f) // control size as needed
                .setWidth(80f)// scale as needed
                .setAutoScale(true)
                .setHorizontalAlignment(HorizontalAlignment.CENTER)



            val businessNameCell = Cell(2, 1).add(businessName).setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE)


            //table info
            val categoryName = Paragraph("ክሉ ዝርዝር ፋክቱር")
                .setTextAlignment(TextAlignment.RIGHT)
                .setFont(font1)

            //date
            val dateText = createLightTextParagraph("ዕለት ደረጃ: ${groupedFarmerPayments.first().date.toShortDateString()} - ${groupedFarmerPayments.last().date.toShortDateString()}")
                .setTextAlignment(TextAlignment.RIGHT)
                .setFont(font1)


            //top section of the PDF
            val topSection = Table(2)
                .setMarginLeft(15f)
                .setMarginRight(15f)
                .setWidth(page.pageSize.width - 30f - 30f)
                .addCell(businessNameCell)
                .addCell(createNoBorderCell(categoryName))
                .addCell(createNoBorderCell(dateText))


            // line separator
            val line = LineSeparator(
                SolidLine().apply {
                    color = DeviceRgb(166, 166, 166)
                }
            ).setMarginTop(3f)


            // table header section
            val allFarmerFacturTable = Table(9)
                .setMarginTop(10f)
                .setFont(font1)
                .setWidth(page.pageSize.width - 30f)
                .setBorder(SolidBorder(DeviceRgb(50,50,50),0.6f))
                .addCell(createHeaderCell("ዕለት"))
                .addCell(createHeaderCell("መፋርቅቲ ሓረስታይ"))
                .addCell(createHeaderCell("ስም ሓረስታይ"))
                .addCell(createHeaderCell("ፍርያት"))
                .addCell(createHeaderCell("ብዝሒ"))
                .addCell(createHeaderCell("ድምር"))
                .addCell(createHeaderCell("ክፍሊት"))
                .addCell(createHeaderCell("ስም ወሳዲ"))
                .addCell(createHeaderCell("ዕለት ምውሳድ"))

            groupedFarmerPayments.forEach { farmerPayment ->

                val tokenDateFormat = if (farmerPayment.tokenDate != null) farmerPayment.tokenDate.toShortDateString() else ""

                allFarmerFacturTable.addCell(createContentCell(farmerPayment.date.toShortDateString()))
                allFarmerFacturTable.addCell(createContentCell(farmerPayment.sharedFarmerName))
                allFarmerFacturTable.addCell(createContentCell(farmerPayment.farmerName))
                allFarmerFacturTable.addCell(createContentCell(farmerPayment.product))
                allFarmerFacturTable.addCell(createContentCell(farmerPayment.quantity.toString()))
                allFarmerFacturTable.addCell(createContentCell(ImportantObjects.formatWithCommas(farmerPayment.total)))
                allFarmerFacturTable.addCell(createContentCell(farmerPayment.status))
                allFarmerFacturTable.addCell(createContentCell(farmerPayment.takerName))
                allFarmerFacturTable.addCell(createContentCell(tokenDateFormat))
            }

            val grandTotalCell = createHeaderCell("ጠቕላላ ድምር", 1, 4)
            val grandTotalGabyaValue = createHeaderCell(groupedFarmerPayments.sumOf { it.quantity }.toFormattedString())
            val grandTotalValueCell = createHeaderCell(ImportantObjects.formatWithCommas(groupedFarmerPayments.sumOf { it.total }))
            val remainingCell = createHeaderCell("", 1, 3)

            allFarmerFacturTable.addCell(grandTotalCell)
            allFarmerFacturTable.addCell(grandTotalGabyaValue)
            allFarmerFacturTable.addCell(grandTotalValueCell)
            allFarmerFacturTable.addCell(remainingCell)

            document.add(topSection)
            document.add(line)
            document.add(allFarmerFacturTable)
            document.close()

            ImportantObjects.printPdf(context, outPutFile,"FarmerPayments")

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


    private fun createLightTextParagraph(text: String): Paragraph {
        val lightTextStyle = Style().apply {
            setFontSize(12f)
            setFontColor(DeviceRgb(166,166,166))
        }
        return Paragraph(text).addStyle(lightTextStyle)
    }

    private fun createNoBorderCell(paragraph: Paragraph): Cell {
        return Cell().add(paragraph).setBorder(null)
    }

    private fun createHeaderCell(text: String,numbRow: Int = 0,numCol: Int = 0): Cell {

        val borderColor = DeviceRgb(207, 207, 207) // Simulates Color.Black.copy(0.07f)
        val borderWidth = 0.7f // Matches 0.7.dp
        val borderLine = SolidBorder(borderColor, borderWidth)

        val headerTextStyle = Style(
        ).apply {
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
            setBackgroundColor(DeviceRgb(50,50,70))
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

}