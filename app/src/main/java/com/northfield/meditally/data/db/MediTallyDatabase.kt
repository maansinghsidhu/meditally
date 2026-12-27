package com.northfield.meditally.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.northfield.meditally.domain.BillingLineItem
import com.northfield.meditally.domain.CodeSystem
import com.northfield.meditally.domain.MedicalClaim
import java.time.LocalDate

@Database(
    entities = [
        ClaimEntity::class,
        LineItemEntity::class,
        DisputePacketEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class MediTallyDatabase : RoomDatabase() {
    abstract fun mediTallyDao(): MediTallyDao

    companion object {
        @Volatile
        private var instance: MediTallyDatabase? = null

        fun getInstance(context: Context): MediTallyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MediTallyDatabase::class.java,
                    "meditally_ledger.db",
                ).build().also { instance = it }
            }
        }
    }
}

/** Provides realistic initial offline audit samples on first cold launch so users see live discrepancies immediately. */
object SeedClaimsFactory {

    const val SAMPLE_ER_CLAIM_ID = "claim-mr-2048"
    const val SAMPLE_DENTAL_CLAIM_ID = "claim-hd-904"

    fun createSeedClaims(): Pair<List<ClaimEntity>, List<LineItemEntity>> {
        val dueEpoch = LocalDate.now().plusDays(30).toEpochDay()
        val erClaim = MedicalClaim(
            id = SAMPLE_ER_CLAIM_ID,
            title = "Memorial Regional ER Visit",
            providerName = "Memorial Regional Medical Center",
            insurerName = "BlueCross PPO",
            memberName = "Primary Member",
            claimNumber = "MR-2048",
            serviceDateIso = "2026-11-12",
            isOutOfNetwork = false,
            disputeStatus = "AUDIT_IN_PROGRESS",
            followUpDueEpochDay = dueEpoch,
            notes = "Sample hospital bill vs. EOB showing NCCI unbundling + duplicate ECG + $45.00 math mismatch.",
        )

        val dentalClaim = MedicalClaim(
            id = SAMPLE_DENTAL_CLAIM_ID,
            title = "Harbor Family Dental Crown",
            providerName = "Harbor Family Dental Group",
            insurerName = "Delta Dental Premier",
            memberName = "Alex (Spouse)",
            claimNumber = "HD-904",
            serviceDateIso = "2026-10-28",
            isOutOfNetwork = false,
            disputeStatus = "OPEN",
            followUpDueEpochDay = null,
            notes = "Dental crown + unbundled bitewing X-ray example.",
        )

        val items = listOf(
            BillingLineItem(
                id = "line-er-1",
                claimId = SAMPLE_ER_CLAIM_ID,
                code = "99284",
                codeSystem = CodeSystem.CPT,
                description = "Emergency Dept Visit Level 4",
                serviceDateIso = "2026-11-12",
                units = 1,
                billedCents = 148000,
                contractualAdjCents = 82000,
                planPaidCents = 52800,
                patientRespCents = 17700, // Expected = 13200 -> $45.00 math mismatch!
                isFlaggedByUser = true,
                flagNote = "Hospital patient balance $45 higher than EOB calculation.",
            ),
            BillingLineItem(
                id = "line-er-2",
                claimId = SAMPLE_ER_CLAIM_ID,
                code = "80053",
                codeSystem = CodeSystem.CPT,
                description = "Comprehensive Metabolic Panel (CMP)",
                serviceDateIso = "2026-11-12",
                units = 1,
                billedCents = 24000,
                contractualAdjCents = 19500,
                planPaidCents = 3600,
                patientRespCents = 900,
            ),
            BillingLineItem(
                id = "line-er-3",
                claimId = SAMPLE_ER_CLAIM_ID,
                code = "80048",
                codeSystem = CodeSystem.CPT,
                description = "Basic Metabolic Panel (BMP)",
                serviceDateIso = "2026-11-12",
                units = 1,
                billedCents = 16500,
                contractualAdjCents = 7500,
                planPaidCents = 0,
                patientRespCents = 9000, // Unbundled inside 80053!
                isFlaggedByUser = true,
                flagNote = "Included inside CMP 80053.",
            ),
            BillingLineItem(
                id = "line-er-4",
                claimId = SAMPLE_ER_CLAIM_ID,
                code = "93000",
                codeSystem = CodeSystem.CPT,
                description = "Electrocardiogram (ECG) Complete",
                serviceDateIso = "2026-11-12",
                units = 1,
                billedCents = 18500,
                contractualAdjCents = 13000,
                planPaidCents = 4400,
                patientRespCents = 1100,
            ),
            BillingLineItem(
                id = "line-er-5",
                claimId = SAMPLE_ER_CLAIM_ID,
                code = "93000",
                codeSystem = CodeSystem.CPT,
                description = "Electrocardiogram (ECG) Complete (Duplicate)",
                serviceDateIso = "2026-11-12",
                units = 1,
                billedCents = 18500,
                contractualAdjCents = 9500,
                planPaidCents = 0,
                patientRespCents = 9000, // Exact duplicate CPT on same date!
                isFlaggedByUser = true,
                flagNote = "Billed twice for single ER ECG.",
            ),
            BillingLineItem(
                id = "line-den-1",
                claimId = SAMPLE_DENTAL_CLAIM_ID,
                code = "D2740",
                codeSystem = CodeSystem.CDT,
                description = "Crown — Porcelain / Ceramic",
                serviceDateIso = "2026-10-28",
                units = 1,
                billedCents = 139000,
                contractualAdjCents = 29000,
                planPaidCents = 55000,
                patientRespCents = 55000,
            ),
            BillingLineItem(
                id = "line-den-2",
                claimId = SAMPLE_DENTAL_CLAIM_ID,
                code = "D0210",
                codeSystem = CodeSystem.CDT,
                description = "Intraoral Complete Series (FMX)",
                serviceDateIso = "2026-10-28",
                units = 1,
                billedCents = 18000,
                contractualAdjCents = 4500,
                planPaidCents = 13500,
                patientRespCents = 0,
            ),
            BillingLineItem(
                id = "line-den-3",
                claimId = SAMPLE_DENTAL_CLAIM_ID,
                code = "D0274",
                codeSystem = CodeSystem.CDT,
                description = "Bitewings — Four Radiographs",
                serviceDateIso = "2026-10-28",
                units = 1,
                billedCents = 8500,
                contractualAdjCents = 1000,
                planPaidCents = 0,
                patientRespCents = 7500, // Unbundled with D0210!
            ),
        )

        val now = System.currentTimeMillis()
        val claimEntities = listOf(
            ClaimEntity.fromDomain(erClaim, now),
            ClaimEntity.fromDomain(dentalClaim, now - 60_000L),
        )
        return claimEntities to items.map { LineItemEntity.fromDomain(it) }
    }
}
