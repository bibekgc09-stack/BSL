package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.ProductCard
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@Composable
fun HomeScreen(state: AppState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(
            title = "Welcome, ${state.currentUser.name}",
            subtitle = "Discover trending products",
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "Recommended for you",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color(0xFF212121),
                )
                Text(
                    text = "Products from shops you follow and love",
                    color = TextGrey,
                    fontSize = 14.sp,
                )
            }

            items(MockData.products) { product ->
                ProductCard(
                    product = product,
                    state = state,
                    onClick = { state.selectedProduct = product },
                )
            }
        }
    }
}
