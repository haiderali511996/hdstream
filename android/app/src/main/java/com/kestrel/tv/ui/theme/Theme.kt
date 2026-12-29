package com.kestrel.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.kestrel.tv.R

object K {
    val Ink = Color(0xFF12110F)
    val Ink2 = Color(0xFF1A1916)
    val Ink3 = Color(0xFF23211D)
    val Line = Color(0xFF2E2B26)
    val Paper = Color(0xFFF1EADB)
    val Muted = Color(0xFF9A927F)
    val Signal = Color(0xFFFF5A1F)
    val Live = Color(0xFFC8F169)
    val Bad = Color(0xFFFF8D8D)

    private val tones = listOf(
        0xFFFF5A1F, 0xFFE8B04A, 0xFF7FB685, 0xFF5F8FB4, 0xFFC97B9C, 0xFFD9D2C3, 0xFFA58C6F, 0xFFEF8A5B,
    ).map { Color(it) }

    /** A colour picked from the name, so it stays the same between launches. */
    fun toneFor(name: String): Color {
        var h = 0L
        for (c in name) h = (h * 31 + c.code) and 0xFFFFFFFFL
        return tones[(h % tones.size).toInt()]
    }

    val Display = FontFamily(
        Font(R.font.bricolage_regular, FontWeight.Normal),
        Font(R.font.bricolage_semibold, FontWeight.SemiBold),
        Font(R.font.bricolage_bold, FontWeight.Bold),
    )
    val Mono = FontFamily(
        Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
        Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    )

    /** Small capitals label used above sections. */
    val Eyebrow = TextStyle(fontFamily = Mono, fontSize = 11.sp, letterSpacing = 0.14.em, color = Signal)
    val Number = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Medium, letterSpacing = (-0.04).em)
}

fun initials(name: String): String {
    val words = name.filter { it.isLetterOrDigit() || it == ' ' }.split(' ').filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> "?"
        words.size == 1 -> words[0].take(2).uppercase()
        else -> "${words[0][0]}${words[1][0]}".uppercase()
    }
}

fun pad(n: Int) = n.toString().padStart(3, '0')

@Composable
fun KestrelTheme(content: @Composable () -> Unit) {
    val base = Typography()
    val type = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = K.Display, fontWeight = FontWeight.Bold, letterSpacing = (-0.03).em),
        headlineLarge = base.headlineLarge.copy(fontFamily = K.Display, fontWeight = FontWeight.Bold, letterSpacing = (-0.03).em),
        headlineMedium = base.headlineMedium.copy(fontFamily = K.Display, fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em),
        titleLarge = base.titleLarge.copy(fontFamily = K.Display, fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontFamily = K.Display, fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.copy(fontFamily = K.Display, fontWeight = FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.copy(fontFamily = K.Display),
        bodyMedium = base.bodyMedium.copy(fontFamily = K.Display),
        bodySmall = base.bodySmall.copy(fontFamily = K.Display),
        labelLarge = base.labelLarge.copy(fontFamily = K.Display, fontWeight = FontWeight.SemiBold),
        labelMedium = base.labelMedium.copy(fontFamily = K.Display, fontWeight = FontWeight.SemiBold),
        labelSmall = base.labelSmall.copy(fontFamily = K.Display, fontWeight = FontWeight.SemiBold),
    )
    val colors = darkColorScheme(
        primary = K.Signal, onPrimary = K.Ink,
        secondary = K.Live, onSecondary = K.Ink,
        background = K.Ink, onBackground = K.Paper,
        surface = K.Ink, onSurface = K.Paper,
        surfaceVariant = K.Ink2, onSurfaceVariant = K.Muted,
        surfaceContainer = K.Ink2, surfaceContainerHigh = K.Ink3, surfaceContainerHighest = K.Ink3,
        surfaceContainerLow = K.Ink2, surfaceContainerLowest = K.Ink,
        outline = K.Line, outlineVariant = K.Line,
        error = K.Bad, onError = K.Ink,
        secondaryContainer = Color(0x33FF5A1F), onSecondaryContainer = K.Signal,
    )
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
