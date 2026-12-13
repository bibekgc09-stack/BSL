package com.bibekgc09stack.socialshop.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bibekgc09stack.socialshop.ui.AppState

/**
 * Follow / Following toggle button.
 * Follow nahi hai -> neela filled button (elevation ke saath)
 * Follow hai     -> outlined button "Following"
 */
@Composable
fun FollowButton(
    userId: String,
    state: AppState,
    label: String? = null,
    modifier: Modifier = Modifier,
) {
    val following = state.isFollowing(userId)
    val text = if (following) "Following" else (label ?: "Follow")

    if (following) {
        OutlinedButton(
            onClick = { state.toggleFollow(userId) },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = modifier,
        ) {
            Text(text = text, fontWeight = FontWeight.SemiBold)
        }
    } else {
        Button(
            onClick = { state.toggleFollow(userId) },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp,
                pressedElevation = 5.dp,
            ),
            modifier = modifier,
        ) {
            Text(text = text, fontWeight = FontWeight.SemiBold)
        }
    }
}
