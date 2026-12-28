package ir.masoudkarimi.movies_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.MarkToggleButton
import ir.masoudkarimi.designsystem.film.FilmStill
import ir.masoudkarimi.designsystem.film.GreasePencilMark
import ir.masoudkarimi.designsystem.film.film
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.model.Movie

private val StripWidth = 240.dp
private val FrameMinHeight = 152.dp

@Composable
internal fun MoviesStrip(
    movies: List<MovieState>,
    isAddToBasketEnabled: Boolean,
    isBasketBarVisible: Boolean,
    onMovieClick: (Movie) -> Unit,
    onAddToBasketClick: (Movie) -> Unit,
    onRemoveFromBasketClick: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = insets.calculateTopPadding(),
            bottom = insets.calculateBottomPadding() + if (isBasketBarVisible) BasketBarHeight else 0.dp
        )
    ) {
        item(key = "header") {
            Header(moviesCount = movies.size)
        }
        items(movies, key = { it.movie.id }) { movieState ->
            MovieFrame(
                movieState = movieState,
                isAddToBasketEnabled = isAddToBasketEnabled,
                onClick = { onMovieClick(movieState.movie) },
                onMarkedChange = { marked ->
                    if (marked) {
                        onAddToBasketClick(movieState.movie)
                    } else {
                        onRemoveFromBasketClick(movieState.movie)
                    }
                }
            )
        }
    }
}

@Composable
private fun Header(moviesCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            modifier = Modifier.semantics { heading() },
            text = "Movies",
            style = LightTable.typography.screenTitle,
            color = LightTable.colors.ink
        )
        Text(
            text = "$moviesCount films",
            style = LightTable.typography.fact,
            color = LightTable.colors.inkMuted
        )
    }
}

@Composable
private fun MovieFrame(
    movieState: MovieState,
    isAddToBasketEnabled: Boolean,
    onClick: () -> Unit,
    onMarkedChange: (Boolean) -> Unit
) {
    val movie = movieState.movie
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = FrameMinHeight)
            .height(IntrinsicSize.Min)
            .clickable(onClickLabel = "Open", onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(StripWidth)
                .fillMaxHeight()
                .film(Orientation.Vertical),
            contentAlignment = Alignment.Center
        ) {
            FilmStill(
                url = movie.posterUrl,
                contentDescription = null,
                modifier = Modifier.size(width = 196.dp, height = 131.dp)
            )
            GreasePencilMark(
                marked = movieState.isAddedToBasket,
                modifier = Modifier.requiredSize(width = 224.dp, height = 160.dp)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = movie.title,
                style = LightTable.typography.frameTitle,
                color = LightTable.colors.ink,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    movie.rating?.let { rating ->
                        Text(
                            text = rating,
                            style = LightTable.typography.fact,
                            fontWeight = FontWeight.ExtraBold,
                            color = LightTable.colors.ink
                        )
                    }
                    movie.year?.let { year ->
                        Text(
                            text = year,
                            style = LightTable.typography.fact,
                            color = LightTable.colors.inkMuted
                        )
                    }
                }
                if (isAddToBasketEnabled) {
                    MarkToggleButton(
                        marked = movieState.isAddedToBasket,
                        onMarkedChange = onMarkedChange,
                        contentDescription = "${movie.title} in basket"
                    )
                }
            }
        }
    }
}
