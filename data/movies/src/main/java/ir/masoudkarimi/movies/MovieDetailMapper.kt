package ir.masoudkarimi.movies

import ir.masoudkarimi.model.MovieDetail
import ir.masoudkarimi.network.model.MovieDto
import javax.inject.Inject

class MovieDetailMapper @Inject constructor(
    private val movieMapper: MovieMapper
) : (MovieDto) -> MovieDetail {
    override fun invoke(dto: MovieDto): MovieDetail {
        return MovieDetail(
            movie = movieMapper(dto),
            runtime = dto.runtime.orNullIfMissing(),
            director = dto.director.orNullIfMissing(),
            cast = dto.actors.orNullIfMissing(),
            plot = dto.plot.orNullIfMissing()
        )
    }
}
