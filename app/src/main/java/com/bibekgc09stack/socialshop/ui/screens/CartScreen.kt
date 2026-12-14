package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.Tab
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.CartItemCard
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SuccessGreen
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

private const val FREE_DELIVERY_THRESHOLD = 499
private const val DELIVERY_CHARGE = 49

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CartScreen(state: AppState) {
    var showOrderPlaced by remember { mutableStateOf(false) }
    val count = state.cartItemCount()
    val subtotal = state.cartTotal()
    val savings = state.cart.sumOf { line ->
        val p = MockData.productById(line.productId)
        if (p != null) (p.mrp - p.price) * line.qty else 0
    }
    val deliveryCharge = if (subtotal >= FREE_DELIVERY_THRESHOLD || subtotal == 0) 0 else DELIVERY_CHARGE
    val grandTotal = subtotal + deliveryCharge
    val progress = (subtotal.toFloat() / FREE_DELIVERY_THRESHOLD.toFloat()).coerceIn(0f, 1f)
    val subtitle = if (count == 1) "1 item in cart" else "$count items in cart"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(title = "Your Cart", subtitle = subtitle)

        if (state.cart.isEmpty()) {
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
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(52.dp),
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Your cart is empty",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkText,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Kuch achha sa add karo! Products explore karo",
                    color = TextGrey,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { state.tab = Tab.SHOP },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                ) {
                    Text(
                        text = "Browse Products",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(state.cart, key = { _, line -> line.productId }) { index, line ->
                    val product = MockData.productById(line.productId)
                    if (product != null) {
                        EntranceBox(index = index, modifier = Modifier.animateItem()) {
                            CartItemCard(line = line, product = product, state = state)
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (subtotal >= FREE_DELIVERY_THRESHOLD) {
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
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = "You've unlocked FREE delivery!",
                                color = SuccessGreen,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else {
                        Text(
                            text = "Add ₹${FREE_DELIVERY_THRESHOLD - subtotal} more for FREE delivery",
                            color = InkText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50.dp)),
                            color = SuccessGreen,
                            trackColor = Color(0xFFE5E7EB),
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = Color(0xFFEEF0F6))
                    Spacer(modifier = Modifier.height(14.dp))

                    PriceRow(label = "Subtotal", value = "₹$subtotal")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = "Delivery", color = TextGrey, fontSize = 14.sp)
                        if (deliveryCharge == 0) {
                            Text(text = "FREE", color = SuccessGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text(text = "₹$deliveryCharge", color = InkText, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFFEEF0F6))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Grand Total",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText,
                        )
                        Text(
                            text = "₹$grandTotal",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryBlue,
                            modifier = Modifier.animateContentSize(
                                spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
                            ),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "You're saving on this order",
                            color = SuccessGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "₹$savings",
                            color = SuccessGreen,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { showOrderPlaced = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    ) {
                        Text(
                            text = "Place Order  •  ₹$grandTotal",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    if (showOrderPlaced) {
        AlertDialog(
            onDismissRequest = { showOrderPlaced = false },
            title = { Text("Order placed") },
            text = { Text("Dhanyavaad! Demo order successfully placed. Grand total: ₹$grandTotal") },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.clearCart()
                        showOrderPlaced = false
                    },
                ) {
                    Text("OK")
                }
            },
        )
    }
}

@Composable
private fun PriceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = TextGrey, fontSize = 14.sp)
        Text(text = value, color = InkText, fontSize = 14.sp)
    }
}
