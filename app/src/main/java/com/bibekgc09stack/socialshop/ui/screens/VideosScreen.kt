package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Product
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.components.AvatarCircle
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.PinkAccent
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SuccessGreen
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

/**
 * Video shopping feed — jaise Meesho / Amazon Live me hota hai:
 * full-screen vertical videos, right side like/share rail, neeche product card.
 * Upar swipe karo to agla video, neeche swipe karo to pichla.
 */
@Composable
fun VideosScreen(state: AppState) {
    val videoProducts = listOf("p1", "p3", "p5", "p8", "p2")
        .mapNotNull { MockData.productById(it) }
    val pagerState = rememberPagerState(pageCount = { videoProducts.size })

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        VideoCard(product = videoProducts[page], state = state)
    }
}

@Composable
private fun VideoCard(product: Product, state: AppState) {
    val shop = MockData.userById(product.shopId)
    val liked = state.isLiked(product.id)
    val haptic = LocalHapticFeedback.current
    var playing by remember(product.id) { mutableStateOf(false) }
    val offPercent = if (product.mrp > product.price) {
        ((product.mrp - product.price) * 100) / product.mrp
    } else 0
    val likesCount = ((product.id.hashCode() and 0x7fffffff) % 12000) + 3000
    val likesLabel = "${likesCount / 1000}.${(likesCount % 1000) / 100}k"

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = product.gallery.firstOrNull() ?: product.image,
            contentDescription = product.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF111111)),
        )

        // Neeche kala gradient taaki product card saaf dikhe
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                    )
                ),
        )

        // Upar-left: shop info + Follow pill
        if (shop != null) {
            val following = state.isFollowing(shop.id)
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AvatarCircle(url = shop.avatar, sizeDp = 36)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = "@${shop.username}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = shop.name, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    color = if (following) Color.White.copy(alpha = 0.25f) else PrimaryBlue,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.bouncyClick { state.toggleFollow(shop.id) },
                ) {
                    Text(
                        text = if (following) "Following" else "Follow",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // Beech me play button (tap = play/pause feel)
        AnimatedVisibility(
            visible = !playing,
            enter = fadeIn() + scaleIn(initialScale = 0.6f),
            exit = fadeOut() + scaleOut(targetScale = 0.6f),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .bouncyClick {
                        playing = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play video",
                    tint = InkText,
                    modifier = Modifier.size(40.dp),
                )
            }
        }

        // Right action rail: Like + Share
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp, bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ActionRailItem(
                icon = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = likesLabel,
                tint = if (liked) PinkAccent else Color.White,
                onClick = {
                    state.toggleLike(product.id)
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                },
            )
            ActionRailItem(
                icon = Icons.Filled.Share,
                label = "Share",
                tint = Color.White,
                onClick = {
                    state.showToast("Link copied to clipboard")
                },
            )
        }

        // Neeche: caption + product mini card (yahi se shopping hoti hai)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = product.description,
                color = Color.White,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = product.image,
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFEDEFF7)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "₹${product.price}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = InkText)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "₹${product.mrp}",
                                fontSize = 11.sp,
                                color = TextGrey,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "$offPercent% off", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                        Text(
                            text = if (product.price >= 499) "Free delivery" else "+₹49 delivery",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (product.price >= 499) SuccessGreen else TextGrey,
                        )
                    }
                    Surface(
                        color = PrimaryBlue,
                        shape = RoundedCornerShape(50.dp),
                        shadowElevation = 3.dp,
                        modifier = Modifier.bouncyClick {
                            state.addToCart(product)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                    ) {
                        Text(
                            text = "ADD",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionRailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .bouncyClick { onClick() }
                .size(52.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
