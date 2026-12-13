package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Product
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.Tab
import com.bibekgc09stack.socialshop.ui.components.AvatarCircle
import com.bibekgc09stack.socialshop.ui.components.FollowButton
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.AccentOrange
import com.bibekgc09stack.socialshop.ui.theme.DiscountRed
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PinkAccent
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.StarAmber
import com.bibekgc09stack.socialshop.ui.theme.SuccessGreen
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@Composable
fun ProductDetailScreen(state: AppState, product: Product) {
    val shop = MockData.userById(product.shopId)
    val liked = state.isLiked(product.id)
    val haptic = LocalHapticFeedback.current
    var qty by remember(product.id) { mutableStateOf(1) }
    val offPercent = if (product.mrp > product.price) {
        ((product.mrp - product.price) * 100) / product.mrp
    } else 0

    // Photo slow zoom-in entrance
    val imageScale = remember { Animatable(1.12f) }
    LaunchedEffect(Unit) {
        imageScale.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        )
    }

    // Heart pop
    val heartPop = remember { Animatable(1f) }
    LaunchedEffect(liked) {
        if (liked) {
            heartPop.animateTo(1.45f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium))
            heartPop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 20.dp),
        ) {
            item {
                Box {
                    AsyncImage(
                        model = product.image,
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .background(Color.White)
                            .graphicsLayer(scaleX = imageScale.value, scaleY = imageScale.value),
                    )

                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 16.dp, top = 30.dp)
                            .bouncyClick { state.selectedProduct = null }
                            .size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = InkText,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 16.dp, top = 30.dp)
                            .bouncyClick {
                                state.toggleLike(product.id)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            .size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (liked) PinkAccent else TextGrey,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer(scaleX = heartPop.value, scaleY = heartPop.value),
                            )
                        }
                    }

                    if (offPercent > 0) {
                        Surface(
                            color = DiscountRed,
                            shape = RoundedCornerShape(50.dp),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                        ) {
                            Text(
                                text = "$offPercent% OFF",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = product.title,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkText,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "₹${product.price}",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryBlue,
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${product.mrp}",
                                fontSize = 14.sp,
                                color = TextGrey,
                                textDecoration = TextDecoration.LineThrough,
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                            Text(
                                text = "$offPercent% off",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen,
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "★★★★★", color = StarAmber, fontSize = 19.sp)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = "${product.rating} rating",
                                color = TextGrey,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 10.dp))
                            Surface(
                                color = Color(0xFFE0E7FF),
                                shape = RoundedCornerShape(50.dp),
                            ) {
                                Text(
                                    text = product.category.uppercase(),
                                    color = PrimaryBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color(0xFFEEF0F6))
                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "About this product",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = product.description,
                            fontSize = 15.sp,
                            color = TextGrey,
                            lineHeight = 22.sp,
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Quantity",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkText,
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(50.dp))
                                    .background(Color(0xFFF7F7FB)),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .bouncyClick { if (qty > 1) qty -= 1 }
                                        .size(38.dp)
                                        .clip(CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(text = "−", color = PrimaryBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = qty.toString(),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkText,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .bouncyClick { qty += 1 }
                                        .size(38.dp)
                                        .clip(CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(text = "+", color = PrimaryBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Delivery & Returns",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PerkRow(text = "Free delivery on orders above ₹499")
                        Spacer(modifier = Modifier.height(10.dp))
                        PerkRow(text = "Easy 7-day returns")
                        Spacer(modifier = Modifier.height(10.dp))
                        PerkRow(text = "Cash on Delivery available")
                    }
                }
            }

            if (shop != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AvatarCircle(url = shop.avatar, sizeDp = 52)
                            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = shop.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkText,
                                )
                                Text(
                                    text = "@${shop.username} • ${MockData.formatCount(shop.followers)} followers",
                                    fontSize = 12.sp,
                                    color = TextGrey,
                                )
                            }
                            FollowButton(userId = shop.id, state = state, label = "Follow")
                        }
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Total price",
                            fontSize = 12.sp,
                            color = TextGrey,
                        )
                        Text(
                            text = "₹${product.price * qty}",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkText,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = StarAmber,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                        Text(
                            text = product.rating.toString(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            state.addToCart(product, qty)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Text(text = "Add to Cart", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Button(
                        onClick = {
                            state.addToCart(product, qty)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            state.selectedProduct = null
                            state.tab = Tab.CART
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Text(text = "Buy Now", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PerkRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(SuccessGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
        }
        Spacer(modifier = Modifier.padding(horizontal = 5.dp))
        Text(text = text, fontSize = 14.sp, color = InkText)
    }
}
