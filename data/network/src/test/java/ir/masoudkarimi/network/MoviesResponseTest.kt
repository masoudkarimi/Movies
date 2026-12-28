package ir.masoudkarimi.network

import com.google.common.truth.Truth.assertThat
import ir.masoudkarimi.network.model.MovieDto
import org.junit.Test

class MoviesResponseTest {
    private val json = NetworkModule.providesJson()

    @Test
    fun `reads a movie without images and genres`() {
        val movie = json.decodeFromString<MovieDto>("""{"id":1,"title":"Title","poster":"poster"}""")

        assertThat(movie.images).isEmpty()
        assertThat(movie.genres).isEmpty()
    }

    @Test
    fun `reads a movie with null images and genres`() {
        val movie = json.decodeFromString<MovieDto>(
            """{"id":1,"title":"Title","poster":"poster","images":null,"genres":null}"""
        )

        assertThat(movie.images).isEmpty()
        assertThat(movie.genres).isEmpty()
    }
}
