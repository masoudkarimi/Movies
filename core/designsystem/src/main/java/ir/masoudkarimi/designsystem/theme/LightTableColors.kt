package ir.masoudkarimi.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * @property table the light table everything lies on. Film perforations show it too.
 * @property glow the brightest part of the table, and unexposed film frames.
 * @property mark the grease pencil. Only used for what is, or can be put, in the basket.
 */
@Immutable
data class LightTableColors(
    val isDark: Boolean,
    val table: Color,
    val glow: Color,
    val ink: Color,
    val inkMuted: Color,
    val film: Color,
    val onFilm: Color,
    val mark: Color,
    val onMark: Color,
    val tape: Color
)

private val GreasePencil = Color(0xFFFF4B1F)
private val Black = Color(0xFF101212)
private val White = Color(0xFFF4F6F5)
private val Tape = Color(0xE6F7E296)

val LightTableLightColors = LightTableColors(
    isDark = false,
    table = Color(0xFFDFE6E5),
    glow = Color(0xFFF8FBFA),
    ink = Black,
    inkMuted = Color(0xFF4A5352),
    film = Color(0xFF121415),
    onFilm = White,
    mark = GreasePencil,
    onMark = Black,
    tape = Tape
)

val LightTableDarkColors = LightTableColors(
    isDark = true,
    table = Color(0xFF0B0C0D),
    glow = Color(0xFF17191B),
    ink = Color(0xFFF1F4F3),
    inkMuted = Color(0xFFA7AEAC),
    film = Color(0xFF2A2D30),
    onFilm = White,
    mark = GreasePencil,
    onMark = Black,
    tape = Tape
)

internal val LocalLightTableColors = staticCompositionLocalOf { LightTableLightColors }
