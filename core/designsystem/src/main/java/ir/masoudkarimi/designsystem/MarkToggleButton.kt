package ir.masoudkarimi.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.theme.LightTable

/** Marks a frame with the grease pencil, or wipes the mark off. */
@Composable
fun MarkToggleButton(
    marked: Boolean,
    onMarkedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val colors = LightTable.colors
    OutlinedIconToggleButton(
        checked = marked,
        onCheckedChange = onMarkedChange,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        colors = IconToggleButtonColors(
            containerColor = Color.Transparent,
            contentColor = colors.ink,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = colors.inkMuted,
            checkedContainerColor = colors.mark,
            checkedContentColor = colors.onMark
        ),
        border = BorderStroke(2.dp, if (marked) colors.mark else colors.ink)
    ) {
        Icon(
            imageVector = if (marked) Icons.Filled.Check else Icons.Filled.Add,
            contentDescription = contentDescription
        )
    }
}
