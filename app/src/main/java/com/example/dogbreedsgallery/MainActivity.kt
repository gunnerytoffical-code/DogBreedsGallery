package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import coil.compose.SubcomposeAsyncImage
import com.example.dogbreedsgallery.data.DogBreedDto
import com.example.dogbreedsgallery.data.local.FavoriteBreedEntity
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.example.dogbreedsgallery.viewmodel.DogBreedsViewModel
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.dogbreedsgallery.viewmodel.DogBreedsUiEvent

private object BreedListRoute
private object FavoritesRoute
private data class BreedDetailRoute(val breed: DogBreedDto)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DogBreedsGalleryTheme {
                DogBreedsApp()
            }
        }
    }
}

@Composable
private fun DogBreedsApp() {
    val backStack: SnapshotStateList<Any> = remember {
        mutableStateListOf(BreedListRoute)
    }
    val viewModel: DogBreedsViewModel = viewModel()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is DogBreedsUiEvent.ShowMessage -> {
                    Toast.makeText(
                        context,
                        event.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        },
        entryProvider = { route ->
            when (route) {
                BreedListRoute -> NavEntry(route) {
                    DogBreedsScreen(
                        viewModel = viewModel,
                        onBreedClick = { breed ->
                            backStack.add(BreedDetailRoute(breed))
                        },
                        onFavoritesClick = {
                            backStack.add(FavoritesRoute)
                        }
                    )
                }

                FavoritesRoute -> NavEntry(route) {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        }
                    )
                }

                is BreedDetailRoute -> NavEntry(route) {
                    BreedDetailScreen(
                        breed = route.breed,
                        viewModel = viewModel,
                        onBack = {
                            if (backStack.size > 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        }
                    )
                }

                else -> error("Неизвестный экран")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DogBreedsScreen(
    viewModel: DogBreedsViewModel,
    onBreedClick: (DogBreedDto) -> Unit,
    onFavoritesClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val filteredBreeds = uiState.filteredBreeds

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Породы собак") },
                actions = {
                    TextButton(onClick = onFavoritesClick) {
                        Text("Избранное (${uiState.favorites.size})")
                    }
                }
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
                value = uiState.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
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
                            Text("Не удалось загрузить породы")
                            Text(uiState.error.orEmpty())
                            Button(onClick = viewModel::loadBreeds) {
                                Text("Повторить")
                            }
                        }
                    }

                    filteredBreeds.isEmpty() -> {
                        Text(
                            if (uiState.searchQuery.isBlank()) {
                                "Список пород пуст"
                            } else {
                                "Породы не найдены"
                            }
                        )
                    }

                    else -> {
                        PullToRefreshBox(
                            isRefreshing = uiState.isLoading,
                            onRefresh = viewModel::loadBreeds,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = filteredBreeds,
                                    key = { breed -> breed.id }
                                ) { breed ->
                                    BreedCard(
                                        breed = breed,
                                        isFavorite = breed.id in uiState.favoriteIds,
                                        onClick = { onBreedClick(breed) },
                                        onFavoriteClick = {
                                            viewModel.toggleFavorite(
                                                breed = breed,
                                                description = russianDescriptionFor(breed.name)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreedCard(
    breed: DogBreedDto,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            val imageUrl = breed.image?.url

            if (!imageUrl.isNullOrBlank()) {
                BreedImage(
                    imageUrl = imageUrl,
                    contentDescription = "Фотография породы ${breed.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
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
                TextButton(onClick = onFavoriteClick) {
                    Text(
                        if (isFavorite) {
                            "♥ Убрать из избранного"
                        } else {
                            "♡ В избранное"
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BreedDetailScreen(
    breed: DogBreedDto,
    viewModel: DogBreedsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isFavorite = breed.id in uiState.favoriteIds

    LaunchedEffect(breed.id) {
        viewModel.loadBreedImages(breed.id)
    }

    val galleryImages = if (
        uiState.galleryBreedId == breed.id &&
        uiState.galleryImages.isNotEmpty()
    ) {
        uiState.galleryImages
    } else {
        listOfNotNull(breed.image)
    }.filter { !it.url.isNullOrBlank() }

    val pagerState = rememberPagerState(
        pageCount = { galleryImages.size }
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                },
                title = { Text(breed.name) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (galleryImages.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) { page ->
                    BreedImage(
                        imageUrl = galleryImages[page].url,
                        contentDescription = "Фотография породы ${breed.name}",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (galleryImages.size > 1) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${galleryImages.size}",
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }

            if (uiState.isGalleryLoading && galleryImages.size <= 1) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Text(
                text = breed.name,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = russianDescriptionFor(breed.name),
                style = MaterialTheme.typography.bodyLarge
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
            breed.bredFor?.takeIf { it.isNotBlank() }?.let {
                Text("Для чего выведена порода: $it")
            }

            Button(
                onClick = {
                    viewModel.toggleFavorite(
                        breed = breed,
                        description = russianDescriptionFor(breed.name)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isFavorite) {
                        "♥ Убрать из избранного"
                    } else {
                        "♡ Добавить в избранное"
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavoritesScreen(
    viewModel: DogBreedsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                },
                title = { Text("Избранное") }
            )
        }
    ) { innerPadding ->
        if (uiState.favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("В избранном пока нет пород")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = uiState.favorites,
                    key = { favorite -> favorite.id }
                ) { favorite ->
                    FavoriteBreedCard(
                        breed = favorite,
                        onRemove = { viewModel.removeFavorite(favorite.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteBreedCard(
    breed: FavoriteBreedEntity,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            if (!breed.imageUrl.isNullOrBlank()) {
                BreedImage(
                    imageUrl = breed.imageUrl,
                    contentDescription = "Фотография породы ${breed.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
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
                    text = breed.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = onRemove) {
                    Text("Убрать из избранного")
                }
            }
        }
    }
}

@Composable
private fun BreedImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Crop,
        loading = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        },
        error = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Не удалось загрузить фото")
            }
        }
    )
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