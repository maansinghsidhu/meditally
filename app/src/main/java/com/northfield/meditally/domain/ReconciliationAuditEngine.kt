package com.northfield.meditally.domain

import kotlin.math.abs

/**
 * Pure-Kotlin offline medical/dental billing & EOB reconciliation engine.
 * Performs exact integer-cent ledger verification, duplicate CPT/CDT detection,
 * NCCI-style unbundling checks, and out-of-network balance-bill anomaly screening.
 */
object ReconciliationAuditEngine {

    private const val ARITHMETIC_TOLERANCE_CENTS = 1L

    /** Audits all [items] belonging to [claim] and produces a complete [ClaimAuditSummary]. */
    fun auditClaim(
        claim: MedicalClaim,
        items: List<BillingLineItem>,
        rules: List<NcciRule> = NcciAndCodeCatalog.ncciRules,
    ): ClaimAuditSummary {
        val findings = mutableListOf<AuditFinding>()
        evaluateArithmetic(items, findings)
        evaluateDuplicates(items, findings)
        evaluateUnbundledPairs(items, rules, findings)
        evaluateBalanceBills(claim, items, findings)

        val totalBilled = items.sumOf { it.billedCents }
        val totalAdj = items.sumOf { it.contractualAdjCents }
        val totalAllowed = items.sumOf { it.allowedCents }
        val totalPlanPaid = items.sumOf { it.planPaidCents }
        val totalExpectedPatient = items.sumOf { it.expectedPatientCents }
        val totalReportedPatient = items.sumOf { it.patientRespCents }
        val discrepancyDelta = totalReportedPatient - totalExpectedPatient
        val flaggedByUserCents = items.filter { it.isFlaggedByUser }.sumOf { it.patientRespCents }

        val lineOverchargeCents = findings
            .filter { it.estimatedOverchargeCents > 0L }
            .groupBy { it.lineItemId ?: it.id }
            .values
            .sumOf { lineFindings -> lineFindings.maxOf { it.estimatedOverchargeCents } }

        val findingsByLine = findings
            .filter { it.lineItemId != null }
            .groupBy { it.lineItemId!! }

        return ClaimAuditSummary(
            claimId = claim.id,
            totalBilledCents = totalBilled,
            totalContractualAdjCents = totalAdj,
            totalAllowedCents = totalAllowed,
            totalPlanPaidCents = totalPlanPaid,
            totalExpectedPatientCents = totalExpectedPatient,
            totalReportedPatientCents = totalReportedPatient,
            discrepancyDeltaCents = discrepancyDelta,
            flaggedByUserCents = flaggedByUserCents,
            detectedOverchargeCents = maxOf(lineOverchargeCents, discrepancyDelta.coerceAtLeast(0L)),
            findings = findings,
            findingsByLineId = findingsByLine,
        )
    }

    private fun evaluateArithmetic(
        items: List<BillingLineItem>,
        out: MutableList<AuditFinding>,
    ) {
        for (item in items) {
            val expected = item.expectedPatientCents
            val diff = item.patientRespCents - expected
            if (abs(diff) > ARITHMETIC_TOLERANCE_CENTS) {
                val overcharge = diff.coerceAtLeast(0L)
                val direction = if (diff > 0L) "overbilled" else "underbilled"
                out += AuditFinding.ArithmeticMismatch(
                    id = "math-${item.id}",
                    lineItemId = item.id,
                    severity = if (diff > 0L) AuditSeverity.CRITICAL else AuditSeverity.INFO,
                    badgeLabel = "MATH MISMATCH",
                    title = "${item.code} $direction by ${MoneyCents.format(abs(diff))}",
                    explanation = "Billed ${MoneyCents.format(item.billedCents)} - " +
                        "Adj ${MoneyCents.format(item.contractualAdjCents)} - " +
                        "Plan Paid ${MoneyCents.format(item.planPaidCents)} = " +
                        "${MoneyCents.format(expected)}, but provider billed " +
                        "${MoneyCents.format(item.patientRespCents)}.",
                    estimatedOverchargeCents = overcharge,
                    expectedPatientCents = expected,
                    reportedPatientCents = item.patientRespCents,
                )
            }
        }
    }

    private fun evaluateDuplicates(
        items: List<BillingLineItem>,
        out: MutableList<AuditFinding>,
    ) {
        val grouped = items.groupBy {
            it.code.trim().uppercase() to it.serviceDateIso.trim()
        }
        for ((key, group) in grouped) {
            val (code, dateIso) = key
            if (group.size > 1) {
                group.drop(1).forEachIndexed { idx, dupItem ->
                    out += AuditFinding.DuplicateCharge(
                        id = "dup-${dupItem.id}-$idx",
                        lineItemId = dupItem.id,
                        severity = AuditSeverity.CRITICAL,
                        badgeLabel = "DUPLICATE CPT",
                        title = "Duplicate $code on $dateIso",
                        explanation = "Code $code appears ${group.size} times on $dateIso without a distinct modifier.",
                        estimatedOverchargeCents = dupItem.patientRespCents.coerceAtLeast(dupItem.allowedCents),
                        code = code,
                        serviceDateIso = dateIso,
                    )
                }
            } else {
                val single = group.first()
                if (single.units > 1 && code in NcciAndCodeCatalog.singleEncounterCodes) {
                    val unitShare = single.patientRespCents / single.units
                    val over = single.patientRespCents - unitShare
                    out += AuditFinding.DuplicateCharge(
                        id = "dup-units-${single.id}",
                        lineItemId = single.id,
                        severity = AuditSeverity.WARNING,
                        badgeLabel = "DUPLICATE UNITS",
                        title = "$code billed ${single.units} units on $dateIso",
                        explanation = "Single-encounter code $code typically allows 1 unit per service date.",
                        estimatedOverchargeCents = over.coerceAtLeast(0L),
                        code = code,
                        serviceDateIso = dateIso,
                    )
                }
            }
        }
    }

    private fun evaluateUnbundledPairs(
        items: List<BillingLineItem>,
        rules: List<NcciRule>,
        out: MutableList<AuditFinding>,
    ) {
        val byDate = items.groupBy { it.serviceDateIso.trim() }
        for ((dateIso, dayItems) in byDate) {
            val byCode = dayItems.associateBy { it.code.trim().uppercase() }
            for (rule in rules) {
                val primary = byCode[rule.primaryCode]
                val component = byCode[rule.componentCode]
                if (primary != null && component != null) {
                    out += AuditFinding.UnbundledPair(
                        id = "ncci-${component.id}-${rule.primaryCode}",
                        lineItemId = component.id,
                        severity = AuditSeverity.CRITICAL,
                        badgeLabel = "UNBUNDLED NCCI",
                        title = "${rule.componentCode} bundled into ${rule.primaryCode} ($dateIso)",
                        explanation = rule.rationale,
                        estimatedOverchargeCents = component.patientRespCents.coerceAtLeast(component.allowedCents),
                        primaryCode = rule.primaryCode,
                        componentCode = rule.componentCode,
                    )
                }
            }
        }
    }

    private fun evaluateBalanceBills(
        claim: MedicalClaim,
        items: List<BillingLineItem>,
        out: MutableList<AuditFinding>,
    ) {
        for (item in items) {
            val isOon = claim.isOutOfNetwork || item.isOutOfNetwork
            if (!isOon) continue
            val zeroAdjHighBalance = item.contractualAdjCents == 0L && item.patientRespCents > 0L
            val nsaProtected = NcciAndCodeCatalog.isNoSurprisesProtectedCode(item.code)
            if (zeroAdjHighBalance && (nsaProtected || item.patientRespCents > item.billedCents / 2L)) {
                val badge = if (nsaProtected) "NSA BALANCE BILL" else "OON BALANCE BILL"
                val reason = if (nsaProtected) {
                    "Out-of-network emergency/ancillary code ${item.code} shows $0.00 contractual adjustment. " +
                        "Federal No Surprises Act caps cost-sharing at in-network rates."
                } else {
                    "Out-of-network line ${item.code} shifts full billed remainder with $0.00 network adjustment."
                }
                out += AuditFinding.BalanceBillAnomaly(
                    id = "oon-${item.id}",
                    lineItemId = item.id,
                    severity = AuditSeverity.WARNING,
                    badgeLabel = badge,
                    title = "Potential balance bill on ${item.code}",
                    explanation = reason,
                    estimatedOverchargeCents = item.patientRespCents,
                    code = item.code,
                )
            }
        }
    }
}
