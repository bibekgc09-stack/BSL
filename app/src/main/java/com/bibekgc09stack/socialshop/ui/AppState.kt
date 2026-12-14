package com.bibekgc09stack.socialshop.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bibekgc09stack.socialshop.data.Address
import com.bibekgc09stack.socialshop.data.CartLine
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Order
import com.bibekgc09stack.socialshop.data.Product
import com.bibekgc09stack.socialshop.data.User
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class Tab {
    HOME, SHOP, VIDEOS, CART, PROFILE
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

    var orders: List<Order> by mutableStateOf(emptyList())

    var addresses: List<Address> by mutableStateOf(
        listOf(
            Address(
                name = "Alex Johnson",
                line = "H-42, Green Park, New Delhi",
                pincode = "110016",
                type = "Home",
            ),
            Address(
                name = "Alex Johnson",
                line = "Connaught Place, New Delhi",
                pincode = "110001",
                type = "Office",
            ),
        )
    )

    var selectedAddressIndex: Int by mutableStateOf(0)

    var showCheckout: Boolean by mutableStateOf(false)

    var showSuccess: Boolean by mutableStateOf(false)

    var showWishlist: Boolean by mutableStateOf(false)

    var showOrders: Boolean by mutableStateOf(false)

    var showAddresses: Boolean by mutableStateOf(false)

    var lastOrderId: String by mutableStateOf("")

    var isRefreshing: Boolean by mutableStateOf(false)

    var toastMessage: String? by mutableStateOf(null)

    var toastActionLabel: String? by mutableStateOf(null)

    var toastId: Int by mutableStateOf(0)

    fun showToast(message: String, actionLabel: String? = null) {
        toastMessage = message
        toastActionLabel = actionLabel
        toastId += 1
    }

    fun clearToast() {
        toastMessage = null
        toastActionLabel = null
    }

    // ---------- Follow ----------

    fun isFollowing(id: String): Boolean = followedIds.contains(id)

    fun toggleFollow(id: String) {
        val nowFollowing = !followedIds.contains(id)
        followedIds = if (nowFollowing) {
            followedIds + id
        } else {
            followedIds - id
        }
        val name = MockData.userById(id)?.name ?: "Shop"
        showToast(if (nowFollowing) "Following $name" else "Unfollowed $name")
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

    fun likedProducts(): List<Product> =
        MockData.products.filter { likedIds.contains(it.id) }

    // ---------- Filters ----------

    fun clearFilters() {
        searchQuery = ""
        selectedCategory = "All"
        shopFilterId = null
    }

    /** Saare filters ek saath reset — quick chip bhi ViewModel me reset hota hai. */
    fun clearAllFilters() {
        clearFilters()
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
        showToast("Added to cart • ${product.title}", actionLabel = "View Cart")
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

    // ---------- Address & Orders ----------

    fun addAddress(address: Address) {
        addresses = addresses + address
        selectedAddressIndex = addresses.lastIndex
    }

    fun placeOrder(paymentMethod: String) {
        val orderId = "OD" + (System.currentTimeMillis() % 100000000L)
        val dateStr = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(Calendar.getInstance().time)
        val delivery = if (cartTotal() >= 499 || cartTotal() == 0) 0 else 49
        val order = Order(
            id = orderId,
            items = cart,
            total = cartTotal() + delivery,
            addressIndex = selectedAddressIndex,
            paymentMethod = paymentMethod,
            dateLabel = dateStr,
        )
        orders = listOf(order) + orders
        lastOrderId = orderId
        clearCart()
    }
}
