package ir.masoudkarimi.basket_screen

import ir.masoudkarimi.model.Movie

data class BasketUiState(
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList()
)
