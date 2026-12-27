package com.northfield.meditally.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.meditally.domain.BillingLineItem
import com.northfield.meditally.domain.CodeSystem
import com.northfield.meditally.domain.MedicalClaim

@Entity(tableName = "claims")
data class ClaimEntity(
    @PrimaryKey val id: String,
    val title: String,
    val providerName: String,
    val insurerName: String,
    val memberName: String,
    val claimNumber: String,
    val serviceDateIso: String,
    val isOutOfNetwork: Boolean,
    val disputeStatus: String,
    val followUpDueEpochDay: Long?,
    val notes: String,
    val updatedAtMillis: Long,
) {
    fun toDomain(): MedicalClaim = MedicalClaim(
        id = id,
        title = title,
        providerName = providerName,
        insurerName = insurerName,
        memberName = memberName,
        claimNumber = claimNumber,
        serviceDateIso = serviceDateIso,
        isOutOfNetwork = isOutOfNetwork,
        disputeStatus = disputeStatus,
        followUpDueEpochDay = followUpDueEpochDay,
        notes = notes,
    )

    companion object {
        fun fromDomain(claim: MedicalClaim, updatedAtMillis: Long = System.currentTimeMillis()): ClaimEntity =
            ClaimEntity(
                id = claim.id,
                title = claim.title,
                providerName = claim.providerName,
                insurerName = claim.insurerName,
                memberName = claim.memberName,
                claimNumber = claim.claimNumber,
                serviceDateIso = claim.serviceDateIso,
                isOutOfNetwork = claim.isOutOfNetwork,
                disputeStatus = claim.disputeStatus,
                followUpDueEpochDay = claim.followUpDueEpochDay,
                notes = claim.notes,
                updatedAtMillis = updatedAtMillis,
            )
    }
}

@Entity(
    tableName = "line_items",
    foreignKeys = [
        ForeignKey(
            entity = ClaimEntity::class,
            parentColumns = ["id"],
            childColumns = ["claimId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["claimId"])],
)
data class LineItemEntity(
    @PrimaryKey val id: String,
    val claimId: String,
    val code: String,
    val codeSystem: String,
    val description: String,
    val serviceDateIso: String,
    val units: Int,
    val billedCents: Long,
    val contractualAdjCents: Long,
    val planPaidCents: Long,
    val patientRespCents: Long,
    val isOutOfNetwork: Boolean,
    val isFlaggedByUser: Boolean,
    val flagNote: String,
) {
    fun toDomain(): BillingLineItem = BillingLineItem(
        id = id,
        claimId = claimId,
        code = code,
        codeSystem = runCatching { CodeSystem.valueOf(codeSystem) }.getOrDefault(CodeSystem.CPT),
        description = description,
        serviceDateIso = serviceDateIso,
        units = units,
        billedCents = billedCents,
        contractualAdjCents = contractualAdjCents,
        planPaidCents = planPaidCents,
        patientRespCents = patientRespCents,
        isOutOfNetwork = isOutOfNetwork,
        isFlaggedByUser = isFlaggedByUser,
        flagNote = flagNote,
    )

    companion object {
        fun fromDomain(item: BillingLineItem): LineItemEntity = LineItemEntity(
            id = item.id,
            claimId = item.claimId,
            code = item.code,
            codeSystem = item.codeSystem.name,
            description = item.description,
            serviceDateIso = item.serviceDateIso,
            units = item.units,
            billedCents = item.billedCents,
            contractualAdjCents = item.contractualAdjCents,
            planPaidCents = item.planPaidCents,
            patientRespCents = item.patientRespCents,
            isOutOfNetwork = item.isOutOfNetwork,
            isFlaggedByUser = item.isFlaggedByUser,
            flagNote = item.flagNote,
        )
    }
}

@Entity(tableName = "dispute_packets")
data class DisputePacketEntity(
    @PrimaryKey val id: String,
    val claimId: String,
    val summaryText: String,
    val letterText: String,
    val sourceMode: String,
    val createdAtMillis: Long,
)
