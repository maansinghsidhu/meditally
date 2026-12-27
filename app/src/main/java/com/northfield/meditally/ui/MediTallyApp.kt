package com.northfield.meditally.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.meditally.BuildConfig
import com.northfield.meditally.R
import com.northfield.meditally.ui.components.AddLineItemDialog
import com.northfield.meditally.ui.components.AiDisputeSheet
import com.northfield.meditally.ui.components.BillScannerSheet
import com.northfield.meditally.ui.components.ClaimEditorDialog
import com.northfield.meditally.ui.components.PaywallSheet
import com.northfield.meditally.ui.screens.AuditDeckScreen
import com.northfield.meditally.ui.screens.CodeCrosswalkScreen
import com.northfield.meditally.ui.screens.DisputeVaultScreen
import com.northfield.meditally.ui.theme.MediTallyTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun MediTallyApp(
    viewModel: MediTallyViewModel,
    initialTab: MediTallyDeckTab = MediTallyDeckTab.AUDIT,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(initialTab) }
    var showAddLineDialog by rememberSaveable { mutableStateOf(false) }
    var prefillAddCode by rememberSaveable { mutableStateOf("") }
    var showNewClaimDialog by rememberSaveable { mutableStateOf(false) }

    MediTallyEventsEffect(viewModel = viewModel, snackbarHostState = snackbarHostState)

    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 680

    MediTallyTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                MediTallyTopBar(
                    isProUnlocked = state.entitlement.isProUnlocked,
                    onTierClick = { viewModel.setPaywallVisible(true) },
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar {
                        DeckBarItems(
                            currentTab = currentTab,
                            onSelect = { currentTab = it },
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isWideScreen) {
                    NavigationRail {
                        DeckRailItems(
                            currentTab = currentTab,
                            onSelect = { currentTab = it },
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    MediTallyTabContent(
                        currentTab = currentTab,
                        state = state,
                        viewModel = viewModel,
                        onOpenNewClaim = { showNewClaimDialog = true },
                        onOpenAddLine = { code ->
                            prefillAddCode = code
                            showAddLineDialog = true
                        },
                        onOpenPrivacy = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)),
                                )
                            }
                        },
                    )
                }
            }
        }

        MediTallyOverlays(
            state = state,
            viewModel = viewModel,
            showAddLineDialog = showAddLineDialog,
            prefillAddCode = prefillAddCode,
            showNewClaimDialog = showNewClaimDialog,
            onDismissAddLine = { showAddLineDialog = false },
            onDismissNewClaim = { showNewClaimDialog = false },
        )
    }
}

@Composable
private fun MediTallyEventsEffect(
    viewModel: MediTallyViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is MediTallyUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is MediTallyUiEvent.ShareText -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, event.subject)
                        putExtra(Intent.EXTRA_TEXT, event.text)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, event.subject))
                    }
                }
                is MediTallyUiEvent.ShareFile -> {
                    runCatching {
                        val contentUri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            event.file,
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = event.mimeType
                            putExtra(Intent.EXTRA_SUBJECT, event.subject)
                            putExtra(Intent.EXTRA_STREAM, contentUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, event.subject))
                    }.onFailure {
                        snackbarHostState.showSnackbar("Saved export to ${event.file.name}")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MediTallyTopBar(
    isProUnlocked: Boolean,
    onTierClick: () -> Unit,
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        actions = {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isProUnlocked) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                },
                modifier = Modifier.padding(end = 8.dp),
            ) {
                TextButton(
                    onClick = onTierClick,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (isProUnlocked) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                    ),
                    modifier = Modifier.testTag("btn_header_tier"),
                ) {
                    Text(
                        text = if (isProUnlocked) "PRO" else "FREE",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    )
}

@Composable
private fun MediTallyTabContent(
    currentTab: MediTallyDeckTab,
    state: MediTallyUiState,
    viewModel: MediTallyViewModel,
    onOpenNewClaim: () -> Unit,
    onOpenAddLine: (String) -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    val context = LocalContext.current
    when (currentTab) {
        MediTallyDeckTab.AUDIT -> AuditDeckScreen(
            claims = state.claims,
            activeClaim = state.activeClaim,
            lineItems = state.activeLineItems,
            summary = state.activeSummary,
            onSelectClaim = viewModel::selectClaim,
            onNewClaimClick = onOpenNewClaim,
            onAddLineItemClick = { onOpenAddLine("") },
            onScanBillClick = { viewModel.setScannerSheetVisible(true) },
            onExportCsvClick = viewModel::exportActiveClaimCsv,
            onOpenAiDisputeClick = { viewModel.setAiSheetVisible(true) },
            onToggleFlagLineItem = viewModel::toggleLineItemFlag,
            onDeleteLineItem = viewModel::deleteLineItem,
        )
        MediTallyDeckTab.CROSSWALK -> CodeCrosswalkScreen(
            totalPatientPaidOrExpectedCents = state.totalYearPatientCents,
            annualDeductibleCents = state.preferences.annualDeductibleCents,
            annualOopMaxCents = state.preferences.annualOopMaxCents,
            isProUnlocked = state.entitlement.isProUnlocked,
            onAddCodeToActiveClaim = onOpenAddLine,
            onOpenPaywall = { viewModel.setPaywallVisible(true) },
        )
        MediTallyDeckTab.VAULT -> DisputeVaultScreen(
            claims = state.claims,
            summariesByClaimId = state.summariesByClaimId,
            activeClaim = state.activeClaim,
            entitlement = state.entitlement,
            dynamicColorEnabled = state.preferences.dynamicColorEnabled,
            syncedUserEmail = state.preferences.syncedUserEmail,
            isFirebaseConfigured = state.isFirebaseConfigured,
            onOpenPaywall = { viewModel.setPaywallVisible(true) },
            onSchedule30DayReminder = viewModel::schedule30DayReminder,
            onSendTestNotification = viewModel::sendTestFollowUpNotification,
            onExportDisputePdf = { viewModel.exportDisputePdfPacket(it) },
            onExportJsonBackup = viewModel::exportJsonBackup,
            onImportJsonUri = viewModel::importJsonBackupUri,
            onGoogleSignIn = { viewModel.signInWithGoogle(context) },
            onSyncVaultNow = viewModel::syncCloudVaultNow,
            onSignOut = viewModel::signOutCloud,
            onDeleteCloudAccount = viewModel::deleteCloudAccount,
            onToggleDynamicColor = viewModel::toggleDynamicColor,
            onDeleteClaim = viewModel::deleteClaim,
            onOpenPrivacyPolicy = onOpenPrivacy,
        )
    }
}

@Composable
private fun MediTallyOverlays(
    state: MediTallyUiState,
    viewModel: MediTallyViewModel,
    showAddLineDialog: Boolean,
    prefillAddCode: String,
    showNewClaimDialog: Boolean,
    onDismissAddLine: () -> Unit,
    onDismissNewClaim: () -> Unit,
) {
    val context = LocalContext.current
    val activeClaim = state.activeClaim

    if (showAddLineDialog && activeClaim != null) {
        AddLineItemDialog(
            claimId = activeClaim.id,
            prefillCode = prefillAddCode,
            onDismiss = onDismissAddLine,
            onSave = { item ->
                viewModel.saveLineItem(item)
                onDismissAddLine()
            },
        )
    }
    if (showNewClaimDialog) {
        ClaimEditorDialog(
            onDismiss = onDismissNewClaim,
            onCreate = { claim ->
                viewModel.createClaim(claim)
                onDismissNewClaim()
            },
        )
    }
    if (state.showScannerSheet) {
        BillScannerSheet(
            initialOcrText = state.scannerOcrText,
            isProcessing = state.isScannerBusy,
            onImportUri = { uri -> viewModel.ingestPortalUri(uri, openScannerOnDone = true) },
            onCaptureBitmapForOcr = viewModel::runOcrOnCapturedBitmap,
            onConfirmCandidates = viewModel::confirmOcrCandidates,
            onDismiss = { viewModel.setScannerSheetVisible(false) },
        )
    }
    if (state.showAiSheet && activeClaim != null) {
        AiDisputeSheet(
            claimTitle = activeClaim.title,
            isProUnlocked = state.entitlement.isProUnlocked,
            isRunning = state.isAiRunning,
            extraction = state.aiExtraction,
            onOpenPaywall = {
                viewModel.setAiSheetVisible(false)
                viewModel.setPaywallVisible(true)
            },
            onRunExtraction = viewModel::runAiAuditExtraction,
            onExportPdfPacket = { letter ->
                viewModel.exportDisputePdfPacket(activeClaim, letter)
            },
            onDismiss = { viewModel.setAiSheetVisible(false) },
        )
    }
    if (state.showPaywallSheet) {
        PaywallSheet(
            entitlement = state.entitlement,
            onPurchaseClick = { productId ->
                (context as? Activity)?.let { act -> viewModel.launchPurchase(act, productId) }
            },
            onRestoreClick = viewModel::restorePurchases,
            onToggleProPreview = viewModel::toggleProPreview,
            onDismiss = { viewModel.setPaywallVisible(false) },
        )
    }
}

private fun deckNavEntries() = listOf(
    Triple(MediTallyDeckTab.AUDIT, R.string.nav_audit, Icons.AutoMirrored.Outlined.ReceiptLong),
    Triple(MediTallyDeckTab.CROSSWALK, R.string.nav_crosswalk, Icons.AutoMirrored.Outlined.MenuBook),
    Triple(MediTallyDeckTab.VAULT, R.string.nav_vault, Icons.Outlined.AccountBalanceWallet),
)

@Composable
private fun androidx.compose.foundation.layout.RowScope.DeckBarItems(
    currentTab: MediTallyDeckTab,
    onSelect: (MediTallyDeckTab) -> Unit,
) {
    deckNavEntries().forEach { (tab, labelRes, icon) ->
        val label = stringResource(labelRes)
        NavigationBarItem(
            selected = currentTab == tab,
            onClick = { onSelect(tab) },
            icon = { Icon(icon, contentDescription = label) },
            label = { Text(label) },
            modifier = Modifier.testTag(tab.tag),
        )
    }
}

@Composable
private fun DeckRailItems(
    currentTab: MediTallyDeckTab,
    onSelect: (MediTallyDeckTab) -> Unit,
) {
    deckNavEntries().forEach { (tab, labelRes, icon) ->
        val label = stringResource(labelRes)
        NavigationRailItem(
            selected = currentTab == tab,
            onClick = { onSelect(tab) },
            icon = { Icon(icon, contentDescription = label) },
            label = { Text(label) },
            modifier = Modifier.testTag(tab.tag),
        )
    }
}
