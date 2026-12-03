package org.unizd.rma.putopis.presentation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.unizd.rma.putopis.MainDispatcherRule
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.repository.PlaceRepository
import org.unizd.rma.putopis.domain.usecase.DeletePlaceUseCase
import org.unizd.rma.putopis.domain.usecase.ObservePlacesUseCase
import org.unizd.rma.putopis.domain.usecase.SavePlaceUseCase
import org.unizd.rma.putopis.presentation.places.PlacesViewModel

/** Lažna "baza" u memoriji: ista sučelja, bez Rooma i bez Androida. */
private class FakePlaceRepository : PlaceRepository {
    val places = MutableStateFlow<List<Place>>(emptyList())
    private var nextId = 1L

    override fun observePlaces(): Flow<List<Place>> = places
    override suspend fun getPlace(id: Long) = places.value.firstOrNull { it.id == id }
    override suspend fun savePlace(place: Place): Long {
        val saved = if (place.id == 0L) place.copy(id = nextId++) else place
        places.value = places.value.filterNot { it.id == saved.id } + saved
        return saved.id
    }
    override suspend fun deletePlace(id: Long) {
        places.value = places.value.filterNot { it.id == id }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PlacesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakePlaceRepository()
    private fun viewModel() = PlacesViewModel(
        ObservePlacesUseCase(repo), SavePlaceUseCase(repo), DeletePlaceUseCase(repo),
    )

    @Test
    fun `prazna baza daje prazno stanje bez ucitavanja`() = runTest {
        val vm = viewModel()
        backgroundScope.launch { vm.uiState.collect {} }
        advanceUntilIdle()
        assertTrue(vm.uiState.value.places.isEmpty())
        assertFalse(vm.uiState.value.loading)
    }

    @Test
    fun `dodavanje i brisanje osvjezava stanje`() = runTest {
        val vm = viewModel()
        backgroundScope.launch { vm.uiState.collect {} }

        vm.addSample()
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.places.size)

        vm.delete(vm.uiState.value.places.first().id)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.places.isEmpty())
    }
}
