package ir.masoudkarimi.movies

import ir.masoudkarimi.model.Movie

/**
 * The movies next to a movie in the list, and its place in it.
 *
 * @property position 1-based position of the movie in the list.
 * @property total number of movies in the list.
 */
data class AdjacentMovies(
    val previous: Movie?,
    val next: Movie?,
    val position: Int,
    val total: Int
)
