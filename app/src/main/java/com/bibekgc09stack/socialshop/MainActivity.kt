package com.bibekgc09stack.socialshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.bibekgc09stack.socialshop.ui.AppState
import com.bibekgc09stack.socialshop.ui.Tab
import com.bibekgc09stack.socialshop.ui.screens.CartScreen
import com.bibekgc09stack.socialshop.ui.screens.HomeScreen
import com.bibekgc09stack.socialshop.ui.screens.ProductDetailScreen
import com.bibekgc09stack.socialshop.ui.screens.ProfileScreen
import com.bibekgc09stack.socialshop.ui.screens.ShopScreen
import com.bibekgc09stack.socialshop.ui.theme.SocialShopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SocialShopTheme {
                SocialShopApp()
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
        TabItem(Tab.SHOP, "Shop", Icons.Filled.List),
        TabItem(Tab.CART, "Cart", Icons.Filled.ShoppingCart),
        TabItem(Tab.PROFILE, "Profile", Icons.Filled.Person),
    )

    val selected = state.selectedProduct

    BackHandler(enabled = selected != null) {
        state.selectedProduct = null
    }

    Scaffold(
        bottomBar = {
            if (selected == null) {
                NavigationBar {
                    tabs.forEach { item ->
                        NavigationBarItem(
                            selected = state.tab == item.tab,
                            onClick = { state.tab = item.tab },
                            icon = {
                                if (item.tab == Tab.CART && state.cartItemCount() > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text(state.cartItemCount().toString())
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
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (selected != null) {
                ProductDetailScreen(state = state, product = selected)
            } else {
                when (state.tab) {
                    Tab.HOME -> HomeScreen(state)
                    Tab.SHOP -> ShopScreen(state)
                    Tab.CART -> CartScreen(state)
                    Tab.PROFILE -> ProfileScreen(state)
                }
            }
        }
    }
}
