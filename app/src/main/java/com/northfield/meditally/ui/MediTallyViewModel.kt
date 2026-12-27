package com.northfield.meditally.ui

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.northfield.meditally.data.ai.AiAuditExtraction
import com.northfield.meditally.data.ai.AiBillExtractorRepository
import com.northfield.meditally.data.billing.EntitlementRepository
import com.northfield.meditally.data.billing.EntitlementState
import com.northfield.meditally.data.billing.PlayBillingEntitlementRepository
import com.northfield.meditally.data.db.ClaimEntity
import com.northfield.meditally.data.db.DisputePacketEntity
import com.northfield.meditally.data.db.LineItemEntity
import com.northfield.meditally.data.db.MediTallyDao
import com.northfield.meditally.data.db.MediTallyDatabase
import com.northfield.meditally.data.db.SeedClaimsFactory
import com.northfield.meditally.data.pdf.DisputePdfGenerator
import com.northfield.meditally.data.pdf.PortalPdfAndOcrHelper
import com.northfield.meditally.data.prefs.AppPreferencesSnapshot
import com.northfield.meditally.data.prefs.AppPreferencesStore
import com.northfield.meditally.data.sync.CloudVaultSyncRepository
import com.northfield.meditally.domain.BillingLineItem
import com.northfield.meditally.domain.ClaimAuditSummary
import com.northfield.meditally.domain.CsvAndJsonCodec
import com.northfield.meditally.domain.MedicalClaim
import com.northfield.meditally.domain.OcrBillParser
import com.northfield.meditally.domain.ParsedBillCandidate
import com.northfield.meditally.domain.ReconciliationAuditEngine
import com.northfield.meditally.notifications.DisputeReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.time.LocalDate
import java.util.UUID

enum class MediTallyDeckTab(val tag: String) {
    AUDIT("nav_audit"),
    CROSSWALK("nav_crosswalk"),
    VAULT("nav_vault"),
}

sealed interface MediTallyUiEvent {
    data class ShowMessage(val message: String) : MediTallyUiEvent
    data class ShareText(val subject: String, val text: String) : MediTallyUiEvent
    data class ShareFile(val file: File, val mimeType: String, val subject: String) : MediTallyUiEvent
}

data class MediTallyUiState(
    val claims: List<MedicalClaim> = emptyList(),
    val activeClaim: MedicalClaim? = null,
    val activeLineItems: List<BillingLineItem> = emptyList(),
    val activeSummary: ClaimAuditSummary? = null,
    val summariesByClaimId: Map<String, ClaimAuditSummary> = emptyMap(),
    val totalYearPatientCents: Long = 0L,
    val preferences: AppPreferencesSnapshot = AppPreferencesSnapshot(),
    val entitlement: EntitlementState = EntitlementState(),
    val isFirebaseConfigured: Boolean = false,
    val isScannerBusy: Boolean = false,
    val scannerOcrText: String = "",
    val lastCapturedBitmap: Bitmap? = null,
    val showScannerSheet: Boolean = false,
    val showAiSheet: Boolean = false,
    val isAiRunning: Boolean = false,
    val aiExtraction: AiAuditExtraction? = null,
    val showPaywallSheet: Boolean = false,
)

class MediTallyViewModel(
    private val appContext: Context,
    private val dao: MediTallyDao,
    private val preferencesStore: AppPreferencesStore,
    private val entitlementRepo: EntitlementRepository,
    private val aiExtractorRepo: AiBillExtractorRepository,
    private val cloudSyncRepo: CloudVaultSyncRepository,
    private val pdfGenerator: DisputePdfGenerator,
    private val portalOcrHelper: PortalPdfAndOcrHelper,
) : ViewModel() {

    private val sheetState = MutableStateFlow(SheetLocalState())
    private val _events = MutableSharedFlow<MediTallyUiEvent>()
    val events: SharedFlow<MediTallyUiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<MediTallyUiState> = combine(
        dao.observeClaims(),
        dao.observeAllLineItems(),
        preferencesStore.preferencesFlow,
        entitlementRepo.state,
        sheetState,
    ) { claimEntities, itemEntities, prefs, entitlement, local ->
        val claims = claimEntities.map { it.toDomain() }
        val items = itemEntities.map { it.toDomain() }
        val itemsByClaim = items.groupBy { it.claimId }
        val summaries = claims.associate { claim ->
            claim.id to ReconciliationAuditEngine.auditClaim(
                claim = claim,
                items = itemsByClaim[claim.id].orEmpty(),
            )
        }
        val activeClaim = claims.firstOrNull { it.id == prefs.activeClaimId } ?: claims.firstOrNull()
        val activeItems = activeClaim?.let { itemsByClaim[it.id].orEmpty() }.orEmpty()
        val activeSummary = activeClaim?.let { summaries[it.id] }
        val totalPatient = summaries.values.sumOf { it.totalExpectedPatientCents }

        MediTallyUiState(
            claims = claims,
            activeClaim = activeClaim,
            activeLineItems = activeItems,
            activeSummary = activeSummary,
            summariesByClaimId = summaries,
            totalYearPatientCents = totalPatient,
            preferences = prefs,
            entitlement = entitlement,
            isFirebaseConfigured = cloudSyncRepo.isFirebaseConfigured(),
            isScannerBusy = local.isScannerBusy,
            scannerOcrText = local.scannerOcrText,
            lastCapturedBitmap = local.lastCapturedBitmap,
            showScannerSheet = local.showScannerSheet,
            showAiSheet = local.showAiSheet,
            isAiRunning = local.isAiRunning,
            aiExtraction = local.aiExtraction,
            showPaywallSheet = local.showPaywallSheet,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MediTallyUiState(),
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.countClaims() == 0) {
                val (seedClaims, seedItems) = SeedClaimsFactory.createSeedClaims()
                dao.replaceSeedOrImport(seedClaims, seedItems)
                preferencesStore.setActiveClaimId(SeedClaimsFactory.SAMPLE_ER_CLAIM_ID)
            }
        }
    }

    fun refreshBilling() {
        entitlementRepo.refreshPurchases()
    }

    fun selectClaim(claimId: String) {
        viewModelScope.launch {
            preferencesStore.setActiveClaimId(claimId)
        }
    }

    fun createClaim(claim: MedicalClaim) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertClaim(ClaimEntity.fromDomain(claim))
            preferencesStore.setActiveClaimId(claim.id)
            _events.emit(MediTallyUiEvent.ShowMessage("Created claim ${claim.title}"))
        }
    }

    fun deleteClaim(claimId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteClaimById(claimId)
            _events.emit(MediTallyUiEvent.ShowMessage("Claim removed from vault."))
        }
    }

    fun saveLineItem(item: BillingLineItem) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertLineItem(LineItemEntity.fromDomain(item))
            _events.emit(MediTallyUiEvent.ShowMessage("Saved ${item.code} to ledger."))
        }
    }

    fun toggleLineItemFlag(lineItemId: String, flagged: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.setLineItemFlagged(lineItemId, flagged)
        }
    }

    fun deleteLineItem(lineItemId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteLineItemById(lineItemId)
        }
    }

    fun setScannerSheetVisible(visible: Boolean) {
        sheetState.value = sheetState.value.copy(showScannerSheet = visible)
    }

    fun setAiSheetVisible(visible: Boolean) {
        sheetState.value = sheetState.value.copy(showAiSheet = visible)
    }

    fun setPaywallVisible(visible: Boolean) {
        sheetState.value = sheetState.value.copy(showPaywallSheet = visible)
    }

    fun ingestPortalUri(uri: Uri, openScannerOnDone: Boolean = true) {
        viewModelScope.launch {
            sheetState.value = sheetState.value.copy(
                isScannerBusy = true,
                showScannerSheet = openScannerOnDone,
            )
            val result = portalOcrHelper.ingestUri(uri)
            result.onSuccess { doc ->
                sheetState.value = sheetState.value.copy(
                    isScannerBusy = false,
                    scannerOcrText = doc.extractedText.ifBlank {
                        "Imported ${doc.displayName}. Paste or edit bill lines below if text was faint."
                    },
                    lastCapturedBitmap = doc.previewBitmap,
                )
                _events.emit(MediTallyUiEvent.ShowMessage("Imported ${doc.displayName} for offline audit."))
            }.onFailure { err ->
                sheetState.value = sheetState.value.copy(isScannerBusy = false)
                _events.emit(MediTallyUiEvent.ShowMessage(err.message ?: "Unable to read document."))
            }
        }
    }

    fun runOcrOnCapturedBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            sheetState.value = sheetState.value.copy(isScannerBusy = true, lastCapturedBitmap = bitmap)
            val text = portalOcrHelper.runOnDeviceOcr(bitmap)
            sheetState.value = sheetState.value.copy(
                isScannerBusy = false,
                scannerOcrText = text.ifBlank { "No crisp CPT text recognized; try better lighting or paste text." },
            )
        }
    }

    fun confirmOcrCandidates(candidates: List<ParsedBillCandidate>) {
        val active = uiState.value.activeClaim ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val newItems = OcrBillParser.toLineItems(active.id, candidates)
            dao.upsertLineItems(newItems.map { LineItemEntity.fromDomain(it) })
            sheetState.value = sheetState.value.copy(showScannerSheet = false)
            _events.emit(MediTallyUiEvent.ShowMessage("Imported ${newItems.size} extracted lines."))
        }
    }

    fun exportActiveClaimCsv() {
        val state = uiState.value
        val claim = state.activeClaim ?: return
        val summary = state.activeSummary ?: return
        viewModelScope.launch {
            val csv = CsvAndJsonCodec.exportClaimCsv(claim, state.activeLineItems, summary)
            val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(dir, "meditally_${claim.claimNumber}.csv")
            outFile.writeText(csv)
            _events.emit(
                MediTallyUiEvent.ShareFile(
                    file = outFile,
                    mimeType = "text/csv",
                    subject = "MediTally Audit CSV — ${claim.title}",
                ),
            )
        }
    }

    fun runAiAuditExtraction(eobTextSnippet: String) {
        val state = uiState.value
        val claim = state.activeClaim ?: return
        val summary = state.activeSummary ?: return
        if (!state.entitlement.isProUnlocked) {
            sheetState.value = sheetState.value.copy(showPaywallSheet = true)
            return
        }
        viewModelScope.launch {
            sheetState.value = sheetState.value.copy(isAiRunning = true)
            val extraction = aiExtractorRepo.analyzeClaimWithAi(
                claim = claim,
                items = state.activeLineItems,
                summary = summary,
                billPhotoBitmap = state.lastCapturedBitmap,
                eobTextSnippet = eobTextSnippet,
            )
            dao.upsertDisputePacket(
                DisputePacketEntity(
                    id = UUID.randomUUID().toString(),
                    claimId = claim.id,
                    summaryText = extraction.plainEnglishSummary,
                    letterText = extraction.disputeLetterDraft,
                    sourceMode = extraction.sourceMode.name,
                    createdAtMillis = System.currentTimeMillis(),
                ),
            )
            sheetState.value = sheetState.value.copy(isAiRunning = false, aiExtraction = extraction)
        }
    }

    fun exportDisputePdfPacket(claim: MedicalClaim, letterOverride: String? = null) {
        val state = uiState.value
        if (!state.entitlement.isProUnlocked) {
            sheetState.value = sheetState.value.copy(showPaywallSheet = true)
            return
        }
        viewModelScope.launch {
            val items = dao.getLineItemsForClaimOnce(claim.id).map { it.toDomain() }
            val summary = ReconciliationAuditEngine.auditClaim(claim, items)
            val letter = letterOverride?.takeIf { it.isNotBlank() }
                ?: aiExtractorRepo.buildDeterministicFallback(claim, items, summary).disputeLetterDraft
            val pdfResult = pdfGenerator.generateDisputePacketPdf(claim, items, summary, letter)
            pdfResult.onSuccess { file ->
                _events.emit(
                    MediTallyUiEvent.ShareFile(
                        file = file,
                        mimeType = "application/pdf",
                        subject = "MediTally Provider Dispute Packet #${claim.claimNumber}",
                    ),
                )
            }.onFailure { err ->
                _events.emit(MediTallyUiEvent.ShowMessage(err.message ?: "PDF export failed."))
            }
        }
    }

    fun schedule30DayReminder(claim: MedicalClaim) {
        viewModelScope.launch(Dispatchers.IO) {
            val dueEpoch = LocalDate.now().plusDays(30).toEpochDay()
            dao.updateClaimDisputeState(
                claimId = claim.id,
                status = "FOLLOWUP_SCHEDULED",
                dueEpochDay = dueEpoch,
                nowMillis = System.currentTimeMillis(),
            )
            DisputeReminderScheduler.scheduleFollowUpWindow(appContext, claim.id, delayDays = 30L)
            _events.emit(MediTallyUiEvent.ShowMessage("30-day dispute follow-up scheduled for ${claim.title}."))
        }
    }

    fun sendTestFollowUpNotification(claim: MedicalClaim) {
        viewModelScope.launch(Dispatchers.IO) {
            val items = dao.getLineItemsForClaimOnce(claim.id).map { it.toDomain() }
            val summary = ReconciliationAuditEngine.auditClaim(claim, items)
            val sent = DisputeReminderScheduler.showDisputeNotificationNow(
                context = appContext,
                claimId = claim.id,
                claimTitle = claim.title,
                overchargeCents = summary.detectedOverchargeCents,
            )
            _events.emit(
                MediTallyUiEvent.ShowMessage(
                    if (sent) {
                        "Dispute reminder notification dispatched with Mark Disputed & Snooze 7d actions."
                    } else {
                        "Enable notification permission to preview dispute reminders."
                    },
                ),
            )
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        entitlementRepo.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        entitlementRepo.restorePurchases()
    }

    fun toggleProPreview(enabled: Boolean) {
        viewModelScope.launch {
            entitlementRepo.setProPreviewEnabled(enabled)
        }
    }

    fun toggleDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setDynamicColorEnabled(enabled)
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            val res = cloudSyncRepo.signInWithGoogle(activityContext)
            _events.emit(MediTallyUiEvent.ShowMessage(res.message))
        }
    }

    fun syncCloudVaultNow() {
        viewModelScope.launch {
            val res = cloudSyncRepo.syncVaultNow()
            _events.emit(MediTallyUiEvent.ShowMessage(res.message))
        }
    }

    fun signOutCloud() {
        viewModelScope.launch {
            cloudSyncRepo.signOut()
            _events.emit(MediTallyUiEvent.ShowMessage("Signed out of Cloud Vault."))
        }
    }

    fun deleteCloudAccount() {
        viewModelScope.launch {
            val res = cloudSyncRepo.deleteCloudAccountData()
            _events.emit(MediTallyUiEvent.ShowMessage(res.message))
        }
    }

    fun exportJsonBackup() {
        viewModelScope.launch(Dispatchers.IO) {
            val claims = dao.getAllClaimsOnce().map { it.toDomain() }
            val items = dao.getAllLineItemsOnce().map { it.toDomain() }
            val jsonText = CsvAndJsonCodec.exportJson(claims, items)
            val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "meditally_backup.json")
            file.writeText(jsonText)
            _events.emit(
                MediTallyUiEvent.ShareFile(
                    file = file,
                    mimeType = "application/json",
                    subject = "MediTally Ledger Backup JSON",
                ),
            )
        }
    }

    fun importJsonBackupUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val raw = runCatching {
                appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    readBoundedUtf8(stream, CsvAndJsonCodec.MAX_IMPORT_BYTES)
                } ?: error("Cannot read selected file.")
            }.getOrElse { err ->
                _events.emit(MediTallyUiEvent.ShowMessage(err.message ?: "Import failed."))
                return@launch
            }
            CsvAndJsonCodec.importJson(raw).onSuccess { bundle ->
                dao.replaceSeedOrImport(
                    claims = bundle.claims.map { ClaimEntity.fromDomain(it) },
                    items = bundle.lineItems.map { LineItemEntity.fromDomain(it) },
                )
                _events.emit(
                    MediTallyUiEvent.ShowMessage("Imported ${bundle.claims.size} claims safely."),
                )
            }.onFailure { err ->
                _events.emit(MediTallyUiEvent.ShowMessage(err.message ?: "Invalid backup archive."))
            }
        }
    }

    private fun readBoundedUtf8(stream: InputStream, maxBytes: Int): String {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                error("Archive exceeds 256 KB limit.")
            }
            out.write(buffer, 0, read)
        }
        return out.toByteArray().toString(Charsets.UTF_8)
    }

    private data class SheetLocalState(
        val isScannerBusy: Boolean = false,
        val scannerOcrText: String = "",
        val lastCapturedBitmap: Bitmap? = null,
        val showScannerSheet: Boolean = false,
        val showAiSheet: Boolean = false,
        val isAiRunning: Boolean = false,
        val aiExtraction: AiAuditExtraction? = null,
        val showPaywallSheet: Boolean = false,
    )

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appCtx = context.applicationContext
            val db = MediTallyDatabase.getInstance(appCtx)
            val prefs = AppPreferencesStore(appCtx)
            return MediTallyViewModel(
                appContext = appCtx,
                dao = db.mediTallyDao(),
                preferencesStore = prefs,
                entitlementRepo = PlayBillingEntitlementRepository(appCtx, prefs),
                aiExtractorRepo = AiBillExtractorRepository(appCtx),
                cloudSyncRepo = CloudVaultSyncRepository(appCtx, db.mediTallyDao(), prefs),
                pdfGenerator = DisputePdfGenerator(appCtx),
                portalOcrHelper = PortalPdfAndOcrHelper(appCtx),
            ) as T
        }
    }
}
