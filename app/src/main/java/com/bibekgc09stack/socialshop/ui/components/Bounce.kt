package com.bibekgc09stack.socialshop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay

/**
 * Dabane par element thoda dabta hai (scale 0.94) phir spring se bouncy wapas aata hai.
 * Yahi "lachilapan" hai — har clickable jagah isko use karo.
 */
@Composable
fun Modifier.bouncyClick(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "bouncyClick",
    )
    return this
        .graphicsLayer(scaleX = scale, scaleY = scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
        ) { onClick() }
}

/** Items ko ek ke baad ek soft spring ke saath andar aane deta hai (staggered entrance). */
@Composable
fun EntranceBox(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((index * 60).coerceAtMost(360).toLong())
        progress.animateTo(
            1f,
            spring(
                dampingRatio = 0.9f,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }
    Box(
        modifier = modifier.graphicsLayer(
            alpha = progress.value,
            translationY = (1f - progress.value) * 90f,
            scaleX = 0.92f + 0.08f * progress.value,
            scaleY = 0.92f + 0.08f * progress.value,
        ),
    ) {
        content()
    }
}

/** Coil image with fixed decode size — scroll smooth rehta hai, badi images chhoti request me load hoti hain. */
@Composable
fun SmoothImage(
    url: String,
    modifier: Modifier = Modifier,
    requestSize: Int = 500,
) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(url)
            .size(requestSize)
            .crossfade(true)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}
