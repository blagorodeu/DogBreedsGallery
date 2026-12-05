package com.example.dogbreedsgallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BreedFavoritesViewModel(
    private val repository: BreedRepository
) : ViewModel() {

    val favorites: StateFlow<List<BreedEntity>> = repository.observeFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun removeFromFavorites(breed: BreedEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(breed.id, currentFavorite = true)
            // Room Flow сам обновит список
        }
    }

    companion object {
        fun factory(repository: BreedRepository) = viewModelFactory {
            initializer { BreedFavoritesViewModel(repository) }
        }
    }
}