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

class AppState {

    var currentUser: User by mutableStateOf(MockData.currentUser)

    var followedIds: Set<String> by mutableStateOf(setOf("shop_1"))

    var likedIds: Set<String> by mutableStateOf(emptySet())

    var cart: List<CartLine> by mutableStateOf(emptyList())

    var selectedProduct: Product? by mutableStateOf(null)

    var tab: Tab by mutableStateOf(Tab.HOME)

    var searchQuery: String by mutableStateOf("")

    var selectedCategory: String by mutableStateOf("All")

    var shopFilterId: String? by mutableStateOf(null)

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

    // ---------- Like / Wishlist ----------

    fun isLiked(id: String): Boolean = likedIds.contains(id)

    fun toggleLike(id: String) {
        likedIds = if (likedIds.contains(id)) {
            likedIds - id
        } else {
            likedIds + id
        }
    }

    // ---------- Filters ----------

    fun clearFilters() {
        searchQuery = ""
        selectedCategory = "All"
        shopFilterId = null
    }

    fun filteredProducts(): List<Product> {
        val q = searchQuery.trim().lowercase()
        return MockData.products.filter { p ->
            val categoryOk = selectedCategory == "All" || p.category == selectedCategory
            val shopOk = shopFilterId == null || p.shopId == shopFilterId
            val queryOk = q.isEmpty() ||
                p.title.contains(q, ignoreCase = true) ||
                p.category.contains(q, ignoreCase = true) ||
                p.description.contains(q, ignoreCase = true)
            categoryOk && shopOk && queryOk
        }
    }

    // ---------- Cart ----------

    fun addToCart(product: Product, qty: Int = 1) {
        val existing = cart.find { it.productId == product.id }
        cart = if (existing == null) {
            cart + CartLine(product.id, qty)
        } else {
            cart.map { line ->
                if (line.productId == product.id) line.copy(qty = line.qty + qty) else line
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
