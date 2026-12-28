package ir.masoudkarimi.movie_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.masoudkarimi.designsystem.DestructiveButton
import ir.masoudkarimi.designsystem.ErrorState
import ir.masoudkarimi.designsystem.PrimaryButton
import ir.masoudkarimi.designsystem.film.FilmCountdown
import ir.masoudkarimi.designsystem.film.FilmFacts
import ir.masoudkarimi.designsystem.film.lightTable
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.designsystem.theme.LightTableTheme
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.model.MovieDetail
import ir.masoudkarimi.movies.AdjacentMovies

@Composable
fun MovieDetailScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onAdjacentMovieClick: (Movie) -> Unit = {},
    viewModel: MovieDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MovieDetailContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onAdjacentMovieClick = onAdjacentMovieClick,
        onAddToBasketClick = viewModel::addMovieToBasket,
        onRemoveFromBasketClick = viewModel::removeMovieFromBasket,
        onRetryClick = viewModel::retryClicked,
        modifier = modifier
    )
}

@Composable
private fun MovieDetailContent(
    uiState: MovieDetailUiState,
    onBackClick: () -> Unit,
    onAdjacentMovieClick: (Movie) -> Unit,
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
        val detail = uiState.detail
        when {
            uiState.isLoading -> FilmCountdown(label = "Loading movie")

            error != null -> ErrorState(
                error = error,
                onRetryClick = onRetryClick
            )

            detail != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                TopRow(
                    adjacentMovies = uiState.adjacentMovies,
                    onBackClick = onBackClick
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    LoupeOverStrip(
                        movie = detail.movie,
                        previous = uiState.adjacentMovies?.previous,
                        next = uiState.adjacentMovies?.next,
                        isMarked = uiState.isAddedToBasket,
                        onMovieClick = onAdjacentMovieClick
                    )
                    MovieInfo(detail)
                }
                BasketButton(
                    isAddedToBasket = uiState.isAddedToBasket,
                    onAddClick = { onAddToBasketClick(detail.movie) },
                    onRemoveClick = { onRemoveFromBasketClick(detail.movie) }
                )
            }
        }
    }
}

@Composable
private fun TopRow(
    adjacentMovies: AdjacentMovies?,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = LightTable.colors.ink
            )
        }
        if (adjacentMovies != null) {
            Text(
                text = "${adjacentMovies.position} of ${adjacentMovies.total}",
                style = LightTable.typography.fact,
                color = LightTable.colors.inkMuted
            )
        }
    }
}

@Composable
private fun MovieInfo(detail: MovieDetail) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            modifier = Modifier.semantics { heading() },
            text = detail.movie.title,
            style = LightTable.typography.filmTitle,
            color = LightTable.colors.ink
        )
        FilmFacts(facts = detail.facts())
        detail.description()?.let { description ->
            Text(
                text = description,
                style = LightTable.typography.body,
                color = LightTable.colors.inkMuted
            )
        }
    }
}

@Composable
private fun BasketButton(
    isAddedToBasket: Boolean,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 12.dp)

    if (isAddedToBasket) {
        DestructiveButton(modifier = modifier, onClick = onRemoveClick) {
            Text(text = "Remove from basket")
        }
    } else {
        PrimaryButton(modifier = modifier, onClick = onAddClick) {
            Text(text = "Add to basket")
        }
    }
}

@Preview
@Composable
private fun MovieDetailPreview() {
    LightTableTheme {
        MovieDetailContent(
            uiState = MovieDetailUiState(
                isLoading = false,
                detail = MovieDetail(
                    movie = Movie(2, "The Godfather", "", "1972", "9.2", listOf("Crime", "Drama")),
                    runtime = "175 min",
                    director = "Francis Ford Coppola"
                ),
                isAddedToBasket = true
            ),
            onBackClick = {},
            onAdjacentMovieClick = {},
            onAddToBasketClick = {},
            onRemoveFromBasketClick = {},
            onRetryClick = {}
        )
    }
}
