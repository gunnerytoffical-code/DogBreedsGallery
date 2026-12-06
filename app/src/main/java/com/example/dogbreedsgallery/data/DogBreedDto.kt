package com.example.dogbreedsgallery.data

import com.google.gson.annotations.SerializedName

data class DogBreedDto(
    val id: Int,
    val name: String,
    val temperament: String?,
    @SerializedName("life_span")
    val lifeSpan: String?,
    val origin: String?,
    @SerializedName("bred_for")
    val bredFor: String?,
    val image: DogImageDto?
)

data class DogImageDto(
    val id: String? = null,
    val url: String? = null,
    val width: Int? = null,
    val height: Int? = null
)