package com.example.dogbreedsgallery.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_breeds")
data class CachedBreedEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val temperament: String?,
    val lifeSpan: String?,
    val origin: String?,
    val bredFor: String?,
    val imageUrl: String?
)