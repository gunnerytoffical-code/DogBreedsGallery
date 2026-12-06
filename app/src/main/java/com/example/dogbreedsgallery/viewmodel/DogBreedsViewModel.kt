package com.example.dogbreedsgallery.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.DogBreedDto
import com.example.dogbreedsgallery.data.DogBreedRepository
import com.example.dogbreedsgallery.data.DogImageDto
import com.example.dogbreedsgallery.data.local.BreedCacheRepository
import com.example.dogbreedsgallery.data.local.DogBreedsDatabase
import com.example.dogbreedsgallery.data.local.FavoriteBreedEntity
import com.example.dogbreedsgallery.data.local.FavoriteBreedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DogBreedsUiEvent {
    data class ShowMessage(val message: String) : DogBreedsUiEvent
}

data class DogBreedsUiState(
    val breeds: List<DogBreedDto> = emptyList(),
    val filteredBreeds: List<DogBreedDto> = emptyList(),
    val searchQuery: String = "",
    val favorites: List<FavoriteBreedEntity> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val galleryBreedId: Int? = null,
    val galleryImages: List<DogImageDto> = emptyList(),
    val isGalleryLoading: Boolean = false,
    val galleryError: String? = null,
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

    private val _events = MutableSharedFlow<DogBreedsUiEvent>(
        extraBufferCapacity = 1
    )
    val events = _events.asSharedFlow()

    private var galleryRequest: Job? = null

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

    fun updateSearchQuery(query: String) {
        val currentState = _uiState.value

        _uiState.value = currentState.copy(
            searchQuery = query,
            filteredBreeds = filterBreeds(currentState.breeds, query)
        )
    }

    private fun filterBreeds(
        breeds: List<DogBreedDto>,
        query: String
    ): List<DogBreedDto> {
        if (query.isBlank()) return breeds

        return breeds.filter { breed ->
            breed.name.contains(query.trim(), ignoreCase = true)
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
                val query = _uiState.value.searchQuery
                _uiState.value = _uiState.value.copy(
                    breeds = cachedBreeds,
                    filteredBreeds = filterBreeds(cachedBreeds, query)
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

                val query = _uiState.value.searchQuery
                _uiState.value = _uiState.value.copy(
                    breeds = freshBreeds,
                    filteredBreeds = filterBreeds(freshBreeds, query),
                    isLoading = false,
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val message = exception.message
                    ?: "Не удалось загрузить список пород"

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = if (cachedBreeds.isEmpty()) message else null
                )

                _events.emit(
                    DogBreedsUiEvent.ShowMessage(
                        if (cachedBreeds.isEmpty()) {
                            message
                        } else {
                            "Нет соединения. Показаны сохранённые породы."
                        }
                    )
                )
            }
        }
    }

    fun loadBreedImages(breedId: Int) {
        galleryRequest?.cancel()

        galleryRequest = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                galleryBreedId = breedId,
                galleryImages = emptyList(),
                isGalleryLoading = true,
                galleryError = null
            )

            try {
                val images = apiRepository.getBreedImages(breedId)

                if (_uiState.value.galleryBreedId == breedId) {
                    _uiState.value = _uiState.value.copy(
                        galleryImages = images,
                        isGalleryLoading = false
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (_uiState.value.galleryBreedId == breedId) {
                    _uiState.value = _uiState.value.copy(
                        isGalleryLoading = false,
                        galleryError = exception.message
                            ?: "Не удалось загрузить фотографии"
                    )
                    _events.emit(
                        DogBreedsUiEvent.ShowMessage(
                            "Не удалось загрузить дополнительные фотографии."
                        )
                    )
                }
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