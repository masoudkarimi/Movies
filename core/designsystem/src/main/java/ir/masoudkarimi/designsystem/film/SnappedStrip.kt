package ir.masoudkarimi.designsystem.film

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.designsystem.theme.LightTableColors

// Depth of the tear, as a fraction of its height, at evenly spaced points across the strip
private val UpperTear = listOf(0.1f, 0.6f, 0f, 0.7f, 0.2f, 1f, 0.3f)
private val LowerTear = listOf(0.8f, 0.1f, 0.9f, 0.2f, 1f, 0f, 0.7f)

/** A strip that snapped in two, coming in from the top and the bottom of the space it is given. */
@Composable
fun SnappedStrip(modifier: Modifier = Modifier) {
    val colors = LightTable.colors
    Canvas(modifier) {
        val width = 240.dp.toPx()
        val length = size.height * 0.34f
        val overshoot = 60.dp.toPx()

        rotate(degrees = 5f, pivot = Offset(center.x, 0f)) {
            drawPiece(
                colors = colors,
                topLeft = Offset(center.x - width / 2, -overshoot),
                pieceSize = Size(width, length + overshoot),
                tear = UpperTear,
                tornAtBottom = true
            )
        }
        rotate(degrees = -7f, pivot = Offset(center.x, size.height)) {
            drawPiece(
                colors = colors,
                topLeft = Offset(center.x - width / 2, size.height - length),
                pieceSize = Size(width, length + overshoot),
                tear = LowerTear,
                tornAtBottom = false
            )
        }
    }
}

private fun DrawScope.drawPiece(
    colors: LightTableColors,
    topLeft: Offset,
    pieceSize: Size,
    tear: List<Float>,
    tornAtBottom: Boolean
) {
    val tearHeight = 32.dp.toPx()
    inset(
        left = topLeft.x,
        top = topLeft.y,
        right = size.width - topLeft.x - pieceSize.width,
        bottom = size.height - topLeft.y - pieceSize.height
    ) {
        val outline = Path().apply {
            val tornEdge = tear.mapIndexed { index, depth ->
                val x = size.width * index / tear.lastIndex
                val y = if (tornAtBottom) size.height - depth * tearHeight else depth * tearHeight
                Offset(x, y)
            }
            val straightEdge = if (tornAtBottom) 0f else size.height
            moveTo(0f, straightEdge)
            tornEdge.forEach { lineTo(it.x, it.y) }
            lineTo(size.width, straightEdge)
            close()
        }
        clipPath(outline) {
            drawFilm(Orientation.Vertical, Perforation(), colors.film, colors.table)

            val frame = Size(196.dp.toPx(), 131.dp.toPx())
            val step = frame.height + 20.dp.toPx()
            val gapToTear = tearHeight + 14.dp.toPx()
            val left = (size.width - frame.width) / 2
            var offset = gapToTear
            while (offset < size.height) {
                val top = if (tornAtBottom) size.height - offset - frame.height else offset
                drawRoundRect(colors.glow, Offset(left, top), frame, CornerRadius(4.dp.toPx()))
                offset += step
            }
        }
    }
}
