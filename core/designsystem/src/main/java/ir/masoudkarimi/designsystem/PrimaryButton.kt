package ir.masoudkarimi.designsystem

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.theme.LightTable

internal val ButtonMinHeight = 60.dp
internal val ButtonPadding = PaddingValues(horizontal = 34.dp, vertical = 12.dp)

@Composable
fun PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = LightTable.colors.mark,
            contentColor = LightTable.colors.onMark
        ),
        contentPadding = ButtonPadding,
        modifier = modifier.heightIn(min = ButtonMinHeight),
    ) {
        ProvideTextStyle(LightTable.typography.action) { content() }
    }
}
