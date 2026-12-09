package com.example.data.invoice

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import com.example.model.Order
import com.example.model.OrderItemRecord
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.roundToInt

object GstInvoicePdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2f)

    fun generateInvoicePdf(context: Context, order: Order): Result<File> {
        return runCatching {
            val invoicesDir = File(context.cacheDir, "invoices").apply {
                if (!exists()) mkdirs()
            }
            val safeOrderId = order.id
                .ifBlank { "Annapurna_Order" }
                .replace(Regex("[^A-Za-z0-9._-]"), "_")
            val outFile = File(invoicesDir, "${safeOrderId}_GST_Invoice.pdf")

            val document = PdfDocument()
            try {
                val brandCocoa = Color.rgb(57, 37, 31)
                val darkInk = Color.rgb(57, 37, 31)
                val mutedInk = Color.rgb(98, 66, 54)
                val borderInk = Color.rgb(237, 225, 210)
                val lightBg = Color.rgb(255, 248, 239)
                val accentGreen = Color.rgb(21, 128, 61)

                val headerBgPaint = Paint().apply {
                    color = brandCocoa
                    style = Paint.Style.FILL
                }
                val boxBgPaint = Paint().apply {
                    color = lightBg
                    style = Paint.Style.FILL
                }
                val borderPaint = Paint().apply {
                    color = borderInk
                    style = Paint.Style.STROKE
                    strokeWidth = 1f
                }
                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 18f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(253, 236, 216)
                    textSize = 10f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 13f
                    textAlign = Paint.Align.RIGHT
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = brandCocoa
                    textSize = 10.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = mutedInk
                    textSize = 9.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = darkInk
                    textSize = 10f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = darkInk
                    textSize = 10f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val discountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentGreen
                    textSize = 10f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }

                var pageNumber = 1
                var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                var canvas: Canvas = page.canvas

                // Top Header Banner
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 84f, headerBgPaint)
                canvas.drawText("Annapurna Cookies", MARGIN, 34f, titlePaint)
                canvas.drawText("Artisan Bakehouse • Fresh Small-Batch Cookie Delivery", MARGIN, 52f, subHeaderPaint)
                canvas.drawText("GST TAX INVOICE", PAGE_WIDTH - MARGIN, 34f, badgePaint)
                canvas.drawText("Fresh Baked Goods", PAGE_WIDTH - MARGIN, 52f, Paint(subHeaderPaint).apply {
                    textAlign = Paint.Align.RIGHT
                })

                var y = 104f

                // Metadata & Consignee Boxes side-by-side
                val colGap = 14f
                val colWidth = (CONTENT_WIDTH - colGap) / 2f
                val infoBoxHeight = 106f

                val leftRect = RectF(MARGIN, y, MARGIN + colWidth, y + infoBoxHeight)
                val rightRect = RectF(MARGIN + colWidth + colGap, y, PAGE_WIDTH - MARGIN, y + infoBoxHeight)
                canvas.drawRoundRect(leftRect, 6f, 6f, boxBgPaint)
                canvas.drawRoundRect(leftRect, 6f, 6f, borderPaint)
                canvas.drawRoundRect(rightRect, 6f, 6f, boxBgPaint)
                canvas.drawRoundRect(rightRect, 6f, 6f, borderPaint)

                // Left Box: Customer / Consignee Details
                var leftY = y + 18f
                val leftX = MARGIN + 10f
                val leftMaxW = colWidth - 20f
                canvas.drawText("BILL TO / DELIVER TO", leftX, leftY, sectionTitlePaint)
                leftY += 15f
                val recipientTitle = order.clinicName.ifBlank { order.doctorName.ifBlank { "Valued Customer" } }
                canvas.drawText(ellipsize(recipientTitle, boldBodyPaint, leftMaxW), leftX, leftY, boldBodyPaint)
                leftY += 13f
                val contactLine = listOfNotNull(
                    order.doctorName.takeIf { it.isNotBlank() && it != recipientTitle },
                    order.contactPhone.takeIf { it.isNotBlank() }
                ).joinToString(" • ").ifBlank { "Authorized Receiver" }
                canvas.drawText(ellipsize(contactLine, bodyPaint, leftMaxW), leftX, leftY, bodyPaint)
                leftY += 13f
                val fullAddr = buildString {
                    append(order.address.ifBlank { "Indore" })
                    if (order.pincode.isNotBlank() && !order.address.contains(order.pincode)) {
                        append(" - ").append(order.pincode)
                    }
                }
                canvas.drawText(ellipsize(fullAddr, labelPaint, leftMaxW), leftX, leftY, labelPaint)
                leftY += 14f
                val gstLabel = if (order.gstin.isNotBlank()) "GSTIN: ${order.gstin}" else "GSTIN: Unregistered / Consumer"
                canvas.drawText(ellipsize(gstLabel, boldBodyPaint, leftMaxW), leftX, leftY, boldBodyPaint)

                // Right Box: Invoice Metadata
                var rightY = y + 18f
                val rightX = MARGIN + colWidth + colGap + 10f
                val rightMaxW = colWidth - 20f
                canvas.drawText("INVOICE & DISPATCH DETAILS", rightX, rightY, sectionTitlePaint)
                rightY += 15f
                canvas.drawText(ellipsize("Invoice / Order No: ${order.id}", boldBodyPaint, rightMaxW), rightX, rightY, boldBodyPaint)
                rightY += 13f
                canvas.drawText(ellipsize("Order Date: ${order.date.ifBlank { "—" }}", bodyPaint, rightMaxW), rightX, rightY, bodyPaint)
                rightY += 13f
                canvas.drawText(ellipsize("Payment Mode: ${order.paymentMethod.ifBlank { "Cash on Delivery" }}", bodyPaint, rightMaxW), rightX, rightY, bodyPaint)
                rightY += 13f
                canvas.drawText(ellipsize("Status: ${order.status.label}", bodyPaint, rightMaxW), rightX, rightY, bodyPaint)
                if (order.prescriptionReference.isNotBlank()) {
                    rightY += 13f
                    canvas.drawText(ellipsize("Gift / Order Note: ${order.prescriptionReference}", labelPaint, rightMaxW), rightX, rightY, labelPaint)
                }

                y += infoBoxHeight + 18f

                // Line Items Table Header
                val tableTopY = y
                fun drawTableHeader(targetCanvas: Canvas, headerY: Float): Float {
                    targetCanvas.drawRect(MARGIN, headerY, PAGE_WIDTH - MARGIN, headerY + 24f, headerBgPaint)
                    val whiteHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE
                        textSize = 9.5f
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    }
                    val whiteRightPaint = Paint(whiteHeaderPaint).apply { textAlign = Paint.Align.RIGHT }
                    val textY = headerY + 15.5f
                    targetCanvas.drawText("#", MARGIN + 8f, textY, whiteHeaderPaint)
                    targetCanvas.drawText("COOKIE / GIFT BOX", MARGIN + 30f, textY, whiteHeaderPaint)
                    targetCanvas.drawText("QTY", MARGIN + 355f, textY, whiteRightPaint)
                    targetCanvas.drawText("RATE", MARGIN + 430f, textY, whiteRightPaint)
                    targetCanvas.drawText("TAXABLE", PAGE_WIDTH - MARGIN - 8f, textY, whiteRightPaint)
                    return headerY + 24f
                }

                y = drawTableHeader(canvas, tableTopY)

                val resolvedRows: List<OrderItemRecord> = when {
                    order.lineItems.isNotEmpty() -> order.lineItems
                    order.items.isNotEmpty() -> order.items.map {
                        OrderItemRecord(
                            productId = it.product.id,
                            name = it.product.name,
                            quantity = it.quantity,
                            unitPrice = it.unitPriceApplied,
                            subtotal = it.subtotal,
                            packSize = it.product.packSize
                        )
                    }
                    order.itemsSummary.isNotBlank() -> listOf(
                        OrderItemRecord(
                            name = order.itemsSummary,
                            quantity = 1,
                            unitPrice = order.subtotal,
                            subtotal = order.subtotal
                        )
                    )
                    else -> listOf(
                        OrderItemRecord(
                            name = "Assorted Cookie Bakery Order",
                            quantity = 1,
                            unitPrice = order.subtotal,
                            subtotal = order.subtotal
                        )
                    )
                }

                val rightAlignBody = TextPaint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
                val rightAlignBold = TextPaint(boldBodyPaint).apply { textAlign = Paint.Align.RIGHT }

                resolvedRows.forEachIndexed { index, record ->
                    if (y > PAGE_HEIGHT - 175f) {
                        document.finishPage(page)
                        pageNumber += 1
                        page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                        canvas = page.canvas
                        y = drawTableHeader(canvas, MARGIN)
                    }

                    val rowHeight = 24f
                    if (index % 2 == 1) {
                        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight, boxBgPaint)
                    }
                    canvas.drawLine(MARGIN, y + rowHeight, PAGE_WIDTH - MARGIN, y + rowHeight, borderPaint)

                    val rowTextY = y + 15.5f
                    val itemTitle = buildString {
                        append(record.name)
                        if (record.packSize.isNotBlank()) {
                            append(" (${record.packSize})")
                        }
                    }
                    canvas.drawText("${index + 1}", MARGIN + 8f, rowTextY, bodyPaint)
                    canvas.drawText(ellipsize(itemTitle, bodyPaint, 290f), MARGIN + 30f, rowTextY, bodyPaint)
                    canvas.drawText("${record.quantity}", MARGIN + 355f, rowTextY, rightAlignBody)
                    canvas.drawText(formatInr(record.unitPrice), MARGIN + 430f, rowTextY, rightAlignBody)
                    canvas.drawText(formatInr(record.subtotal), PAGE_WIDTH - MARGIN - 8f, rowTextY, rightAlignBold)
                    y += rowHeight
                }

                y += 18f
                if (y > PAGE_HEIGHT - 165f) {
                    document.finishPage(page)
                    pageNumber += 1
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    y = MARGIN + 16f
                }

                // Financial Summary Box (aligned right)
                val summaryWidth = 260f
                val summaryLeft = PAGE_WIDTH - MARGIN - summaryWidth
                val summaryRows = buildList {
                    add("Taxable Subtotal" to formatInr(order.subtotal))
                    if (order.discountAmount > 0.0) {
                        val promoTag = if (order.promoCode.isNotBlank()) " (${order.promoCode})" else ""
                        add("Promo Discount$promoTag" to "-${formatInr(order.discountAmount)}")
                    }
                    add("GST (Included)" to formatInr(order.gstAmount))
                    add("Delivery Charge" to if (order.deliveryFee <= 0.0) "FREE" else formatInr(order.deliveryFee))
                }
                val summaryHeight = 32f + (summaryRows.size * 18f) + 28f
                val summaryRect = RectF(summaryLeft, y, PAGE_WIDTH - MARGIN, y + summaryHeight)
                canvas.drawRoundRect(summaryRect, 6f, 6f, boxBgPaint)
                canvas.drawRoundRect(summaryRect, 6f, 6f, borderPaint)

                var sumY = y + 18f
                canvas.drawText("TAX SUMMARY", summaryLeft + 12f, sumY, sectionTitlePaint)
                sumY += 18f

                summaryRows.forEach { (label, value) ->
                    val isDiscount = value.startsWith("-")
                    val valPaint = if (isDiscount) {
                        Paint(discountPaint).apply { textAlign = Paint.Align.RIGHT }
                    } else {
                        rightAlignBody
                    }
                    val lblPaint = if (isDiscount) discountPaint else labelPaint
                    canvas.drawText(label, summaryLeft + 12f, sumY, lblPaint)
                    canvas.drawText(value, PAGE_WIDTH - MARGIN - 12f, sumY, valPaint)
                    sumY += 18f
                }

                canvas.drawLine(summaryLeft + 10f, sumY - 6f, PAGE_WIDTH - MARGIN - 10f, sumY - 6f, borderPaint)
                sumY += 10f
                val grandLabelPaint = Paint(boldBodyPaint).apply { textSize = 11.5f }
                val grandValuePaint = Paint(boldBodyPaint).apply {
                    textSize = 12.5f
                    color = brandCocoa
                    textAlign = Paint.Align.RIGHT
                }
                canvas.drawText("Grand Total (INR)", summaryLeft + 12f, sumY, grandLabelPaint)
                canvas.drawText(formatInr(order.totalAmount), PAGE_WIDTH - MARGIN - 12f, sumY, grandValuePaint)

                // Footer Declaration
                val footerY = PAGE_HEIGHT - 36f
                canvas.drawLine(MARGIN, footerY - 14f, PAGE_WIDTH - MARGIN, footerY - 14f, borderPaint)
                canvas.drawText(
                    "Computer-generated GST Tax Invoice • Annapurna Cookies Artisan Bakehouse • Retain for your records.",
                    MARGIN,
                    footerY,
                    labelPaint
                )

                document.finishPage(page)
                FileOutputStream(outFile).use { fos ->
                    document.writeTo(fos)
                }
            } finally {
                document.close()
            }
            outFile
        }
    }

    fun shareOrOpenInvoicePdf(context: Context, order: Order): Result<Unit> {
        return runCatching {
            val pdfFile = generateInvoicePdf(context, order).getOrThrow()
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, pdfFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Annapurna Cookies GST Tax Invoice - ${order.id}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "GST Tax Invoice for Annapurna Cookies order ${order.id} (Total: ${formatInr(order.totalAmount)})."
                )
                clipData = ClipData.newRawUri("GST Tax Invoice", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Save or Share GST Tax Invoice").apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(chooser)
        }
    }

    private fun ellipsize(text: String, paint: TextPaint, maxWidth: Float): String {
        return TextUtils.ellipsize(text, paint, maxWidth, TextUtils.TruncateAt.END).toString()
    }

    private fun formatInr(amount: Double): String {
        val rounded = amount.roundToInt()
        return if (kotlin.math.abs(amount - rounded) < 0.01) {
            "₹$rounded"
        } else {
            String.format(Locale.US, "₹%.2f", amount)
        }
    }
}
