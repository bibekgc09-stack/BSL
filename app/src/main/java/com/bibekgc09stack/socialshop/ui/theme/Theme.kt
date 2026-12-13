package com.bibekgc09stack.socialshop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val PrimaryBlue = Color(0xFF4F46E5)
val PrimaryDarkBlue = Color(0xFF3730A3)
val PinkAccent = Color(0xFFEC4899)
val AccentOrange = Color(0xFFF97316)
val LightGreyBg = Color(0xFFF7F7FB)
val TextGrey = Color(0xFF6B7280)
val InkText = Color(0xFF111827)
val StarAmber = Color(0xFFF59E0B)
val SuccessGreen = Color(0xFF16A34A)
val DiscountRed = Color(0xFFE11D48)

val GradientPrimary = Brush.linearGradient(
    listOf(Color(0xFF4F46E5), Color(0xFF7C3AED), Color(0xFFEC4899))
)

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = PrimaryDarkBlue,
    secondary = PinkAccent,
    onSecondary = Color.White,
    tertiary = AccentOrange,
    onTertiary = Color.White,
    background = LightGreyBg,
    onBackground = InkText,
    surface = Color.White,
    onSurface = InkText,
    error = Color(0xFFDC2626),
)

@Composable
fun SocialShopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
