package com.example.dogbreedsgallery

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class RemoteDataSource(private val api: DogApi) {
    suspend fun fetchBreeds(): List<BreedEntity> {
        return api.getBreeds().map { dto ->
            val imageUrl = if (dto.image?.url != null) {
                dto.image.url
            } else {
                val fallbackUrl = api.getBreedImage(dto.id).firstOrNull()?.url
                if (fallbackUrl != null) fallbackUrl else ""
            }

            BreedEntity(
                id = dto.id,
                name = dto.name,
                temperament = dto.temperament ?: "",
                origin = dto.origin,
                lifeSpan = dto.lifeSpan ?: "",
                description = dto.description,
                imageUrl = imageUrl,
                isFavorite = false
            )
        }
    }

    suspend fun fetchBreedImages(breedId: Int): List<String> {
        return api.getBreedImages(breedId).map { it.url }
    }
}

class LocalDataSource(private val dao: BreedDao) {
    fun observeAll() = dao.observeAll()
    fun observeFavorites() = dao.observeFavorites()
    suspend fun insertAll(breeds: List<BreedEntity>) = dao.insertAll(breeds)
    suspend fun setFavorite(id: Int, favorite: Boolean) = dao.setFavorite(id, favorite)
    suspend fun getById(id: Int) = dao.getById(id)
    suspend fun count() = dao.count()
    suspend fun getFavoriteIds(): Set<Int> =
        dao.observeFavorites().first().map { it.id }.toSet()
}

class BreedRepository (private val remote: RemoteDataSource, private val local: LocalDataSource)
{
    fun observeBreeds(): Flow<List<BreedEntity>> = local.observeAll()
    fun observeFavorites(): Flow<List<BreedEntity>> = local.observeFavorites()

    // Обновление из сети с сохранением в Room
    suspend fun refresh(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val remoteBreeds = remote.fetchBreeds()
            // Сохраняем, но не затираем isFavorite у уже существующих записей
            val existingFavorites = local.getFavoriteIds()
            val merged = remoteBreeds.map { breed ->
                breed.copy(isFavorite = existingFavorites.contains(breed.id))
            }
            local.insertAll(merged)
        }
    }

    suspend fun toggleFavorite(id: Int, currentFavorite: Boolean) {
        local.setFavorite(id, !currentFavorite)
    }

    suspend fun getBreedById(id: Int): BreedEntity? = local.getById(id)

    suspend fun hasLocalData(): Boolean = local.count() > 0

    suspend fun getBreedImages(breedId: Int): List<String> = withContext(Dispatchers.IO) {
        runCatching { remote.fetchBreedImages(breedId) }.getOrDefault(emptyList())
    }
}