package com.northfield.meditally.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.meditally.R
import com.northfield.meditally.data.billing.EntitlementState
import com.northfield.meditally.domain.ClaimAuditSummary
import com.northfield.meditally.domain.MedicalClaim
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.ui.theme.TabularMonoNumberStyle
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun DisputeVaultScreen(
    claims: List<MedicalClaim>,
    summariesByClaimId: Map<String, ClaimAuditSummary>,
    activeClaim: MedicalClaim?,
    entitlement: EntitlementState,
    dynamicColorEnabled: Boolean,
    syncedUserEmail: String,
    isFirebaseConfigured: Boolean,
    onOpenPaywall: () -> Unit,
    onSchedule30DayReminder: (MedicalClaim) -> Unit,
    onSendTestNotification: (MedicalClaim) -> Unit,
    onExportDisputePdf: (MedicalClaim) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonUri: (android.net.Uri) -> Unit,
    onGoogleSignIn: () -> Unit,
    onSyncVaultNow: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteCloudAccount: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onDeleteClaim: (String) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pendingDeleteClaimId by rememberSaveable { mutableStateOf<String?>(null) }
    var showDeleteCloudConfirm by rememberSaveable { mutableStateOf(false) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val pendingDeleteClaim = claims.firstOrNull { it.id == pendingDeleteClaimId }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            pendingNotificationAction?.invoke()
        }
        pendingNotificationAction = null
    }

    fun runWithNotificationPermission(block: () -> Unit) {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            block()
        } else {
            pendingNotificationAction = block
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportJsonUri(uri)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ProStatusVaultCard(
                entitlement = entitlement,
                onOpenPaywall = onOpenPaywall,
            )
        }

        if (activeClaim != null) {
            item {
                DisputeWindowCard(
                    claim = activeClaim,
                    onSchedule30DayReminder = {
                        runWithNotificationPermission { onSchedule30DayReminder(activeClaim) }
                    },
                    onSendTestNotification = {
                        runWithNotificationPermission { onSendTestNotification(activeClaim) }
                    },
                    onExportDisputePdf = { onExportDisputePdf(activeClaim) },
                )
            }
        }

        item {
            CloudVaultSyncCard(
                syncedUserEmail = syncedUserEmail,
                isFirebaseConfigured = isFirebaseConfigured,
                onGoogleSignIn = onGoogleSignIn,
                onSyncVaultNow = onSyncVaultNow,
                onSignOut = onSignOut,
                onRequestDeleteCloud = { showDeleteCloudConfirm = true },
            )
        }

        item {
            BackupAndAppearanceCard(
                dynamicColorEnabled = dynamicColorEnabled,
                onToggleDynamicColor = onToggleDynamicColor,
                onExportJsonBackup = onExportJsonBackup,
                onImportJsonBackup = { jsonImportLauncher.launch(arrayOf("application/json", "*/*")) },
                onOpenPrivacyPolicy = onOpenPrivacyPolicy,
            )
        }

        item {
            Text(
                text = "Saved Claims Vault (${claims.size})",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        items(claims, key = { it.id }) { claim ->
            val summary = summariesByClaimId[claim.id]
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = claim.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "#${claim.claimNumber} • ${claim.providerName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (summary != null) {
                            Text(
                                text = "Overcharge Flagged: ${MoneyCents.format(summary.detectedOverchargeCents)}",
                                style = MaterialTheme.typography.labelLarge.merge(TabularMonoNumberStyle),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { pendingDeleteClaimId = claim.id },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(R.string.action_delete))
                    }
                }
            }
        }
    }

    pendingDeleteClaim?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteClaimId = null },
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = { Text("Delete ${target.title}?") },
            text = {
                Text(
                    "This removes claim #${target.claimNumber} and its itemized ledger lines " +
                        "from your local vault.",
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteClaim(target.id)
                        pendingDeleteClaimId = null
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteClaimId = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showDeleteCloudConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteCloudConfirm = false },
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            title = { Text("Delete Cloud Vault Account?") },
            text = {
                Text(
                    "Permanently deletes your Cloud Vault Firestore records and Firebase Auth account. " +
                        "Local claims stay on this device.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCloudAccount()
                        showDeleteCloudConfirm = false
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteCloudConfirm = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun ProStatusVaultCard(
    entitlement: EntitlementState,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = entitlement.activePlanLabel,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("vault_tier_label"),
            )
            Text(
                text = stringResource(R.string.vault_pro_summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Button(
                onClick = onOpenPaywall,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_open_paywall"),
            ) {
                Text(
                    if (entitlement.isProUnlocked) {
                        stringResource(R.string.action_manage_pro)
                    } else {
                        stringResource(R.string.action_upgrade_pro)
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DisputeWindowCard(
    claim: MedicalClaim,
    onSchedule30DayReminder: () -> Unit,
    onSendTestNotification: () -> Unit,
    onExportDisputePdf: () -> Unit,
) {
    val dueText = claim.followUpDueEpochDay?.let {
        "Follow-up window due: ${LocalDate.ofEpochDay(it)}"
    } ?: "No 30-day billing follow-up scheduled yet."

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.dispute_reminders_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "${claim.title}: $dueText",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSchedule30DayReminder,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_schedule_reminder"),
                ) {
                    Text(stringResource(R.string.action_schedule_30d))
                }
                OutlinedButton(
                    onClick = onSendTestNotification,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_test_notification"),
                ) {
                    Text(stringResource(R.string.action_preview_notification))
                }
                OutlinedButton(
                    onClick = onExportDisputePdf,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_generate_dispute_pdf"),
                ) {
                    Text(stringResource(R.string.action_export_dispute_pdf))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudVaultSyncCard(
    syncedUserEmail: String,
    isFirebaseConfigured: Boolean,
    onGoogleSignIn: () -> Unit,
    onSyncVaultNow: () -> Unit,
    onSignOut: () -> Unit,
    onRequestDeleteCloud: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.cloud_vault_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = when {
                    syncedUserEmail.isNotBlank() -> "Signed in as $syncedUserEmail (Tenant Vault Ready)"
                    isFirebaseConfigured -> stringResource(R.string.cloud_vault_optional_body)
                    else -> stringResource(R.string.cloud_vault_offline_body)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (syncedUserEmail.isBlank()) {
                    Button(
                        onClick = onGoogleSignIn,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_google_sync"),
                    ) {
                        Text(stringResource(R.string.action_google_sign_in))
                    }
                } else {
                    Button(
                        onClick = onSyncVaultNow,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_google_sync"),
                    ) {
                        Text(stringResource(R.string.action_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(R.string.action_sign_out))
                    }
                    OutlinedButton(
                        onClick = onRequestDeleteCloud,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_delete_cloud_account"),
                    ) {
                        Text("Delete Cloud Data")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackupAndAppearanceCard(
    dynamicColorEnabled: Boolean,
    onToggleDynamicColor: (Boolean) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.vault_backup_settings_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.setting_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = dynamicColorEnabled, onCheckedChange = onToggleDynamicColor)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportJsonBackup,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_export_json))
                }
                OutlinedButton(
                    onClick = onImportJsonBackup,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_import_json))
                }
                OutlinedButton(
                    onClick = onOpenPrivacyPolicy,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_privacy_policy))
                }
            }
        }
    }
}
