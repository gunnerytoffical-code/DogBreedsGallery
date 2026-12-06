package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dogbreedsgallery.data.DogBreedDto
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.example.dogbreedsgallery.viewmodel.DogBreedsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DogBreedsGalleryTheme {
                DogBreedsScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DogBreedsScreen(
    viewModel: DogBreedsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredBreeds = uiState.breeds.filter { breed ->
        breed.name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Породы собак") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search by breed name") },
                singleLine = true
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when {
                    uiState.isLoading && uiState.breeds.isEmpty() -> {
                        CircularProgressIndicator()
                    }

                    uiState.error != null && uiState.breeds.isEmpty() -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Не удалось загрузить породы",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = uiState.error.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = viewModel::loadBreeds) {
                                Text("Повторить")
                            }
                        }
                    }

                    filteredBreeds.isEmpty() -> {
                        Text(
                            text = if (searchQuery.isBlank()) {
                                "Список пород пуст"
                            } else {
                                "Породы не найдены"
                            }
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredBreeds,
                                key = { breed -> breed.id }
                            ) { breed ->
                                BreedCard(breed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreedCard(breed: DogBreedDto) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            val imageUrl = breed.image?.url

            if (!imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Фотография породы ${breed.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = breed.name,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = russianDescriptionFor(breed.name),
                    style = MaterialTheme.typography.bodyMedium
                )

                breed.temperament?.let {
                    Text("Темперамент: $it")
                }
                breed.lifeSpan?.let {
                    Text("Продолжительность жизни: $it")
                }
                breed.origin?.takeIf { it.isNotBlank() }?.let {
                    Text("Происхождение: $it")
                }
            }
        }
    }
}

private fun russianDescriptionFor(name: String): String {
    return when (name) {
        "Golden Retriever" ->
            "Дружелюбная, умная и активная собака."
        "German Shepherd" ->
            "Преданная, внимательная и легко обучаемая собака."
        "Pembroke Welsh Corgi" ->
            "Энергичная и общительная собака с короткими лапами."
        "Shiba Inu" ->
            "Независимая, уверенная и очень чистоплотная собака."
        else ->
            "Описание этой породы будет добавлено."
    }
}