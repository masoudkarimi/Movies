package ir.masoudkarimi.movies_list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.masoudkarimi.designsystem.ErrorState
import ir.masoudkarimi.designsystem.film.FilmCountdown
import ir.masoudkarimi.designsystem.film.lightTable
import ir.masoudkarimi.designsystem.theme.LightTableTheme
import ir.masoudkarimi.model.Movie

@Composable
fun MoviesListScreen(
    modifier: Modifier = Modifier,
    onMovieClick: (Movie) -> Unit = {},
    onBasketClick: () -> Unit = {},
    viewModel: MoviesListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MoviesListContent(
        uiState = uiState,
        onMovieClick = onMovieClick,
        onBasketClick = onBasketClick,
        onAddToBasketClick = viewModel::addMovieToBasket,
        onRemoveFromBasketClick = viewModel::removeMovieFromBasket,
        onRetryClick = viewModel::retryClicked,
        modifier = modifier
    )
}

@Composable
private fun MoviesListContent(
    uiState: MoviesListUiState,
    onMovieClick: (Movie) -> Unit,
    onBasketClick: () -> Unit,
    onAddToBasketClick: (Movie) -> Unit,
    onRemoveFromBasketClick: (Movie) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .lightTable()
    ) {
        val error = uiState.error
        when {
            uiState.isLoading -> FilmCountdown(label = "Loading movies")

            error != null -> ErrorState(
                error = error,
                onRetryClick = onRetryClick
            )

            else -> {
                MoviesStrip(
                    movies = uiState.movies,
                    isAddToBasketEnabled = uiState.isBasketEnabled,
                    isBasketBarVisible = uiState.basketSize > 0,
                    onMovieClick = onMovieClick,
                    onAddToBasketClick = onAddToBasketClick,
                    onRemoveFromBasketClick = onRemoveFromBasketClick
                )
                BasketBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    basketSize = uiState.basketSize,
                    posterUrls = uiState.basketPosterUrls,
                    onClick = onBasketClick
                )
            }
        }
    }
}

@Preview
@Composable
private fun MoviesListPreview() {
    LightTableTheme {
        MoviesListContent(
            uiState = MoviesListUiState(
                isLoading = false,
                movies = listOf(
                    MovieState(Movie(1, "The Shawshank Redemption", "", "1994", "9.3"), isAddedToBasket = false),
                    MovieState(Movie(2, "The Godfather", "", "1972", "9.2"), isAddedToBasket = true)
                ),
                isBasketEnabled = true,
                basketSize = 1,
                basketPosterUrls = listOf("")
            ),
            onMovieClick = {},
            onBasketClick = {},
            onAddToBasketClick = {},
            onRemoveFromBasketClick = {},
            onRetryClick = {}
        )
    }
}
