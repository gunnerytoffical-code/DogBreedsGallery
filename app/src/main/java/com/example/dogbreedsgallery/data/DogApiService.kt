package com.example.dogbreedsgallery.data

import retrofit2.http.GET
import retrofit2.http.Query

interface DogApiService {

    @GET("breeds")
    suspend fun getBreeds(): List<DogBreedDto>

    @GET("images/search")
    suspend fun getBreedImages(
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int = 10
    ): List<DogImageDto>
}