package com.northfield.meditally.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.meditally.R
import com.northfield.meditally.domain.CodeSystem
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.domain.NcciAndCodeCatalog
import com.northfield.meditally.ui.theme.TabularMonoNumberStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CodeCrosswalkScreen(
    totalPatientPaidOrExpectedCents: Long,
    annualDeductibleCents: Long,
    annualOopMaxCents: Long,
    isProUnlocked: Boolean,
    onAddCodeToActiveClaim: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedSystem by rememberSaveable { mutableStateOf<CodeSystem?>(null) }
    var ncciCodeA by rememberSaveable { mutableStateOf("80053") }
    var ncciCodeB by rememberSaveable { mutableStateOf("80048") }
    var checkedCodeA by rememberSaveable { mutableStateOf("80053") }
    var checkedCodeB by rememberSaveable { mutableStateOf("80048") }
    var pairCheckedOnce by rememberSaveable { mutableStateOf(true) }
    val checkedPairResult = remember(checkedCodeA, checkedCodeB) {
        NcciAndCodeCatalog.checkPairConflict(checkedCodeA, checkedCodeB)
    }

    val matchingCodes = remember(searchQuery, selectedSystem) {
        NcciAndCodeCatalog.search(searchQuery, selectedSystem)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("crosswalk_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            DeductibleProgressCard(
                totalPatientCents = totalPatientPaidOrExpectedCents,
                deductibleCents = annualDeductibleCents,
                oopMaxCents = annualOopMaxCents,
                isProUnlocked = isProUnlocked,
                onOpenPaywall = onOpenPaywall,
            )
        }

        item {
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
                        text = stringResource(R.string.ncci_checker_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ncciCodeA,
                            onValueChange = { ncciCodeA = it.uppercase().take(8) },
                            label = { Text("Code A") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_ncci_a"),
                        )
                        OutlinedTextField(
                            value = ncciCodeB,
                            onValueChange = { ncciCodeB = it.uppercase().take(8) },
                            label = { Text("Code B") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_ncci_b"),
                        )
                    }
                    Button(
                        onClick = {
                            checkedCodeA = ncciCodeA
                            checkedCodeB = ncciCodeB
                            pairCheckedOnce = true
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_check_ncci"),
                    ) {
                        Text(stringResource(R.string.action_check_ncci_pair))
                    }
                    if (pairCheckedOnce) {
                        val rule = checkedPairResult
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (rule != null) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ncci_result_card"),
                        ) {
                            Text(
                                text = if (rule != null) {
                                    "CONFLICT (${rule.primaryCode} + ${rule.componentCode}): ${rule.rationale}"
                                } else {
                                    "No NCCI bundling conflict found in offline catalog for " +
                                        "$checkedCodeA + $checkedCodeB."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (rule != null) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                label = { Text(stringResource(R.string.crosswalk_search_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_code_search"),
            )
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedSystem == null,
                    onClick = { selectedSystem = null },
                    label = { Text(stringResource(R.string.filter_all)) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                )
                CodeSystem.entries.forEach { system ->
                    FilterChip(
                        selected = selectedSystem == system,
                        onClick = { selectedSystem = system },
                        label = { Text(system.name) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
        }

        items(matchingCodes, key = { it.code }) { entry ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "${entry.system.name} ${entry.code}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                text = entry.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = { onAddCodeToActiveClaim(entry.code) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_add_code_${entry.code}"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Text(" Add")
                        }
                    }
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = entry.plainEnglish,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "Typical Allowed: ${MoneyCents.format(entry.typicalAllowedMinCents)} – " +
                            MoneyCents.format(entry.typicalAllowedMaxCents),
                        style = MaterialTheme.typography.labelLarge.merge(TabularMonoNumberStyle),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Audit Tip: ${entry.commonErrorTip}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeductibleProgressCard(
    totalPatientCents: Long,
    deductibleCents: Long,
    oopMaxCents: Long,
    isProUnlocked: Boolean,
    onOpenPaywall: () -> Unit,
) {
    val dedProgress = (totalPatientCents.toFloat() / deductibleCents.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val oopProgress = (totalPatientCents.toFloat() / oopMaxCents.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.deductible_tracker_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (!isProUnlocked) {
                    OutlinedButton(
                        onClick = onOpenPaywall,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text("Family Pro")
                    }
                }
            }
            Text(
                text = "Deductible: ${MoneyCents.format(totalPatientCents)} / ${MoneyCents.format(deductibleCents)}",
                style = MaterialTheme.typography.labelLarge.merge(TabularMonoNumberStyle),
            )
            LinearProgressIndicator(progress = { dedProgress }, modifier = Modifier.fillMaxWidth())
            Text(
                text = "OOP Max: ${MoneyCents.format(totalPatientCents)} / ${MoneyCents.format(oopMaxCents)}",
                style = MaterialTheme.typography.labelLarge.merge(TabularMonoNumberStyle),
            )
            LinearProgressIndicator(
                progress = { oopProgress },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
