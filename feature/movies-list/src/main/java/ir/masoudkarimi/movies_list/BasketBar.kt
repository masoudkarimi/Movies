package ir.masoudkarimi.movies_list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.film.FilmStill
import ir.masoudkarimi.designsystem.film.film
import ir.masoudkarimi.designsystem.theme.LightTable

internal val BasketBarHeight = 100.dp
private const val MAX_FRAMES = 3

/** The latest films in the basket on a strip of their own. Hidden while the basket is empty. */
@Composable
internal fun BasketBar(
    basketSize: Int,
    posterUrls: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        modifier = modifier,
        visible = basketSize > 0,
        enter = slideInVertically { it },
        exit = slideOutVertically { it }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightTable.colors.film)
                .clickable(role = Role.Button, onClickLabel = "Open basket", onClick = onClick)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BasketBarHeight)
                    .film(Orientation.Horizontal)
                    .padding(end = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    posterUrls.takeLast(MAX_FRAMES).forEach { url ->
                        FilmStill(
                            url = url,
                            contentDescription = null,
                            modifier = Modifier.size(width = 80.dp, height = 56.dp)
                        )
                    }
                }
                BasketCount(basketSize)
            }
        }
    }
}

@Composable
private fun BasketCount(basketSize: Int) {
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = "Basket, $basketSize" },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Basket",
            style = LightTable.typography.action,
            color = LightTable.colors.onFilm
        )
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 32.dp, minHeight = 32.dp)
                .background(LightTable.colors.mark, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$basketSize",
                style = LightTable.typography.action,
                color = LightTable.colors.onMark
            )
        }
    }
}
