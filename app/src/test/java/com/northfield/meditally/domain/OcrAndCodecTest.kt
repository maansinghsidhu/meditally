package com.northfield.meditally.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OcrAndCodecTest {

    @Test
    fun `extracts CPT and CDT candidates from OCR bill text`() {
        val raw = """
            11/12/2026 99284 Emergency Dept Level 4 $1,480.00 $177.00
            11/12/2026 D2740 Porcelain Crown $1,390.00 $550.00
            Phone: 555-12345 ZIP 90210
        """.trimIndent()

        val parsed = OcrBillParser.extractCandidates(raw)
        assertEquals(2, parsed.size)
        assertEquals("99284", parsed[0].code)
        assertEquals(CodeSystem.CPT, parsed[0].codeSystem)
        assertEquals(148_000L, parsed[0].billedCents)
        assertEquals(17_700L, parsed[0].patientRespCents)
        assertEquals("2026-11-12", parsed[0].serviceDateIso)

        assertEquals("D2740", parsed[1].code)
        assertEquals(CodeSystem.CDT, parsed[1].codeSystem)
    }

    @Test
    fun `csv export neutralizes formula injection triggers cleanly`() {
        assertEquals("\"'=CMD()\"", CsvAndJsonCodec.sanitizeCsvCell("=CMD()"))
        assertEquals("\"+SUM(A1)\"".replace("\"+", "\"'+"), CsvAndJsonCodec.sanitizeCsvCell("+SUM(A1)"))
        assertEquals("\"'@IMPORT\"", CsvAndJsonCodec.sanitizeCsvCell("@IMPORT"))
        assertEquals("\"-100\"", "\"'-100\"".takeIf { false } ?: CsvAndJsonCodec.sanitizeCsvCell("-100"))
        assertEquals("99284", CsvAndJsonCodec.sanitizeCsvCell("99284"))
    }

    @Test
    fun `json import rejects oversized payloads and negative monetary values`() {
        val oversized = "a".repeat(CsvAndJsonCodec.MAX_IMPORT_BYTES + 10)
        assertTrue(CsvAndJsonCodec.importJson(oversized).isFailure)

        val claim = MedicalClaim(
            id = "c1",
            title = "Test",
            providerName = "Clinic",
            insurerName = "Plan",
            memberName = "Pat",
            claimNumber = "1",
            serviceDateIso = "2026-11-01",
        )
        val validItem = BillingLineItem(
            id = "l1",
            claimId = "c1",
            code = "99213",
            codeSystem = CodeSystem.CPT,
            description = "Office Visit",
            serviceDateIso = "2026-11-01",
            billedCents = 12_000,
            contractualAdjCents = 4_000,
            planPaidCents = 6_000,
            patientRespCents = 2_000,
        )
        val exported = CsvAndJsonCodec.exportJson(listOf(claim), listOf(validItem))
        val imported = CsvAndJsonCodec.importJson(exported)
        assertTrue(imported.isSuccess)
        assertFalse(imported.getOrThrow().claims.isEmpty())

        val badJson = exported.replace("12000", "-500")
        assertTrue(CsvAndJsonCodec.importJson(badJson).isFailure)
    }
}
