package ir.masoudkarimi.basket_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.masoudkarimi.designsystem.PrimaryButton
import ir.masoudkarimi.designsystem.film.FilmStill
import ir.masoudkarimi.designsystem.film.GreasePencilMark
import ir.masoudkarimi.designsystem.film.Perforation
import ir.masoudkarimi.designsystem.film.film
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.model.Movie

private val StripPerforation = Perforation(along = 13.dp, across = 11.dp, pitch = 22.dp, inset = 7.dp)
private val StripMaxWidth = 480.dp
private const val FRAME_RATIO = 298f / 152f

/** A piece of the basket's strip. When [isSpliced], it is taped to the piece above it. */
@Composable
internal fun BasketFrame(
    movie: Movie,
    isSpliced: Boolean,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .widthIn(max = StripMaxWidth)
            .fillMaxWidth()
            .film(Orientation.Vertical, StripPerforation)
    ) {
        Column(modifier = Modifier.padding(horizontal = 26.dp, vertical = 18.dp)) {
            FilmStill(
                url = movie.posterUrl,
                contentDescription = "Open ${movie.title}",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(FRAME_RATIO)
                    .clickable(onClick = onClick)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = movie.title,
                    style = LightTable.typography.frameTitle,
                    color = LightTable.colors.onFilm
                )
                TextButton(
                    modifier = Modifier.semantics {
                        contentDescription = "Remove ${movie.title} from basket"
                    },
                    contentPadding = PaddingValues(0.dp),
                    onClick = onRemoveClick
                ) {
                    Text(
                        text = "Remove",
                        style = LightTable.typography.fact,
                        color = LightTable.colors.onFilm,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }
        if (isSpliced) {
            SplicingTape(Modifier.align(Alignment.TopCenter))
        }
    }
}

/** Lies over the joint of two pieces, and sticks out on both sides. */
@Composable
private fun SplicingTape(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .offset(y = (-12).dp)
            .layout { measurable, constraints ->
                val overhang = 9.dp.roundToPx()
                val width = constraints.maxWidth + overhang * 2
                val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                layout(constraints.maxWidth, placeable.height) { placeable.place(-overhang, 0) }
            }
            .height(24.dp)
            .fillMaxWidth()
            .rotate(-1.6f)
            .background(LightTable.colors.tape)
    )
}

@Composable
internal fun EmptyBasket(
    onBrowseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .widthIn(max = StripMaxWidth)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .film(Orientation.Vertical, StripPerforation)
                .padding(horizontal = 26.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BlankFrame {
                Text(
                    text = "Circle a film\nto keep it here",
                    style = LightTable.typography.frameTitle,
                    fontSize = 34.sp,
                    color = LightTable.colors.ink,
                    textAlign = TextAlign.Center
                )
                GreasePencilMark(marked = true, modifier = Modifier.matchParentSize())
            }
            BlankFrame()
        }
        PrimaryButton(modifier = Modifier.fillMaxWidth(), onClick = onBrowseClick) {
            Text(text = "Browse movies")
        }
    }
}

@Composable
private fun BlankFrame(content: @Composable BoxScope.() -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(FRAME_RATIO)
            .background(LightTable.colors.glow, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center,
        content = content
    )
}
