package org.unizd.rma.putopis.presentation.placedetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.model.PlaceCategory
import org.unizd.rma.putopis.ui.theme.PutopisTheme

@Composable
fun PlaceDetailRoute(id: Long, onBack: () -> Unit, onEdit: () -> Unit) {
    val viewModel = hiltViewModel<PlaceDetailViewModel, PlaceDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(id) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    PlaceDetailScreen(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onDelete = {
            viewModel.delete()
            onBack()
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailScreen(
    state: PlaceDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.place?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Natrag")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit, enabled = state.place != null) {
                        Icon(Icons.Default.Edit, contentDescription = "Uredi")
                    }
                    IconButton(onClick = { confirmDelete = true }, enabled = state.place != null) {
                        Icon(Icons.Default.Delete, contentDescription = "Obriši")
                    }
                },
            )
        },
    ) { padding ->
        val place = state.place
        when {
            state.loading -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }
            place == null -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                Text("Mjesto više ne postoji")
            }
            else -> Column(
                modifier = Modifier.padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Field("Kategorija", place.category.label)
                Field("Datum posjeta", place.visitDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)))
                Field("Opis", place.description.ifBlank { "—" })
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Obrisati mjesto?") },
            text = { Text("Ovo se ne može poništiti.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text("Obriši") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Odustani") } },
        )
    }
}

@Composable
private fun Field(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun PlaceDetailPreview() {
    PutopisTheme {
        PlaceDetailScreen(
            state = PlaceDetailUiState(
                place = Place(1, "Morske orgulje", "Zvuk valova kroz cijevi na rivi.", null, PlaceCategory.NATURE, LocalDate.of(2026, 7, 2)),
                loading = false,
            ),
            onBack = {}, onEdit = {}, onDelete = {},
        )
    }
}
