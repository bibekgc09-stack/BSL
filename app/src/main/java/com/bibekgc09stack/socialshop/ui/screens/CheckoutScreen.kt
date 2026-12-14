package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SuccessGreen
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

private const val FREE_DELIVERY_THRESHOLD = 499
private const val DELIVERY_CHARGE = 49

@Composable
fun CheckoutScreen(state: AppState) {
    var selectedPayment by remember { mutableStateOf("Cash on Delivery") }
    var showAddDialog by remember { mutableStateOf(false) }
    val subtotal = state.cartTotal()
    val deliveryCharge = if (subtotal >= FREE_DELIVERY_THRESHOLD || subtotal == 0) 0 else DELIVERY_CHARGE
    val savings = state.cart.sumOf { line ->
        val p = MockData.productById(line.productId)
        if (p != null) (p.mrp - p.price) * line.qty else 0
    }
    val grandTotal = subtotal + deliveryCharge

    val paymentOptions = listOf(
        "UPI" to "GPay, PhonePe, Paytm accepted",
        "Credit / Debit Card" to "Visa, Mastercard, RuPay",
        "Cash on Delivery" to "Pay when your order arrives",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(
            title = "Checkout",
            subtitle = "Review & place your order",
            onBack = { state.showCheckout = false },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(text = "Delivery Address", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = InkText)
            }

            itemsIndexed(state.addresses, key = { _, address -> address.line + address.pincode }) { index, address ->
                EntranceBox(index = index) {
                    AddressCard(
                        address = address,
                        selected = state.selectedAddressIndex == index,
                        onClick = { state.selectedAddressIndex = index },
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Add new address", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(text = "Payment Method", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkText)
                        Spacer(modifier = Modifier.height(14.dp))
                        paymentOptions.forEach { option ->
                            val selected = selectedPayment == option.first
                            Surface(
                                color = if (selected) Color(0xFFE0E7FF) else Color.White,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) PrimaryBlue else Color(0xFFE5E7EB),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bouncyClick { selectedPayment = option.first },
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) PrimaryBlue else Color.White)
                                            .border(2.dp, PrimaryBlue, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = option.first, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                                        Text(text = option.second, fontSize = 12.sp, color = TextGrey)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(text = "Price Details", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkText)
                        Spacer(modifier = Modifier.height(14.dp))
                        CheckoutPriceRow(label = "Subtotal", value = "₹$subtotal")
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
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(text = "You're saving", color = SuccessGreen, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(text = "₹$savings", color = SuccessGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color(0xFFEEF0F6))
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "Grand Total", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkText)
                            Text(text = "₹$grandTotal", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryBlue)
                        }
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Button(
                onClick = {
                    state.placeOrder(selectedPayment)
                    state.showCheckout = false
                    state.showSuccess = true
                },
                enabled = state.cart.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Text(text = "Place Order  •  ₹$grandTotal", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showAddDialog) {
        AddAddressDialog(
            onDismiss = { showAddDialog = false },
            onSave = { address ->
                state.addAddress(address)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun CheckoutPriceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = TextGrey, fontSize = 14.sp)
        Text(text = value, color = InkText, fontSize = 14.sp)
    }
}
