package com.northfield.meditally.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.northfield.meditally.R
import com.northfield.meditally.domain.AuditFinding
import com.northfield.meditally.domain.AuditSeverity
import com.northfield.meditally.domain.BillingLineItem
import com.northfield.meditally.domain.ClaimAuditSummary
import com.northfield.meditally.domain.MedicalClaim
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.ui.components.EobWaterfallCanvasCard
import com.northfield.meditally.ui.theme.TabularMonoNumberStyle
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuditDeckScreen(
    claims: List<MedicalClaim>,
    activeClaim: MedicalClaim?,
    lineItems: List<BillingLineItem>,
    summary: ClaimAuditSummary?,
    onSelectClaim: (String) -> Unit,
    onNewClaimClick: () -> Unit,
    onAddLineItemClick: () -> Unit,
    onScanBillClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onOpenAiDisputeClick: () -> Unit,
    onToggleFlagLineItem: (String, Boolean) -> Unit,
    onDeleteLineItem: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ClaimSwitcherStrip(
                claims = claims,
                activeClaimId = activeClaim?.id.orEmpty(),
                onSelectClaim = onSelectClaim,
                onNewClaimClick = onNewClaimClick,
            )
        }

        if (activeClaim == null || summary == null) {
            item {
                EmptyAuditCard(onNewClaimClick = onNewClaimClick)
            }
            return@LazyColumn
        }

        item {
            ClaimContextHeader(claim = activeClaim)
        }

        item {
            EobWaterfallCanvasCard(summary = summary)
        }

        item {
            QuickActionRow(
                onAddLineItemClick = onAddLineItemClick,
                onScanBillClick = onScanBillClick,
                onExportCsvClick = onExportCsvClick,
                onOpenAiDisputeClick = onOpenAiDisputeClick,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Itemized Ledger (${lineItems.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.ledger_swipe_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (lineItems.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.empty_lines_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.empty_lines_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onAddLineItemClick,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text(stringResource(R.string.action_add_line_item))
                            }
                            OutlinedButton(
                                onClick = onScanBillClick,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text(stringResource(R.string.action_scan_bill))
                            }
                        }
                    }
                }
            }
        } else {
            items(lineItems, key = { it.id }) { item ->
                val itemFindings = summary.findingsByLineId[item.id].orEmpty()
                SwipeableLedgerLineCard(
                    item = item,
                    findings = itemFindings,
                    onToggleFlag = { onToggleFlagLineItem(item.id, !item.isFlaggedByUser) },
                    onDelete = { onDeleteLineItem(item.id) },
                )
            }
        }
    }
}

@Composable
private fun ClaimSwitcherStrip(
    claims: List<MedicalClaim>,
    activeClaimId: String,
    onSelectClaim: (String) -> Unit,
    onNewClaimClick: () -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(claims, key = { it.id }) { claim ->
            FilterChip(
                selected = claim.id == activeClaimId,
                onClick = { onSelectClaim(claim.id) },
                label = {
                    Text(
                        text = "${claim.title} (#${claim.claimNumber})",
                        maxLines = 1,
                    )
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("claim_chip_${claim.id}"),
            )
        }
        item {
            AssistChip(
                onClick = onNewClaimClick,
                label = { Text(stringResource(R.string.action_new_claim)) },
                leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_new_claim"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClaimContextHeader(claim: MedicalClaim) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = claim.providerName,
                    style = MaterialTheme.typography.titleMedium,
                )
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = claim.disputeStatus.replace('_', ' '),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = "${claim.insurerName} • ${claim.memberName} • DOS ${claim.serviceDateIso}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickActionRow(
    onAddLineItemClick: () -> Unit,
    onScanBillClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onOpenAiDisputeClick: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onAddLineItemClick,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_add_line_item"),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Text(" ${stringResource(R.string.action_add_line_item)}")
        }
        OutlinedButton(
            onClick = onScanBillClick,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_scan_bill"),
        ) {
            Icon(Icons.Outlined.DocumentScanner, contentDescription = null)
            Text(" ${stringResource(R.string.action_scan_bill)}")
        }
        OutlinedButton(
            onClick = onExportCsvClick,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_export_csv"),
        ) {
            Icon(Icons.Outlined.Download, contentDescription = null)
            Text(" ${stringResource(R.string.action_export_csv)}")
        }
        Button(
            onClick = onOpenAiDisputeClick,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_ai_dispute"),
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
            Text(" ${stringResource(R.string.action_ai_dispute)}")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SwipeableLedgerLineCard(
    item: BillingLineItem,
    findings: List<AuditFinding>,
    onToggleFlag: () -> Unit,
    onDelete: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var crossedThreshold by remember { mutableFloatStateOf(0f) }

    val borderColor = when {
        findings.any { it.severity == AuditSeverity.CRITICAL } -> MaterialTheme.colorScheme.secondary
        item.isFlaggedByUser -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = if (item.isFlaggedByUser) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            },
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(dragOffsetX.roundToInt(), 0) }
                .border(1.dp, borderColor, MaterialTheme.shapes.medium)
                .testTag("line_item_${item.code}")
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        dragOffsetX = (dragOffsetX + delta).coerceIn(-120f, 120f)
                        if (abs(dragOffsetX) > 64f && crossedThreshold == 0f) {
                            crossedThreshold = 1f
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    onDragStopped = {
                        if (abs(dragOffsetX) > 64f) {
                            onToggleFlag()
                        }
                        dragOffsetX = 0f
                        crossedThreshold = 0f
                    },
                ),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = item.code,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${item.codeSystem.name} • DOS ${item.serviceDateIso} • x${item.units}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleFlag()
                            },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("btn_flag_${item.code}"),
                        ) {
                            Icon(
                                imageVector = if (item.isFlaggedByUser) Icons.Rounded.Flag else Icons.Outlined.Flag,
                                contentDescription = stringResource(R.string.cd_toggle_flag),
                                tint = if (item.isFlaggedByUser) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_line),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.small)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MetricCell("Billed", MoneyCents.format(item.billedCents))
                    MetricCell("Adj", MoneyCents.format(item.contractualAdjCents))
                    MetricCell("Plan Paid", MoneyCents.format(item.planPaidCents))
                    MetricCell("Expected", MoneyCents.format(item.expectedPatientCents))
                    MetricCell(
                        label = "Billed You",
                        value = MoneyCents.format(item.patientRespCents),
                        highlight = item.patientRespCents > item.expectedPatientCents + 1L,
                    )
                }

                findings.forEach { finding ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${finding.badgeLabel}: ${finding.title}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = finding.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCell(label: String, value: String, highlight: Boolean = false) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.merge(TabularMonoNumberStyle),
            color = if (highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun EmptyAuditCard(onNewClaimClick: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.empty_claims_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.empty_claims_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onNewClaimClick,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.action_new_claim))
            }
        }
    }
}
