package com.northfield.meditally.data.pdf

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.meditally.domain.BillingLineItem
import com.northfield.meditally.domain.ClaimAuditSummary
import com.northfield.meditally.domain.MedicalClaim
import com.northfield.meditally.domain.MoneyCents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** Generates a branded Provider Dispute & Itemized Audit PDF Packet using Android's native [PdfDocument]. */
class DisputePdfGenerator(private val context: Context) {

    suspend fun generateDisputePacketPdf(
        claim: MedicalClaim,
        items: List<BillingLineItem>,
        summary: ClaimAuditSummary,
        disputeLetterText: String,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val outDir = File(context.cacheDir, "disputes").apply { mkdirs() }
            val safeClaimNum = claim.claimNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val outFile = File(outDir, "MediTally_Dispute_${safeClaimNum}.pdf")

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            drawHeaderBanner(canvas, claim)
            val afterLinesY = drawSummaryAndLines(canvas, items, summary)
            drawDisputeLetter(canvas, disputeLetterText, afterLinesY)

            document.finishPage(page)
            FileOutputStream(outFile).use { stream ->
                document.writeTo(stream)
            }
            document.close()
            outFile
        }
    }

    private fun drawHeaderBanner(canvas: android.graphics.Canvas, claim: MedicalClaim) {
        val headerPaint = Paint().apply {
            color = Color.parseColor("#0F766E")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, 612f, 74f, headerPaint)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("MEDITALLY — ITEMIZED AUDIT & DISPUTE PACKET", 36f, 36f, titlePaint)

        val subHeaderPaint = Paint().apply {
            color = Color.parseColor("#CCFBF1")
            textSize = 11f
            typeface = Typeface.MONOSPACE
        }
        canvas.drawText(
            "Claim #${claim.claimNumber} | ${claim.providerName} | DOS ${claim.serviceDateIso}",
            36f,
            56f,
            subHeaderPaint,
        )
    }

    private fun drawSummaryAndLines(
        canvas: android.graphics.Canvas,
        items: List<BillingLineItem>,
        summary: ClaimAuditSummary,
    ): Float {
        val monoPaint = Paint().apply {
            color = Color.parseColor("#0F1B1D")
            textSize = 9.5f
            typeface = Typeface.MONOSPACE
        }
        val alertPaint = Paint().apply {
            color = Color.parseColor("#C2410C")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        var y = 104f
        canvas.drawText("EOB WATERFALL RECONCILIATION SUMMARY", 36f, y, alertPaint)
        y += 18f
        canvas.drawText(
            "Billed: ${MoneyCents.format(summary.totalBilledCents)}   |   " +
                "Allowed: ${MoneyCents.format(summary.totalAllowedCents)}   |   " +
                "Plan Paid: ${MoneyCents.format(summary.totalPlanPaidCents)}",
            36f,
            y,
            monoPaint,
        )
        y += 16f
        canvas.drawText(
            "Expected: ${MoneyCents.format(summary.totalExpectedPatientCents)}   |   " +
                "Demands: ${MoneyCents.format(summary.totalReportedPatientCents)}   |   " +
                "Flagged: ${MoneyCents.format(summary.detectedOverchargeCents)}",
            36f,
            y,
            monoPaint,
        )
        y += 24f
        canvas.drawText("FLAGGED & AUDITED LINE ITEMS", 36f, y, alertPaint)
        y += 16f
        for (item in items.take(12)) {
            if (y > 430f) break
            val flags = summary.findingsByLineId[item.id]
                ?.joinToString(", ") { it.badgeLabel }
                .orEmpty()
            val suffix = if (flags.isNotEmpty()) " [$flags]" else ""
            val lineText = "${item.code.padEnd(6)} ${item.description.take(26).padEnd(27)} " +
                "Exp:${MoneyCents.format(item.expectedPatientCents)} " +
                "Bill:${MoneyCents.format(item.patientRespCents)}$suffix"
            canvas.drawText(lineText, 36f, y, monoPaint)
            y += 14f
        }
        return y
    }

    private fun drawDisputeLetter(
        canvas: android.graphics.Canvas,
        disputeLetterText: String,
        startY: Float,
    ) {
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#0F1B1D")
            textSize = 10.5f
            typeface = Typeface.SANS_SERIF
        }
        val alertPaint = Paint().apply {
            color = Color.parseColor("#C2410C")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        var y = startY + 14f
        canvas.drawText("PROVIDER DISPUTE LETTER DRAFT", 36f, y, alertPaint)
        y += 16f
        for (rawLine in disputeLetterText.lines()) {
            for (w in wrapLine(rawLine, 84)) {
                if (y > 756f) return
                canvas.drawText(w, 36f, y, bodyPaint)
                y += 13f
            }
        }
    }

    private fun wrapLine(text: String, maxChars: Int): List<String> {
        if (text.length <= maxChars) return listOf(text)
        val out = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxChars) {
            val splitAt = remaining.lastIndexOf(' ', maxChars).let { if (it <= 0) maxChars else it }
            out += remaining.substring(0, splitAt)
            remaining = remaining.substring(splitAt).trimStart()
        }
        if (remaining.isNotEmpty()) out += remaining
        return out
    }
}
