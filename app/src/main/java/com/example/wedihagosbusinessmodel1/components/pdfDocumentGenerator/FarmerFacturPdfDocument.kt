package com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.wedihagosbusinessmodel1.ImportantObjects
import com.example.wedihagosbusinessmodel1.ImportantObjects.PEPPER
import com.example.wedihagosbusinessmodel1.ImportantObjects.PER_KG
import com.example.wedihagosbusinessmodel1.ImportantObjects.toFormattedString
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.itextpdf.io.font.PdfEncodings
import com.itextpdf.io.source.ByteArrayOutputStream
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.Style
import com.itextpdf.layout.borders.DashedBorder
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.element.Text
import com.itextpdf.layout.properties.Leading
import com.itextpdf.layout.properties.Property
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import com.itextpdf.layout.properties.VerticalAlignment
import java.io.File

class FarmerFacturPdfDocument (
    private val context: Context,
) {

    fun generateFarmerFacturPdf(
        farmerPayments: List<FarmerPayment>,
        customDirPath: String,
        isCopy: Boolean
    ) {

        // Create custom directory structure
        val rootDir = File(customDirPath)
        rootDir.mkdirs()

        val facturDir = File(rootDir, "Facturs")
        facturDir.mkdirs()


        val yearDir = File(facturDir, farmerPayments.first().date.year.toString())
        yearDir.mkdirs() // Ensure the year directory exists

        val monthDir = File(yearDir, farmerPayments.first().date.monthValue.toString())
        monthDir.mkdirs() // Ensure the month directory exists

        val dayDir = File(monthDir, farmerPayments.first().date.dayOfMonth.toString())
        dayDir.mkdirs() // Ensure the day directory exists

        val pdfName = if (isCopy)
            "Factur_COPY_${farmerPayments.first().date.year}_${farmerPayments.first().date.monthValue}_${farmerPayments.first().date.dayOfMonth}.pdf"
        else
            "Factur_${farmerPayments.first().date.year}_${farmerPayments.first().date.monthValue}_${farmerPayments.first().date.dayOfMonth}.pdf"

        val outPutFile = File(dayDir, pdfName)
        val pdfWriter = PdfWriter(outPutFile)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument, PageSize(595f, 842f)).apply {
            setMargins(2f, 2f, 2f, 2f)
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
            val font1 = PdfFontFactory.createFont(fontBytes, PdfEncodings.IDENTITY_H)


            //Group by farmerSells
            val farmerPaymentsGroupedByCode = farmerPayments.groupBy { it.code }


            val parentTable = Table(UnitValue.createPercentArray(floatArrayOf(2f, 2f)))
                .setWidth(UnitValue.createPercentValue(100f))
                .setTextAlignment(TextAlignment.LEFT)

            farmerPaymentsGroupedByCode.forEach { (code, payments) ->

                //outerTable
                val outerTable = Table(1)
                    .setWidth(UnitValue.createPercentValue(100f))

                //top section
                val businessName = if (isCopy) {
                    val wediHagosText = Text("ወዲ ሓጎስ     ")
                        .setFont(font1)
                        .setFontSize(18f)
                        .setFontColor(DeviceRgb(0, 0, 0)) // Black or any color


                    val copyText = Text("ቅዳሕ")
                        .setFont(font1)
                        .setFontSize(16f)
                        .setFontColor(DeviceRgb(200, 0, 0)) // Red

                    Paragraph().add(wediHagosText).add(copyText)
                        .setMarginLeft(10f)
                        .setTextAlignment(TextAlignment.LEFT)
                } else {
                    Paragraph("ወዲ ሓጎስ")
                        .setMarginLeft(15f)
                        .setFont(font1)
                        .setFontSize(18f)
                        .setTextAlignment(TextAlignment.LEFT)
                }

                val businessNameCell = Cell(2, 1).add(businessName)
                    .apply {
                        setBorder(null)
                        setVerticalAlignment(VerticalAlignment.MIDDLE)
                        setPadding(0f)
                        setMargin(0f)
                    }


                //date
                val dateText =
                    Paragraph("ዕለት: ${payments.first().date.toShortDateString()}")
                        .setTextAlignment(TextAlignment.RIGHT)
                        .setFontSize(10f)
                        .setFont(font1)

                //table info
                val categoryName = Paragraph("ፍርያት: ${payments.first().product}")
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontSize(10f)
                    .setFont(font1)


                //top section of the PDF
                val topSection = Table(2)
                    .setWidth(UnitValue.createPercentValue(100f))
                    .addCell(businessNameCell)
                    .addCell(createNoBorderCell(dateText))
                    .addCell(createNoBorderCell(categoryName))


                //sharedFarmerNames
                val sharedFarmerName =
                    Paragraph("መፋርቅቲ ሓረስታይ: ${payments.first().sharedFarmerName}")
                        .setTextAlignment(TextAlignment.LEFT)
                        .setFontSize(11f)
                        .setFont(font1)

                //code
                val codeName = Paragraph("ኮድ: $code")
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontSize(9f)
                    .setFont(font1)

                // farmer name
                val farmerName = Paragraph("ስም ሓረስታይ: ${payments.first().farmerName}")
                    .setTextAlignment(TextAlignment.LEFT)
                    .setFontSize(11f)
                    .setFont(font1)

                //address
                val address = Paragraph("ቦታ ሕርሻ: ${payments.first().address}")
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontSize(9f)
                    .setFont(font1)

                //second top section
                val secondTopSection = Table(2)
                    .setWidth(UnitValue.createPercentValue(100f))
                    .addCell(createNoBorderCell(sharedFarmerName))
                    .addCell(createNoBorderCell(codeName))
                    .addCell(createNoBorderCell(farmerName))
                    .addCell(createNoBorderCell(address))

                //table header section
                val headerSection = Table(4)
                    .setWidth(UnitValue.createPercentValue(100f))
                    .setFont(font1)
                    .addCell(createHeaderCell("ብዝሒ"))
                    .addCell(createHeaderCell("ኪሎ ሓረስታይ"))
                    .addCell(createHeaderCell("መሸጣ ሓረስታይ"))
                    .addCell(createHeaderCell("ድምር"))


                val border = SolidBorder(DeviceRgb(147, 147, 147), 0.8f)

                outerTable.addCell(
                    Cell().add(topSection).setBorder(null).setBorderTop(border)
                        .setBorderLeft(border)
                        .setBorderRight(border)
                )
                outerTable.addCell(
                    Cell().add(secondTopSection).setBorder(null).setBorderLeft(border)
                        .setBorderRight(border)
                )
                outerTable.addCell(
                    Cell().add(headerSection).setBorder(null).setBorderLeft(border)
                        .setBorderRight(border)
                )

//                // Add this outerTable to a parentTable cell
                val wrapperCell = Cell().add(outerTable)
                    .setBorder(DashedBorder(DeviceRgb(200, 200, 200), 0.7f))
                    .setPadding(2f)
                    .setKeepTogether(true)
                    .setMinHeight(273f)

                parentTable.addCell(wrapperCell)

                //Group by farmerSells
                val farmerPaymentsGroupedBySells =
                    payments.groupBy { it.farmerSells }.map { (farmerSells, farmerPayments) ->
                        val quantity = farmerPayments.sumOf { it.quantity }
                        val farmerKg = farmerPayments.sumOf { it.farmerKg }
                        val productTransport = farmerPayments.sumOf { it.productTransport }
                        val total = farmerPayments.sumOf { it.total }
                        FarmerPayment(
                            farmerPaymentId = farmerPayments.first().farmerPaymentId,
                            code = farmerPayments.first().code,
                            sharedFarmerName = farmerPayments.first().sharedFarmerName,
                            farmerName = farmerPayments.first().farmerName,
                            quantity = quantity,
                            pureKg = farmerPayments.first().pureKg,
                            farmerKg = farmerKg,
                            price = farmerPayments.first().price,
                            farmerSells = farmerSells,
                            productTransportType = farmerPayments.first().productTransportType,
                            productTransport = productTransport,
                            total = total,
                            status = farmerPayments.first().status,
                            date = farmerPayments.first().date,
                            product = farmerPayments.first().product,
                            address = farmerPayments.first().address,
                            sellIdFK = farmerPayments.first().sellIdFK
                        )
                    }.sortedByDescending { it.farmerSells }

                farmerPaymentsGroupedBySells.forEach { farmerPayment ->

                    val farmerSellsWithTransportFormatted =
                        ImportantObjects.formatWithCommas(farmerPayment.farmerSells - (farmerPayment.productTransport / farmerPayment.farmerKg))
                    val totalFormatted = ImportantObjects.formatWithCommas(farmerPayment.total)

                    val farmerSellsFormatted =
                        ImportantObjects.formatWithCommas(farmerPayment.farmerSells)
                    val totalWithoutTransportFormatted =
                        ImportantObjects.formatWithCommas(farmerPayment.total + farmerPayment.productTransport)


                    headerSection.addCell(createContentCell(farmerPayment.quantity.toFormattedString()))
                    headerSection.addCell(createContentCell( farmerPayment.farmerKg.toFormattedString()))
                    if (farmerPayment.productTransportType == PER_KG) {
                        headerSection.addCell(createContentCell(farmerSellsWithTransportFormatted))
                        headerSection.addCell(createContentCell(totalFormatted))
                    } else {
                        headerSection.addCell(createContentCell(farmerSellsFormatted))
                        headerSection.addCell(createContentCell(totalWithoutTransportFormatted))
                    }
                }


                //lowerSection of the table
                val sumOfQuantity = payments.sumOf { it.quantity }
                val sumOfProductTransport = payments.sumOf { it.productTransport }
                val sumOfTotalWithoutTransport = payments.sumOf { it.farmerSells * it.farmerKg }
                val sumOfTotal = payments.sumOf { it.total }

                val eachProductTransportFormatted = ImportantObjects.formatWithCommas(sumOfProductTransport / sumOfQuantity)
                val sumOfQuantityFormatted = sumOfQuantity.toFormattedString()
                val sumOfProductTransportFormatted = ImportantObjects.formatWithCommas(sumOfProductTransport)
                val sumOfTotalWithoutTransportFormatted = ImportantObjects.formatWithCommas(sumOfTotalWithoutTransport)
                val sumOfTotalFormatted = ImportantObjects.formatWithCommas(sumOfTotal)

                val halfOfTotalFormatted = ImportantObjects.formatWithCommas(sumOfTotal / 2)

                val background = DeviceRgb(240, 240, 235)

                val gabyaLabel = if (payments.first().product == PEPPER) "ኪሻ" else "ጋብያ"

                if (payments.first().productTransportType == PER_KG) {
                    headerSection.addCell(createContentCell(" ጠቕላላ ድምር  : ", numCol = 2, background = background))
                    headerSection.addCell(createContentCell("$sumOfQuantityFormatted  $gabyaLabel ", background = background))
                    headerSection.addCell(createContentCell(sumOfTotalFormatted, background = background))

                    if (payments.first().status == "ፍርቒ ተኸፊሉ") {
                        headerSection.addCell(
                            createContentCell(
                                " ጠቕላላ ፍርቂ ሕሳብ : ",
                                numCol = 3,
                                background = background
                            )
                        )
                        headerSection.addCell(
                            createContentCell(
                                halfOfTotalFormatted,
                                background = background
                            )
                        )
                    }

                } else {
                    headerSection.addCell(
                        createContentCell(
                            " ድምር : ",
                            numCol = 2,
                            background = background
                        )
                    )
                    headerSection.addCell(
                        createContentCell(
                            "$sumOfQuantityFormatted  $gabyaLabel ",
                            background = background
                        )
                    )
                    headerSection.addCell(
                        createContentCell(
                            sumOfTotalWithoutTransportFormatted,
                            background = background
                        )
                    )

                    headerSection.addCell(
                        createContentCell(
                            "ናይ መኪና :",
                            numCol = 2,
                            background = background
                        )
                    )
                    headerSection.addCell(
                        createContentCell(
                            " $sumOfQuantityFormatted x $eachProductTransportFormatted",
                            background = background
                        )
                    )
                    headerSection.addCell(
                        createContentCell(
                            "-$sumOfProductTransportFormatted",
                            background = background
                        )
                    )

                    headerSection.addCell(
                        createContentCell(
                            " ጠቕላላ ድምር :",
                            numCol = 3,
                            background = background
                        )
                    )
                    headerSection.addCell(
                        createContentCell(
                            sumOfTotalFormatted,
                            background = background
                        )
                    )

                    if (payments.first().status == "ፍርቒ ተኸፊሉ") {
                        headerSection.addCell(
                            createContentCell(
                                " ጠቕላላ ፍርቂ ሕሳብ :",
                                numCol = 3,
                                background = background
                            )
                        )
                        headerSection.addCell(
                            createContentCell(
                                halfOfTotalFormatted,
                                background = background
                            )
                        )
                    }
                }


                //status section
                val status = Paragraph("ክፍሊት ሓረስታይ : ${payments.first().status}")
                    .setTextAlignment(TextAlignment.LEFT)
                    .setFontSize(10f)
                    .setFont(font1)

                val statusCell = Cell(2, 1).add(status).setBorder(null).setBorderBottom(border)
                    .setBorderLeft(border)
                    .setBorderRight(border)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE)
                    .setPadding(10f)
                    .setFont(font1)


                outerTable.addCell(statusCell)

            }

            document.add(parentTable)
            document.close()


            ImportantObjects.printPdf(context, outPutFile, "FarmerFactur")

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

    private fun createNoBorderCell(paragraph: Paragraph): Cell {
        return Cell().add(paragraph).apply {
            setBorder(null)
            setPadding(0f)
            setMargin(0f)
        }
    }

    private fun createHeaderCell(text: String, numbRow: Int = 0, numCol: Int = 0, backgroundColor: DeviceRgb = DeviceRgb(51,51,61)): Cell {

        val borderColor = DeviceRgb(207, 207, 207) // Simulates Color.Black.copy(0.07f)
        val borderWidth = 0.7f // Matches 0.7.dp
        val borderLine = SolidBorder(borderColor, borderWidth)

        val headerTextStyle = Style(
        ).apply {
            setFontSize(9.5f)
//            setPadding(2f)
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
            setPadding(0f)
            setMargin(0f)
        }
    }

    private fun createContentCell(text: String, numbRow: Int = 0, numCol: Int = 0, background: DeviceRgb = DeviceRgb(255,255,255)): Cell {

        val cellBackground = if (text == "0" || text == "Not Found" || text == "Pending") {
            DeviceRgb(164,19,60)
        }else{
            background
        }

        val borderColor = DeviceRgb(207, 207, 207) // Simulates Color.Black.copy(0.07f)
        val borderWidth = 0.7f // Matches 0.7.dp
        val borderLine = SolidBorder(borderColor, borderWidth)

        val headerTextStyle = Style().apply {
            setFontSize(8.5f)
//            setPadding(2f)
            setTextAlignment(TextAlignment.CENTER)
        }

        val paragraph = Paragraph(text).addStyle(headerTextStyle)

        return Cell(numbRow,numCol).add(paragraph).apply {
            setBorder(null)
            setBorderTop(borderLine)
            setBorderBottom(borderLine)
            setBorderLeft(borderLine)
            setBorderRight(borderLine)
            setBackgroundColor(cellBackground)
            setPadding(0f)
            setMargin(0f)
        }
    }
}