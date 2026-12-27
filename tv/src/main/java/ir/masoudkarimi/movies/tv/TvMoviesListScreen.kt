package ir.masoudkarimi.movies.tv

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.masoudkarimi.designsystem.film.FilmCountdown
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.movies_list.MoviesListViewModel

@Composable
fun TvMoviesListScreen(
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MoviesListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        val error = uiState.error
        when {
            uiState.isLoading -> FilmCountdown(label = "Loading movies")

            error != null -> TvErrorState(
                message = error,
                onRetryClick = viewModel::retryClicked
            )

            uiState.movies.isNotEmpty() -> {
                val markedIds = uiState.movies.filter { it.isAddedToBasket }.map { it.movie.id }.toSet()
                TvFilmStrip(
                    title = "Movies",
                    movies = uiState.movies.map { it.movie },
                    isMarked = { it.id in markedIds },
                    onMovieClick = onMovieClick
                )
            }
        }
    }
}
