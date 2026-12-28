package ir.masoudkarimi.movies

import com.google.common.truth.Truth.assertThat
import ir.masoudkarimi.network.model.MovieDto
import org.junit.Test

class MovieMapperTest {
    private val movieMapper = MovieMapper()
    private val movieDetailMapper = MovieDetailMapper(movieMapper)

    private val dto = MovieDto(
        id = 1,
        title = "Title",
        posterUrl = "poster",
        images = listOf("still 1", "still 2"),
        year = "1994",
        imdbRating = "9.3",
        genres = listOf("Crime", "Drama"),
        runtime = "142 min",
        director = "Director",
        actors = "Actor 1, Actor 2",
        plot = "Plot"
    )

    @Test
    fun `maps the fields shown in the list`() {
        val movie = movieMapper(dto)

        assertThat(movie.posterUrl).isEqualTo("still 1")
        assertThat(movie.year).isEqualTo("1994")
        assertThat(movie.rating).isEqualTo("9.3")
        assertThat(movie.genres).containsExactly("Crime", "Drama").inOrder()
    }

    @Test
    fun `falls back to the poster when there are no stills`() {
        assertThat(movieMapper(dto.copy(images = emptyList())).posterUrl).isEqualTo("poster")
    }

    @Test
    fun `maps the fields shown in the detail`() {
        val detail = movieDetailMapper(dto)

        assertThat(detail.movie).isEqualTo(movieMapper(dto))
        assertThat(detail.runtime).isEqualTo("142 min")
        assertThat(detail.director).isEqualTo("Director")
        assertThat(detail.cast).isEqualTo("Actor 1, Actor 2")
        assertThat(detail.plot).isEqualTo("Plot")
    }

    @Test
    fun `treats blank and not available values as missing`() {
        val detail = movieDetailMapper(dto.copy(year = "", imdbRating = "N/A", runtime = " ", plot = "N/A"))

        assertThat(detail.movie.year).isNull()
        assertThat(detail.movie.rating).isNull()
        assertThat(detail.runtime).isNull()
        assertThat(detail.plot).isNull()
    }
}
