package ir.masoudkarimi.movies

private const val NOT_AVAILABLE = "N/A"

/** The API marks unknown values as blank or "N/A". */
internal fun String?.orNullIfMissing(): String? =
    this?.trim()?.takeUnless { it.isEmpty() || it == NOT_AVAILABLE }
