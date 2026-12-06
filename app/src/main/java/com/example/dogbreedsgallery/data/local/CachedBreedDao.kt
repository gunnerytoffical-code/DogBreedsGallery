package com.example.dogbreedsgallery.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CachedBreedDao {

    @Query("SELECT * FROM cached_breeds ORDER BY name")
    suspend fun getCachedBreeds(): List<CachedBreedEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBreeds(breeds: List<CachedBreedEntity>)

    @Query("DELETE FROM cached_breeds")
    suspend fun clearCache()
}