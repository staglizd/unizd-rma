package org.unizd.rma.putopis.presentation

import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.unizd.rma.putopis.MainDispatcherRule
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.model.PlaceCategory
import org.unizd.rma.putopis.domain.usecase.GetPlaceUseCase
import org.unizd.rma.putopis.domain.usecase.SavePlaceUseCase
import org.unizd.rma.putopis.domain.usecase.ValidatePlaceUseCase
import org.unizd.rma.putopis.presentation.placeform.PlaceFormEvent
import org.unizd.rma.putopis.presentation.placeform.PlaceFormViewModel

class PlaceFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(repo: FakePlaceRepository, id: Long? = null) = PlaceFormViewModel(
        id, GetPlaceUseCase(repo), SavePlaceUseCase(repo), ValidatePlaceUseCase(),
    )

    @Test
    fun `prazan naziv ne sprema i pokazuje gresku`() = runTest {
        val repo = FakePlaceRepository()
        val vm = viewModel(repo)

        vm.onSave()
        advanceUntilIdle()

        assertNotNull(vm.state.value.nameError)
        assertTrue(repo.places.value.isEmpty())
    }

    @Test
    fun `ispravan unos sprema novo mjesto i javlja Saved`() = runTest {
        val repo = FakePlaceRepository()
        val vm = viewModel(repo)

        vm.onNameChange("Morske orgulje")
        vm.onCategoryChange(PlaceCategory.NATURE)
        vm.onSave()
        advanceUntilIdle()

        assertEquals(PlaceFormEvent.Saved, vm.events.first())
        assertEquals(1, repo.places.value.size)
        assertEquals("Morske orgulje", repo.places.value.first().name)
    }

    @Test
    fun `uredivanje ucita postojece mjesto i izmjena zadrzava id`() = runTest {
        val old = Place(5, "Staro ime", "opis", null, PlaceCategory.BEACH, LocalDate.of(2026, 7, 2))
        val repo = FakePlaceRepository(listOf(old))
        val vm = viewModel(repo, id = 5)
        advanceUntilIdle()
        assertEquals("Staro ime", vm.state.value.name)

        vm.onNameChange("Novo ime")
        vm.onSave()
        advanceUntilIdle()

        assertEquals(1, repo.places.value.size)       // nije nastao novi zapis
        assertEquals("Novo ime", repo.places.value.first().name)
        assertEquals(5L, repo.places.value.first().id)
    }
}
