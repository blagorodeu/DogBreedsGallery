package com.example.dogbreedsgallery

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

interface DogApi {
    @GET("breeds")
    suspend fun getBreeds(): List<BreedDto>

    @GET("images/search")
    suspend fun getBreedImage(
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int = 1
    ): List<ImageDto>

    @GET("images/search")
    suspend fun getBreedImages(
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int = 20
    ): List<ImageDto>
}

data class BreedDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "temperament") val temperament: String?,
    @Json(name = "origin") val origin: String?,
    @Json(name = "life_span") val lifeSpan: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "image") val image: ImageDto
)

data class ImageDto(
    @Json(name = "url") val url: String
)