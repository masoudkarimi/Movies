package ir.masoudkarimi.movie_detail

import ir.masoudkarimi.model.MovieDetail

fun MovieDetail.facts(): List<String> = listOfNotNull(
    movie.rating?.let { "$it IMDb" },
    movie.year,
    runtime,
    movie.genres.joinToString().ifEmpty { null }
)

/** The plot followed by who made the film. Null when nothing is known. */
fun MovieDetail.description(): String? = listOfNotNull(
    plot,
    director?.let { "Directed by $it." },
    cast?.let { "With $it." }
).joinToString(separator = " ").ifEmpty { null }
