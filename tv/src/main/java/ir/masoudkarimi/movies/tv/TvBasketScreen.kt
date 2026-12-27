package ir.masoudkarimi.movies.tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Text
import ir.masoudkarimi.basket_screen.BasketViewModel
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.movies.tv.ui.theme.tvButtonColors

@Composable
fun TvBasketScreen(
    onMovieClick: (Movie) -> Unit,
    onBrowseClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BasketViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> Unit

            uiState.movies.isEmpty() -> TvEmptyBasket(onBrowseClick = onBrowseClick)

            else -> TvFilmStrip(
                title = "Basket",
                movies = uiState.movies,
                isMarked = { true },
                onMovieClick = onMovieClick
            )
        }
    }
}

@Composable
private fun TvEmptyBasket(onBrowseClick: () -> Unit) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = "Nothing in the basket yet",
            style = LightTable.typography.filmTitle,
            color = LightTable.colors.ink
        )
        Button(
            modifier = Modifier.focusRequester(focusRequester),
            onClick = onBrowseClick,
            colors = tvButtonColors()
        ) {
            Text(text = "Browse movies", style = LightTable.typography.action)
        }
    }
}
