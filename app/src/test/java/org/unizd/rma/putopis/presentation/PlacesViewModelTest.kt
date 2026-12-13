package org.unizd.rma.putopis.presentation

import java.time.LocalDate
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.unizd.rma.putopis.MainDispatcherRule
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.model.PlaceCategory
import org.unizd.rma.putopis.domain.usecase.ObservePlacesUseCase
import org.unizd.rma.putopis.presentation.places.PlacesViewModel

class PlacesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakePlaceRepository()
    private fun viewModel() = PlacesViewModel(ObservePlacesUseCase(repo))

    @Test
    fun `prazna baza daje prazno stanje bez ucitavanja`() = runTest {
        val vm = viewModel()
        backgroundScope.launch { vm.uiState.collect {} }
        advanceUntilIdle()
        assertTrue(vm.uiState.value.places.isEmpty())
        assertFalse(vm.uiState.value.loading)
    }

    @Test
    fun `promjena u bazi se odmah vidi u stanju`() = runTest {
        val vm = viewModel()
        backgroundScope.launch { vm.uiState.collect {} }

        repo.savePlace(Place(0, "Zadar", "", null, PlaceCategory.OTHER, LocalDate.of(2026, 7, 2)))
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.places.size)
    }
}
