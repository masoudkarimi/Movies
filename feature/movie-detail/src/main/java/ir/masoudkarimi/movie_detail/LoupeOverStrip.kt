package ir.masoudkarimi.movie_detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.film.FilmStill
import ir.masoudkarimi.designsystem.film.GreasePencilMark
import ir.masoudkarimi.designsystem.film.Loupe
import ir.masoudkarimi.designsystem.film.MarkShape
import ir.masoudkarimi.designsystem.film.Perforation
import ir.masoudkarimi.designsystem.film.film
import ir.masoudkarimi.model.Movie

private val FrameWidth = 266.dp
private val FrameHeight = 180.dp
private val FrameSpacing = 10.dp
private val MaxLoupeSize = 316.dp

// Keeps the neighbouring frames in sight, and big enough to tap, next to the loupe
private val LoupeMargin = 74.dp
private const val MARK_TO_LOUPE = 1.17f

/** The movie under a loupe, on the strip between the previous and the next movie. */
@Composable
internal fun LoupeOverStrip(
    movie: Movie,
    previous: Movie?,
    next: Movie?,
    isMarked: Boolean,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(372.dp),
        contentAlignment = Alignment.Center
    ) {
        val loupeSize = (maxWidth - LoupeMargin).coerceAtMost(MaxLoupeSize)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .clipToBounds()
                .film(
                    orientation = Orientation.Horizontal,
                    perforation = Perforation(along = 13.dp, across = 11.dp, pitch = 22.dp, inset = 7.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            FilmStill(
                url = movie.posterUrl,
                contentDescription = null,
                modifier = Modifier.requiredSize(FrameWidth, FrameHeight)
            )
            previous?.let { Neighbour(it, "Previous film", -(FrameWidth + FrameSpacing), onMovieClick) }
            next?.let { Neighbour(it, "Next film", FrameWidth + FrameSpacing, onMovieClick) }
        }
        Loupe(Modifier.size(loupeSize)) {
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
            strokeWidth = 7.dp,
            modifier = Modifier.size(loupeSize * MARK_TO_LOUPE)
        )
    }
}

@Composable
private fun BoxScope.Neighbour(
    movie: Movie,
    label: String,
    offset: Dp,
    onClick: (Movie) -> Unit
) {
    FilmStill(
        url = movie.posterUrl,
        contentDescription = "$label, ${movie.title}",
        modifier = Modifier
            .align(Alignment.Center)
            .offset(x = offset)
            .requiredSize(FrameWidth, FrameHeight)
            .clickable(onClickLabel = "Open", role = Role.Button) { onClick(movie) }
    )
}
