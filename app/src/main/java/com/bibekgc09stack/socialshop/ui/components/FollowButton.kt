package com.bibekgc09stack.socialshop.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState

@Composable
fun FollowButton(
    userId: String,
    state: AppState,
    label: String? = null,
    modifier: Modifier = Modifier,
) {
    val following = state.isFollowing(userId)
    val text = if (following) "Following" else (label ?: "Follow")
    val padding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "followPress",
    )
    val animatedModifier = modifier.graphicsLayer(scaleX = scale, scaleY = scale)

    if (following) {
        OutlinedButton(
            onClick = { state.toggleFollow(userId) },
            interactionSource = interactionSource,
            shape = RoundedCornerShape(50.dp),
            contentPadding = padding,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PrimaryBlue,
            ),
            modifier = animatedModifier,
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    } else {
        Button(
            onClick = { state.toggleFollow(userId) },
            interactionSource = interactionSource,
            shape = RoundedCornerShape(50.dp),
            contentPadding = padding,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryBlue,
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp,
                pressedElevation = 5.dp,
            ),
            modifier = animatedModifier,
        ) {
            Text(text = text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}
