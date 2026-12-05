package com.example.dogbreedsgallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface BreedUiState {
    data object Loading : BreedUiState
    data class Success(val breeds: List<BreedEntity>) : BreedUiState
    data class Error(val message: String) : BreedUiState
    data object Empty : BreedUiState
}

class BreedViewModel (private val repository: BreedRepository): ViewModel()
{
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _uiState = MutableStateFlow<BreedUiState>(BreedUiState.Loading)
    val uiState: StateFlow<BreedUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    // Поток найденных пород
    val filteredBreeds: StateFlow<List<BreedEntity>> = combine(
        repository.observeBreeds(),
        _searchQuery
    ) { breeds, query ->
        if (query.isBlank()) breeds
        else breeds.filter { it.name.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            // Если в БД уже есть данные и это не принудительное обновление - показываем локальные данные
            if (!forceRefresh && repository.hasLocalData()) {
                _uiState.value = BreedUiState.Success(filteredBreeds.value)
                // Фоновое обновление
                refreshInternal()
                return@launch
            }

            _uiState.value = BreedUiState.Loading
            val result = repository.refresh()
            result.onFailure { e ->
                // Если сеть исчезла, но в локальной БД что-то есть - показываем локальные данные
                if (repository.hasLocalData()) {
                    _uiState.value = BreedUiState.Success(filteredBreeds.value)
                } else {
                    _uiState.value = BreedUiState.Error(
                        e.message ?: "Ошибка загрузки"
                    )
                }
            }
            result.onSuccess {
                _uiState.value = BreedUiState.Success(filteredBreeds.value)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            refreshInternal()
            _isRefreshing.value = false
        }
    }

    private suspend fun refreshInternal() {
        repository.refresh().onFailure {
            // Игнорируем, если есть локальные данные
        }
    }

    fun toggleFavorite(breed: BreedEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(breed.id, breed.isFavorite)
        }
    }

    // Фабрика модели представления
    companion object {
        fun factory(repository: BreedRepository) = viewModelFactory {
            initializer { BreedViewModel(repository) }
        }
    }
}