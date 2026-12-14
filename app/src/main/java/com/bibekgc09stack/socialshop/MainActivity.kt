package com.bibekgc09stack.socialshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.Tab
import com.bibekgc09stack.socialshop.ui.screens.AddressesScreen
import com.bibekgc09stack.socialshop.ui.screens.CartScreen
import com.bibekgc09stack.socialshop.ui.screens.CheckoutScreen
import com.bibekgc09stack.socialshop.ui.screens.HomeScreen
import com.bibekgc09stack.socialshop.ui.screens.OrderSuccessScreen
import com.bibekgc09stack.socialshop.ui.screens.OrdersScreen
import com.bibekgc09stack.socialshop.ui.screens.ProductDetailScreen
import com.bibekgc09stack.socialshop.ui.screens.ProfileScreen
import com.bibekgc09stack.socialshop.ui.screens.ShopScreen
import com.bibekgc09stack.socialshop.ui.screens.SplashScreen
import com.bibekgc09stack.socialshop.ui.screens.VideosScreen
import com.bibekgc09stack.socialshop.ui.screens.WishlistScreen
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SocialShopTheme
import com.bibekgc09stack.socialshop.ui.theme.TextGrey
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SocialShopTheme {
                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(1900)
                    showSplash = false
                }
                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(350))
                    },
                    label = "splash-transition",
                ) { splash ->
                    if (splash) {
                        SplashScreen()
                    } else {
                        SocialShopApp()
                    }
                }
            }
        }
    }
}

private data class TabItem(
    val tab: Tab,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun SocialShopApp() {
    val state = remember { AppState() }

    val tabs = listOf(
        TabItem(Tab.HOME, "Home", Icons.Filled.Home),
        TabItem(Tab.SHOP, "Explore", Icons.Filled.Search),
        TabItem(Tab.VIDEOS, "Video", Icons.Filled.PlayArrow),
        TabItem(Tab.CART, "Cart", Icons.Filled.ShoppingCart),
        TabItem(Tab.PROFILE, "Profile", Icons.Filled.Person),
    )

    val selected = state.selectedProduct
    val overlayKey: String? = when {
        selected != null -> "detail:${selected.id}"
        state.showCheckout -> "checkout"
        state.showSuccess -> "success"
        state.showWishlist -> "wishlist"
        state.showOrders -> "orders"
        state.showAddresses -> "addresses"
        else -> null
    }

    BackHandler(enabled = overlayKey != null) {
        when (overlayKey) {
            "checkout" -> state.showCheckout = false
            "success" -> {
                state.showSuccess = false
                state.tab = Tab.HOME
            }
            "wishlist" -> state.showWishlist = false
            "orders" -> state.showOrders = false
            "addresses" -> state.showAddresses = false
            else -> state.selectedProduct = null
        }
    }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = overlayKey == null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            ) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp,
                ) {
                    tabs.forEach { item ->
                        NavigationBarItem(
                            selected = state.tab == item.tab,
                            onClick = { state.tab = item.tab },
                            icon = {
                                if (item.tab == Tab.CART && state.cartItemCount() > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text(
                                                    text = state.cartItemCount().toString(),
                                                    modifier = Modifier.animateContentSize(
                                                        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
                                                    ),
                                                )
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontWeight = if (state.tab == item.tab) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = PrimaryBlue,
                                indicatorColor = PrimaryBlue,
                                unselectedIconColor = TextGrey,
                                unselectedTextColor = TextGrey,
                            ),
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            AnimatedContent(
                targetState = overlayKey,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(260)) +
                        scaleIn(initialScale = 0.94f, animationSpec = tween(260)) +
                        slideInVertically(animationSpec = tween(260)) { it / 10 }) togetherWith
                        (fadeOut(animationSpec = tween(180)) +
                            scaleOut(targetScale = 0.97f, animationSpec = tween(180)))
                },
                label = "overlay-transition",
            ) { key ->
                when {
                    key?.startsWith("detail") == true -> {
                        val productId = key.substringAfter(":")
                        val product = MockData.productById(productId)
                        if (product != null) {
                            ProductDetailScreen(state = state, product = product)
                        } else {
                            TabsContent(state)
                        }
                    }
                    key == "checkout" -> CheckoutScreen(state)
                    key == "success" -> OrderSuccessScreen(state)
                    key == "wishlist" -> WishlistScreen(state)
                    key == "orders" -> OrdersScreen(state)
                    key == "addresses" -> AddressesScreen(state)
                    else -> TabsContent(state)
                }
            }
        }
    }
}

@Composable
private fun TabsContent(state: AppState) {
    AnimatedContent(
        targetState = state.tab,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
        },
        label = "tab-transition",
    ) { currentTab ->
        when (currentTab) {
            Tab.HOME -> HomeScreen(state)
            Tab.SHOP -> ShopScreen(state)
            Tab.VIDEOS -> VideosScreen(state)
            Tab.CART -> CartScreen(state)
            Tab.PROFILE -> ProfileScreen(state)
        }
    }
}
