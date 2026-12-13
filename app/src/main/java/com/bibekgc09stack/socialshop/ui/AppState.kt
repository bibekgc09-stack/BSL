package com.bibekgc09stack.socialshop.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bibekgc09stack.socialshop.data.CartLine
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Product
import com.bibekgc09stack.socialshop.data.User

enum class Tab {
    HOME, SHOP, CART, PROFILE
}

/**
 * Poori app ka state — Compose remember se ek hi instance chalta hai.
 * Follow/Unfollow aur Cart ka saara logic yahi hai.
 */
class AppState {

    var currentUser: User by mutableStateOf(MockData.currentUser)

    /** Jin users/shops ko follow kiya hai — sab ek hi set me (id se). */
    var followedIds: Set<String> by mutableStateOf(setOf("shop_1"))

    var cart: List<CartLine> by mutableStateOf(emptyList())

    var selectedProduct: Product? by mutableStateOf(null)

    var tab: Tab by mutableStateOf(Tab.HOME)

    // ---------- Follow ----------

    fun isFollowing(id: String): Boolean = followedIds.contains(id)

    fun toggleFollow(id: String) {
        followedIds = if (followedIds.contains(id)) {
            followedIds - id
        } else {
            followedIds + id
        }
    }

    fun followedShops(): List<User> =
        followedIds.mapNotNull { MockData.userById(it) }.filter { it.isShop }

    fun followedUsersCount(): Int =
        followedIds.count { !MockData.isShop(it) }

    fun followedShopsCount(): Int =
        followedIds.count { MockData.isShop(it) }

    // ---------- Cart ----------

    fun addToCart(product: Product) {
        val existing = cart.find { it.productId == product.id }
        cart = if (existing == null) {
            cart + CartLine(product.id, 1)
        } else {
            cart.map { line ->
                if (line.productId == product.id) line.copy(qty = line.qty + 1) else line
            }
        }
    }

    fun changeQty(productId: String, newQty: Int) {
        if (newQty <= 0) {
            removeFromCart(productId)
        } else {
            cart = cart.map { line ->
                if (line.productId == productId) line.copy(qty = newQty) else line
            }
        }
    }

    fun removeFromCart(productId: String) {
        cart = cart.filter { it.productId != productId }
    }

    fun clearCart() {
        cart = emptyList()
    }

    fun cartItemCount(): Int = cart.sumOf { it.qty }

    fun cartTotal(): Int = cart.sumOf { line ->
        (MockData.productById(line.productId)?.price ?: 0) * line.qty
    }
}
