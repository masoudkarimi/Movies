package ir.masoudkarimi.movie_detail

import androidx.compose.runtime.Stable
import ir.masoudkarimi.model.MovieDetail
import ir.masoudkarimi.movies.AdjacentMovies

@Stable
data class MovieDetailUiState(
    val isLoading: Boolean = false,
    val detail: MovieDetail? = null,
    val adjacentMovies: AdjacentMovies? = null,
    val isAddedToBasket: Boolean = false,
    val error: String? = null
)
