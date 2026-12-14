package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
import com.bibekgc09stack.socialshop.ui.components.FollowButton
import com.bibekgc09stack.socialshop.ui.theme.GradientPrimary
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(state: AppState) {
    val user = state.currentUser
    var selectedMenu by remember { mutableStateOf<String?>(null) }

    val menuItems = listOf(
        Icons.Filled.List to "My Orders",
        Icons.Filled.FavoriteBorder to "Wishlist",
        Icons.Filled.LocationOn to "Saved Addresses",
        Icons.Filled.Notifications to "Notifications",
        Icons.Filled.Settings to "Settings",
        Icons.Filled.Info to "Help & Support",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(GradientPrimary),
                    )
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 84.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 58.dp, bottom = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = user.name,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkText,
                            )
                            Text(
                                text = "@${user.username}",
                                color = PrimaryBlue,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = user.bio,
                                color = TextGrey,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatItem(
                                    value = user.following.toString(),
                                    label = "Following",
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(38.dp)
                                        .background(Color(0xFFE5E7EB)),
                                )
                                StatItem(
                                    value = user.followers.toString(),
                                    label = "Followers",
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(38.dp)
                                        .background(Color(0xFFE5E7EB)),
                                )
                                StatItem(
                                    value = state.followedShopsCount().toString(),
                                    label = "Shops",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { selectedMenu = "Edit Profile" },
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Edit Profile",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 38.dp)
                            .size(98.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AsyncImage(
                            model = user.avatar,
                            contentDescription = user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFFEDEFF7)),
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Shops you follow (${state.followedShopsCount()})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (state.followedShops().isEmpty()) {
                            Text(
                                text = "Abhi koi shop follow nahi hai. Explore tab me jaakar Follow dabao!",
                                color = TextGrey,
                                fontSize = 14.sp,
                            )
                        } else {
                            Text(
                                text = "In shops ke naye products tumhe Home pe dikhenge",
                                color = TextGrey,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            itemsIndexed(state.followedShops(), key = { _, shop -> shop.id }) { index, shop ->
                EntranceBox(index = index, modifier = Modifier.animateItem()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = shop.avatar,
                                contentDescription = shop.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEDEFF7)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = shop.name,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkText,
                                )
                                Text(
                                    text = "@${shop.username} • ${MockData.formatCount(shop.followers)} followers",
                                    color = TextGrey,
                                    fontSize = 12.sp,
                                )
                            }
                            FollowButton(userId = shop.id, state = state)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column {
                        menuItems.forEachIndexed { index, entry ->
                            MenuRow(icon = entry.first, title = entry.second) {
                                when (entry.second) {
                                    "My Orders" -> state.showOrders = true
                                    "Wishlist" -> state.showWishlist = true
                                    "Saved Addresses" -> state.showAddresses = true
                                    else -> selectedMenu = entry.second
                                }
                            }
                            if (index < menuItems.lastIndex) {
                                HorizontalDivider(color = Color(0xFFEEF0F6), modifier = Modifier.padding(horizontal = 18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedMenu != null) {
        AlertDialog(
            onDismissRequest = { selectedMenu = null },
            title = { Text(text = selectedMenu ?: "") },
            text = { Text("Ye feature abhi demo me hai — jald aa raha hai!") },
            confirmButton = {
                TextButton(onClick = { selectedMenu = null }) { Text("OK") }
            },
        )
        }
}

@Composable
private fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            color = InkText,
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextGrey,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0E7FF)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = PrimaryBlue,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = InkText,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextGrey,
            modifier = Modifier.size(20.dp),
        )
    }
}
