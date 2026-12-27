package com.northfield.meditally.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MediTallyDao {
    @Query("SELECT * FROM claims ORDER BY updatedAtMillis DESC")
    fun observeClaims(): Flow<List<ClaimEntity>>

    @Query("SELECT * FROM claims ORDER BY updatedAtMillis DESC")
    suspend fun getAllClaimsOnce(): List<ClaimEntity>

    @Query("SELECT * FROM claims WHERE id = :claimId LIMIT 1")
    suspend fun getClaimById(claimId: String): ClaimEntity?

    @Query("SELECT * FROM line_items ORDER BY serviceDateIso DESC, code ASC")
    fun observeAllLineItems(): Flow<List<LineItemEntity>>

    @Query("SELECT * FROM line_items WHERE claimId = :claimId ORDER BY serviceDateIso DESC, code ASC")
    suspend fun getLineItemsForClaimOnce(claimId: String): List<LineItemEntity>

    @Query("SELECT * FROM line_items ORDER BY serviceDateIso DESC, code ASC")
    suspend fun getAllLineItemsOnce(): List<LineItemEntity>

    @Query("SELECT * FROM dispute_packets ORDER BY createdAtMillis DESC")
    fun observeDisputePackets(): Flow<List<DisputePacketEntity>>

    @Query("SELECT * FROM dispute_packets ORDER BY createdAtMillis DESC")
    suspend fun getAllDisputePacketsOnce(): List<DisputePacketEntity>

    @Query("SELECT COUNT(*) FROM claims")
    suspend fun countClaims(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClaim(claim: ClaimEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClaims(claims: List<ClaimEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLineItem(item: LineItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLineItems(items: List<LineItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDisputePacket(packet: DisputePacketEntity)

    @Query("DELETE FROM claims WHERE id = :claimId")
    suspend fun deleteClaimById(claimId: String)

    @Query("DELETE FROM line_items WHERE id = :lineItemId")
    suspend fun deleteLineItemById(lineItemId: String)

    @Query("UPDATE line_items SET isFlaggedByUser = :flagged WHERE id = :lineItemId")
    suspend fun setLineItemFlagged(lineItemId: String, flagged: Boolean)

    @Query(
        "UPDATE claims SET disputeStatus = :status, followUpDueEpochDay = :dueEpochDay, " +
            "updatedAtMillis = :nowMillis WHERE id = :claimId",
    )
    suspend fun updateClaimDisputeState(
        claimId: String,
        status: String,
        dueEpochDay: Long?,
        nowMillis: Long,
    )

    @Transaction
    suspend fun replaceSeedOrImport(claims: List<ClaimEntity>, items: List<LineItemEntity>) {
        upsertClaims(claims)
        upsertLineItems(items)
    }
}
