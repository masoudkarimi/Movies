package ir.masoudkarimi.movies

import arrow.core.Either
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import ir.masoudkarimi.model.Movie
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetAdjacentMoviesUseCaseTest {
    private val repository = mockk<MoviesRepository>()
    private val getAdjacentMovies = GetAdjacentMoviesUseCase(GetMoviesListUseCase(repository))

    private val first = Movie(10, "First", "")
    private val second = Movie(20, "Second", "")
    private val third = Movie(30, "Third", "")

    @Test
    fun `returns both neighbours for a movie in the middle`() = runTest {
        givenMovies(first, second, third)

        assertThat(getAdjacentMovies(20).getOrNull())
            .isEqualTo(AdjacentMovies(previous = first, next = third, position = 2, total = 3))
    }

    @Test
    fun `has no previous movie at the start and no next movie at the end`() = runTest {
        givenMovies(first, second)

        assertThat(getAdjacentMovies(10).getOrNull())
            .isEqualTo(AdjacentMovies(previous = null, next = second, position = 1, total = 2))
        assertThat(getAdjacentMovies(20).getOrNull())
            .isEqualTo(AdjacentMovies(previous = first, next = null, position = 2, total = 2))
    }

    @Test
    fun `fails when the movie is not in the list`() = runTest {
        givenMovies(first)

        assertThat(getAdjacentMovies(99).isLeft()).isTrue()
    }

    @Test
    fun `fails when the list can not be loaded`() = runTest {
        coEvery { repository.getMovies(any()) } returns Either.Left(MoviesError())

        assertThat(getAdjacentMovies(10).isLeft()).isTrue()
    }

    private fun givenMovies(vararg movies: Movie) {
        coEvery { repository.getMovies(any()) } returns Either.Right(movies.toList())
    }
}
