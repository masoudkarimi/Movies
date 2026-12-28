package ir.masoudkarimi.basket_screen

import app.cash.turbine.test
import arrow.core.Either
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import ir.masoudkarimi.basket.BasketRepository
import ir.masoudkarimi.basket.ObserveBasketContentUseCase
import ir.masoudkarimi.basket.RemoveFromBasketUseCase
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

class BasketViewModelTest {
    private val content = MutableStateFlow(emptyList<Product>())
    private val repository = mockk<BasketRepository> {
        every { observeBasketContent() } returns content
        coEvery { remove(any()) } returns Either.Right(Unit)
    }
    private val movie = Movie(1, "Movie", "")

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `shows the movies in the basket as it changes`() = runTest {
        createViewModel().uiState.test {
            assertThat(expectMostRecentItem()).isEqualTo(BasketUiState(isLoading = false))

            content.value = listOf(movie)
            assertThat(awaitItem().movies).containsExactly(movie)

            content.value = emptyList()
            assertThat(awaitItem().movies).isEmpty()
        }
    }

    @Test
    fun `removes a movie from the basket`() = runTest {
        createViewModel().removeMovieFromBasket(movie)

        coVerify { repository.remove(movie) }
    }

    private fun createViewModel() = BasketViewModel(
        observeBasketContent = ObserveBasketContentUseCase(repository),
        removeFromBasket = RemoveFromBasketUseCase(repository)
    )
}
