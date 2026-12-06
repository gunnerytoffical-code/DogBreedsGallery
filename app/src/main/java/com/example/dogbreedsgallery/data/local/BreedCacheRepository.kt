package com.example.dogbreedsgallery.data.local

import com.example.dogbreedsgallery.data.DogBreedDto
import com.example.dogbreedsgallery.data.DogImageDto

class BreedCacheRepository(
    private val dao: CachedBreedDao
) {
    suspend fun getCachedBreeds(): List<DogBreedDto> {
        return dao.getCachedBreeds().map { cached ->
            DogBreedDto(
                id = cached.id,
                name = cached.name,
                temperament = cached.temperament,
                lifeSpan = cached.lifeSpan,
                origin = cached.origin,
                bredFor = cached.bredFor,
                image = cached.imageUrl?.let { url ->
                    DogImageDto(url = url)
                }
            )
        }
    }

    suspend fun saveBreeds(breeds: List<DogBreedDto>) {
        dao.clearCache()

        dao.saveBreeds(
            breeds.map { breed ->
                CachedBreedEntity(
                    id = breed.id,
                    name = breed.name,
                    temperament = breed.temperament,
                    lifeSpan = breed.lifeSpan,
                    origin = breed.origin,
                    bredFor = breed.bredFor,
                    imageUrl = breed.image?.url
                )
            }
        )
    }
}