package ir.masoudkarimi.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalLightTableTypography = staticCompositionLocalOf { LightTableTypography() }

object LightTable {
    val colors: LightTableColors
        @Composable @ReadOnlyComposable
        get() = LocalLightTableColors.current

    val typography: LightTableTypography
        @Composable @ReadOnlyComposable
        get() = LocalLightTableTypography.current
}

/**
 * Provides the Light Table tokens without a Material theme, for apps that bring their own
 * (e.g. Compose for TV).
 */
@Composable
fun ProvideLightTable(
    colors: LightTableColors,
    typography: LightTableTypography = LightTableTypography(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalLightTableColors provides colors,
        LocalLightTableTypography provides typography,
        content = content
    )
}

@Composable
fun LightTableTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) LightTableDarkColors else LightTableLightColors
    ProvideLightTable(colors = colors) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(),
            typography = MaterialTypography,
            content = content
        )
    }
}

private fun LightTableColors.toColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = mark,
        onPrimary = onMark,
        secondary = ink,
        onSecondary = table,
        background = table,
        onBackground = ink,
        surface = table,
        onSurface = ink,
        surfaceContainerLow = glow,
        onSurfaceVariant = inkMuted,
        outline = inkMuted
    )
}

private val MaterialTypography = Typography().run {
    copy(
        titleLarge = titleLarge.copy(fontFamily = Archivo),
        titleMedium = titleMedium.copy(fontFamily = Archivo),
        bodyLarge = bodyLarge.copy(fontFamily = Archivo),
        bodyMedium = bodyMedium.copy(fontFamily = Archivo),
        labelLarge = labelLarge.copy(fontFamily = Archivo)
    )
}
