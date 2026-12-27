package ir.masoudkarimi.movies.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.ButtonColors
import androidx.tv.material3.ButtonDefaults
import ir.masoudkarimi.designsystem.theme.LightTable

@Composable
fun tvButtonColors(): ButtonColors {
    val colors = LightTable.colors
    return ButtonDefaults.colors(
        containerColor = colors.film,
        contentColor = colors.onFilm,
        focusedContainerColor = colors.mark,
        focusedContentColor = colors.onMark,
        pressedContainerColor = colors.mark,
        pressedContentColor = colors.onMark,
    )
}
