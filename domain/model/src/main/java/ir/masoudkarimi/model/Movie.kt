package ir.masoudkarimi.model

data class Movie(
    override val id: Int,
    override val title: String,
    val posterUrl: String,
    val year: String? = null,
    val rating: String? = null,
    val genres: List<String> = emptyList()
) : Product
