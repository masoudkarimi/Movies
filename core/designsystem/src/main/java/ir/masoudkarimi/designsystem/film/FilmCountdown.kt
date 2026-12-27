package ir.masoudkarimi.designsystem.film

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.theme.LightTable

private const val COUNT_FROM = 3
private const val COUNT_DURATION_MILLIS = 1_000

/** The loading state: the countdown on the leader of a film reel. Fills the space it is given. */
@Composable
fun FilmCountdown(
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = LightTable.colors
    val transition = rememberInfiniteTransition(label = "countdown")
    val elapsed by transition.animateFloat(
        initialValue = 0f,
        targetValue = COUNT_FROM.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(COUNT_FROM * COUNT_DURATION_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "elapsed"
    )
    val number by remember {
        derivedStateOf { (COUNT_FROM - elapsed.toInt()).coerceIn(1, COUNT_FROM) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .film(
                orientation = Orientation.Vertical,
                perforation = Perforation(along = 22.dp, across = 18.dp, pitch = 38.dp, inset = 9.dp)
            )
            .clearAndSetSemantics {
                contentDescription = label
                liveRegion = LiveRegionMode.Polite
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 38.dp, vertical = 24.dp)
                .widthIn(max = 480.dp)
                .aspectRatio(ratio = 0.62f, matchHeightConstraintsFirst = false),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.matchParentSize()) {
                drawRoundRect(colors.glow, cornerRadius = CornerRadius(8.dp.toPx()))

                val line = 2.dp.toPx()
                val radius = size.minDimension * 0.44f
                drawLine(colors.ink, Offset(0f, center.y), Offset(size.width, center.y), line)
                drawLine(colors.ink, Offset(center.x, 0f), Offset(center.x, size.height * 0.84f), line)
                drawCircle(colors.ink, radius, style = Stroke(line))
                drawCircle(colors.ink, radius * 0.88f, style = Stroke(line))
                rotate(degrees = elapsed * 360f) {
                    drawLine(
                        color = colors.mark,
                        start = center,
                        end = Offset(center.x, center.y - radius),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            Text(
                text = "$number",
                style = LightTable.typography.action.copy(
                    fontWeight = FontWeight.Black,
                    // Part of the drawing, so it doesn't follow the font size setting
                    fontSize = with(LocalDensity.current) { 180.dp.toSp() }
                ),
                color = colors.ink
            )
            Text(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp),
                text = label,
                style = LightTable.typography.fact,
                color = colors.ink
            )
        }
    }
}
