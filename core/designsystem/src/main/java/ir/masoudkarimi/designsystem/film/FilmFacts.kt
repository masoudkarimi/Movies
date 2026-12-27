package ir.masoudkarimi.designsystem.film

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.theme.LightTable

/** Short facts next to each other, wrapping when they don't fit. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilmFacts(
    facts: List<String>,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        facts.forEach { fact ->
            Text(
                text = fact,
                style = LightTable.typography.fact,
                color = LightTable.colors.ink
            )
        }
    }
}
