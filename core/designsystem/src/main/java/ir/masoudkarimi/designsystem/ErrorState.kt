package ir.masoudkarimi.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.film.SnappedStrip
import ir.masoudkarimi.designsystem.film.lightTable
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.designsystem.theme.LightTableTheme

/** A full screen error: the film snapped. */
@Composable
fun ErrorState(
    error: String,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        SnappedStrip(Modifier.matchParentSize())
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 320.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Text(
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                text = error,
                style = LightTable.typography.filmTitle,
                color = LightTable.colors.ink,
                textAlign = TextAlign.Center
            )
            PrimaryButton(onClick = onRetryClick) {
                Text(text = "Try again")
            }
        }
    }
}

@Preview
@Composable
private fun ErrorStatePreview() {
    LightTableTheme {
        ErrorState(
            modifier = Modifier.lightTable(),
            error = "Failed to load movies",
            onRetryClick = {}
        )
    }
}
