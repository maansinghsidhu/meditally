package com.northfield.meditally.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Serializable claim + line-item archive payload for bounded JSON export/import. */
@Serializable
data class ClaimArchiveBundle(
    val schemaVersion: Int = 1,
    val claims: List<MedicalClaim>,
    val lineItems: List<BillingLineItem>,
)

/** Codec for safe CSV discrepancy logs (RFC-4180 + formula-injection neutralization) & bounded JSON backups. */
object CsvAndJsonCodec {
    const val MAX_IMPORT_BYTES = 262_144 // 256 KB strict cap
    const val MAX_IMPORT_CLAIMS = 50
    const val MAX_IMPORT_ITEMS = 500

    private val formulaPrefixes = setOf('=', '+', '-', '@', '\t', '\r')
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    /**
     * Neutralizes spreadsheet formula triggers (`=`, `+`, `-`, `@`, `\t`, `\r`) and wraps in
     * RFC-4180 double-quotes when delimiters or quotes appear.
     */
    fun sanitizeCsvCell(raw: String): String {
        val normalized = raw.replace("\n", " ").replace("\r", " ")
        val neutralized = if (normalized.isNotEmpty() && normalized.first() in formulaPrefixes) {
            "'$normalized"
        } else {
            normalized
        }
        val needsQuotes = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.startsWith("'")
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    /** Exports a claim's itemized ledger and audit findings as a formula-safe CSV discrepancy report. */
    fun exportClaimCsv(
        claim: MedicalClaim,
        items: List<BillingLineItem>,
        summary: ClaimAuditSummary,
    ): String {
        val sb = StringBuilder()
        sb.appendLine(
            "ClaimNumber,Provider,Insurer,ServiceDate,CodeSystem,Code,Description," +
                "Units,Billed,ContractualAdj,PlanPaid,ExpectedPatient,ProviderBilledPatient,Flagged,AuditAlerts",
        )
        for (item in items) {
            val alerts = summary.findingsByLineId[item.id]
                ?.joinToString("; ") { "${it.badgeLabel}: ${it.title}" }
                .orEmpty()
            val row = listOf(
                claim.claimNumber,
                claim.providerName,
                claim.insurerName,
                item.serviceDateIso,
                item.codeSystem.name,
                item.code,
                item.description,
                item.units.toString(),
                MoneyCents.format(item.billedCents),
                MoneyCents.format(item.contractualAdjCents),
                MoneyCents.format(item.planPaidCents),
                MoneyCents.format(item.expectedPatientCents),
                MoneyCents.format(item.patientRespCents),
                if (item.isFlaggedByUser) "YES" else "NO",
                alerts,
            ).joinToString(",") { sanitizeCsvCell(it) }
            sb.appendLine(row)
        }
        return sb.toString()
    }

    /** Generates a plain-text call-script summary for calling hospital billing departments. */
    fun exportDisputeCallScript(
        claim: MedicalClaim,
        summary: ClaimAuditSummary,
    ): String {
        val lines = mutableListOf(
            "MEDITALLY BILLING AUDIT CALL SCRIPT",
            "Claim: ${claim.title} (#${claim.claimNumber})",
            "Provider: ${claim.providerName} | Insurer: ${claim.insurerName}",
            "Service Date: ${claim.serviceDateIso}",
            "Total Billed: ${MoneyCents.format(summary.totalBilledCents)}",
            "Allowed Amount: ${MoneyCents.format(summary.totalAllowedCents)}",
            "Plan Paid: ${MoneyCents.format(summary.totalPlanPaidCents)}",
            "Expected Patient Owes: ${MoneyCents.format(summary.totalExpectedPatientCents)}",
            "Provider Statement Amount: ${MoneyCents.format(summary.totalReportedPatientCents)}",
            "Estimated Overcharge / Discrepancy: ${MoneyCents.format(summary.detectedOverchargeCents)}",
            "",
            "FLAGGED ITEMS & AUDIT FINDINGS:",
        )
        if (summary.findings.isEmpty()) {
            lines += "- Arithmetic balanced across all entered line items."
        } else {
            summary.findings.forEachIndexed { idx, finding ->
                lines += "${idx + 1}. [${finding.badgeLabel}] ${finding.title} — ${finding.explanation}"
            }
        }
        return lines.joinToString("\n")
    }

    /** Serializes claims and line items into a bounded JSON archive string. */
    fun exportJson(claims: List<MedicalClaim>, lineItems: List<BillingLineItem>): String {
        return json.encodeToString(ClaimArchiveBundle(claims = claims, lineItems = lineItems))
    }

    /** Parses and validates imported JSON backup with strict size and non-negative monetary bounds. */
    fun importJson(rawJson: String): Result<ClaimArchiveBundle> {
        if (rawJson.length > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import exceeds 256 KB safety limit."))
        }
        return runCatching {
            val bundle = json.decodeFromString<ClaimArchiveBundle>(rawJson)
            require(bundle.claims.size <= MAX_IMPORT_CLAIMS) {
                "Too many claims in archive (max $MAX_IMPORT_CLAIMS)."
            }
            require(bundle.lineItems.size <= MAX_IMPORT_ITEMS) {
                "Too many line items in archive (max $MAX_IMPORT_ITEMS)."
            }
            bundle.lineItems.forEach { item ->
                require(item.units in 1..999) { "Invalid unit count on ${item.code}." }
                require(
                    item.billedCents >= 0L &&
                        item.contractualAdjCents >= 0L &&
                        item.planPaidCents >= 0L &&
                        item.patientRespCents >= 0L,
                ) { "Negative currency values are not permitted on ${item.code}." }
            }
            bundle
        }
    }
}
