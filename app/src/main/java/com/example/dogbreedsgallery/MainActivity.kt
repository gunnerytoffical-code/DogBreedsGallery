package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme

private data class DogBreed(
    val name: String,
    val description: String,
    val temperament: String,
    val lifeSpan: String,
    val origin: String,
    val imageUrl: String
)

private val sampleBreeds = listOf(
    DogBreed(
        name = "Golden Retriever",
        description = "Дружелюбная, умная и активная собака.",
        temperament = "Дружелюбный, умный, преданный",
        lifeSpan = "10–12 лет",
        origin = "Шотландия",
        imageUrl = "https://i.ytimg.com/vi/4takC_hmVBQ/maxresdefault.jpg"
    ),
    DogBreed(
        name = "German Shepherd",
        description = "Преданная, внимательная и легко обучаемая собака.",
        temperament = "Уверенный, смелый, умный",
        lifeSpan = "9–13 лет",
        origin = "Германия",
        imageUrl = "https://avatars.mds.yandex.net/i?id=f9b053e517e02c31139287b5c9f13bf3_l-5287388-images-thumbs&n=13"
    ),
    DogBreed(
        name = "Pembroke Welsh Corgi",
        description = "Энергичная и общительная собака с короткими лапами.",
        temperament = "Общительный, активный, дружелюбный",
        lifeSpan = "12–15 лет",
        origin = "Уэльс",
        imageUrl = "https://superpet.ru/wp-content/uploads/2021/10/%D0%9A%D0%90%D0%A0%D0%94%D0%98%D0%93%D0%90%D0%9D-2-1024x670.jpg"
    ),
    DogBreed(
        name = "Shiba Inu",
        description = "Независимая, уверенная и очень чистоплотная собака.",
        temperament = "Независимый, уверенный, внимательный",
        lifeSpan = "13–16 лет",
        origin = "Япония",
        imageUrl = "https://avatars.mds.yandex.net/i?id=dc3c510a67489b3f5834db3911b48936_l-8565700-images-thumbs&n=13"
    )
)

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
private fun DogBreedsScreen() {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredBreeds = sampleBreeds.filter { breed ->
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search by breed name") },
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredBreeds) { breed ->
                    BreedCard(breed)
                }

                if (filteredBreeds.isEmpty()) {
                    item {
                        Text(
                            text = "Породы не найдены",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreedCard(breed: DogBreed) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AsyncImage(
                model = breed.imageUrl,
                contentDescription = "Фотография породы ${breed.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop,
                onLoading = {
                },
                onError = {
                }
            )

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = breed.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = breed.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Темперамент: ${breed.temperament}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Продолжительность жизни: ${breed.lifeSpan}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Происхождение: ${breed.origin}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}