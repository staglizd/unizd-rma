package org.unizd.rma.putopis.presentation.placeform

import java.time.LocalDate
import org.unizd.rma.putopis.domain.model.PlaceCategory

/**
 * Treći model: stanje forme. Dok korisnik tipka, podaci su "nepotpuni"
 * (prazan naziv), pa ovo NIJE domain Place nego zasebna klasa.
 */
data class PlaceFormState(
    val name: String = "",
    val description: String = "",
    val category: PlaceCategory = PlaceCategory.OTHER,
    val visitDate: LocalDate = LocalDate.now(),
    val photoPath: String? = null,
    val nameError: String? = null,
    val descriptionError: String? = null,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
)

/** Jednokratni događaji (ne stanje): potroše se jednom. */
sealed interface PlaceFormEvent {
    data object Saved : PlaceFormEvent
}
