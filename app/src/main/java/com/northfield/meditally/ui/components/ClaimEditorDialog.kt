package com.northfield.meditally.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.meditally.R
import com.northfield.meditally.domain.MedicalClaim
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ClaimEditorDialog(
    onDismiss: () -> Unit,
    onCreate: (MedicalClaim) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var providerName by rememberSaveable { mutableStateOf("") }
    var insurerName by rememberSaveable { mutableStateOf("") }
    var claimNumber by rememberSaveable { mutableStateOf("") }
    var memberName by rememberSaveable { mutableStateOf("Primary Member") }
    var serviceDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var isOon by rememberSaveable { mutableStateOf(false) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = { Text(stringResource(R.string.new_claim_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(stringResource(R.string.field_claim_title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_claim_title"),
                )
                OutlinedTextField(
                    value = providerName,
                    onValueChange = { providerName = it.take(80) },
                    label = { Text(stringResource(R.string.field_provider)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = insurerName,
                    onValueChange = { insurerName = it.take(80) },
                    label = { Text(stringResource(R.string.field_insurer)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = claimNumber,
                        onValueChange = { claimNumber = it.take(24) },
                        label = { Text(stringResource(R.string.field_claim_number)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = serviceDate,
                        onValueChange = { serviceDate = it.take(10) },
                        label = { Text(stringResource(R.string.field_service_date)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = memberName,
                    onValueChange = { memberName = it.take(50) },
                    label = { Text(stringResource(R.string.field_member_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isOon, onCheckedChange = { isOon = it })
                    Text(
                        text = stringResource(R.string.field_out_of_network),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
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
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_save_claim"),
                onClick = {
                    if (title.isBlank()) {
                        errorMsg = "Please enter a claim title."
                        return@TextButton
                    }
                    onCreate(
                        MedicalClaim(
                            id = UUID.randomUUID().toString(),
                            title = title.trim(),
                            providerName = providerName.trim().ifBlank { "Healthcare Provider" },
                            insurerName = insurerName.trim().ifBlank { "Health Plan" },
                            memberName = memberName.trim().ifBlank { "Primary Member" },
                            claimNumber = claimNumber.trim().ifBlank {
                                "MT-${(1000..9999).random()}"
                            },
                            serviceDateIso = serviceDate.trim().ifBlank { LocalDate.now().toString() },
                            isOutOfNetwork = isOon,
                        ),
                    )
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
