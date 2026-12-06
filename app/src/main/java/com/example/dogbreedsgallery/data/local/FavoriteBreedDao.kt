package com.example.dogbreedsgallery.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteBreedDao {

    @Query("SELECT * FROM favorite_breeds ORDER BY name")
    fun getAllFavorites(): Flow<List<FavoriteBreedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(breed: FavoriteBreedEntity)

    @Query("DELETE FROM favorite_breeds WHERE id = :breedId")
    suspend fun removeFavorite(breedId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_breeds WHERE id = :breedId)")
    suspend fun isFavorite(breedId: Int): Boolean
}