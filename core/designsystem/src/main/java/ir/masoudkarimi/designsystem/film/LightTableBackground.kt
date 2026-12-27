package ir.masoudkarimi.designsystem.film

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import ir.masoudkarimi.designsystem.theme.LightTable

/** The lit surface behind every screen. */
@Composable
fun Modifier.lightTable(): Modifier {
    val colors = LightTable.colors
    return drawBehind {
        drawRect(
            Brush.radialGradient(
                colors = listOf(colors.glow, colors.table),
                center = Offset(size.width * 0.8f, size.height * 0.18f),
                radius = size.maxDimension * 0.6f
            )
        )
    }
}
