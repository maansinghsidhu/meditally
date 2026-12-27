package com.northfield.meditally.domain

import kotlinx.serialization.Serializable
import java.util.Locale
import kotlin.math.abs

/** Code classification system for medical and dental line items. */
@Serializable
enum class CodeSystem {
    CPT,
    HCPCS,
    CDT,
}

/** Severity level assigned to an offline reconciliation or bundling finding. */
@Serializable
enum class AuditSeverity {
    CRITICAL,
    WARNING,
    INFO,
}

/** Represents one itemized line on a hospital, clinic, or dental bill paired with EOB figures. */
@Serializable
data class BillingLineItem(
    val id: String,
    val claimId: String,
    val code: String,
    val codeSystem: CodeSystem,
    val description: String,
    val serviceDateIso: String,
    val units: Int = 1,
    val billedCents: Long,
    val contractualAdjCents: Long,
    val planPaidCents: Long,
    val patientRespCents: Long,
    val isOutOfNetwork: Boolean = false,
    val isFlaggedByUser: Boolean = false,
    val flagNote: String = "",
) {
    /** Expected patient responsibility derived from standard EOB ledger arithmetic. */
    val expectedPatientCents: Long
        get() = (billedCents - contractualAdjCents - planPaidCents).coerceAtLeast(0L)

    /** Allowed amount after contractual write-off. */
    val allowedCents: Long
        get() = (billedCents - contractualAdjCents).coerceAtLeast(0L)
}

/** Claim header grouping itemized lines for a single provider visit or EOB statement. */
@Serializable
data class MedicalClaim(
    val id: String,
    val title: String,
    val providerName: String,
    val insurerName: String,
    val memberName: String,
    val claimNumber: String,
    val serviceDateIso: String,
    val isOutOfNetwork: Boolean = false,
    val disputeStatus: String = "OPEN",
    val followUpDueEpochDay: Long? = null,
    val notes: String = "",
)

/** Individual audit issue discovered by [ReconciliationAuditEngine]. */
@Serializable
sealed interface AuditFinding {
    val id: String
    val lineItemId: String?
    val severity: AuditSeverity
    val badgeLabel: String
    val title: String
    val explanation: String
    val estimatedOverchargeCents: Long

    @Serializable
    data class ArithmeticMismatch(
        override val id: String,
        override val lineItemId: String,
        override val severity: AuditSeverity,
        override val badgeLabel: String,
        override val title: String,
        override val explanation: String,
        override val estimatedOverchargeCents: Long,
        val expectedPatientCents: Long,
        val reportedPatientCents: Long,
    ) : AuditFinding

    @Serializable
    data class DuplicateCharge(
        override val id: String,
        override val lineItemId: String,
        override val severity: AuditSeverity,
        override val badgeLabel: String,
        override val title: String,
        override val explanation: String,
        override val estimatedOverchargeCents: Long,
        val code: String,
        val serviceDateIso: String,
    ) : AuditFinding

    @Serializable
    data class UnbundledPair(
        override val id: String,
        override val lineItemId: String,
        override val severity: AuditSeverity,
        override val badgeLabel: String,
        override val title: String,
        override val explanation: String,
        override val estimatedOverchargeCents: Long,
        val primaryCode: String,
        val componentCode: String,
    ) : AuditFinding

    @Serializable
    data class BalanceBillAnomaly(
        override val id: String,
        override val lineItemId: String,
        override val severity: AuditSeverity,
        override val badgeLabel: String,
        override val title: String,
        override val explanation: String,
        override val estimatedOverchargeCents: Long,
        val code: String,
    ) : AuditFinding
}

/** Aggregated totals and findings for one [MedicalClaim]. */
@Serializable
data class ClaimAuditSummary(
    val claimId: String,
    val totalBilledCents: Long,
    val totalContractualAdjCents: Long,
    val totalAllowedCents: Long,
    val totalPlanPaidCents: Long,
    val totalExpectedPatientCents: Long,
    val totalReportedPatientCents: Long,
    val discrepancyDeltaCents: Long,
    val flaggedByUserCents: Long,
    val detectedOverchargeCents: Long,
    val findings: List<AuditFinding>,
    val findingsByLineId: Map<String, List<AuditFinding>>,
)

/** Local NCCI-style bundling rule pairing a comprehensive code with a component code. */
data class NcciRule(
    val primaryCode: String,
    val componentCode: String,
    val rationale: String,
)

/** Offline dictionary record for CPT, HCPCS, or CDT billing codes. */
data class MedicalCodeEntry(
    val code: String,
    val system: CodeSystem,
    val category: String,
    val title: String,
    val plainEnglish: String,
    val typicalAllowedMinCents: Long,
    val typicalAllowedMaxCents: Long,
    val commonErrorTip: String,
)

/** Pure-Kotlin currency formatting & parsing utilities using exact integer cents. */
object MoneyCents {
    private const val CENTS_PER_DOLLAR = 100L

    /** Formats cents as US dollars with two decimal places, preserving sign. */
    fun format(cents: Long): String {
        val sign = if (cents < 0L) "-" else ""
        val absCents = abs(cents)
        val dollars = absCents / CENTS_PER_DOLLAR
        val rem = absCents % CENTS_PER_DOLLAR
        return String.format(Locale.US, "%s$%,d.%02d", sign, dollars, rem)
    }

    /** Formats signed delta with explicit leading + or - for waterfall badges. */
    fun formatSignedDelta(cents: Long): String {
        if (cents == 0L) return "$0.00"
        val prefix = if (cents > 0L) "+" else "-"
        return "$prefix${format(abs(cents))}"
    }

    /** Parses user-typed currency string (e.g. "$1,240.50" or "420") into non-negative cents. */
    fun parseToCentsOrNull(raw: String): Long? {
        val cleaned = raw.trim().replace("$", "").replace(",", "").replace(" ", "")
        if (cleaned.isEmpty()) return null
        val parsed = cleaned.toBigDecimalOrNull() ?: return null
        if (parsed.signum() < 0) return null
        return parsed.movePointRight(2).toLong()
    }
}
