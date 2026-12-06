package com.example.dogbreedsgallery.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.DogBreedDto
import com.example.dogbreedsgallery.data.DogBreedRepository
import com.example.dogbreedsgallery.data.local.DogBreedsDatabase
import com.example.dogbreedsgallery.data.local.FavoriteBreedEntity
import com.example.dogbreedsgallery.data.local.FavoriteBreedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DogBreedsUiState(
    val breeds: List<DogBreedDto> = emptyList(),
    val favorites: List<FavoriteBreedEntity> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class DogBreedsViewModel(application: Application) : AndroidViewModel(application) {

    private val apiRepository = DogBreedRepository()

    private val favoriteRepository = FavoriteBreedRepository(
        DogBreedsDatabase
            .getDatabase(application)
            .favoriteBreedDao()
    )

    private val _uiState = MutableStateFlow(
        DogBreedsUiState(isLoading = true)
    )
    val uiState = _uiState.asStateFlow()

    init {
        observeFavorites()
        loadBreeds()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteRepository.getFavorites().collect { favorites ->
                _uiState.value = _uiState.value.copy(
                    favorites = favorites,
                    favoriteIds = favorites.map { it.id }.toSet()
                )
            }
        }
    }

    fun loadBreeds() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val breeds = apiRepository.getBreeds()
                _uiState.value = _uiState.value.copy(
                    breeds = breeds,
                    isLoading = false,
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Не удалось загрузить список пород"
                )
            }
        }
    }

    fun toggleFavorite(
        breed: DogBreedDto,
        description: String
    ) {
        viewModelScope.launch {
            if (favoriteRepository.isFavorite(breed.id)) {
                favoriteRepository.removeFavorite(breed.id)
            } else {
                favoriteRepository.addFavorite(breed, description)
            }
        }
    }

    fun removeFavorite(breedId: Int) {
        viewModelScope.launch {
            favoriteRepository.removeFavorite(breedId)
        }
    }
}