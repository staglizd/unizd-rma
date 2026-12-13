package org.unizd.rma.putopis.presentation.placeform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.unizd.rma.putopis.domain.model.Place
import org.unizd.rma.putopis.domain.model.PlaceCategory
import org.unizd.rma.putopis.domain.usecase.GetPlaceUseCase
import org.unizd.rma.putopis.domain.usecase.SavePlaceUseCase
import org.unizd.rma.putopis.domain.usecase.ValidatePlaceUseCase

/** id == null → novo mjesto (Create); id != null → uređivanje (Update). */
@HiltViewModel(assistedFactory = PlaceFormViewModel.Factory::class)
class PlaceFormViewModel @AssistedInject constructor(
    @Assisted private val id: Long?,
    private val getPlace: GetPlaceUseCase,
    private val savePlace: SavePlaceUseCase,
    private val validate: ValidatePlaceUseCase,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(id: Long?): PlaceFormViewModel
    }

    private val _state = MutableStateFlow(PlaceFormState(isEditing = id != null))
    val state: StateFlow<PlaceFormState> = _state.asStateFlow()

    private val _events = Channel<PlaceFormEvent>(Channel.BUFFERED)
    val events: Flow<PlaceFormEvent> = _events.receiveAsFlow()

    init {
        if (id != null) {
            viewModelScope.launch {
                getPlace(id)?.let { p ->
                    _state.value = PlaceFormState(
                        name = p.name,
                        description = p.description,
                        category = p.category,
                        visitDate = p.visitDate,
                        photoPath = p.photoPath,
                        isEditing = true,
                    )
                }
            }
        }
    }

    // update { copy(...) }: atomarna izmjena (nema izgubljenih promjena)
    fun onNameChange(value: String) = _state.update { it.copy(name = value, nameError = null) }
    fun onDescriptionChange(value: String) = _state.update { it.copy(description = value, descriptionError = null) }
    fun onCategoryChange(value: PlaceCategory) = _state.update { it.copy(category = value) }
    fun onDateChange(value: LocalDate) = _state.update { it.copy(visitDate = value) }

    fun onSave() {
        val s = _state.value
        if (s.isSaving) return
        val result = validate(s.name, s.description)
        if (!result.isValid) {
            _state.update { it.copy(nameError = result.nameError, descriptionError = result.descriptionError) }
            return
        }
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            savePlace(
                Place(
                    id = id ?: 0L,
                    name = s.name.trim(),
                    description = s.description.trim(),
                    photoPath = s.photoPath,
                    category = s.category,
                    visitDate = s.visitDate,
                ),
            )
            _events.send(PlaceFormEvent.Saved)
        }
    }
}
