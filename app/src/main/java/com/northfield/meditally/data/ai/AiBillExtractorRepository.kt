package com.northfield.meditally.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.meditally.domain.BillingLineItem
import com.northfield.meditally.domain.ClaimAuditSummary
import com.northfield.meditally.domain.MedicalClaim
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.domain.NcciAndCodeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
enum class AiSourceMode {
    GEMINI_2_5_FLASH_LIVE,
    OFFLINE_ENGINE_PREVIEW,
}

@Serializable
data class AiExtractedLineSummary(
    val code: String,
    val plainEnglish: String,
    val anomalyAlert: String = "",
)

@Serializable
data class AiAuditExtraction(
    val plainEnglishSummary: String,
    val lineExplanations: List<AiExtractedLineSummary>,
    val upcodingAlerts: List<String>,
    val disputeLetterDraft: String,
    val sourceMode: AiSourceMode = AiSourceMode.OFFLINE_ENGINE_PREVIEW,
)

@Serializable
private data class GeminiRawExtractionResponse(
    val plainEnglishSummary: String = "",
    val lineExplanations: List<AiExtractedLineSummary> = emptyList(),
    val upcodingAlerts: List<String> = emptyList(),
    val disputeLetterDraft: String = "",
)

/**
 * Multimodal Firebase AI Logic (`gemini-2.5-flash`) analyzer for hospital/dental bills and EOBs.
 * Safely degrades to deterministic offline CPT/NCCI synthesis when offline or when `google-services.json`
 * is absent in untrusted PR CI builds.
 */
class AiBillExtractorRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun analyzeClaimWithAi(
        claim: MedicalClaim,
        items: List<BillingLineItem>,
        summary: ClaimAuditSummary,
        billPhotoBitmap: Bitmap? = null,
        eobTextSnippet: String = "",
    ): AiAuditExtraction = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!firebaseReady) {
            return@withContext buildDeterministicFallback(claim, items, summary)
        }

        val liveAttempt = runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                },
            )
            val promptText = buildPrompt(claim, items, summary, eobTextSnippet)
            val response = model.generateContent(
                content {
                    if (billPhotoBitmap != null) {
                        image(scaleDownForInference(billPhotoBitmap))
                    }
                    text(promptText)
                },
            )
            val rawJson = response.text?.trim().orEmpty()
            val parsed = json.decodeFromString<GeminiRawExtractionResponse>(rawJson)
            AiAuditExtraction(
                plainEnglishSummary = parsed.plainEnglishSummary.ifBlank {
                    buildPlainSummaryText(claim, summary)
                },
                lineExplanations = parsed.lineExplanations,
                upcodingAlerts = parsed.upcodingAlerts,
                disputeLetterDraft = parsed.disputeLetterDraft.ifBlank {
                    buildDisputeLetter(claim, items, summary)
                },
                sourceMode = AiSourceMode.GEMINI_2_5_FLASH_LIVE,
            )
        }

        liveAttempt.getOrElse {
            buildDeterministicFallback(claim, items, summary)
        }
    }

    internal fun buildDeterministicFallback(
        claim: MedicalClaim,
        items: List<BillingLineItem>,
        summary: ClaimAuditSummary,
    ): AiAuditExtraction {
        val lineExplanations = items.map { item ->
            val dict = NcciAndCodeCatalog.findByCode(item.code)
            val lineAlerts = summary.findingsByLineId[item.id]
                ?.joinToString("; ") { it.title }
                .orEmpty()
            AiExtractedLineSummary(
                code = item.code,
                plainEnglish = dict?.plainEnglish ?: item.description,
                anomalyAlert = lineAlerts,
            )
        }
        val alerts = summary.findings.map { "[${it.badgeLabel}] ${it.title}: ${it.explanation}" }
        return AiAuditExtraction(
            plainEnglishSummary = buildPlainSummaryText(claim, summary),
            lineExplanations = lineExplanations,
            upcodingAlerts = if (alerts.isEmpty()) {
                listOf("No duplicate or NCCI unbundling anomalies detected across ${items.size} line items.")
            } else {
                alerts
            },
            disputeLetterDraft = buildDisputeLetter(claim, items, summary),
            sourceMode = AiSourceMode.OFFLINE_ENGINE_PREVIEW,
        )
    }

    private fun buildPlainSummaryText(claim: MedicalClaim, summary: ClaimAuditSummary): String {
        return "${claim.providerName} billed ${MoneyCents.format(summary.totalBilledCents)} across " +
            "claim #${claim.claimNumber}. After ${MoneyCents.format(summary.totalContractualAdjCents)} " +
            "in network adjustments and ${MoneyCents.format(summary.totalPlanPaidCents)} paid by " +
            "${claim.insurerName}, expected patient responsibility is " +
            "${MoneyCents.format(summary.totalExpectedPatientCents)} vs. " +
            "${MoneyCents.format(summary.totalReportedPatientCents)} requested " +
            "(discrepancy: ${MoneyCents.format(summary.detectedOverchargeCents)})."
    }

    private fun buildPrompt(
        claim: MedicalClaim,
        items: List<BillingLineItem>,
        summary: ClaimAuditSummary,
        eobTextSnippet: String,
    ): String {
        val itemLines = items.joinToString("\n") {
            "- ${it.code} (${it.codeSystem}): ${it.description} | Billed=${MoneyCents.format(it.billedCents)} | " +
                "Adj=${MoneyCents.format(it.contractualAdjCents)} | Paid=${MoneyCents.format(it.planPaidCents)} | " +
                "Patient=${MoneyCents.format(it.patientRespCents)}"
        }
        return """
            You are a medical billing & EOB reconciliation specialist. Analyze this claim and return strict JSON
            matching: {"plainEnglishSummary": String, "lineExplanations": [{"code": String, "plainEnglish": String,
            "anomalyAlert": String}], "upcodingAlerts": [String], "disputeLetterDraft": String}.
            Claim: ${claim.title} (#${claim.claimNumber}), Provider: ${claim.providerName}, Insurer: ${claim.insurerName},
            Service Date: ${claim.serviceDateIso}, Out-of-Network: ${claim.isOutOfNetwork}.
            Detected Offline Discrepancy: ${MoneyCents.format(summary.detectedOverchargeCents)}.
            Line Items:
            $itemLines
            Additional EOB/Bill Text: ${eobTextSnippet.take(4000)}
            Include clear No Surprises Act or NCCI bundling citations in disputeLetterDraft when applicable.
            """.trimIndent()
    }

    private fun buildDisputeLetter(
        claim: MedicalClaim,
        items: List<BillingLineItem>,
        summary: ClaimAuditSummary,
    ): String {
        val flaggedLines = items.filter {
            it.isFlaggedByUser || !summary.findingsByLineId[it.id].isNullOrEmpty()
        }
        val bulletBlock = if (flaggedLines.isEmpty()) {
            "- Please provide a complete itemized ledger with UB-04 / CMS-1500 CPT/CDT codes and EOB reconciliation."
        } else {
            flaggedLines.joinToString("\n") { item ->
                val reasons = summary.findingsByLineId[item.id]
                    ?.joinToString("; ") { it.title }
                    ?.ifBlank { "Manual audit flag" }
                    ?: "Manual audit flag"
                "- ${item.code} (${item.description}, ${item.serviceDateIso}): " +
                    "Statement ${MoneyCents.format(item.patientRespCents)} vs Expected " +
                    "${MoneyCents.format(item.expectedPatientCents)} [$reasons]"
            }
        }
        return """
            Date: ${claim.serviceDateIso}
            To: Billing & Patient Financial Services, ${claim.providerName}
            Re: Formal Itemized Bill Dispute & EOB Audit — Claim #${claim.claimNumber} (${claim.insurerName})

            To Whom It May Concern,

            I am requesting a formal billing audit and hold on collections for Claim #${claim.claimNumber}
            (${claim.title}). Comparing my itemized statement against my insurer's Explanation of Benefits
            reveals a potential overcharge of ${MoneyCents.format(summary.detectedOverchargeCents)}.

            Specific Discrepancies Requiring Correction:
            $bulletBlock

            Under federal No Surprises Act protections (where applicable to out-of-network emergency or
            ancillary services) and payer NCCI bundling/contractual write-off rules, please pause any
            late fees or credit reporting while issuing a corrected statement showing an expected balance
            of ${MoneyCents.format(summary.totalExpectedPatientCents)}.

            Sincerely,
            ${claim.memberName}
            """.trimIndent()
    }

    private fun scaleDownForInference(bitmap: Bitmap): Bitmap {
        val maxDim = 1600
        if (bitmap.width <= maxDim && bitmap.height <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
