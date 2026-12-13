package com.bibekgc09stack.socialshop.ui.components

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue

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

    if (following) {
        OutlinedButton(
            onClick = { state.toggleFollow(userId) },
            shape = RoundedCornerShape(50.dp),
            contentPadding = padding,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PrimaryBlue,
            ),
            modifier = modifier,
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
            shape = RoundedCornerShape(50.dp),
            contentPadding = padding,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryBlue,
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp,
                pressedElevation = 5.dp,
            ),
            modifier = modifier,
        ) {
            Text(text = text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}
