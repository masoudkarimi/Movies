package ir.masoudkarimi.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import ir.masoudkarimi.core.designsystem.R

private const val CONDENSED = 62f
private const val NORMAL = 100f
private const val EXPANDED = 125f

/**
 * Archivo is one variable font. Font variations need API 26, older versions show its regular style.
 */
@OptIn(ExperimentalTextApi::class)
private fun archivo(width: Float, vararg weights: FontWeight) = FontFamily(
    weights.map { weight ->
        Font(
            resId = R.font.archivo,
            weight = weight,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(weight.weight),
                FontVariation.width(width)
            )
        )
    }
)

private val ArchivoCondensed = archivo(CONDENSED, FontWeight.ExtraBold, FontWeight.Black)
private val ArchivoExpanded = archivo(EXPANDED, FontWeight.Black)
internal val Archivo = archivo(
    NORMAL,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
    FontWeight.ExtraBold,
    FontWeight.Black
)

/**
 * @property screenTitle very wide, names a screen.
 * @property filmTitle very narrow and large, names the film being looked at.
 * @property frameTitle very narrow, names a frame on a strip.
 */
@Immutable
data class LightTableTypography(
    val screenTitle: TextStyle = TextStyle(
        fontFamily = ArchivoExpanded,
        fontWeight = FontWeight.Black,
        fontSize = 56.sp,
        lineHeight = 0.9.em,
        letterSpacing = (-0.055).em
    ),
    val filmTitle: TextStyle = TextStyle(
        fontFamily = ArchivoCondensed,
        fontWeight = FontWeight.Black,
        fontSize = 58.sp,
        lineHeight = 0.88.em,
        letterSpacing = (-0.015).em
    ),
    val frameTitle: TextStyle = TextStyle(
        fontFamily = ArchivoCondensed,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 0.96.em
    ),
    val body: TextStyle = TextStyle(
        fontFamily = Archivo,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 1.4.em
    ),
    val fact: TextStyle = TextStyle(
        fontFamily = Archivo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 1.4.em,
        fontFeatureSettings = "tnum"
    ),
    val action: TextStyle = TextStyle(
        fontFamily = Archivo,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp
    )
)
