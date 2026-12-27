package com.northfield.meditally.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.mediTallyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "meditally_preferences",
)

/** Snapshot of user preferences persisted in DataStore. */
data class AppPreferencesSnapshot(
    val activeClaimId: String = "",
    val dynamicColorEnabled: Boolean = false,
    val proPreviewEnabled: Boolean = false,
    val playEntitlementCachedPro: Boolean = false,
    val annualDeductibleCents: Long = 300_000L, // $3,000.00 default
    val annualOopMaxCents: Long = 750_000L, // $7,500.00 default
    val syncedUserEmail: String = "",
    val lastSyncEpochMillis: Long = 0L,
)

/**
 * DataStore-backed preferences store.
 * Every read/write explicitly runs on [Dispatchers.IO] to prevent Main-thread AB-BA deadlocks.
 */
class AppPreferencesStore(private val context: Context) {

    private object Keys {
        val activeClaimId = stringPreferencesKey("active_claim_id")
        val dynamicColorEnabled = booleanPreferencesKey("dynamic_color_enabled")
        val proPreviewEnabled = booleanPreferencesKey("pro_preview_enabled")
        val playEntitlementCachedPro = booleanPreferencesKey("play_entitlement_cached_pro")
        val annualDeductibleCents = longPreferencesKey("annual_deductible_cents")
        val annualOopMaxCents = longPreferencesKey("annual_oop_max_cents")
        val syncedUserEmail = stringPreferencesKey("synced_user_email")
        val lastSyncEpochMillis = longPreferencesKey("last_sync_epoch_millis")
    }

    val preferencesFlow: Flow<AppPreferencesSnapshot> = context.mediTallyDataStore.data
        .map { prefs -> prefs.toSnapshot() }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): AppPreferencesSnapshot = withContext(Dispatchers.IO) {
        context.mediTallyDataStore.data.first().toSnapshot()
    }

    suspend fun setActiveClaimId(claimId: String) = withContext(Dispatchers.IO) {
        context.mediTallyDataStore.edit { it[Keys.activeClaimId] = claimId }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.mediTallyDataStore.edit { it[Keys.dynamicColorEnabled] = enabled }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.mediTallyDataStore.edit { it[Keys.proPreviewEnabled] = enabled }
    }

    suspend fun setPlayEntitlementCachedPro(isPro: Boolean) = withContext(Dispatchers.IO) {
        context.mediTallyDataStore.edit { it[Keys.playEntitlementCachedPro] = isPro }
    }

    suspend fun setAnnualCaps(deductibleCents: Long, oopMaxCents: Long) = withContext(Dispatchers.IO) {
        context.mediTallyDataStore.edit {
            it[Keys.annualDeductibleCents] = deductibleCents.coerceAtLeast(0L)
            it[Keys.annualOopMaxCents] = oopMaxCents.coerceAtLeast(0L)
        }
    }

    suspend fun setSyncAccount(email: String, lastSyncMillis: Long) = withContext(Dispatchers.IO) {
        context.mediTallyDataStore.edit {
            it[Keys.syncedUserEmail] = email
            it[Keys.lastSyncEpochMillis] = lastSyncMillis
        }
    }

    private fun Preferences.toSnapshot(): AppPreferencesSnapshot = AppPreferencesSnapshot(
        activeClaimId = this[Keys.activeClaimId].orEmpty(),
        dynamicColorEnabled = this[Keys.dynamicColorEnabled] ?: false,
        proPreviewEnabled = this[Keys.proPreviewEnabled] ?: false,
        playEntitlementCachedPro = this[Keys.playEntitlementCachedPro] ?: false,
        annualDeductibleCents = this[Keys.annualDeductibleCents] ?: 300_000L,
        annualOopMaxCents = this[Keys.annualOopMaxCents] ?: 750_000L,
        syncedUserEmail = this[Keys.syncedUserEmail].orEmpty(),
        lastSyncEpochMillis = this[Keys.lastSyncEpochMillis] ?: 0L,
    )
}
