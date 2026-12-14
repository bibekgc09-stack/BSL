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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.CategoryChipsRow
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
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
    val hasCategory = state.selectedCategory != "All"
    val hasSearch = state.searchQuery.isNotBlank()
    val hasAnyFilter = activeShop != null || hasCategory || hasSearch

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(
            title = "Explore",
            subtitle = "Discover shops & products",
        )

        Surface(
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Surface(
                    color = Color(0xFFF1F2FA),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = { state.searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = InkText, fontSize = 15.sp),
                            modifier = Modifier.weight(1f),
                            decorationBox = { inner ->
                                Box {
                                    if (state.searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search in Explore...",
                                            color = TextGrey,
                                            fontSize = 15.sp,
                                        )
                                    }
                                    inner()
                                }
                            },
                        )
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { state.searchQuery = "" },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = TextGrey,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (hasAnyFilter) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = "Filters:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextGrey)
                if (activeShop != null) {
                    FilterPill(label = activeShop.name) { state.shopFilterId = null }
                }
                if (hasCategory) {
                    FilterPill(label = state.selectedCategory) { state.selectedCategory = "All" }
                }
                if (hasSearch) {
                    FilterPill(label = "\"${state.searchQuery}\"") { state.searchQuery = "" }
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = { state.clearFilters() },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                ) {
                    Text(text = "Clear all", color = PrimaryBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(MockData.shops(), key = { _, shop -> shop.id }) { index, shop ->
                val selected = state.shopFilterId == shop.id
                val productCount = MockData.products.count { it.shopId == shop.id }
                EntranceBox(index = index) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = if (selected) BorderStroke(2.dp, PrimaryBlue) else null,
                        modifier = Modifier.width(172.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.bouncyClick {
                                    state.shopFilterId = if (selected) null else shop.id
                                },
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
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                                Text(
                                    text = "@${shop.username}",
                                    fontSize = 12.sp,
                                    color = TextGrey,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                                Text(
                                    text = "${MockData.formatCount(shop.followers)} followers",
                                    fontSize = 11.sp,
                                    color = TextGrey,
                                    maxLines = 1,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                                Text(
                                    text = "$productCount products",
                                    fontSize = 11.sp,
                                    color = TextGrey,
                                    maxLines = 1,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FollowButton(
                                userId = shop.id,
                                state = state,
                                label = "Follow",
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (selected) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Showing products — tap again to clear",
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    color = PrimaryBlue,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    maxLines = 2,
                                    softWrap = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                )
                            }
                        }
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

@Composable
private fun FilterPill(label: String, onClear: () -> Unit) {
    Surface(
        color = Color(0xFFE0E7FF),
        shape = RoundedCornerShape(50.dp),
        modifier = Modifier.bouncyClick { onClear() },
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = PrimaryBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.size(4.dp))
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove filter",
                tint = PrimaryBlue,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
