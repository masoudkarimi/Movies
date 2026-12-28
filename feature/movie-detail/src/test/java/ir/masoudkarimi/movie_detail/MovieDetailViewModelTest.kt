package ir.masoudkarimi.movie_detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import arrow.core.Either
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import ir.masoudkarimi.basket.AddItemToBasketUseCase
import ir.masoudkarimi.basket.BasketRepository
import ir.masoudkarimi.basket.ObserveItemInBasketUseCase
import ir.masoudkarimi.basket.RemoveFromBasketUseCase
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.model.MovieDetail
import ir.masoudkarimi.movies.AdjacentMovies
import ir.masoudkarimi.movies.GetAdjacentMoviesUseCase
import ir.masoudkarimi.movies.GetMovieDetailUseCase
import ir.masoudkarimi.movies.GetMoviesListUseCase
import ir.masoudkarimi.movies.MoviesError
import ir.masoudkarimi.movies.MoviesRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

class MovieDetailViewModelTest {
    private val movie = Movie(2, "Movie", "")
    private val nextMovie = Movie(3, "Next", "")
    private val detail = MovieDetail(movie, runtime = "175 min")

    private val isInBasket = MutableStateFlow(false)
    private val basketRepository = mockk<BasketRepository> {
        every { observeProduct(movie) } returns isInBasket
    }
    private val moviesRepository = mockk<MoviesRepository> {
        coEvery { getMovieDetails(2) } returns Either.Right(detail)
        coEvery { getMovies(any()) } returns Either.Right(listOf(movie, nextMovie))
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `shows the movie, its neighbours and whether it is in the basket`() = runTest {
        createViewModel().uiState.test {
            val state = expectMostRecentItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.detail).isEqualTo(detail)
            assertThat(state.adjacentMovies)
                .isEqualTo(AdjacentMovies(previous = null, next = nextMovie, position = 1, total = 2))
            assertThat(state.isAddedToBasket).isFalse()

            isInBasket.value = true
            assertThat(awaitItem().isAddedToBasket).isTrue()
        }
    }

    @Test
    fun `still shows the movie when its neighbours can not be loaded`() = runTest {
        coEvery { moviesRepository.getMovies(any()) } returns Either.Left(MoviesError())

        createViewModel().uiState.test {
            val state = expectMostRecentItem()
            assertThat(state.detail).isEqualTo(detail)
            assertThat(state.adjacentMovies).isNull()
            assertThat(state.error).isNull()
        }
    }

    @Test
    fun `shows an error, and the movie after a successful retry`() = runTest {
        coEvery { moviesRepository.getMovieDetails(2) } returns Either.Left(MoviesError())
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertThat(expectMostRecentItem().error).isNotNull()

            coEvery { moviesRepository.getMovieDetails(2) } returns Either.Right(detail)
            viewModel.retryClicked()

            val state = expectMostRecentItem()
            assertThat(state.error).isNull()
            assertThat(state.detail).isEqualTo(detail)
        }
    }

    @Test
    fun `does not load the movie again when the screen comes back`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test { cancelAndIgnoreRemainingEvents() }
        testScheduler.advanceTimeBy(6_000)
        viewModel.uiState.test { cancelAndIgnoreRemainingEvents() }

        coVerify(exactly = 1) { moviesRepository.getMovieDetails(2) }
    }

    @Test
    fun `does not start a second load when the screen comes back during the first one`() = runTest {
        val response = CompletableDeferred<Either<MoviesError, MovieDetail>>()
        val listResponse = CompletableDeferred<Either<MoviesError, List<Movie>>>()
        coEvery { moviesRepository.getMovieDetails(2) } coAnswers { response.await() }
        coEvery { moviesRepository.getMovies(any()) } coAnswers { listResponse.await() }
        val viewModel = createViewModel()

        viewModel.uiState.test { cancelAndIgnoreRemainingEvents() }
        testScheduler.advanceTimeBy(6_000)
        viewModel.uiState.test {
            response.complete(Either.Right(detail))
            listResponse.complete(Either.Right(listOf(movie, nextMovie)))
            assertThat(expectMostRecentItem().detail).isEqualTo(detail)
        }

        coVerify(exactly = 1) { moviesRepository.getMovieDetails(2) }
        coVerify(exactly = 1) { moviesRepository.getMovies(any()) }
        verify(exactly = 1) { basketRepository.observeProduct(movie) }
    }

    @Test
    fun `is loading before the first response`() {
        assertThat(createViewModel().uiState.value.isLoading).isTrue()
    }

    private fun createViewModel() = MovieDetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf("movieId" to "2")),
        getMovieDetail = GetMovieDetailUseCase(moviesRepository),
        getAdjacentMovies = GetAdjacentMoviesUseCase(GetMoviesListUseCase(moviesRepository)),
        addToBasket = AddItemToBasketUseCase(basketRepository),
        removeFromBasket = RemoveFromBasketUseCase(basketRepository),
        observeItemInBasket = ObserveItemInBasketUseCase(basketRepository)
    )
}
