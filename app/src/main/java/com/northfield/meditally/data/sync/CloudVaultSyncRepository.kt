package com.northfield.meditally.data.sync

import android.annotation.SuppressLint
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.meditally.BuildConfig
import com.northfield.meditally.data.db.ClaimEntity
import com.northfield.meditally.data.db.DisputePacketEntity
import com.northfield.meditally.data.db.LineItemEntity
import com.northfield.meditally.data.db.MediTallyDao
import com.northfield.meditally.data.prefs.AppPreferencesStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncResult(
    val success: Boolean,
    val message: String,
    val syncedClaimsCount: Int = 0,
    val userEmail: String = "",
)

/**
 * Optional Google Sign-In (Credential Manager) + Multi-Tenant Firebase Auth (`tenantId = meditally-dfpmb`)
 * + Named Cloud Firestore (`databaseId = meditally`) family vault sync.
 * Strictly optional and gracefully offline-safe when unprovisioned or offline.
 */
class CloudVaultSyncRepository(
    private val context: Context,
    private val dao: MediTallyDao,
    private val preferencesStore: AppPreferencesStore,
) {

    fun isFirebaseConfigured(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    fun currentUserEmail(): String {
        if (!isFirebaseConfigured()) return ""
        return runCatching {
            tenantAuth()?.currentUser?.email.orEmpty()
        }.getOrDefault("")
    }

    suspend fun signInWithGoogle(activityContext: Context): CloudSyncResult = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured()) {
            return@withContext CloudSyncResult(
                success = false,
                message = "Cloud sync is in local offline mode (Firebase config not bundled in this build).",
            )
        }
        @SuppressLint("DiscouragedApi")
        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            return@withContext CloudSyncResult(
                success = false,
                message = "Google OAuth web client ID not provisioned in this build.",
            )
        }
        val serverClientId = context.getString(webClientIdRes)
        return@withContext runCatching {
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(serverClientId)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val credentialManager = CredentialManager.create(activityContext)
                val result = credentialManager.getCredential(activityContext, request)
                val cred = result.credential
                require(
                    cred is CustomCredential &&
                        cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
                ) { "Unsupported credential type returned." }

                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val auth = tenantAuth() ?: error("FirebaseAuth unavailable")
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val email = authResult.user?.email.orEmpty()
                preferencesStore.setSyncAccount(email, System.currentTimeMillis())
                CloudSyncResult(
                    success = true,
                    message = "Signed in to MediTally Family Vault as $email",
                    userEmail = email,
                )
            } catch (_: NoCredentialException) {
                CloudSyncResult(
                    success = false,
                    message = "No Google account available on this device for cloud sign-in.",
                )
            } catch (err: GetCredentialException) {
                CloudSyncResult(
                    success = false,
                    message = "Sign-in canceled or unavailable: ${err.localizedMessage ?: "Credential error"}",
                )
            }
        }.getOrElse { err ->
            CloudSyncResult(
                success = false,
                message = "Sign-in paused: ${err.localizedMessage ?: "Account unavailable"}",
            )
        }
    }

    suspend fun syncVaultNow(): CloudSyncResult = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured()) {
            return@withContext CloudSyncResult(
                success = false,
                message = "Local vault mode active — all claims saved safely on device.",
            )
        }
        val auth = tenantAuth()
        val user = auth?.currentUser
            ?: return@withContext CloudSyncResult(
                success = false,
                message = "Sign in with Google first to sync across family devices.",
            )
        return@withContext runCatching {
            val db = namedFirestore() ?: error("Firestore unavailable")
            val uid = user.uid
            val claims = dao.getAllClaimsOnce()
            val items = dao.getAllLineItemsOnce()
            val packets = dao.getAllDisputePacketsOnce()

            pushRecords(db, uid, claims, items, packets)
            val now = System.currentTimeMillis()
            db.collection("users").document(uid)
                .collection("preferences").document("settings")
                .set(
                    mapOf(
                        "updatedAtMillis" to now,
                        "tenantId" to BuildConfig.FIREBASE_TENANT_ID,
                    ),
                ).await()

            val email = user.email.orEmpty()
            preferencesStore.setSyncAccount(email, now)
            CloudSyncResult(
                success = true,
                message = "Synced ${claims.size} claims & ${items.size} lines to Cloud Vault.",
                syncedClaimsCount = claims.size,
                userEmail = email,
            )
        }.getOrElse { err ->
            CloudSyncResult(
                success = false,
                message = "Cloud sync deferred: ${err.localizedMessage ?: "Check connection"}",
            )
        }
    }

    suspend fun signOut() = withContext(Dispatchers.IO) {
        if (isFirebaseConfigured()) {
            runCatching { tenantAuth()?.signOut() }
        }
        preferencesStore.setSyncAccount("", 0L)
    }

    suspend fun deleteCloudAccountData(): CloudSyncResult = withContext(Dispatchers.IO) {
        val user = tenantAuth()?.currentUser
            ?: return@withContext CloudSyncResult(
                success = false,
                message = "No active Cloud Vault account signed in on this device.",
            )
        return@withContext runCatching {
            val db = namedFirestore() ?: error("Firestore unavailable")
            val uid = user.uid
            val recordsRoot = db.collection("users").document(uid).collection("records")
            for (bucket in listOf("medical_claims", "bill_line_items", "dispute_packets")) {
                val snap = recordsRoot.document(bucket).collection("items").get().await()
                for (doc in snap.documents) {
                    doc.reference.delete().await()
                }
            }
            db.collection("users").document(uid).collection("preferences").document("settings")
                .delete()
                .await()
            user.delete().await()
            preferencesStore.setSyncAccount("", 0L)
            CloudSyncResult(
                success = true,
                message = "Deleted all Cloud Vault records and account from Firebase.",
            )
        }.getOrElse { err ->
            CloudSyncResult(
                success = false,
                message = "Account deletion requires recent sign-in: ${err.localizedMessage ?: "Retry sign-in"}",
            )
        }
    }

    private suspend fun pushRecords(
        db: FirebaseFirestore,
        uid: String,
        claims: List<ClaimEntity>,
        items: List<LineItemEntity>,
        packets: List<DisputePacketEntity>,
    ) {
        val recordsRoot = db.collection("users").document(uid).collection("records")
        for (c in claims) {
            recordsRoot.document("medical_claims").collection("items").document(c.id).set(
                mapOf(
                    "id" to c.id,
                    "title" to c.title,
                    "providerName" to c.providerName,
                    "insurerName" to c.insurerName,
                    "memberName" to c.memberName,
                    "claimNumber" to c.claimNumber,
                    "serviceDateIso" to c.serviceDateIso,
                    "isOutOfNetwork" to c.isOutOfNetwork,
                    "disputeStatus" to c.disputeStatus,
                    "followUpDueEpochDay" to c.followUpDueEpochDay,
                    "notes" to c.notes,
                    "updatedAtMillis" to c.updatedAtMillis,
                ),
            ).await()
        }
        for (item in items) {
            recordsRoot.document("bill_line_items").collection("items").document(item.id).set(
                mapOf(
                    "id" to item.id,
                    "claimId" to item.claimId,
                    "code" to item.code,
                    "codeSystem" to item.codeSystem,
                    "description" to item.description,
                    "serviceDateIso" to item.serviceDateIso,
                    "units" to item.units,
                    "billedCents" to item.billedCents,
                    "contractualAdjCents" to item.contractualAdjCents,
                    "planPaidCents" to item.planPaidCents,
                    "patientRespCents" to item.patientRespCents,
                    "isOutOfNetwork" to item.isOutOfNetwork,
                    "isFlaggedByUser" to item.isFlaggedByUser,
                    "flagNote" to item.flagNote,
                ),
            ).await()
        }
        for (packet in packets) {
            recordsRoot.document("dispute_packets").collection("items").document(packet.id).set(
                mapOf(
                    "id" to packet.id,
                    "claimId" to packet.claimId,
                    "summaryText" to packet.summaryText,
                    "letterText" to packet.letterText,
                    "sourceMode" to packet.sourceMode,
                    "createdAtMillis" to packet.createdAtMillis,
                ),
            ).await()
        }
    }

    private fun tenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun namedFirestore(): FirebaseFirestore? = runCatching {
        FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }.getOrNull()
}
