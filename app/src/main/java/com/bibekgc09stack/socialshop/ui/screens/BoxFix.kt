package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Local Box helper for screens in this package that use Box without importing it.
 * Delegates directly to the foundation Box.
 */
@Composable
fun Box(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    androidx.compose.foundation.layout.Box(modifier = modifier, content = content)
}
