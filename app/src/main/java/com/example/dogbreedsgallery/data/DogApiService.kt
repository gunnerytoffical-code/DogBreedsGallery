package com.example.dogbreedsgallery.data

import retrofit2.http.GET

interface DogApiService {
    @GET("breeds")
    suspend fun getBreeds(): List<DogBreedDto>
}