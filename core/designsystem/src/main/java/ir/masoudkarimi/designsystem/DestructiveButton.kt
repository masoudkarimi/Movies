package ir.masoudkarimi.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.masoudkarimi.designsystem.theme.LightTable

@Composable
fun DestructiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = LightTable.colors.ink),
        border = BorderStroke(2.5.dp, LightTable.colors.ink),
        contentPadding = ButtonPadding,
        modifier = modifier.heightIn(min = ButtonMinHeight),
    ) {
        ProvideTextStyle(LightTable.typography.action) { content() }
    }
}
