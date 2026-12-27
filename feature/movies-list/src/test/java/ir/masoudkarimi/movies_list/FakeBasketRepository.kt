package ir.masoudkarimi.movies_list

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import ir.masoudkarimi.basket.BasketError
import ir.masoudkarimi.basket.BasketRepository
import ir.masoudkarimi.model.Product
import ir.masoudkarimi.model.isSameProductAs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeBasketRepository : BasketRepository {
    private val products = MutableStateFlow(emptyList<Product>())
    private val basketSize = products.map { it.size }

    override suspend fun add(product: Product): Either<BasketError, Unit> = either {
        ensure(!products.value.has(product)) { BasketError.ItemAlreadyExists }
        products.update {
            it + product
        }
    }

    override suspend fun remove(product: Product) = either {
        ensure(products.value.has(product)) { BasketError.ItemNotFound }
        products.update {
            it.filterNot(product::isSameProductAs)
        }
    }

    override fun observeProduct(product: Product): Flow<Boolean> {
        return products
            .map { it.has(product) }
    }

    override fun observeBasketContent(): Flow<List<Product>> {
        return products
    }

    override fun getBasketSize(): Flow<Int> {
        return basketSize
    }

    fun clear() {
        products.update { emptyList() }
    }

    private fun List<Product>.has(product: Product) = any(product::isSameProductAs)
}
