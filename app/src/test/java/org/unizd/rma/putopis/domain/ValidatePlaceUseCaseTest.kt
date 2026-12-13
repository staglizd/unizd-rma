package org.unizd.rma.putopis.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.unizd.rma.putopis.domain.usecase.ValidatePlaceUseCase

/** Najjednostavniji test: čista Kotlin klasa, bez Androida, bez ViewModela. */
class ValidatePlaceUseCaseTest {

    private val validate = ValidatePlaceUseCase()

    @Test
    fun `prekratki naziv daje gresku`() {
        val result = validate("a", "opis")
        assertNotNull(result.nameError)
        assertFalse(result.isValid)
    }

    @Test
    fun `razmaci se ne racunaju u naziv`() {
        assertNotNull(validate("  a  ", "").nameError)
    }

    @Test
    fun `predug opis daje gresku`() {
        assertNotNull(validate("Zadar", "x".repeat(501)).descriptionError)
    }

    @Test
    fun `ispravan unos je valjan`() {
        val result = validate("Zadar", "Morske orgulje")
        assertTrue(result.isValid)
        assertNull(result.nameError)
        assertEquals(null, result.descriptionError)
    }
}
