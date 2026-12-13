package com.bibekgc09stack.socialshop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bibekgc09stack.socialshop.data.CartLine
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Product
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@Composable
fun CartItemCard(
    line: CartLine,
    product: Product,
    state: AppState,
    modifier: Modifier = Modifier,
) {
    val shop = MockData.userById(product.shopId)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = product.image,
                contentDescription = product.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEDEFF7)),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = InkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (shop != null) {
                    Text(
                        text = shop.name,
                        fontSize = 11.sp,
                        color = TextGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "₹${product.price}",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )

                Spacer(modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(50.dp))
                        .background(Color(0xFFF7F7FB)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { state.changeQty(line.productId, line.qty - 1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "−",
                            color = PrimaryBlue,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = line.qty.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkText,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { state.changeQty(line.productId, line.qty + 1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "+",
                            color = PrimaryBlue,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹${product.price * line.qty}",
                    fontWeight = FontWeight.ExtraBold,
                    color = InkText,
                    fontSize = 15.sp,
                )
                IconButton(onClick = { state.removeFromCart(line.productId) }) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Remove",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
