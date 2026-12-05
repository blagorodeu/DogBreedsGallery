package com.example.dogbreedsgallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BreedDetailUiState {
    data object Loading : BreedDetailUiState
    data class Success(
        val breed: BreedEntity,
        val galleryImages: List<String>,
        val isGalleryLoading: Boolean
    ) : BreedDetailUiState
    data class Error(val message: String) : BreedDetailUiState
}

class BreedDetailViewModel(
    private val repository: BreedRepository,
    private val breedId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow<BreedDetailUiState>(BreedDetailUiState.Loading)
    val uiState: StateFlow<BreedDetailUiState> = _uiState.asStateFlow()

    init {
        loadBreed()
    }

    private fun loadBreed() {
        viewModelScope.launch {
            // Сразу пытаемся отдать данные из Room (офлайн-режим)
            val cached = repository.getBreedById(breedId)
            if (cached != null) {
                _uiState.value = BreedDetailUiState.Success(
                    breed = cached,
                    galleryImages = listOfNotNull(cached.imageUrl.takeIf { it.isNotBlank() }),
                    isGalleryLoading = true
                )
            } else {
                _uiState.value = BreedDetailUiState.Loading
            }

            // Подгружаем галерею из сети (если есть интернет)
            val images = repository.getBreedImages(breedId)
            val current = _uiState.value
            _uiState.value = when {
                current is BreedDetailUiState.Success -> current.copy(
                    galleryImages = images.ifEmpty { current.galleryImages },
                    isGalleryLoading = false
                )
                cached == null && images.isEmpty() -> BreedDetailUiState.Error(
                    "Не удалось загрузить породу"
                )
                cached == null -> BreedDetailUiState.Error("Нет данных")
                else -> current
            }
        }
    }

    fun observeBreed() {
        viewModelScope.launch {
            repository.observeBreeds().collect { breeds ->
                val breed = breeds.firstOrNull { it.id == breedId } ?: return@collect
                val current = _uiState.value
                if (current is BreedDetailUiState.Success) {
                    _uiState.value = current.copy(breed = breed)
                }
            }
        }
    }

    fun toggleFavorite() {
        val current = _uiState.value as? BreedDetailUiState.Success ?: return
        viewModelScope.launch {
            repository.toggleFavorite(current.breed.id, current.breed.isFavorite)
            val updated = repository.getBreedById(current.breed.id)
            if (updated != null) {
                _uiState.value = current.copy(breed = updated)
            }
        }
    }

    companion object {
        fun factory(repository: BreedRepository, breedId: Int) = viewModelFactory {
            initializer { BreedDetailViewModel(repository, breedId) }
        }
    }
}