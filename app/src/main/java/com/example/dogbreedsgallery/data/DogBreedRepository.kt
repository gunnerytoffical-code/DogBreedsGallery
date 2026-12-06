package com.example.dogbreedsgallery.data

class DogBreedRepository(
    private val api: DogApiService = DogApiClient.service
) {
    suspend fun getBreeds(): List<DogBreedDto> {
        return api.getBreeds()
    }

    suspend fun getBreedImages(breedId: Int): List<DogImageDto> {
        return api.getBreedImages(breedId = breedId)
    }
}