package com.example.dogbreedsgallery.data.local

import com.example.dogbreedsgallery.data.DogBreedDto
import com.example.dogbreedsgallery.data.DogImageDto
import kotlinx.coroutines.flow.Flow

class FavoriteBreedRepository(
    private val dao: FavoriteBreedDao
) {
    fun getFavorites(): Flow<List<FavoriteBreedEntity>> {
        return dao.getAllFavorites()
    }

    suspend fun addFavorite(
        breed: DogBreedDto,
        description: String
    ) {
        dao.addFavorite(
            FavoriteBreedEntity(
                id = breed.id,
                name = breed.name,
                description = description,
                temperament = breed.temperament,
                lifeSpan = breed.lifeSpan,
                origin = breed.origin,
                bredFor = breed.bredFor,
                imageUrl = breed.image?.url
            )
        )
    }

    suspend fun removeFavorite(breedId: Int) {
        dao.removeFavorite(breedId)
    }

    suspend fun isFavorite(breedId: Int): Boolean {
        return dao.isFavorite(breedId)
    }

    fun FavoriteBreedEntity.toDogBreedDto(): DogBreedDto {
        return DogBreedDto(
            id = id,
            name = name,
            temperament = temperament,
            lifeSpan = lifeSpan,
            origin = origin,
            bredFor = bredFor,
            image = imageUrl?.let { url -> DogImageDto(url = url) }
        )
    }
}