package com.foodprep.readiness.ui.water

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.model.WaterEntry
import com.foodprep.readiness.domain.model.WaterSourceType
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWaterSheet(
    existingEntry: WaterEntry?,
    onSave: (WaterEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var label by remember { mutableStateOf(existingEntry?.label ?: "") }
    var sourceType by remember { mutableStateOf(existingEntry?.sourceType ?: WaterSourceType.BOTTLED_CASE) }
    var containersText by remember { mutableStateOf(existingEntry?.containerCount?.toString() ?: "2") }
    var litersPerUnitText by remember { mutableStateOf(existingEntry?.litersPerContainer?.toString() ?: "12.0") }
    var rotationDaysText by remember {
        mutableStateOf(
            existingEntry?.rotationIntervalDays?.toString() ?: WaterSourceType.BOTTLED_CASE.defaultRotationDays.toString()
        )
    }
    var storageLocation by remember { mutableStateOf(existingEntry?.storageLocation ?: StorageLocation.BASEMENT) }
    var treated by remember { mutableStateOf(existingEntry?.treated ?: true) }
    var notes by remember { mutableStateOf(existingEntry?.notes ?: "") }
    var labelError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingEntry == null) "Add Water Reserve" else "Edit Water Reserve",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = label,
                onValueChange = {
                    label = it
                    labelError = false
                },
                label = { Text("Reserve Label *") },
                isError = labelError,
                supportingText = if (labelError) ({ Text("Please enter a label") }) else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Container / Source Type",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WaterSourceType.entries.forEach { type ->
                    FilterChip(
                        selected = sourceType == type,
                        onClick = {
                            sourceType = type
                            if (existingEntry == null) {
                                rotationDaysText = type.defaultRotationDays.toString()
                            }
                        },
                        label = { Text(type.displayName) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = containersText,
                    onValueChange = { containersText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Containers") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = litersPerUnitText,
                    onValueChange = { litersPerUnitText = it },
                    label = { Text("Liters each") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = rotationDaysText,
                onValueChange = { rotationDaysText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Rotation interval (days)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Storage Location",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StorageLocation.entries.forEach { loc ->
                    FilterChip(
                        selected = storageLocation == loc,
                        onClick = { storageLocation = loc },
                        label = { Text(loc.displayName) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Potable / Treated", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Factory sealed or disinfected for drinking",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = treated, onCheckedChange = { treated = it })
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (label.trim().isEmpty()) {
                            labelError = true
                            return@Button
                        }
                        onSave(
                            WaterEntry(
                                id = existingEntry?.id ?: 0L,
                                label = label.trim(),
                                sourceType = sourceType,
                                containerCount = containersText.toIntOrNull()?.coerceAtLeast(0) ?: 1,
                                litersPerContainer = litersPerUnitText.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 1.0,
                                lastRotatedEpochDay = existingEntry?.lastRotatedEpochDay ?: LocalDate.now().toEpochDay(),
                                rotationIntervalDays = rotationDaysText.toIntOrNull()?.coerceAtLeast(1) ?: sourceType.defaultRotationDays,
                                treated = treated,
                                storageLocation = storageLocation,
                                notes = notes.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (existingEntry == null) "Add Reserve" else "Save Changes")
                }
            }
        }
    }
}
