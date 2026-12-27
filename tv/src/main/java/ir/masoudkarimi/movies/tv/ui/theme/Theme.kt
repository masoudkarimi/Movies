package ir.masoudkarimi.movies.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import ir.masoudkarimi.designsystem.theme.LightTableDarkColors
import ir.masoudkarimi.designsystem.theme.LightTableTypography
import ir.masoudkarimi.designsystem.theme.ProvideLightTable

private val TvColorScheme = with(LightTableDarkColors) {
    darkColorScheme(
        primary = mark,
        onPrimary = onMark,
        background = table,
        onBackground = ink,
        surface = table,
        onSurface = ink,
        surfaceVariant = film,
        onSurfaceVariant = inkMuted,
        border = ink,
    )
}

// Sized to be read from across the room
private val TvTypography = with(LightTableTypography()) {
    copy(
        screenTitle = screenTitle.copy(fontSize = 44.sp),
        filmTitle = filmTitle.copy(fontSize = 64.sp),
        fact = fact.copy(fontSize = 16.sp),
        body = body.copy(fontSize = 18.sp),
        action = action.copy(fontSize = 16.sp)
    )
}

/** The light table with the room lights off. A TV is always dark, a lit table would be glaring. */
@Composable
fun TvMoviesTheme(
    content: @Composable () -> Unit,
) {
    ProvideLightTable(
        colors = LightTableDarkColors,
        typography = TvTypography
    ) {
        MaterialTheme(
            colorScheme = TvColorScheme,
            content = content,
        )
    }
}
