package com.bibekgc09stack.socialshop.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Product
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.theme.DiscountRed
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.PinkAccent
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SuccessGreen
import com.bibekgc09stack.socialshop.ui.theme.TextGrey
import kotlinx.coroutines.delay

@Composable
fun ProductCard(
    product: Product,
    state: AppState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val shop = MockData.userById(product.shopId)
    val liked = state.isLiked(product.id)
    val haptic = LocalHapticFeedback.current
    val offPercent = if (product.mrp > product.price) {
        ((product.mrp - product.price) * 100) / product.mrp
    } else 0
    val ratingsCount = ((product.id.hashCode() and 0x7fffffff) % 2500 + 700)

    val heartPop = remember { Animatable(1f) }
    LaunchedEffect(liked) {
        if (liked) {
            heartPop.animateTo(1.45f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium))
            heartPop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
        }
    }

    var added by remember(product.id) { mutableStateOf(false) }
    val addBgColor by animateColorAsState(
        targetValue = if (added) SuccessGreen else PrimaryBlue,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "addButtonColor",
    )
    LaunchedEffect(added) {
        if (added) {
            delay(950)
            added = false
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .bouncyClick { onClick() }
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column {
            Box {
                SmoothImage(
                    url = product.image,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(Color(0xFFEDEFF7)),
                    requestSize = 500,
                )

                if (offPercent > 0) {
                    Surface(
                        color = DiscountRed,
                        shape = RoundedCornerShape(50.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    ) {
                        Text(
                            text = "-$offPercent%",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .bouncyClick {
                            state.toggleLike(product.id)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.94f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (liked) PinkAccent else TextGrey,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer(scaleX = heartPop.value, scaleY = heartPop.value),
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(
                    text = product.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                    modifier = Modifier.height(36.dp),
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = SuccessGreen,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = product.rating.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 1.dp))
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(
                        text = "($ratingsCount)",
                        fontSize = 11.sp,
                        color = TextGrey,
                        maxLines = 1,
                    )
                    if (shop != null) {
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(
                            text = "• ${shop.name}",
                            fontSize = 11.sp,
                            color = TextGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${product.price}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkText,
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = "₹${product.mrp}",
                                fontSize = 11.sp,
                                color = TextGrey,
                                textDecoration = TextDecoration.LineThrough,
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (product.price >= 499) "Free delivery" else "$offPercent% off • +₹49 delivery",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (product.price >= 499) SuccessGreen else TextGrey,
                            maxLines = 1,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .bouncyClick {
                                state.addToCart(product)
                                added = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(addBgColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (added) Icons.Filled.Check else Icons.Filled.ShoppingCart,
                            contentDescription = "Add to cart",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
