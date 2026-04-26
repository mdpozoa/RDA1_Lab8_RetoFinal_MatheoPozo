package com.gustavo.miproyect1.ui.theme

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustavo.miproyect1.data.ReviewPreferences
import kotlinx.coroutines.launch

class ReviewViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ReviewPreferences
) : ViewModel() {

    // 1. El Puntaje: Solo sobrevive a rotación (LiveData normal)
    private val _rating = MutableLiveData(0)
    val rating: LiveData<Int> = _rating

    // 2. El Comentario: Sobrevive a rotación y Muerte de Proceso (SavedStateHandle)
    // Usamos la clave "comment_key" para que el sistema lo recupere automáticamente
    val comment = savedStateHandle.getStateFlow("comment_key", "")

    // 3. El Borrador: Viene desde el DataStore (Disco)
    val draftFromDisk = repository.draftContent

    fun updateRating(newRating: Int) {
        _rating.value = newRating
    }

    fun updateComment(newComment: String) {
        savedStateHandle["comment_key"] = newComment
    }

    // Función para el botón "Guardar Borrador" (Persistencia en Disco)
    fun saveReviewToDisk() {
        viewModelScope.launch {
            repository.saveDraft(comment.value)
        }
    }
}