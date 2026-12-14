package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.HomeViewModel
import com.bibekgc09stack.socialshop.ui.QuickFilter
import com.bibekgc09stack.socialshop.ui.Tab
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
import com.bibekgc09stack.socialshop.ui.components.ProductCard
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.DiscountRed
import com.bibekgc09stack.socialshop.ui.theme.GradientPrimary
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.TextGrey
import kotlinx.coroutines.launch

data class CategoryItem(
    val name: String,
    val emoji: String,
    val colors: List<Color>,
)

data class BannerItem(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val category: String,
    val colors: List<Color>,
)

val CATEGORIES = listOf(
    CategoryItem("All", "🛍️", listOf(Color(0xFF4F46E5), Color(0xFFEC4899))),
    CategoryItem("Electronics", "📱", listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))),
    CategoryItem("Fashion", "👗", listOf(Color(0xFFEC4899), Color(0xFFF97316))),
    CategoryItem("Sports", "👟", listOf(Color(0xFF16A34A), Color(0xFF0EA5E9))),
    CategoryItem("Beauty", "💄", listOf(Color(0xFFF59E0B), Color(0xFFEC4899))),
    CategoryItem("Home", "🛋️", listOf(Color(0xFFF97316), Color(0xFFF59E0B))),
)

val BANNERS = listOf(
    BannerItem("Big Electronics Sale", "Up to 60% OFF on gadgets", "📱", "Electronics", listOf(Color(0xFFF43397), Color(0xFFFF6B35))),
    BannerItem("Fashion Fest", "Min. 50% OFF on styles", "👗", "Fashion", listOf(Color(0xFF7C3AED), Color(0xFFF43397))),
    BannerItem("Sports Zone", "Starting at just ₹149", "👟", "Sports", listOf(Color(0xFF16A34A), Color(0xFF0EA5E9))),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(state: AppState) {
    val homeViewModel: HomeViewModel = viewModel()
    val uiState by homeViewModel.uiState.collectAsState()

    LaunchedEffect(state) {
        homeViewModel.bind(state)
    }

    val searching = state.searchQuery.isNotBlank()
    val filtered = uiState.products
    val pagerState = rememberPagerState(pageCount = { BANNERS.size })
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showTopFab by remember { derivedStateOf { listState.firstVisibleItemIndex > 2 } }

    var headerCollapsed by remember { mutableStateOf(false) }
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            headerCollapsed = when {
                index > 0 || offset > 220 -> true
                index == 0 && offset < 60 -> false
                else -> headerCollapsed
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AnimatedVisibility(
            visible = !headerCollapsed,
            enter = expandVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeIn(),
            exit = shrinkVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeOut(),
        ) {
            Column(
                modifier = Modifier.animateContentSize(
                    spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GradientPrimary),
                ) {
                    Column(
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SocialShop",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f),
                            )
                            Box {
                                IconButton(onClick = {}) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = "Notifications",
                                        tint = Color.White,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 10.dp, end = 10.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                )
                            }
                            if (state.cartItemCount() > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge { Text(state.cartItemCount().toString()) }
                                    },
                                    modifier = Modifier.bouncyClick { state.tab = Tab.CART },
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingCart,
                                        contentDescription = "Cart",
                                        tint = Color.White,
                                    )
                                }
                            } else {
                                IconButton(onClick = { state.tab = Tab.CART }) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingCart,
                                        contentDescription = "Cart",
                                        tint = Color.White,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Deliver to Home - 110001",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        SearchPill(state = state, modifier = Modifier.fillMaxWidth(), containerColor = Color.White)
                    }
                }

                QuickChipsRow(
                    selected = uiState.quickFilter,
                    onSelect = { filter -> homeViewModel.selectQuickFilter(filter) },
                )

                if (!searching) {
                    CategoriesSection(state)
                    BannerSection(pagerState) { category -> state.selectedCategory = category }
                }
            }
        }

        AnimatedVisibility(
            visible = headerCollapsed,
            enter = expandVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeIn(),
            exit = shrinkVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeOut(),
        ) {
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "110001", color = InkText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    SearchPill(state = state, modifier = Modifier.weight(1f), verticalPadding = 9.dp)
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = {
                    headerCollapsed = false
                    homeViewModel.refresh(state)
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    if (!searching) {
                        item { FlashSaleSection(state) }
                        item { StoriesSection(state) }
                        item {
                            Column(
                                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 4.dp),
                            ) {
                                Text(
                                    text = "Recommended for you",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkText,
                                )
                                Text(
                                    text = "Handpicked from shops you follow and love",
                                    fontSize = 13.sp,
                                    color = TextGrey,
                                )
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = "Results for \"${state.searchQuery}\"",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkText,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            )
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyResults(state, onClearAll = { homeViewModel.clearAllFilters(state) })
                        }
                    } else {
                        val rows = filtered.chunked(2)
                        itemsIndexed(rows, key = { _, row -> row.first().id }) { rowIndex, rowProducts ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                rowProducts.forEachIndexed { colIndex, product ->
                                    EntranceBox(
                                        index = rowIndex * 2 + colIndex,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        ProductCard(
                                            product = product,
                                            state = state,
                                            onClick = { state.selectedProduct = product },
                                        )
                                    }
                                }
                                if (rowProducts.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showTopFab,
                enter = fadeIn() + scaleIn(initialScale = 0.6f),
                exit = fadeOut() + scaleOut(targetScale = 0.6f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp),
            ) {
                FloatingActionButton(
                    onClick = {
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    containerColor = PrimaryBlue,
                    contentColor = Color.White,
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = "Back to top",
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchPill(state: AppState, modifier: Modifier = Modifier, verticalPadding: Dp = 12.dp, containerColor: Color = Color(0xFFF1F2FA)) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = PrimaryBlue,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.padding(horizontal = 5.dp))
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
                                text = "Search products, shops, brands...",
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

@Composable
private fun QuickChipsRow(selected: QuickFilter, onSelect: (QuickFilter) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
    ) {
        items(QuickFilter.entries) { filter ->
            val isSelected = selected == filter
            Surface(
                color = if (isSelected) PrimaryBlue else Color.White,
                shape = RoundedCornerShape(50.dp),
                shadowElevation = if (isSelected) 3.dp else 1.dp,
                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.bouncyClick { onSelect(filter) },
            ) {
                Text(
                    text = filter.label,
                    color = if (isSelected) Color.White else InkText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}
