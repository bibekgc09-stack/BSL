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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ProductDetailScreen(state: AppState, product: Product) {
    val shop = MockData.userById(product.shopId)
    val liked = state.isLiked(product.id)
    val haptic = LocalHapticFeedback.current
    var qty by remember(product.id) { mutableStateOf(1) }
    var pincode by remember(product.id) { mutableStateOf("") }
    var pinResult by remember(product.id) { mutableStateOf<String?>(null) }
    var pinError by remember(product.id) { mutableStateOf<String?>(null) }
    var helpfulClicked by remember(product.id) { mutableStateOf<Set<Int>>(emptySet()) }
    val offPercent = if (product.mrp > product.price) {
        ((product.mrp - product.price) * 100) / product.mrp
    } else 0
    val ratingsCount = ((product.id.hashCode() and 0x7fffffff) % 2500 + 700)
    val pagerState = rememberPagerState(pageCount = { product.gallery.size })

    val imageScale = remember { Animatable(1.12f) }
    LaunchedEffect(Unit) {
        imageScale.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        )
    }

    val heartPop = remember { Animatable(1f) }
    LaunchedEffect(liked) {
        if (liked) {
            heartPop.animateTo(1.45f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium))
            heartPop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
        }
    }

    val offers = listOf(
        "Extra ₹100 off with code SOCIAL100 (min order ₹499)",
        "No-cost EMI available on orders above ₹999",
        "Flat ₹200 off on HDFC Bank cards",
    )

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
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                    ) { page ->
                        AsyncImage(
                            model = product.gallery[page],
                            contentDescription = product.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White)
                                .graphicsLayer(scaleX = imageScale.value, scaleY = imageScale.value),
                        )
                    }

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

                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${product.gallery.size}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        product.gallery.indices.forEach { index ->
                            val selectedDot = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .width(if (selectedDot) 18.dp else 7.dp)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (selectedDot) Color.White else Color.White.copy(alpha = 0.5f)),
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
                            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                            Text(text = "Inclusive of all taxes", fontSize = 11.sp, color = TextGrey)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "★★★★★", color = StarAmber, fontSize = 19.sp)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = "${product.rating} • $ratingsCount ratings",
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
                            text = "Offers & Benefits",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        offers.forEach { offer ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE0E7FF)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = PrimaryBlue,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.padding(horizontal = 5.dp))
                                Text(text = offer, fontSize = 13.sp, color = InkText)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Delivery",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color(0xFFF7F7FB),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier.weight(1f),
                            ) {
                                BasicTextField(
                                    value = pincode,
                                    onValueChange = { value ->
                                        if (value.length <= 6 && value.all { it.isDigit() }) {
                                            pincode = value
                                        }
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = TextStyle(color = InkText, fontSize = 15.sp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    decorationBox = { inner ->
                                        Box {
                                            if (pincode.isEmpty()) {
                                                Text(text = "Enter pincode", color = TextGrey, fontSize = 15.sp)
                                            }
                                            inner()
                                        }
                                    },
                                )
                            }
                            TextButton(
                                onClick = {
                                    if (pincode.length == 6) {
                                        val cal = Calendar.getInstance()
                                        cal.add(Calendar.DAY_OF_YEAR, 1)
                                        val dateStr = SimpleDateFormat("EEE, d MMM", Locale.ENGLISH).format(cal.time)
                                        pinResult = "Delivery by $dateStr • FREE"
                                        pinError = null
                                    } else {
                                        pinError = "Please enter a valid 6-digit pincode"
                                        pinResult = null
                                    }
                                },
                            ) {
                                Text(text = "Check", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            }
                        }
                        if (pinResult != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = pinResult ?: "", color = SuccessGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (pinError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = pinError ?: "", color = DiscountRed, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color(0xFFEEF0F6))
                        Spacer(modifier = Modifier.height(14.dp))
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

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Ratings & Reviews",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkText,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = product.rating.toString(),
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkText,
                                )
                                Text(text = "★★★★★", color = StarAmber, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "$ratingsCount ratings", fontSize = 11.sp, color = TextGrey)
                            }
                            Spacer(modifier = Modifier.width(20.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                val distribution = listOf(68, 18, 8, 3, 3)
                                distribution.forEachIndexed { index, pct ->
                                    val star = 5 - index
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "$star ★", fontSize = 12.sp, color = TextGrey, modifier = Modifier.width(30.dp))
                                        LinearProgressIndicator(
                                            progress = { pct / 100f },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50.dp)),
                                            color = when (star) {
                                                5, 4 -> SuccessGreen
                                                3 -> StarAmber
                                                2 -> AccentOrange
                                                else -> DiscountRed
                                            },
                                            trackColor = Color(0xFFEEF0F6),
                                        )
                                        Text(
                                            text = "$pct%",
                                            fontSize = 12.sp,
                                            color = TextGrey,
                                            modifier = Modifier
                                                .width(38.dp),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = Color(0xFFEEF0F6))
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Customer Reviews",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        MockData.reviews.forEachIndexed { reviewIndex, review ->
                            if (reviewIndex > 0) {
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = Color(0xFFEEF0F6))
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            val clicked = helpfulClicked.contains(reviewIndex)
                            Row {
                                AvatarCircle(
                                    url = "https://ui-avatars.com/api/?name=${review.name.replace(" ", "+")}&background=4F46E5&color=fff",
                                    sizeDp = 40,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = review.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkText,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(text = review.date, fontSize = 11.sp, color = TextGrey)
                                    }
                                    Row {
                                        Text(text = "★".repeat(review.rating), color = StarAmber, fontSize = 13.sp)
                                        Text(text = "☆".repeat(5 - review.rating), color = TextGrey, fontSize = 13.sp)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = review.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                                    Text(text = review.text, fontSize = 13.sp, color = TextGrey, lineHeight = 18.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        color = Color(0xFFF7F7FB),
                                        shape = RoundedCornerShape(50.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                        modifier = Modifier.bouncyClick {
                                            helpfulClicked = if (clicked) {
                                                helpfulClicked - reviewIndex
                                            } else {
                                                helpfulClicked + reviewIndex
                                            }
                                        },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ThumbUp,
                                                contentDescription = null,
                                                tint = if (clicked) PrimaryBlue else TextGrey,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                                            Text(
                                                text = "Helpful (${review.helpful + if (clicked) 1 else 0})",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (clicked) PrimaryBlue else TextGrey,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shrinkElevation(),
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

fun shrinkElevation(): androidx.compose.ui.unit.Dp = 10.dp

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
