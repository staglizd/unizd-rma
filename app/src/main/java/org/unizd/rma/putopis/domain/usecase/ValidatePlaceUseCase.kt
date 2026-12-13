package org.unizd.rma.putopis.domain.usecase

import javax.inject.Inject

data class ValidationResult(
    val nameError: String? = null,
    val descriptionError: String? = null,
) {
    val isValid: Boolean get() = nameError == null && descriptionError == null
}

/** Poslovna pravila forme na jednom mjestu: čista Kotlin klasa, lako se testira. */
class ValidatePlaceUseCase @Inject constructor() {
    operator fun invoke(name: String, description: String): ValidationResult = ValidationResult(
        nameError = if (name.trim().length < 2) "Naziv mora imati barem 2 znaka" else null,
        descriptionError = if (description.length > 500) "Opis je predug (najviše 500 znakova)" else null,
    )
}
