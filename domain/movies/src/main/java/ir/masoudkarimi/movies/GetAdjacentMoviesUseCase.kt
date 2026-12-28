package ir.masoudkarimi.movies

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import javax.inject.Inject

class GetAdjacentMoviesUseCase @Inject constructor(
    private val getMoviesList: GetMoviesListUseCase
) {
    /** Fails with [MoviesError] when the list can't be loaded or doesn't contain the movie. */
    suspend operator fun invoke(movieId: Int): Either<MoviesError, AdjacentMovies> = either {
        val movies = getMoviesList().bind()
        val index = movies.indexOfFirst { it.id == movieId }
        ensure(index >= 0) { MoviesError() }

        AdjacentMovies(
            previous = movies.getOrNull(index - 1),
            next = movies.getOrNull(index + 1),
            position = index + 1,
            total = movies.size
        )
    }
}
