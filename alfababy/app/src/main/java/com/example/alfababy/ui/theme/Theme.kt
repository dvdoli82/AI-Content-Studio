package com.example.alfababy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object Kid {
    val Bg = Color(0xFFFFF6E5)
    val Ink = Color(0xFF3B2F5C)
    val Soft = Color(0xFF7A6E99)
    val Purple = Color(0xFF7C4DFF)
    val Pink = Color(0xFFFF6FA5)
    val Orange = Color(0xFFFF9A3C)
    val Green = Color(0xFF34C77B)
    val Blue = Color(0xFF3FA7F5)
    val Yellow = Color(0xFFFFC94D)
    val Red = Color(0xFFFF6B6B)

    /** Cores pastel dos cartões de letras (mesma ideia do app original). */
    val cards = listOf(
        Color(0xFFFFD9E2), Color(0xFFFFE5B4), Color(0xFFD7F5DC),
        Color(0xFFD6E9FF), Color(0xFFEDE0F8), Color(0xFFFFF1CC),
    )
    fun card(i: Int) = cards[Math.floorMod(i, cards.size)]
}

private val scheme = lightColorScheme(
    primary = Kid.Purple,
    secondary = Kid.Pink,
    tertiary = Kid.Orange,
    background = Kid.Bg,
    surface = Color.White,
    onBackground = Kid.Ink,
    onSurface = Kid.Ink,
)

private val type = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, color = Kid.Ink),
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Kid.Ink),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Kid.Ink),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Kid.Ink),
    bodyLarge = TextStyle(fontSize = 18.sp, color = Kid.Ink),
    bodyMedium = TextStyle(fontSize = 16.sp, color = Kid.Soft),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp),
)

/** Tema fixo e colorido: não usa cores dinâmicas nem modo escuro, para ficar igual em todo aparelho. */
@Composable
fun AlfababyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = type, content = content)
}
