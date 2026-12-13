package com.bibekgc09stack.socialshop.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.theme.GradientPrimary
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.TextGrey
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Smooth image: load hone pe soft fade-in, optimized size pe decode, flicker nahi. */
@Composable
fun SmoothImage(
    url: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    requestSize: Int = 600,
) {
    val context = LocalContext.current
    var loaded by remember(url) { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (loaded) 1f else 0f,
        animationSpec = tween(350),
        label = "smoothImage",
    )
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(url)
            .size(requestSize, requestSize)
            .build(),
        contentDescription = null,
        contentScale = contentScale,
        modifier = modifier,
        loading = {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFEDEFF7)))
        },
        error = {
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xFFEDEFF7)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "🖼️", fontSize = 22.sp)
            }
        },
        success = { success ->
            LaunchedEffect(Unit) { loaded = true }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(alpha = alpha),
            ) {
                AsyncImage(
                    painter = success.painter,
                    contentDescription = null,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
    )
}

@Composable
fun AvatarCircle(
    url: String,
    sizeDp: Int,
    modifier: Modifier = Modifier,
) {
    SmoothImage(
        url = url,
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color(0xFFEDEFF7)),
        requestSize = 200,
    )
}

@Composable
fun GradientAvatar(
    url: String,
    sizeDp: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(GradientPrimary)
            .padding(3.dp),
        contentAlignment = Alignment.Center,
    ) {
        SmoothImage(
            url = url,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color.White),
            requestSize = 200,
        )
    }
}

@Composable
fun CategoryChipsRow(state: AppState, modifier: Modifier = Modifier) {
    val categories = listOf("All") + MockData.products.map { it.category }.distinct()
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(categories) { category ->
            val selected = state.selectedCategory == category
            Surface(
                color = if (selected) PrimaryBlue else Color.White,
                shape = RoundedCornerShape(50.dp),
                shadowElevation = if (selected) 3.dp else 1.dp,
                border = if (selected) null else BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.bouncyClick { state.selectedCategory = category },
            ) {
                Text(
                    text = category,
                    color = if (selected) Color.White else InkText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProductsGrid(state: AppState, modifier: Modifier = Modifier) {
    val products = state.filteredProducts()
    val scope = rememberCoroutineScope()

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = {
            scope.launch {
                state.isRefreshing = true
                delay(700)
                state.isRefreshing = false
            }
        },
        modifier = modifier,
    ) {
        if (products.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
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
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(products, key = { _, product -> product.id }) { index, product ->
                    EntranceBox(index = index, modifier = Modifier.animateItem()) {
                        ProductCard(
                            product = product,
                            state = state,
                            onClick = { state.selectedProduct = product },
                        )
                    }
                }
            }
        }
    }
}
