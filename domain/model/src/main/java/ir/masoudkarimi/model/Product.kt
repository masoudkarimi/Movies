package ir.masoudkarimi.model

/**
 * Represents a general product that can be added to the basket.
 * This interface is designed to provide a common structure for various types of products
 * (e.g., movies, books, etc.), making it easier to manage them uniformly in the basket.
 */

interface Product {
    val id: Int
    val title: String
}

/**
 * Two products are the same when they are of the same type and share an id, even if the rest of
 * their data differs (e.g. a movie loaded from the list and the same movie loaded on its own).
 */
fun Product.isSameProductAs(other: Product): Boolean =
    this::class == other::class && id == other.id
