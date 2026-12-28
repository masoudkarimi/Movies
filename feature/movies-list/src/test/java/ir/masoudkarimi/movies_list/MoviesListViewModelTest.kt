package ir.masoudkarimi.movies_list

import android.util.Log
import app.cash.turbine.test
import arrow.core.Either
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.SpyK
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import ir.masoudkarimi.basket.AddItemToBasketUseCase
import ir.masoudkarimi.basket.ObserveBasketContentUseCase
import ir.masoudkarimi.basket.RemoveFromBasketUseCase
import ir.masoudkarimi.feature_flag.FeatureFlagRepository
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.movies.GetMoviesListUseCase
import ir.masoudkarimi.movies.MoviesError
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoviesListViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: MoviesListViewModel
    private val getMoviesListUseCase = mockk<GetMoviesListUseCase>()

    private val basketRepository = FakeBasketRepository()
    @SpyK
    var addItemToBasketUseCase = AddItemToBasketUseCase(basketRepository)
    @SpyK
    var removeFromBasketUseCase = mockk<RemoveFromBasketUseCase>()
    @SpyK
    var observeBasketContentUseCase = ObserveBasketContentUseCase(basketRepository)
    private val featureFlagRepository = mockk<FeatureFlagRepository>()


    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 1
        coEvery { featureFlagRepository.isEnabled(any()) } returns flowOf(true)
    }

    private fun createMoviesListViewModel() = MoviesListViewModel(
        moviesList = getMoviesListUseCase,
        addToBasket = addItemToBasketUseCase,
        removeFromBasket = removeFromBasketUseCase,
        observeBasketContent = observeBasketContentUseCase,
        featureFlagRepository = featureFlagRepository
    )

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkStatic(Log::class)
    }

    @Test
    fun `loadMovies should update uiState with movies`() = runTest {
        // Mock the use case to return a successful result
        val mockMovies = listOf(Movie(1, "Movie 1", ""), Movie(2, "Movie 2", ""))

        coEvery { getMoviesListUseCase() } returns Either.Right(mockMovies)
        viewModel = createMoviesListViewModel()
        viewModel.uiState.test {
            // Skip initial state
            awaitItem()

            // Check final state with loaded movies
            val state = awaitItem()
            println(state)
            assertThat(state.isLoading).isFalse()
            assertThat(state.movies).hasSize(2)
            assertThat(state.movies[0].movie.title).isEqualTo("Movie 1")
            assertThat(state.movies[1].movie.title).isEqualTo("Movie 2")

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadMovies should emit error on failure`() = runTest {
        // Arrange
        coEvery { getMoviesListUseCase() } returns Either.Left(MoviesError())
        viewModel = createMoviesListViewModel()
        // Act
        viewModel.uiState.test {
            // Skip initial state
            awaitItem()

            val errorState = awaitItem()
            assertThat(errorState.isLoading).isFalse()
            assertThat(errorState.error).isNotNull()
            assertThat(errorState.movies).isEmpty()

            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `addMovieToBasket should update basket size correctly`() = runTest {
        basketRepository.clear()
        val mockMovies = listOf(Movie(1, "Movie 1", ""), Movie(2, "Movie 2", ""))
        coEvery { getMoviesListUseCase() } returns Either.Right(mockMovies)

        // Mock add movie to basket
        val mockMovie = Movie(1, "Movie 1", "")
        viewModel = createMoviesListViewModel()

        // Start observing the UI state
        viewModel.uiState.test {
            // Check initial basket size (should be 0)
            assertThat(awaitItem().basketSize).isEqualTo(0)

            viewModel.addMovieToBasket(mockMovie)

            val updatedState = awaitItem()
            assertThat(updatedState.basketSize).isEqualTo(1)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should keep the same movies when the screen comes back after a while`() = runTest {
        val mockMovies = listOf(Movie(1, "Movie 1", ""), Movie(2, "Movie 2", ""))
        coEvery { getMoviesListUseCase() } returns Either.Right(mockMovies)
        viewModel = createMoviesListViewModel()

        viewModel.uiState.test {
            testScheduler.advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }
        testScheduler.advanceTimeBy(6_000)

        viewModel.uiState.test {
            testScheduler.advanceUntilIdle()
            assertThat(expectMostRecentItem().movies.map { it.movie }).isEqualTo(mockMovies)
        }
        coVerify(exactly = 1) { getMoviesListUseCase() }
    }

    @Test
    fun `should not start a second load when the screen comes back during the first one`() = runTest {
        val mockMovies = listOf(Movie(1, "Movie 1", ""))
        val response = CompletableDeferred<Either<MoviesError, List<Movie>>>()
        coEvery { getMoviesListUseCase() } coAnswers { response.await() }
        viewModel = createMoviesListViewModel()

        viewModel.uiState.test {
            testScheduler.advanceUntilIdle()
            cancelAndIgnoreRemainingEvents()
        }
        testScheduler.advanceTimeBy(6_000)

        viewModel.uiState.test {
            testScheduler.advanceUntilIdle()
            response.complete(Either.Right(mockMovies))
            testScheduler.advanceUntilIdle()
            assertThat(expectMostRecentItem().movies.map { it.movie }).isEqualTo(mockMovies)
        }
        coVerify(exactly = 1) { getMoviesListUseCase() }
    }

    @Test
    fun `should be loading before the first response`() {
        assertThat(createMoviesListViewModel().uiState.value.isLoading).isTrue()
    }

    @Test
    fun `should mark a movie that was added to the basket with different data`() = runTest {
        val movie = Movie(1, "Movie 1", "")
        coEvery { getMoviesListUseCase() } returns Either.Right(listOf(movie))
        basketRepository.add(movie.copy(posterUrl = "still", year = "1994"))
        viewModel = createMoviesListViewModel()

        viewModel.uiState.test {
            testScheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            assertThat(state.movies.single().isAddedToBasket).isTrue()
            assertThat(state.basketPosterUrls).containsExactly("still")
        }
    }

    @Test
    fun `should mark a movie in the basket when the add button is disabled`() = runTest {
        val movie = Movie(1, "Movie 1", "")
        coEvery { getMoviesListUseCase() } returns Either.Right(listOf(movie))
        every { featureFlagRepository.isEnabled(any()) } returns flowOf(false)
        basketRepository.add(movie)
        viewModel = createMoviesListViewModel()

        viewModel.uiState.test {
            testScheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            assertThat(state.isBasketEnabled).isFalse()
            assertThat(state.movies.single().isAddedToBasket).isTrue()
        }
    }
}
