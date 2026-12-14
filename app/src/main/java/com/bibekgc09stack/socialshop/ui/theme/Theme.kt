package com.bibekgc09stack.socialshop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// V9 theme: Meesho-style pink brand. Existing color names are kept so every
// screen updates automatically — only the values (brand palette) change here.
val PrimaryBlue = Color(0xFFF43397)
val PrimaryDarkBlue = Color(0xFFC2185B)
val PinkAccent = Color(0xFFFF6B35)
val AccentOrange = Color(0xFFF97316)
val LightGreyBg = Color(0xFFFFF7FA)
val TextGrey = Color(0xFF757575)
val InkText = Color(0xFF212121)
val StarAmber = Color(0xFFF59E0B)
val SuccessGreen = Color(0xFF16A34A)
val DiscountRed = Color(0xFFE11D48)

val GradientPrimary = Brush.linearGradient(
    listOf(Color(0xFFF43397), Color(0xFFD81B60), Color(0xFFFF6B35))
)

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE4EC),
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
