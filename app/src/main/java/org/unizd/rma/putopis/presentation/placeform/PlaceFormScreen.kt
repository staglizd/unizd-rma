package org.unizd.rma.putopis.presentation.placeform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.unizd.rma.putopis.domain.model.PlaceCategory
import org.unizd.rma.putopis.ui.theme.PutopisTheme

@Composable
fun PlaceFormRoute(id: Long?, onBack: () -> Unit) {
    val viewModel = hiltViewModel<PlaceFormViewModel, PlaceFormViewModel.Factory>(
        creationCallback = { factory -> factory.create(id) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    // jednokratni događaj: nakon spremanja se vrati; rotacija ga NE ponavlja
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                PlaceFormEvent.Saved -> onBack()
            }
        }
    }

    PlaceFormScreen(
        state = state,
        onNameChange = viewModel::onNameChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onCategoryChange = viewModel::onCategoryChange,
        onDateChange = viewModel::onDateChange,
        onSave = viewModel::onSave,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlaceFormScreen(
    state: PlaceFormState,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (PlaceCategory) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    // vidljivost dijaloga je stanje samo ovog ekrana: rememberSaveable preživi rotaciju
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Uredi mjesto" else "Novo mjesto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Natrag")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = { Text("Naziv") },
                isError = state.nameError != null,
                supportingText = { state.nameError?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.description,
                onValueChange = onDescriptionChange,
                label = { Text("Opis") },
                isError = state.descriptionError != null,
                supportingText = { state.descriptionError?.let { Text(it) } },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Kategorija", style = MaterialTheme.typography.labelLarge)
            // odabir JEDNE opcije iz fiksnog popisa (enum)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlaceCategory.entries.forEach { category ->
                    FilterChip(
                        selected = category == state.category,
                        onClick = { onCategoryChange(category) },
                        label = { Text(category.label) },
                    )
                }
            }

            Text("Datum posjeta", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(onClick = { showDatePicker = true }) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(state.visitDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)))
            }

            Button(onClick = onSave, enabled = !state.isSaving, modifier = Modifier.fillMaxWidth()) {
                Text("Spremi")
            }
        }
    }

    if (showDatePicker) {
        // DatePicker radi s ponoći po UTC-u: zato ZoneOffset.UTC, NE ZoneId.systemDefault()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.visitDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onDateChange(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showDatePicker = false
                }) { Text("U redu") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Odustani") } },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlaceFormPreview() {
    PutopisTheme {
        PlaceFormScreen(
            state = PlaceFormState(name = "A", nameError = "Naziv mora imati barem 2 znaka"),
            onNameChange = {}, onDescriptionChange = {}, onCategoryChange = {},
            onDateChange = {}, onSave = {}, onBack = {},
        )
    }
}
