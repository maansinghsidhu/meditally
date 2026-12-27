package com.northfield.meditally.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.meditally.R
import com.northfield.meditally.domain.ClaimAuditSummary
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.ui.theme.TabularMonoNumberStyle

private data class WaterfallBucket(
    val label: String,
    val amountCents: Long,
    val detail: String,
)

/**
 * Signature bespoke Compose Canvas visualization for MediTally:
 * Stepped EOB Waterfall Chart comparing Billed -> Contractual Discount -> Allowed -> Plan Paid ->
 * Expected Patient Owes vs. Provider Statement Balance, with animated discrepancy delta bar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EobWaterfallCanvasCard(
    summary: ClaimAuditSummary,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var selectedBucket by rememberSaveable { mutableIntStateOf(4) }

    val buckets = remember(summary) {
        listOf(
            WaterfallBucket(
                label = "Billed",
                amountCents = summary.totalBilledCents,
                detail = "Gross provider charges before network write-offs",
            ),
            WaterfallBucket(
                label = "-Discount",
                amountCents = summary.totalContractualAdjCents,
                detail = "Insurer contractual network reduction",
            ),
            WaterfallBucket(
                label = "Allowed",
                amountCents = summary.totalAllowedCents,
                detail = "Contracted eligible rate (Billed minus Discount)",
            ),
            WaterfallBucket(
                label = "-Plan Paid",
                amountCents = summary.totalPlanPaidCents,
                detail = "Benefits paid directly by your health/dental plan",
            ),
            WaterfallBucket(
                label = "Patient Owes",
                amountCents = summary.totalReportedPatientCents,
                detail = "Expected ${MoneyCents.format(summary.totalExpectedPatientCents)} vs. " +
                    "Statement ${MoneyCents.format(summary.totalReportedPatientCents)}",
            ),
        )
    }

    val maxCents = remember(summary) {
        maxOf(
            summary.totalBilledCents,
            summary.totalReportedPatientCents,
            summary.totalExpectedPatientCents,
            100L,
        )
    }

    val animatedFlaggedRatio by animateFloatAsState(
        targetValue = (summary.flaggedByUserCents.toFloat() / maxCents.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "flaggedRatio",
    )
    val animatedExpectedRatio by animateFloatAsState(
        targetValue = (summary.totalExpectedPatientCents.toFloat() / maxCents.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "expectedRatio",
    )
    val animatedReportedRatio by animateFloatAsState(
        targetValue = (summary.totalReportedPatientCents.toFloat() / maxCents.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "reportedRatio",
    )

    val gridLineColor = MaterialTheme.colorScheme.outlineVariant
    val billedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val discountColor = MaterialTheme.colorScheme.outline
    val allowedColor = MaterialTheme.colorScheme.tertiary
    val planPaidColor = MaterialTheme.colorScheme.primary
    val discrepancyColor = MaterialTheme.colorScheme.secondary
    val selectionRing = MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.waterfall_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AnimatedContent(
                        targetState = summary.detectedOverchargeCents,
                        label = "overchargeHero",
                    ) { overcharge ->
                        Text(
                            text = if (overcharge > 0L) {
                                "${MoneyCents.format(overcharge)} overcharge flagged"
                            } else {
                                stringResource(R.string.waterfall_balanced)
                            },
                            style = MaterialTheme.typography.titleLarge.merge(TabularMonoNumberStyle),
                            color = if (overcharge > 0L) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val chartDesc = "EOB waterfall chart: Billed ${MoneyCents.format(summary.totalBilledCents)}, " +
                "Expected ${MoneyCents.format(summary.totalExpectedPatientCents)}, " +
                "Statement ${MoneyCents.format(summary.totalReportedPatientCents)}"
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .testTag("waterfall_canvas")
                    .semantics { contentDescription = chartDesc }
                    .pointerInput(buckets) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width.coerceAtLeast(1)) * buckets.size)
                                .toInt()
                                .coerceIn(0, buckets.lastIndex)
                            selectedBucket = idx
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
            ) {
                val padTop = 10.dp.toPx()
                val padBottom = 10.dp.toPx()
                val chartHeight = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))

                // Swiss ledger horizontal guide lines
                for (step in 0..3) {
                    val y = padTop + (chartHeight * step / 3f)
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (step in 1..2) dash else null,
                    )
                }

                val slotWidth = size.width / buckets.size.toFloat()
                val barWidth = (slotWidth * 0.56f).coerceAtLeast(12.dp.toPx())
                val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                val billedRatio = (summary.totalBilledCents.toFloat() / maxCents).coerceIn(0f, 1f)
                val discountRatio = (summary.totalContractualAdjCents.toFloat() / maxCents).coerceIn(0f, 1f)
                val allowedRatio = (summary.totalAllowedCents.toFloat() / maxCents).coerceIn(0f, 1f)
                val planPaidRatio = (summary.totalPlanPaidCents.toFloat() / maxCents).coerceIn(0f, 1f)

                val baseBottom = padTop + chartHeight

                fun drawBar(slot: Int, topFrac: Float, heightFrac: Float, color: Color) {
                    val left = slot * slotWidth + (slotWidth - barWidth) / 2f
                    val barH = (heightFrac * chartHeight).coerceAtLeast(4.dp.toPx())
                    val topY = (baseBottom - topFrac * chartHeight).coerceIn(padTop, baseBottom - 4.dp.toPx())
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, topY),
                        size = Size(barWidth, barH.coerceAtMost(baseBottom - topY)),
                        cornerRadius = radius,
                    )
                    if (selectedBucket == slot) {
                        drawRoundRect(
                            color = selectionRing,
                            topLeft = Offset(left - 2.dp.toPx(), topY - 2.dp.toPx()),
                            size = Size(
                                barWidth + 4.dp.toPx(),
                                barH.coerceAtMost(baseBottom - topY) + 4.dp.toPx(),
                            ),
                            cornerRadius = radius,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8.dp.toPx()),
                        )
                    }
                }

                // Slot 0: Total Billed (full height from 0 to billedRatio)
                drawBar(0, billedRatio, billedRatio, billedColor)
                // Slot 1: Contractual Discount step-down floating from billedRatio down to allowedRatio
                drawBar(1, billedRatio, discountRatio, discountColor)
                // Slot 2: Allowed Amount
                drawBar(2, allowedRatio, allowedRatio, allowedColor)
                // Slot 3: Plan Paid step-down from allowedRatio toward expected patient responsibility
                drawBar(3, allowedRatio, planPaidRatio, planPaidColor)

                // Slot 4: Expected Patient Owes (Teal) + Animated Discrepancy / Flagged Overlay (Coral)
                val left4 = 4 * slotWidth + (slotWidth - barWidth) / 2f
                val expH = (animatedExpectedRatio * chartHeight).coerceAtLeast(4.dp.toPx())
                val repH = (animatedReportedRatio * chartHeight).coerceAtLeast(4.dp.toPx())
                drawRoundRect(
                    color = planPaidColor,
                    topLeft = Offset(left4, baseBottom - expH),
                    size = Size(barWidth * 0.48f, expH),
                    cornerRadius = radius,
                )
                drawRoundRect(
                    color = discrepancyColor,
                    topLeft = Offset(left4 + barWidth * 0.52f, baseBottom - repH),
                    size = Size(barWidth * 0.48f, repH),
                    cornerRadius = radius,
                )
                if (animatedFlaggedRatio > 0f) {
                    val flaggedY = baseBottom - (animatedFlaggedRatio * chartHeight)
                    drawLine(
                        color = discrepancyColor,
                        start = Offset(0f, flaggedY),
                        end = Offset(size.width, flaggedY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = dash,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                buckets.forEachIndexed { idx, bucket ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = bucket.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selectedBucket == idx) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedBucket == idx) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = MoneyCents.format(bucket.amountCents),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val activeBucket = buckets[selectedBucket]
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.shapes.small,
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${activeBucket.label}: ${activeBucket.detail}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Swipe-Flagged: ${MoneyCents.format(summary.flaggedByUserCents)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}
