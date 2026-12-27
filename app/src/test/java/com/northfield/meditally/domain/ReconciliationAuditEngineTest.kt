package com.northfield.meditally.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReconciliationAuditEngineTest {

    private fun sampleClaim(isOon: Boolean = false) = MedicalClaim(
        id = "c1",
        title = "ER Audit",
        providerName = "City Hospital",
        insurerName = "Acme PPO",
        memberName = "Alex",
        claimNumber = "C-101",
        serviceDateIso = "2026-11-10",
        isOutOfNetwork = isOon,
    )

    @Test
    fun `detects exact arithmetic mismatch in cents`() {
        val item = BillingLineItem(
            id = "i1",
            claimId = "c1",
            code = "99284",
            codeSystem = CodeSystem.CPT,
            description = "ED Visit Level 4",
            serviceDateIso = "2026-11-10",
            billedCents = 100_000,
            contractualAdjCents = 60_000,
            planPaidCents = 30_000,
            patientRespCents = 15_500, // Expected = 10,000 -> +5,500 overcharge
        )
        val summary = ReconciliationAuditEngine.auditClaim(sampleClaim(), listOf(item))
        assertEquals(10_000L, summary.totalExpectedPatientCents)
        assertEquals(15_500L, summary.totalReportedPatientCents)
        assertEquals(5_500L, summary.discrepancyDeltaCents)
        assertTrue(summary.findings.any { it is AuditFinding.ArithmeticMismatch })
    }

    @Test
    fun `flags duplicate CPT codes on same service date`() {
        val line1 = BillingLineItem(
            id = "i1",
            claimId = "c1",
            code = "93000",
            codeSystem = CodeSystem.CPT,
            description = "ECG Complete",
            serviceDateIso = "2026-11-10",
            billedCents = 15_000,
            contractualAdjCents = 10_000,
            planPaidCents = 4_000,
            patientRespCents = 1_000,
        )
        val line2 = line1.copy(id = "i2", planPaidCents = 0, patientRespCents = 5_000)
        val summary = ReconciliationAuditEngine.auditClaim(sampleClaim(), listOf(line1, line2))
        val dup = summary.findings.filterIsInstance<AuditFinding.DuplicateCharge>()
        assertEquals(1, dup.size)
        assertEquals("93000", dup.first().code)
        assertEquals(5_000L, dup.first().estimatedOverchargeCents)
    }

    @Test
    fun `flags NCCI unbundled pair on same date for medical and dental codes`() {
        val cmp = BillingLineItem(
            id = "l1",
            claimId = "c1",
            code = "80053",
            codeSystem = CodeSystem.CPT,
            description = "CMP",
            serviceDateIso = "2026-11-10",
            billedCents = 20_000,
            contractualAdjCents = 15_000,
            planPaidCents = 4_000,
            patientRespCents = 1_000,
        )
        val bmp = BillingLineItem(
            id = "l2",
            claimId = "c1",
            code = "80048",
            codeSystem = CodeSystem.CPT,
            description = "BMP",
            serviceDateIso = "2026-11-10",
            billedCents = 12_000,
            contractualAdjCents = 4_000,
            planPaidCents = 0,
            patientRespCents = 8_000,
        )
        val summary = ReconciliationAuditEngine.auditClaim(sampleClaim(), listOf(cmp, bmp))
        val unbundled = summary.findings.filterIsInstance<AuditFinding.UnbundledPair>()
        assertEquals(1, unbundled.size)
        assertEquals("80053", unbundled.first().primaryCode)
        assertEquals("80048", unbundled.first().componentCode)

        assertNotNull(NcciAndCodeCatalog.checkPairConflict("D0210", "D0274"))
        assertNull(NcciAndCodeCatalog.checkPairConflict("99284", "71046"))
    }

    @Test
    fun `flags out of network emergency balance bill under No Surprises Act`() {
        val er = BillingLineItem(
            id = "l1",
            claimId = "c1",
            code = "99285",
            codeSystem = CodeSystem.CPT,
            description = "ER Level 5",
            serviceDateIso = "2026-11-10",
            billedCents = 250_000,
            contractualAdjCents = 0,
            planPaidCents = 90_000,
            patientRespCents = 160_000,
            isOutOfNetwork = true,
        )
        val summary = ReconciliationAuditEngine.auditClaim(sampleClaim(isOon = true), listOf(er))
        val oon = summary.findings.filterIsInstance<AuditFinding.BalanceBillAnomaly>()
        assertEquals(1, oon.size)
        assertEquals("NSA BALANCE BILL", oon.first().badgeLabel)
    }

    @Test
    fun `money parsing handles dollars commas and rejects negative amounts`() {
        assertEquals(124_050L, MoneyCents.parseToCentsOrNull("$1,240.50"))
        assertEquals(42_000L, MoneyCents.parseToCentsOrNull("420"))
        assertNull(MoneyCents.parseToCentsOrNull("-12.00"))
        assertEquals("$1,240.50", MoneyCents.format(124_050L))
    }
}
