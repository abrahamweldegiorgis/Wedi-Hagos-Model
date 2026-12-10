package com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator
import com.itextpdf.kernel.geom.Rectangle
import com.itextpdf.kernel.pdf.event.AbstractPdfDocumentEvent
import com.itextpdf.kernel.pdf.event.AbstractPdfDocumentEventHandler
import com.itextpdf.kernel.pdf.event.PdfDocumentEvent
import com.itextpdf.layout.Canvas
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.properties.TextAlignment

class PageNumberFooterHandler : AbstractPdfDocumentEventHandler() {
    override fun onAcceptedEvent(event: AbstractPdfDocumentEvent) {
        val docEvent = event as PdfDocumentEvent
        val pdfDoc = docEvent.document
        val page = docEvent.page
        val pageNumber = pdfDoc.getPageNumber(page)
        val pageSize: Rectangle = page.pageSize

        val footer = Paragraph("Page $pageNumber")
            .setFontSize(10f)
            .setTextAlignment(TextAlignment.CENTER)

        val x = (pageSize.left + pageSize.right) / 2
        val y = pageSize.bottom + 15f

        Canvas(page, pageSize).use { canvas ->
            canvas.showTextAligned(footer, x, y, TextAlignment.CENTER)
        }
    }
}
