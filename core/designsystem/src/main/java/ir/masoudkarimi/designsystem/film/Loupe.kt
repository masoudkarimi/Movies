package ir.masoudkarimi.designsystem.film

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A round magnifier. [content] is what is seen through it, usually an image that fills it. */
@Composable
fun Loupe(
    modifier: Modifier = Modifier,
    rimColor: Color = Color(0xFF08090A),
    rimWidth: Dp = 11.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(elevation = 24.dp, shape = CircleShape)
            .background(rimColor, CircleShape)
            .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            .padding(rimWidth)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color.Black)
                .drawWithContent {
                    drawContent()
                    drawCircle(
                        Brush.radialGradient(
                            0.82f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.55f)
                        )
                    )
                },
            content = content
        )
    }
}
