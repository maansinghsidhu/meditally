package com.northfield.meditally.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.meditally.R
import com.northfield.meditally.domain.BillingLineItem
import com.northfield.meditally.domain.CodeSystem
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.domain.NcciAndCodeCatalog
import java.time.LocalDate
import java.util.UUID

@Composable
fun AddLineItemDialog(
    claimId: String,
    prefillCode: String = "",
    onDismiss: () -> Unit,
    onSave: (BillingLineItem) -> Unit,
) {
    val prefillEntry = remember(prefillCode) { NcciAndCodeCatalog.findByCode(prefillCode) }
    var code by remember { mutableStateOf(prefillCode.ifBlank { "" }) }
    var codeSystem by remember { mutableStateOf(prefillEntry?.system ?: CodeSystem.CPT) }
    var description by remember { mutableStateOf(prefillEntry?.title ?: "") }
    var serviceDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var unitsText by remember { mutableStateOf("1") }
    var billedText by remember { mutableStateOf("") }
    var adjText by remember { mutableStateOf("0.00") }
    var planPaidText by remember { mutableStateOf("0.00") }
    var patientRespText by remember { mutableStateOf("") }
    var isOon by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_line_item_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CodeSystem.entries.forEach { system ->
                        FilterChip(
                            selected = codeSystem == system,
                            onClick = { codeSystem = system },
                            label = { Text(system.name) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = code,
                    onValueChange = { raw ->
                        val next = raw.uppercase().take(10)
                        code = next
                        NcciAndCodeCatalog.findByCode(next)?.let { entry ->
                            codeSystem = entry.system
                            if (description.isBlank()) description = entry.title
                        }
                    },
                    label = { Text(stringResource(R.string.field_cpt_code)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_cpt_code"),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(120) },
                    label = { Text(stringResource(R.string.field_description)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_description"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = serviceDate,
                        onValueChange = { serviceDate = it.take(10) },
                        label = { Text(stringResource(R.string.field_service_date)) },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f),
                    )
                    OutlinedTextField(
                        value = unitsText,
                        onValueChange = { unitsText = it.filter(Char::isDigit).take(3) },
                        label = { Text(stringResource(R.string.field_units)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.8f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = billedText,
                        onValueChange = { billedText = it },
                        label = { Text(stringResource(R.string.field_billed)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_billed"),
                    )
                    OutlinedTextField(
                        value = adjText,
                        onValueChange = { adjText = it },
                        label = { Text(stringResource(R.string.field_contractual_adj)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_adj"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = planPaidText,
                        onValueChange = { planPaidText = it },
                        label = { Text(stringResource(R.string.field_plan_paid)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_paid"),
                    )
                    OutlinedTextField(
                        value = patientRespText,
                        onValueChange = { patientRespText = it },
                        label = { Text(stringResource(R.string.field_patient_resp)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_patient_resp"),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Checkbox(checked = isOon, onCheckedChange = { isOon = it })
                    Text(
                        text = stringResource(R.string.field_out_of_network),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = errorText.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_save_line_item"),
                onClick = {
                    val cleanCode = code.trim().uppercase()
                    val billed = MoneyCents.parseToCentsOrNull(billedText)
                    val adj = MoneyCents.parseToCentsOrNull(adjText) ?: 0L
                    val paid = MoneyCents.parseToCentsOrNull(planPaidText) ?: 0L
                    val patient = MoneyCents.parseToCentsOrNull(patientRespText)
                    val units = unitsText.toIntOrNull()?.coerceIn(1, 999) ?: 1

                    when {
                        cleanCode.isBlank() -> errorText = "Enter a CPT, HCPCS, or CDT code."
                        billed == null -> errorText = "Enter a valid Billed dollar amount."
                        patient == null -> errorText = "Enter the Provider Patient Owes amount."
                        else -> {
                            onSave(
                                BillingLineItem(
                                    id = UUID.randomUUID().toString(),
                                    claimId = claimId,
                                    code = cleanCode,
                                    codeSystem = codeSystem,
                                    description = description.ifBlank { "$codeSystem $cleanCode" },
                                    serviceDateIso = serviceDate.ifBlank { LocalDate.now().toString() },
                                    units = units,
                                    billedCents = billed,
                                    contractualAdjCents = adj,
                                    planPaidCents = paid,
                                    patientRespCents = patient,
                                    isOutOfNetwork = isOon,
                                ),
                            )
                        }
                    }
                },
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
