package com.example.dogbreedsgallery

import androidx.navigation3.runtime.NavKey

@kotlinx.serialization.Serializable data object BreedListRoute : NavKey
@kotlinx.serialization.Serializable data class BreedDetailRoute(val breedId: Int) : NavKey
@kotlinx.serialization.Serializable data object BreedFavoritesRoute : NavKey