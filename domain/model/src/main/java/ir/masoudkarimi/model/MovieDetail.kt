package ir.masoudkarimi.model

/**
 * A [Movie] together with the facts that are only available when a single movie is requested.
 */
data class MovieDetail(
    val movie: Movie,
    val runtime: String? = null,
    val director: String? = null,
    val cast: String? = null,
    val plot: String? = null
)
