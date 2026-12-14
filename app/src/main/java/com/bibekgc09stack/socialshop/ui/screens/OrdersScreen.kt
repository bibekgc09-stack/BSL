package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.Tab
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SuccessGreen
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrdersScreen(state: AppState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(
            title = "My Orders",
            subtitle = if (state.orders.isEmpty()) "No orders yet" else "${state.orders.size} orders",
            onBack = { state.showOrders = false },
        )

        if (state.orders.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE0E7FF)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.List,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(52.dp),
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "No orders yet",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkText,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "When you place an order, it will appear here.",
                    color = TextGrey,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        state.showOrders = false
                        state.tab = Tab.HOME
                    },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                ) {
                    Text(
                        text = "Start Shopping",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(state.orders, key = { _, order -> order.id }) { index, order ->
                    EntranceBox(index = index, modifier = Modifier.animateItem()) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = order.id, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InkText)
                                        Text(text = order.dateLabel, fontSize = 12.sp, color = TextGrey)
                                    }
                                    Surface(
                                        color = Color(0xFFDCFCE7),
                                        shape = RoundedCornerShape(50.dp),
                                    ) {
                                        Text(
                                            text = "Placed",
                                            color = SuccessGreen,
                                            fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    order.items.forEach { line ->
                                        val product = MockData.productById(line.productId)
                                        if (product != null) {
                                            AsyncImage(
                                                model = product.image,
                                                contentDescription = product.title,
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0xFFEDEFF7)),
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Items: ${order.items.sumOf { it.qty }} • ${order.paymentMethod}",
                                    fontSize = 13.sp,
                                    color = TextGrey,
                                )
                                val address = state.addresses.getOrNull(order.addressIndex)
                                if (address != null) {
                                    Text(
                                        text = "Deliver to: ${address.name}, ${address.line} - ${address.pincode}",
                                        fontSize = 12.sp,
                                        color = TextGrey,
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color(0xFFEEF0F6))
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(text = "Total paid", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                                    Text(text = "₹${order.total}", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
