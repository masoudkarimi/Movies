package ir.masoudkarimi.movies.tv

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.masoudkarimi.designsystem.film.FilmFacts
import ir.masoudkarimi.designsystem.film.FilmStill
import ir.masoudkarimi.designsystem.film.GreasePencilMark
import ir.masoudkarimi.designsystem.film.Loupe
import ir.masoudkarimi.designsystem.film.MarkShape
import ir.masoudkarimi.designsystem.film.Perforation
import ir.masoudkarimi.designsystem.film.film
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.model.Movie

private val FrameWidth = 225.dp
private val FrameHeight = 150.dp
private val FrameSpacing = 12.dp
private val StripTop = 112.dp
private val StripHeight = 198.dp
private val LoupeSize = 280.dp
private val LoupeStart = 40.dp

// The loupe is over the center of the focused frame
private val FocusedFrameStart = LoupeStart + (LoupeSize - FrameWidth) / 2
private const val MARK_TO_LOUPE = 1.17f

/**
 * A film strip that runs under a loupe: the frame below the loupe is the focused one, and moving
 * focus with the D-pad moves the strip.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvFilmStrip(
    title: String,
    movies: List<Movie>,
    isMarked: (Movie) -> Boolean,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    var savedIndex by rememberSaveable { mutableIntStateOf(0) }
    val focusedIndex = savedIndex.coerceAtMost(movies.lastIndex)
    val focusedMovie = movies.getOrNull(focusedIndex) ?: return
    var hasFocus by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    LaunchedEffect(Unit) {
        // Only composed frames can be focused, so make sure the focused one is on the screen
        listState.scrollToItem(focusedIndex)
        focusRequester.requestFocus()
    }

    val focusedFrameStartPx = with(LocalDensity.current) { FocusedFrameStart.toPx() }
    val keepUnderLoupe = remember(focusedFrameStartPx) {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float) =
                offset - focusedFrameStartPx
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val endPadding = (maxWidth - FocusedFrameStart - FrameWidth).coerceAtLeast(0.dp)

        CompositionLocalProvider(LocalBringIntoViewSpec provides keepUnderLoupe) {
            LazyRow(
                modifier = Modifier
                    .offset(y = StripTop)
                    .fillMaxWidth()
                    .height(StripHeight)
                    .clipToBounds()
                    .film(
                        orientation = Orientation.Horizontal,
                        perforation = Perforation(along = 12.dp, across = 10.dp, pitch = 20.dp, inset = 7.dp)
                    )
                    .onFocusChanged { hasFocus = it.hasFocus },
                state = listState,
                contentPadding = PaddingValues(start = FocusedFrameStart, end = endPadding),
                horizontalArrangement = Arrangement.spacedBy(FrameSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(movies, key = { _, movie -> movie.id }) { index, movie ->
                    Frame(
                        modifier = Modifier
                            .then(
                                if (index == focusedIndex) Modifier.focusRequester(focusRequester) else Modifier
                            )
                            .onFocusChanged { if (it.isFocused) savedIndex = index },
                        movie = movie,
                        isMarked = isMarked(movie) && index != focusedIndex,
                        onClick = { onMovieClick(movie) }
                    )
                }
            }
        }

        FocusLoupe(
            modifier = Modifier.offset(
                x = LoupeStart,
                y = StripTop + (StripHeight - LoupeSize) / 2
            ),
            movie = focusedMovie,
            isMarked = isMarked(focusedMovie),
            hasFocus = hasFocus
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = LoupeStart + LoupeSize + 40.dp, end = 48.dp, top = 44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                modifier = Modifier.semantics { heading() },
                text = title,
                style = LightTable.typography.screenTitle,
                color = LightTable.colors.ink
            )
            Text(
                text = "${focusedIndex + 1} of ${movies.size}",
                style = LightTable.typography.fact,
                color = LightTable.colors.inkMuted
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = LoupeStart, end = 48.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = focusedMovie.title,
                style = LightTable.typography.filmTitle,
                color = LightTable.colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            FilmFacts(facts = focusedMovie.facts())
        }
    }
}

@Composable
private fun Frame(
    movie: Movie,
    isMarked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            // The loupe shows the focus
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        FilmStill(
            url = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.size(FrameWidth, FrameHeight)
        )
        GreasePencilMark(
            marked = isMarked,
            modifier = Modifier.requiredSize(width = 248.dp, height = 174.dp)
        )
    }
}

@Composable
private fun FocusLoupe(
    movie: Movie,
    isMarked: Boolean,
    hasFocus: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(LoupeSize),
        contentAlignment = Alignment.Center
    ) {
        Loupe(
            modifier = Modifier.fillMaxSize(),
            rimColor = if (hasFocus) LightTable.colors.ink else LightTable.colors.film
        ) {
            Crossfade(targetState = movie.posterUrl, label = "loupe") { url ->
                FilmStill(
                    url = url,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape
                )
            }
        }
        GreasePencilMark(
            marked = isMarked,
            shape = MarkShape.Loupe,
            modifier = Modifier.requiredSize(LoupeSize * MARK_TO_LOUPE)
        )
    }
}

private fun Movie.facts(): List<String> = listOfNotNull(
    rating?.let { "$it IMDb" },
    year,
    genres.joinToString().ifEmpty { null }
)
