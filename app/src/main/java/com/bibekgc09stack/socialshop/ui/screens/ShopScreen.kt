package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.CategoryChipsRow
import com.bibekgc09stack.socialshop.ui.components.FollowButton
import com.bibekgc09stack.socialshop.ui.components.GradientAvatar
import com.bibekgc09stack.socialshop.ui.components.ProductsGrid
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@Composable
fun ShopScreen(state: AppState) {
    val activeShop = state.shopFilterId?.let { MockData.userById(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(
            title = "Explore",
            subtitle = "Discover shops & products",
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Discover Shops",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InkText,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(MockData.shops()) { shop ->
                val selected = state.shopFilterId == shop.id
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = if (selected) BorderStroke(2.dp, PrimaryBlue) else null,
                    modifier = Modifier
                        .width(172.dp)
                        .bouncyClick {
                            state.shopFilterId = if (selected) null else shop.id
                        }
                        .clip(RoundedCornerShape(20.dp)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        GradientAvatar(url = shop.avatar, sizeDp = 60)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = shop.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "@${shop.username}",
                            fontSize = 12.sp,
                            color = TextGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${MockData.formatCount(shop.followers)} followers",
                            fontSize = 11.sp,
                            color = TextGrey,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FollowButton(
                            userId = shop.id,
                            state = state,
                            label = "Follow",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        if (activeShop != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color(0xFFE0E7FF),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.bouncyClick { state.shopFilterId = null },
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activeShop.name,
                            color = PrimaryBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear shop filter",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Products",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InkText,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        CategoryChipsRow(state)

        ProductsGrid(state, modifier = Modifier.weight(1f))
    }
}
