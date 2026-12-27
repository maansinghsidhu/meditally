package com.northfield.meditally.domain

import java.time.LocalDate
import java.util.UUID

/** Candidate line extracted offline from OCR / portal PDF text before user confirmation. */
data class ParsedBillCandidate(
    val code: String,
    val codeSystem: CodeSystem,
    val description: String,
    val serviceDateIso: String,
    val billedCents: Long,
    val patientRespCents: Long,
)

/**
 * Pure-Kotlin offline parser extracting CPT/HCPCS/CDT codes and dollar totals from
 * ML Kit OCR text or pasted hospital/dental portal bill lines.
 */
object OcrBillParser {
    private const val MAX_INPUT_CHARS = 65_536
    private const val MAX_CANDIDATES = 80

    private val cptOrCdtRegex = Regex("""\b(D\d{4}|[A-Z]\d{4}|\d{5})\b""")
    private val moneyRegex = Regex("""\$?\s*(\d{1,3}(?:,\d{3})*(?:\.\d{2})|\d+\.\d{2})""")
    private val isoDateRegex = Regex("""\b(20\d{2}-\d{2}-\d{2})\b""")
    private val usDateRegex = Regex("""\b(\d{1,2})/(\d{1,2})/(20\d{2}|\d{2})\b""")

    /** Extracts structured billing candidates from OCR or pasted bill text. */
    fun extractCandidates(
        rawText: String,
        fallbackDateIso: String = LocalDate.now().toString(),
    ): List<ParsedBillCandidate> {
        val bounded = rawText.take(MAX_INPUT_CHARS)
        val results = mutableListOf<ParsedBillCandidate>()

        for (rawLine in bounded.lineSequence()) {
            if (results.size >= MAX_CANDIDATES) break
            val line = rawLine.trim()
            if (line.length < 6) continue

            val codeMatch = cptOrCdtRegex.find(line) ?: continue
            val code = codeMatch.value.uppercase()
            if (isLikelyZipOrPhone(line, code)) continue

            val amounts = moneyRegex.findAll(line)
                .mapNotNull { MoneyCents.parseToCentsOrNull(it.groupValues[1]) }
                .toList()
            if (amounts.isEmpty()) continue

            val billed = amounts.first()
            val patient = if (amounts.size >= 2) amounts.last() else billed
            val dateIso = parseDateIso(line) ?: fallbackDateIso
            val knownEntry = NcciAndCodeCatalog.findByCode(code)
            val system = when {
                code.startsWith("D") -> CodeSystem.CDT
                code.first().isLetter() -> CodeSystem.HCPCS
                else -> CodeSystem.CPT
            }
            val cleanedDesc = knownEntry?.title ?: extractDescriptionSegment(line, codeMatch.range.last + 1)

            results += ParsedBillCandidate(
                code = code,
                codeSystem = system,
                description = cleanedDesc.ifBlank { "$system Procedure $code" },
                serviceDateIso = dateIso,
                billedCents = billed,
                patientRespCents = patient,
            )
        }
        return results
    }

    /** Converts extracted OCR candidates into ready-to-save [BillingLineItem]s. */
    fun toLineItems(claimId: String, candidates: List<ParsedBillCandidate>): List<BillingLineItem> {
        return candidates.map { c ->
            BillingLineItem(
                id = UUID.randomUUID().toString(),
                claimId = claimId,
                code = c.code,
                codeSystem = c.codeSystem,
                description = c.description,
                serviceDateIso = c.serviceDateIso,
                units = 1,
                billedCents = c.billedCents,
                contractualAdjCents = 0L,
                planPaidCents = (c.billedCents - c.patientRespCents).coerceAtLeast(0L),
                patientRespCents = c.patientRespCents,
            )
        }
    }

    private fun parseDateIso(line: String): String? {
        isoDateRegex.find(line)?.let { return it.groupValues[1] }
        usDateRegex.find(line)?.let { m ->
            val month = m.groupValues[1].toIntOrNull()?.coerceIn(1, 12) ?: return null
            val day = m.groupValues[2].toIntOrNull()?.coerceIn(1, 31) ?: return null
            val yrRaw = m.groupValues[3].toIntOrNull() ?: return null
            val year = if (yrRaw < 100) 2000 + yrRaw else yrRaw
            return "%04d-%02d-%02d".format(year, month, day)
        }
        return null
    }

    private fun extractDescriptionSegment(line: String, startIndex: Int): String {
        val tail = line.drop(startIndex.coerceAtMost(line.length))
        val beforeMoney = moneyRegex.find(tail)?.let { tail.substring(0, it.range.first) } ?: tail
        return beforeMoney.replace(Regex("""\s+"""), " ").trim(' ', '-', ':', '|', '/')
            .take(64)
    }

    private fun isLikelyZipOrPhone(line: String, code: String): Boolean {
        val lower = line.lowercase()
        val hasZipCue = lower.contains("zip") || lower.contains("phone") || lower.contains("fax")
        return hasZipCue && code.all { it.isDigit() }
    }
}
