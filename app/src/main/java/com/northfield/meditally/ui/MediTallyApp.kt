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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.ReceiptLong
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

enum class MediTallyDeckTab(val tag: String) {
    AUDIT("nav_audit"),
    CROSSWALK("nav_crosswalk"),
    VAULT("nav_vault"),
}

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
    var showAddLineDialog by remember { mutableStateOf(false) }
    var prefillAddCode by remember { mutableStateOf("") }
    var showNewClaimDialog by remember { mutableStateOf(false) }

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

    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 680

    MediTallyTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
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
                            color = if (state.entitlement.isProUnlocked) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            modifier = Modifier.padding(end = 8.dp),
                        ) {
                            TextButton(
                                onClick = { viewModel.setPaywallVisible(true) },
                                modifier = Modifier.testTag("btn_header_tier"),
                            ) {
                                Text(
                                    text = if (state.entitlement.isProUnlocked) "PRO" else "FREE",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar {
                        DeckNavDestinations(
                            currentTab = currentTab,
                            onSelect = { currentTab = it },
                            isRail = false,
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
                        DeckNavDestinations(
                            currentTab = currentTab,
                            onSelect = { currentTab = it },
                            isRail = true,
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        MediTallyDeckTab.AUDIT -> AuditDeckScreen(
                            claims = state.claims,
                            activeClaim = state.activeClaim,
                            lineItems = state.activeLineItems,
                            summary = state.activeSummary,
                            onSelectClaim = viewModel::selectClaim,
                            onNewClaimClick = { showNewClaimDialog = true },
                            onAddLineItemClick = {
                                prefillAddCode = ""
                                showAddLineDialog = true
                            },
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
                            onAddCodeToActiveClaim = { code ->
                                prefillAddCode = code
                                showAddLineDialog = true
                            },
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
                            onToggleDynamicColor = viewModel::toggleDynamicColor,
                            onDeleteClaim = viewModel::deleteClaim,
                            onOpenPrivacyPolicy = {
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
        }

        if (showAddLineDialog && state.activeClaim != null) {
            AddLineItemDialog(
                claimId = state.activeClaim!!.id,
                prefillCode = prefillAddCode,
                onDismiss = { showAddLineDialog = false },
                onSave = { item ->
                    viewModel.saveLineItem(item)
                    showAddLineDialog = false
                },
            )
        }

        if (showNewClaimDialog) {
            ClaimEditorDialog(
                onDismiss = { showNewClaimDialog = false },
                onCreate = { claim ->
                    viewModel.createClaim(claim)
                    showNewClaimDialog = false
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

        if (state.showAiSheet && state.activeClaim != null) {
            AiDisputeSheet(
                claimTitle = state.activeClaim!!.title,
                isProUnlocked = state.entitlement.isProUnlocked,
                isRunning = state.isAiRunning,
                extraction = state.aiExtraction,
                onOpenPaywall = {
                    viewModel.setAiSheetVisible(false)
                    viewModel.setPaywallVisible(true)
                },
                onRunExtraction = viewModel::runAiAuditExtraction,
                onExportPdfPacket = { letter ->
                    viewModel.exportDisputePdfPacket(state.activeClaim!!, letter)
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
}

@Composable
private fun DeckNavDestinations(
    currentTab: MediTallyDeckTab,
    onSelect: (MediTallyDeckTab) -> Unit,
    isRail: Boolean,
) {
    val items = listOf(
        Triple(MediTallyDeckTab.AUDIT, R.string.nav_audit, Icons.Outlined.ReceiptLong),
        Triple(MediTallyDeckTab.CROSSWALK, R.string.nav_crosswalk, Icons.Outlined.MenuBook),
        Triple(MediTallyDeckTab.VAULT, R.string.nav_vault, Icons.Outlined.AccountBalanceWallet),
    )
    items.forEach { (tab, labelRes, icon) ->
        val label = stringResource(labelRes)
        if (isRail) {
            NavigationRailItem(
                selected = currentTab == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                modifier = Modifier.testTag(tab.tag),
            )
        } else {
            NavigationBarItem(
                selected = currentTab == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                modifier = Modifier.testTag(tab.tag),
            )
        }
    }
}
