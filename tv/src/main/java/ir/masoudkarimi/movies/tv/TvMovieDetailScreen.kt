package ir.masoudkarimi.movies.tv

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Text
import ir.masoudkarimi.designsystem.film.FilmCountdown
import ir.masoudkarimi.designsystem.film.FilmFacts
import ir.masoudkarimi.designsystem.film.FilmStill
import ir.masoudkarimi.designsystem.film.GreasePencilMark
import ir.masoudkarimi.designsystem.film.Loupe
import ir.masoudkarimi.designsystem.film.MarkShape
import ir.masoudkarimi.designsystem.film.Perforation
import ir.masoudkarimi.designsystem.film.film
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.model.MovieDetail
import ir.masoudkarimi.movie_detail.MovieDetailViewModel
import ir.masoudkarimi.movie_detail.description
import ir.masoudkarimi.movie_detail.facts
import ir.masoudkarimi.movies.AdjacentMovies
import ir.masoudkarimi.movies.tv.ui.theme.tvButtonColors

private val LoupeSize = 380.dp
private val FrameOffset = 266.dp
private const val MARK_TO_LOUPE = 1.17f

@Composable
fun TvMovieDetailScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MovieDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        val error = uiState.error
        val detail = uiState.detail
        when {
            uiState.isLoading -> FilmCountdown(label = "Loading movie")

            error != null -> TvErrorState(
                message = error,
                onRetryClick = viewModel::retryClicked,
            )

            detail != null -> TvMovieDetailContent(
                detail = detail,
                adjacentMovies = uiState.adjacentMovies,
                isAddedToBasket = uiState.isAddedToBasket,
                onBackClick = onBackClick,
                onAddToBasketClick = viewModel::addMovieToBasket,
                onRemoveFromBasketClick = viewModel::removeMovieFromBasket,
            )
        }
    }
}

@Composable
private fun TvMovieDetailContent(
    detail: MovieDetail,
    adjacentMovies: AdjacentMovies?,
    isAddedToBasket: Boolean,
    onBackClick: () -> Unit,
    onAddToBasketClick: (Movie) -> Unit,
    onRemoveFromBasketClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    val movie = detail.movie
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Row(
        modifier = modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LoupeOverStrip(
            movie = movie,
            previous = adjacentMovies?.previous,
            next = adjacentMovies?.next,
            isMarked = isAddedToBasket,
            modifier = Modifier.width(440.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 20.dp, end = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                modifier = Modifier.semantics { heading() },
                text = movie.title,
                style = LightTable.typography.filmTitle,
                color = LightTable.colors.ink,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            FilmFacts(facts = detail.facts())
            detail.description()?.let { description ->
                Text(
                    text = description,
                    style = LightTable.typography.body,
                    color = LightTable.colors.inkMuted,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                // One button for both actions, so it keeps the focus when the action changes
                Button(
                    modifier = Modifier.focusRequester(focusRequester),
                    onClick = {
                        if (isAddedToBasket) onRemoveFromBasketClick(movie) else onAddToBasketClick(movie)
                    },
                    colors = tvButtonColors(),
                ) {
                    Text(
                        text = if (isAddedToBasket) "Remove from basket" else "Add to basket",
                        style = LightTable.typography.action
                    )
                }
                Button(
                    onClick = onBackClick,
                    colors = tvButtonColors(),
                ) {
                    Text(text = "Back", style = LightTable.typography.action)
                }
            }
        }
    }
}

@Composable
private fun LoupeOverStrip(
    movie: Movie,
    previous: Movie?,
    next: Movie?,
    isMarked: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(294.dp)
                .fillMaxHeight()
                .clipToBounds()
                .film(
                    orientation = Orientation.Vertical,
                    perforation = Perforation(along = 14.dp, across = 11.dp, pitch = 22.dp, inset = 8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            listOf(previous to -FrameOffset, next to FrameOffset).forEach { (neighbour, offset) ->
                if (neighbour != null) {
                    FilmStill(
                        url = neighbour.posterUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .offset(y = offset)
                            .requiredSize(width = 240.dp, height = 160.dp)
                    )
                }
            }
        }
        Loupe(modifier = Modifier.size(LoupeSize)) {
            FilmStill(
                url = movie.posterUrl,
                contentDescription = "Still from ${movie.title}",
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape
            )
        }
        GreasePencilMark(
            marked = isMarked,
            shape = MarkShape.Loupe,
            strokeWidth = 8.dp,
            modifier = Modifier.requiredSize(LoupeSize * MARK_TO_LOUPE)
        )
    }
}
