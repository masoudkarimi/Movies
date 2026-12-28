package ir.masoudkarimi.designsystem.film

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.theme.LightTable
import kotlin.math.roundToInt

/** Size and spacing of the perforations along both edges of a strip. */
data class Perforation(
    val along: Dp = 12.dp,
    val across: Dp = 10.dp,
    val pitch: Dp = 19.dp,
    val inset: Dp = 6.dp
)

/**
 * Draws a piece of film running in [orientation] behind the content.
 *
 * The perforations are spread evenly over the length, so pieces placed one after the other, such
 * as the items of a lazy list, read as one continuous strip.
 */
@Composable
fun Modifier.film(
    orientation: Orientation,
    perforation: Perforation = Perforation(),
    filmColor: Color = LightTable.colors.film,
    perforationColor: Color = LightTable.colors.table
): Modifier = drawBehind {
    drawFilm(orientation, perforation, filmColor, perforationColor)
}

internal fun DrawScope.drawFilm(
    orientation: Orientation,
    perforation: Perforation,
    filmColor: Color,
    perforationColor: Color
) {
    drawRect(filmColor)

    val isVertical = orientation == Orientation.Vertical
    val length = if (isVertical) size.height else size.width
    val breadth = if (isVertical) size.width else size.height
    val along = perforation.along.toPx()
    val across = perforation.across.toPx()
    val inset = perforation.inset.toPx()
    val count = (length / perforation.pitch.toPx()).roundToInt().coerceAtLeast(1)
    val pitch = length / count
    val holeSize = if (isVertical) Size(across, along) else Size(along, across)
    val radius = CornerRadius(across / 4)

    repeat(count) { index ->
        val start = index * pitch + (pitch - along) / 2
        listOf(inset, breadth - inset - across).forEach { edge ->
            drawRoundRect(
                color = perforationColor,
                topLeft = if (isVertical) Offset(edge, start) else Offset(start, edge),
                size = holeSize,
                cornerRadius = radius
            )
        }
    }
}
