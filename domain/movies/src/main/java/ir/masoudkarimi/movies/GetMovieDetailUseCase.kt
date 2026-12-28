package ir.masoudkarimi.movies

import arrow.core.Either
import ir.masoudkarimi.model.MovieDetail
import javax.inject.Inject

class GetMovieDetailUseCase @Inject constructor(
    private val moviesRepository: MoviesRepository
) {
    suspend operator fun invoke(movieId: Int): Either<MoviesError, MovieDetail> =
        moviesRepository.getMovieDetails(movieId)
}