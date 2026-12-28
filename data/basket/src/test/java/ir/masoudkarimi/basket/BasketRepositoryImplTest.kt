package ir.masoudkarimi.basket

import com.google.common.truth.Truth.assertThat
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.model.Product
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class BasketRepositoryImplTest {
    private val repository = BasketRepositoryImpl()

    private val fromList = Movie(id = 1, title = "Movie", posterUrl = "still")
    private val fromDetail = fromList.copy(posterUrl = "other still", year = "1994")

    @Test
    fun `finds a movie that was added with different data`() = runTest {
        repository.add(fromList)

        assertThat(repository.observeProduct(fromDetail).first()).isTrue()
    }

    @Test
    fun `does not add the same movie twice`() = runTest {
        repository.add(fromList)

        val result = repository.add(fromDetail)

        assertThat(result.leftOrNull()).isEqualTo(BasketError.ItemAlreadyExists)
        assertThat(repository.observeBasketContent().first()).containsExactly(fromList)
    }

    @Test
    fun `removes a movie that was added with different data`() = runTest {
        repository.add(fromList)

        val result = repository.remove(fromDetail)

        assertThat(result.isRight()).isTrue()
        assertThat(repository.observeBasketContent().first()).isEmpty()
    }

    @Test
    fun `fails to remove a movie that is not in the basket`() = runTest {
        assertThat(repository.remove(fromList).leftOrNull()).isEqualTo(BasketError.ItemNotFound)
    }

    @Test
    fun `keeps products of different types apart when they share an id`() = runTest {
        repository.add(fromList)

        assertThat(repository.observeProduct(Book(id = 1, title = "Book")).first()).isFalse()
    }

    private data class Book(override val id: Int, override val title: String) : Product
}
