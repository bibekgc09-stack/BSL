package com.bibekgc09stack.socialshop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// VideoCall app theme (WhatsApp-style teal/green). Existing color names are
// kept so old screens still compile — only the palette values changed.
val PrimaryBlue = Color(0xFF128C7E)
val PrimaryDarkBlue = Color(0xFF075E54)
val PinkAccent = Color(0xFF25D366)
val AccentOrange = Color(0xFFF97316)
val LightGreyBg = Color(0xFFF0F2F5)
val TextGrey = Color(0xFF667781)
val InkText = Color(0xFF111B21)
val StarAmber = Color(0xFFFFB020)
val SuccessGreen = Color(0xFF25D366)
val DiscountRed = Color(0xFFE11D48)

val GradientPrimary = Brush.linearGradient(
    listOf(Color(0xFF075E54), Color(0xFF128C7E), Color(0xFF25D366))
)

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9FDD3),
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

private val DarkColors = darkColorScheme(
    primary = Color(0xFF00A884),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF005C4B),
    onPrimaryContainer = Color(0xFFD9FDD3),
    secondary = Color(0xFF25D366),
    onSecondary = Color(0xFF111B21),
    background = Color(0xFF0B141A),
    onBackground = Color(0xFFE9EDEF),
    surface = Color(0xFF1F2C34),
    onSurface = Color(0xFFE9EDEF),
    error = Color(0xFFFF8A80),
)

@Composable
fun SocialShopTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content,
    )
}
