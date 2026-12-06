package com.example.freegames

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.freegames.ui.theme.FreeGamesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreeGamesTheme {
                FreeGamesApp()
            }
        }
    }
}
@Composable
fun FreeGamesApp(
    viewModel: GamesViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val catalogListState = rememberLazyListState()

    val openCatalog: () -> Unit = {
        navController.navigate("catalog") {
            popUpTo("catalog") { inclusive = false }
            launchSingleTop = true
        }
    }

    val openFavorites: () -> Unit = {
        navController.navigate("favorites") {
            popUpTo("catalog") { inclusive = false }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = "catalog"
    ) {
        composable(route = "catalog") {
            GamesCatalogContent(
                uiState = uiState,
                listState = catalogListState,
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onClearSearch = viewModel::onClearSearch,
                onGenreSelected = viewModel::onGenreSelected,
                onResetFilter = viewModel::onResetFilter,
                onRetry = viewModel::onRetry,
                onRefresh = viewModel::onRefresh,
                onFavoriteClick = viewModel::onToggleFavorite,
                onItemClick = { gameId ->
                    navController.navigate("details/$gameId")
                },
                onFavoritesClick = openFavorites,
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable(route = "favorites") {
            LaunchedEffect(Unit) {
                viewModel.loadFavoriteGames()
            }

            FavoritesScreen(
                favoriteGames = uiState.favoriteGames,
                favoriteIds = uiState.favoriteIds,
                isLoading = uiState.isFavoritesLoading,
                errorMessage = uiState.favoritesErrorMessage,
                onRetry = viewModel::loadFavoriteGames,
                onFavoriteClick = viewModel::onToggleFavorite,
                onItemClick = { gameId ->
                    navController.navigate("details/$gameId")
                },
                onOpenCatalog = openCatalog,
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable(
            route = "details/{gameId}",
            arguments = listOf(
                navArgument("gameId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getInt("gameId") ?: -1

            LaunchedEffect(gameId) {
                viewModel.loadGameDetails(gameId)
            }

            GameDetailsScreen(
                game = uiState.selectedGame,
                gameId = gameId,
                isLoading = uiState.isDetailsLoading,
                errorMessage = uiState.detailsErrorMessage,
                isFavorite = gameId in uiState.favoriteIds,
                onFavoriteClick = { viewModel.onToggleFavorite(gameId) },
                onRetryClick = { viewModel.loadGameDetails(gameId) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = "settings") {
            SettingsScreen(
                selectedPlatform = uiState.defaultPlatform,
                onPlatformSelected = viewModel::onPlatformSelected,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    currentRoute: String,
    favoritesCount: Int,
    onNavigateCatalog: () -> Unit,
    onNavigateFavorites: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == "catalog",
            onClick = onNavigateCatalog,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Каталог"
                )
            },
            label = { Text(text = "Каталог") }
        )
        NavigationBarItem(
            selected = currentRoute == "favorites",
            onClick = onNavigateFavorites,
            icon = {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Обране"
                )
            },
            label = {
                val title = if (favoritesCount > 0) "Обране ($favoritesCount)" else "Обране"
                Text(text = title)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesCatalogContent(
    uiState: GamesUiState,
    listState: LazyListState,
    onSearchQueryChanged: (String) -> Unit,
    onClearSearch: () -> Unit,
    onGenreSelected: (String) -> Unit,
    onResetFilter: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onItemClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "FreeGames",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = PlatformOption.label(uiState.defaultPlatform),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Обране"
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Налаштування"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = "catalog",
                favoritesCount = uiState.favoriteIds.size,
                onNavigateCatalog = {},
                onNavigateFavorites = onFavoritesClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SearchGamesBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChanged,
                onClearClick = onClearSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            GenreFilterRow(
                genres = uiState.genres,
                selectedGenre = uiState.selectedGenre,
                onGenreSelected = onGenreSelected,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.errorMessage != null && uiState.games.isEmpty() -> {
                    ErrorGamesState(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                uiState.games.isEmpty() && uiState.appliedSearchQuery.isNotBlank() -> {
                    EmptySearchState(
                        query = uiState.appliedSearchQuery,
                        onClearSearch = onClearSearch,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                uiState.games.isEmpty() -> {
                    EmptyGamesState(
                        selectedGenre = uiState.selectedGenre,
                        onResetFilter = onResetFilter,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item(key = "catalog_count") {
                                val countText = if (uiState.appliedSearchQuery.isNotBlank()) {
                                    "За запитом «${uiState.appliedSearchQuery}» знайдено: ${uiState.games.size}"
                                } else {
                                    "Знайдено ігор: ${uiState.games.size}"
                                }
                                Text(
                                    text = countText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            items(
                                items = uiState.games,
                                key = { it.id }
                            ) { game ->
                                GameCard(
                                    game = game,
                                    isFavorite = game.id in uiState.favoriteIds,
                                    onFavoriteClick = { onFavoriteClick(game.id) },
                                    onClick = { onItemClick(game.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchGamesBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text(text = "Пошук ігор за назвою або видавцем...") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Пошук"
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClearClick) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Очистити пошук"
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
fun EmptySearchState(
    query: String,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "За пошуком нічого не знайдено",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "За запитом «$query» ігор не знайдено. Спробуйте інше слово або очистіть пошук.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onClearSearch) {
            Text(text = "Очистити пошук")
        }
    }
}

@Composable
fun ErrorGamesState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Помилка завантаження",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(text = "Спробувати ще")
        }
    }
}

@Composable
fun GenreFilterRow(
    genres: List<String>,
    selectedGenre: String,
    onGenreSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        genres.forEach { genre ->
            FilterChip(
                selected = genre == selectedGenre,
                onClick = { onGenreSelected(genre) },
                label = { Text(text = genre) }
            )
        }
    }
}

@Composable
fun EmptyGamesState(
    selectedGenre: String,
    onResetFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Нічого не знайдено",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Для обраної платформи та жанру «$selectedGenre» ігор не знайдено.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onResetFilter) {
            Text(text = "Скинути фільтр жанру")
        }
    }
}