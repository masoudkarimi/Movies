package ir.masoudkarimi.movies.tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Text
import ir.masoudkarimi.designsystem.film.SnappedStrip
import ir.masoudkarimi.designsystem.theme.LightTable
import ir.masoudkarimi.movies.tv.ui.theme.tvButtonColors

@Composable
fun TvErrorState(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        SnappedStrip(Modifier.matchParentSize())
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = message,
                style = LightTable.typography.filmTitle,
                color = LightTable.colors.ink,
                textAlign = TextAlign.Center
            )
            Button(
                modifier = Modifier.focusRequester(focusRequester),
                onClick = onRetryClick,
                colors = tvButtonColors(),
            ) {
                Text(text = "Try again", style = LightTable.typography.action)
            }
        }
    }
}
