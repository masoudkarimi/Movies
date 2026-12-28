package ir.masoudkarimi.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MoviesResponse(
    @SerialName("data")
    val data: List<MovieDto>
)

@Serializable
data class MovieDto(
    @SerialName("id")
    val id: Int,
    @SerialName("title")
    val title: String,
    @SerialName("poster")
    val posterUrl: String,
    @SerialName("images")
    val images: List<String> = emptyList(),
    @SerialName("year")
    val year: String? = null,
    @SerialName("imdb_rating")
    val imdbRating: String? = null,
    @SerialName("genres")
    val genres: List<String> = emptyList(),
    // The fields below are only returned when a single movie is requested
    @SerialName("runtime")
    val runtime: String? = null,
    @SerialName("director")
    val director: String? = null,
    @SerialName("actors")
    val actors: String? = null,
    @SerialName("plot")
    val plot: String? = null
)