package ir.masoudkarimi.movies

import arrow.core.Either
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.model.MovieDetail
import ir.masoudkarimi.network.MoviesService
import javax.inject.Inject

class MoviesRepositoryImpl @Inject constructor(
    private val moviesService: MoviesService,
    private val movieMapper: MovieMapper,
    private val movieDetailMapper: MovieDetailMapper
) : MoviesRepository {

    override suspend fun getMovies(page: Int): Either<MoviesError, List<Movie>> =
        Either.catch { moviesService.getMovies(page) }
            .mapLeft { MoviesError() }
            .map { response ->
                response.data
                    .map(movieMapper)
            }

    override suspend fun getMovieDetails(movieId: Int): Either<MoviesError, MovieDetail> =
        Either.catch { moviesService.getMovieDetails(movieId) }
            .mapLeft { MoviesError() }
            .map(movieDetailMapper)
}
