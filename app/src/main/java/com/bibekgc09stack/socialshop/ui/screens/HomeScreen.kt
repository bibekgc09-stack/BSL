package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Product
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.HomeViewModel
import com.bibekgc09stack.socialshop.ui.QuickFilter
import com.bibekgc09stack.socialshop.ui.Tab
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
import com.bibekgc09stack.socialshop.ui.components.GradientAvatar
import com.bibekgc09stack.socialshop.ui.components.ProductCard
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.DiscountRed
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.TextGrey
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private data class CategoryItem(
    val name: String,
    val emoji: String,
    val colors: List<Color>,
)

private data class BannerItem(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val category: String,
    val colors: List<Color>,
)

private val CATEGORIES = listOf(
    CategoryItem("All", "🛍️", listOf(Color(0xFF4F46E5), Color(0xFFEC4899))),
    CategoryItem("Electronics", "📱", listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))),
    CategoryItem("Fashion", "👗", listOf(Color(0xFFEC4899), Color(0xFFF97316))),
    CategoryItem("Sports", "👟", listOf(Color(0xFF16A34A), Color(0xFF0EA5E9))),
    CategoryItem("Beauty", "💄", listOf(Color(0xFFF59E0B), Color(0xFFEC4899))),
    CategoryItem("Home", "🛋️", listOf(Color(0xFFF97316), Color(0xFFF59E0B))),
)

private val BANNERS = listOf(
    BannerItem("Big Electronics Sale", "Up to 60% OFF on gadgets", "📱", "Electronics", listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))),
    BannerItem("Fashion Fest", "Min. 50% OFF on styles", "👗", "Fashion", listOf(Color(0xFFEC4899), Color(0xFFF97316))),
    BannerItem("Sports Zone", "Starting at just ₹149", "👟", "Sports", listOf(Color(0xFF16A34A), Color(0xFF0EA5E9))),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(state: AppState) {
    // Feed state ViewModel + StateFlow se aata hai (refresh, quick filter, final list)
    val homeViewModel: HomeViewModel = viewModel()
    val uiState by homeViewModel.uiState.collectAsState()

    // Shared filters (search/category/shop) badalte hi feed dobara banao — background thread par
    LaunchedEffect(state.searchQuery, state.selectedCategory, state.shopFilterId) {
        homeViewModel.applyFilters(state)
    }

    val searching = state.searchQuery.isNotBlank()
    val filtered = uiState.products
    val pagerState = rememberPagerState(pageCount = { BANNERS.size })
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showTopFab by remember { derivedStateOf { listState.firstVisibleItemIndex > 2 } }

    // Promo block scroll par collapse hoga — hysteresis ke saath taaki boundary par flicker na ho:
    // 220px se zyada scroll = collapse, 60px se kam = wapas expand.
    var promoCollapsed by remember { mutableStateOf(false) }
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            promoCollapsed = when {
                index > 0 || offset > 220 -> true
                index == 0 && offset < 60 -> false
                else -> promoCollapsed
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        // ---- Fixed header: location + actions + search (hamesha visible) ----
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Deliver to", color = TextGrey, fontSize = 11.sp)
                        Text(text = "Home - 110001", color = InkText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Box {
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = InkText,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(DiscountRed),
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
                                tint = InkText,
                            )
                        }
                    } else {
                        IconButton(onClick = { state.tab = Tab.CART }) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = "Cart",
                                tint = InkText,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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
        }

        // ---- Quick-action chips: hamesha visible, feed turant filter karte hain ----
        QuickChipsRow(
            selected = uiState.quickFilter,
            onSelect = { filter -> homeViewModel.selectQuickFilter(filter, state) },
        )

        // ---- Collapsible promo block: scroll upar = smooth shrink, neeche = wapas expand ----
        AnimatedVisibility(
            visible = !promoCollapsed && !searching,
            enter = expandVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeIn(),
            exit = shrinkVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeOut(),
        ) {
            Column {
                CategoriesSection(state)
                BannerSection(pagerState) { category -> state.selectedCategory = category }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { homeViewModel.refresh(state) },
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
                        item { EmptyResults(state) }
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

@Composable
private fun CategoriesSection(state: AppState) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(top = 18.dp),
    ) {
        items(CATEGORIES) { category ->
            val selected = state.selectedCategory == category.name
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .bouncyClick { state.selectedCategory = category.name },
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(
                            brush = if (selected) {
                                Brush.linearGradient(category.colors)
                            } else {
                                Brush.linearGradient(listOf(Color(0xFFF1F2FA), Color(0xFFF1F2FA)))
                            }
                        )
                        .border(
                            width = if (selected) 0.dp else 1.dp,
                            color = Color(0xFFE5E7EB),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = category.emoji, fontSize = 26.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = category.name,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) PrimaryBlue else InkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BannerSection(pagerState: androidx.compose.foundation.pager.PagerState, onShopNow: (String) -> Unit) {
    LaunchedEffect(pagerState) {
        while (true) {
            delay(3500)
            val next = (pagerState.currentPage + 1) % BANNERS.size
            pagerState.animateScrollToPage(next)
        }
    }
    Column(modifier = Modifier.padding(top = 18.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 12.dp,
        ) { page ->
            val banner = BANNERS[page]
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(banner.colors)),
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = banner.title,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 24.sp,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = banner.subtitle,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(50.dp),
                                shadowElevation = 3.dp,
                                modifier = Modifier.bouncyClick { onShopNow(banner.category) },
                            ) {
                                Text(
                                    text = "Shop Now",
                                    color = PrimaryBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                        Text(text = banner.emoji, fontSize = 56.sp)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            BANNERS.indices.forEach { index ->
                val selected = pagerState.currentPage == index
                val width by animateDpAsState(
                    targetValue = if (selected) 20.dp else 8.dp,
                    animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
                    label = "bannerDot",
                )
                Box(
                    modifier = Modifier
                        .width(width)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (selected) PrimaryBlue else Color(0xFFD1D5DB)),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
        }
    }
}

@Composable
private fun FlashSaleSection(state: AppState) {
    val saleEndMillis = remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 0)
        if (cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        cal.timeInMillis
    }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowMillis = System.currentTimeMillis()
        }
    }
    val remainingSeconds = ((saleEndMillis - nowMillis) / 1000).coerceAtLeast(0)
    val hours = remainingSeconds / 3600
    val minutes = (remainingSeconds % 3600) / 60
    val seconds = remainingSeconds % 60

    Column(modifier = Modifier.padding(top = 22.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "⚡ Flash Sale",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkText,
                modifier = Modifier.weight(1f),
            )
            Text(text = "Ends in", fontSize = 12.sp, color = TextGrey)
            Spacer(modifier = Modifier.width(8.dp))
            TimeBox(hours)
            Text(text = ":", color = InkText, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 3.dp))
            TimeBox(minutes)
            Text(text = ":", color = InkText, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 3.dp))
            TimeBox(seconds)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(MockData.products.take(8)) { product ->
                DealCard(product = product, state = state, onClick = { state.selectedProduct = product })
            }
        }
    }
}

@Composable
private fun TimeBox(value: Long) {
    Surface(
        color = InkText,
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = "%02d".format(value),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .width(36.dp)
                .padding(vertical = 5.dp),
        )
    }
}

@Composable
private fun DealCard(product: Product, state: AppState, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val offPercent = if (product.mrp > product.price) {
        ((product.mrp - product.price) * 100) / product.mrp
    } else 0
    Card(
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .width(152.dp)
            .bouncyClick { onClick() }
            .clip(RoundedCornerShape(18.dp)),
    ) {
        Column {
            Box {
                AsyncImage(
                    model = product.image,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .background(Color(0xFFEDEFF7)),
                )
                if (offPercent > 0) {
                    Surface(
                        color = DiscountRed,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                    ) {
                        Text(
                            text = "-$offPercent%",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "₹${product.price}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkText,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "₹${product.mrp}",
                        fontSize = 10.sp,
                        color = TextGrey,
                        style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        state.addToCart(product)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(text = "ADD", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StoriesSection(state: AppState) {
    Column(modifier = Modifier.padding(top = 22.dp)) {
        Text(
            text = "Shops to follow",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = InkText,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            items(MockData.shops()) { shop ->
                val active = state.shopFilterId == shop.id
                val following = state.isFollowing(shop.id)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.bouncyClick {
                        state.shopFilterId = if (active) null else shop.id
                        state.tab = Tab.SHOP
                    },
                ) {
                    GradientAvatar(url = shop.avatar, sizeDp = 64)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = shop.name,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) PrimaryBlue else InkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (following) "Following" else "Follow",
                        fontSize = 11.sp,
                        color = if (following) PrimaryBlue else TextGrey,
                        fontWeight = if (following) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyResults(state: AppState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0E7FF)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No products found",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InkText,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Search ya category change karke dekho",
            fontSize = 14.sp,
            color = TextGrey,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            color = PrimaryBlue,
            shape = RoundedCornerShape(50.dp),
            shadowElevation = 3.dp,
            modifier = Modifier.bouncyClick { state.clearFilters() },
        ) {
            Text(
                text = "Clear filters",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
            )
        }
    }
}
