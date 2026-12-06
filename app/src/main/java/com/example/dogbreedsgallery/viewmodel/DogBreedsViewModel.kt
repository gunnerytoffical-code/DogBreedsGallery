package com.example.dogbreedsgallery.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.DogBreedDto
import com.example.dogbreedsgallery.data.DogBreedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DogBreedsUiState(
    val breeds: List<DogBreedDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class DogBreedsViewModel(
    private val repository: DogBreedRepository = DogBreedRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DogBreedsUiState(isLoading = true)
    )
    val uiState = _uiState.asStateFlow()

    init {
        loadBreeds()
    }

    fun loadBreeds() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val breeds = repository.getBreeds()
                _uiState.value = DogBreedsUiState(
                    breeds = breeds,
                    isLoading = false
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = DogBreedsUiState(
                    isLoading = false,
                    error = exception.message ?: "Не удалось загрузить список пород"
                )
            }
        }
    }
}