package org.unizd.rma.putopis.presentation.places

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
fun PlacesRoute(viewModel: PlacesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PlacesScreen(state = state, onAddSample = viewModel::addSample, onDelete = viewModel::delete)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesScreen(
    state: PlacesUiState,
    onAddSample: () -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Moja mjesta") },
                actions = {
                    IconButton(onClick = onAddSample) {
                        Icon(Icons.Default.Add, contentDescription = "Dodaj primjer")
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            state.loading -> Box(
                Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            state.places.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { Text("Još nema mjesta – dodaj prvo!") }

            else -> LazyColumn(
                modifier = Modifier.padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.places, key = { it.id }) { place ->
                    PlaceCard(place = place, onDelete = { onDelete(place.id) })
                }
            }
        }
    }
}

@Composable
fun PlaceCard(place: Place, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(place.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${place.category.label} · ${place.visitDate.format(DATE_FORMAT)}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(place.description, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Obriši")
            }
        }
    }
}

private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

@Preview(showBackground = true)
@Composable
private fun PlacesScreenPreview() {
    PutopisTheme {
        PlacesScreen(
            state = PlacesUiState(
                places = listOf(
                    Place(1, "Morske orgulje", "Zvuk valova.", null, PlaceCategory.NATURE, LocalDate.of(2026, 7, 2)),
                ),
                loading = false,
            ),
            onAddSample = {},
            onDelete = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PlacesScreenEmptyPreview() {
    PutopisTheme { PlacesScreen(PlacesUiState(loading = false), onAddSample = {}, onDelete = {}) }
}
