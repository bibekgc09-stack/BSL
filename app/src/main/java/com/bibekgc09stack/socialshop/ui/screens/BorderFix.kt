package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.border as foundationBorder
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

/**
 * Local helper so screens in this package can use Modifier.border without
 * importing it in every file.
 */
fun Modifier.border(width: Dp, color: Color, shape: Shape): Modifier =
    this.foundationBorder(width, color, shape)
