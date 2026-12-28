package ir.masoudkarimi.basket_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import ir.masoudkarimi.designsystem.film.lightTable
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.designsystem.theme.LightTableTheme
import ir.masoudkarimi.model.Movie

@Composable
fun BasketScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onMovieClick: (Movie) -> Unit = {},
    viewModel: BasketViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BasketContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onMovieClick = onMovieClick,
        onRemoveClick = viewModel::removeMovieFromBasket,
        modifier = modifier
    )
}

@Composable
private fun BasketContent(
    uiState: BasketUiState,
    onBackClick: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onRemoveClick: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .lightTable(),
        contentPadding = PaddingValues(
            top = insets.calculateTopPadding(),
            bottom = insets.calculateBottomPadding() + 32.dp
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "header") {
            Header(moviesCount = uiState.movies.size, onBackClick = onBackClick)
        }
        when {
            uiState.isLoading -> Unit

            uiState.movies.isEmpty() -> item(key = "empty") {
                EmptyBasket(onBrowseClick = onBackClick)
            }

            else -> itemsIndexed(
                items = uiState.movies,
                key = { _, movie -> movie.id }
            ) { index, movie ->
                BasketFrame(
                    modifier = Modifier.animateItem(),
                    movie = movie,
                    isSpliced = index > 0,
                    onClick = { onMovieClick(movie) },
                    onRemoveClick = { onRemoveClick(movie) }
                )
            }
        }
    }
}

@Composable
private fun Header(moviesCount: Int, onBackClick: () -> Unit) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        IconButton(
            modifier = Modifier.padding(start = 8.dp),
            onClick = onBackClick
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = LightTable.colors.ink
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                modifier = Modifier.semantics { heading() },
                text = "Basket",
                style = LightTable.typography.screenTitle,
                color = LightTable.colors.ink
            )
            Text(
                text = if (moviesCount == 1) "1 film" else "$moviesCount films",
                style = LightTable.typography.fact,
                color = LightTable.colors.inkMuted
            )
        }
    }
}

@Preview
@Composable
private fun BasketPreview() {
    LightTableTheme {
        BasketContent(
            uiState = BasketUiState(
                isLoading = false,
                movies = listOf(Movie(1, "The Godfather", ""), Movie(2, "12 Angry Men", ""))
            ),
            onBackClick = {},
            onMovieClick = {},
            onRemoveClick = {}
        )
    }
}

@Preview
@Composable
private fun EmptyBasketPreview() {
    LightTableTheme {
        BasketContent(
            uiState = BasketUiState(isLoading = false),
            onBackClick = {},
            onMovieClick = {},
            onRemoveClick = {}
        )
    }
}
