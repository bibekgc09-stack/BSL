package com.bibekgc09stack.socialshop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryBlue = Color(0xFF2196F3)
val PrimaryDarkBlue = Color(0xFF1976D2)
val AccentOrange = Color(0xFFFF9800)
val LightGreyBg = Color(0xFFF5F5F5)
val TextGrey = Color(0xFF757575)
val StarAmber = Color(0xFFFFB300)

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F2FD),
    onPrimaryContainer = PrimaryDarkBlue,
    secondary = AccentOrange,
    onSecondary = Color.White,
    background = LightGreyBg,
    onBackground = Color(0xFF212121),
    surface = Color.White,
    onSurface = Color(0xFF212121),
    error = Color(0xFFF44336),
)

@Composable
fun SocialShopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
