package ir.masoudkarimi.designsystem.film

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.theme.LightTable

private const val DRAW_DURATION_MILLIS = 500

/** The hand-drawn shapes of [GreasePencilMark], each with the size it was drawn at. */
enum class MarkShape(internal val pathData: String, internal val viewport: Size) {
    Frame(
        pathData = "M40 24C92 4 190 5 209 48C225 92 200 146 122 151C52 156 9 134 10 86" +
            "C11 40 54 11 134 12C166 13 190 18 202 30",
        viewport = Size(224f, 160f)
    ),
    Loupe(
        pathData = "M70 62C130 4 262 2 326 84C388 176 336 330 208 358C98 376 6 296 12 180" +
            "C18 78 104 10 206 14C258 16 296 38 318 60",
        viewport = Size(372f, 372f)
    )
}

/**
 * A grease pencil circle that is drawn when [marked] becomes true and wiped off when it becomes
 * false. It is decorative: the control that marks a film announces the state.
 */
@Composable
fun GreasePencilMark(
    marked: Boolean,
    modifier: Modifier = Modifier,
    shape: MarkShape = MarkShape.Frame,
    strokeWidth: Dp = 5.5.dp,
    color: Color = LightTable.colors.mark
) {
    val progress by animateFloatAsState(
        targetValue = if (marked) 1f else 0f,
        animationSpec = if (marked) tween(DRAW_DURATION_MILLIS, easing = FastOutSlowInEasing) else snap(),
        label = "greasePencil"
    )

    Spacer(
        modifier = modifier.drawWithCache {
            val path = PathParser().parsePathString(shape.pathData).toPath().apply {
                transform(
                    Matrix().apply {
                        scale(size.width / shape.viewport.width, size.height / shape.viewport.height)
                    }
                )
            }
            val measure = PathMeasure().apply { setPath(path, forceClosed = false) }
            val drawn = Path()
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)

            onDrawBehind {
                if (progress > 0f) {
                    drawn.reset()
                    measure.getSegment(0f, measure.length * progress, drawn)
                    drawPath(drawn, color, style = stroke)
                }
            }
        }
    )
}
