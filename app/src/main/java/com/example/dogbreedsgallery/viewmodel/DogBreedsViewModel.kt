package com.example.dogbreedsgallery.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.DogBreedDto
import com.example.dogbreedsgallery.data.DogBreedRepository
import com.example.dogbreedsgallery.data.local.BreedCacheRepository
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

    private val database = DogBreedsDatabase.getDatabase(application)

    private val apiRepository = DogBreedRepository()

    private val favoriteRepository = FavoriteBreedRepository(
        database.favoriteBreedDao()
    )

    private val cacheRepository = BreedCacheRepository(
        database.cachedBreedDao()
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

            val cachedBreeds = try {
                cacheRepository.getCachedBreeds()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                emptyList()
            }

            if (cachedBreeds.isNotEmpty()) {
                _uiState.value = _uiState.value.copy(
                    breeds = cachedBreeds
                )
            }

            try {
                val freshBreeds = apiRepository.getBreeds()

                try {
                    cacheRepository.saveBreeds(freshBreeds)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    // Показываем данные API, даже если локальный кэш не обновился.
                }

                _uiState.value = _uiState.value.copy(
                    breeds = freshBreeds,
                    isLoading = false,
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = if (cachedBreeds.isEmpty()) {
                        exception.message ?: "Не удалось загрузить список пород"
                    } else {
                        null
                    }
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