package com.bibekgc09stack.socialshop.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Quick-action chips jo feed ko turant filter karte hain (YouTube/Flipkart style). */
enum class QuickFilter(val label: String) {
    ALL("All"),
    FAST_DELIVERY("Fast Delivery"),
    TRENDING("Trending"),
    DEALS("Deals"),
    NEW("New"),
}

/**
 * Home feed ka immutable UI state.
 * UI sirf isko observe karta hai (collectAsState) — koi bhi change yahan se
 * StateFlow ke through aata hai, screen kabhi block nahi hoti.
 */
data class HomeUiState(
    val products: List<Product> = MockData.products,
    val isRefreshing: Boolean = false,
    val quickFilter: QuickFilter = QuickFilter.ALL,
)

/**
 * Home feed ka ViewModel.
 *
 * - Feed filtering [Dispatchers.Default] par hoti hai (main thread free).
 * - Pull-to-refresh [refresh] se chalta hai — asal app me yahan network call
 *   IO dispatcher par hogi, filtering Default par.
 * - Search / category / shop filters shared [AppState] se aate hain kyunki
 *   Explore screen bhi unhi ko use karti hai; yahan sirf feed-specific state
 *   (quick filter + refreshing + final list) rakha hai.
 */
class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Chip select hone par quick filter badlo aur feed dobara banao. */
    fun selectQuickFilter(filter: QuickFilter, appState: AppState) {
        _uiState.update { it.copy(quickFilter = filter) }
        applyFilters(appState)
    }

    /** Search / category / shop change par feed update karo (bina spinner ke). */
    fun applyFilters(appState: AppState) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                applyQuickFilter(appState.filteredProducts(), _uiState.value.quickFilter)
            }
            _uiState.update { it.copy(products = result) }
        }
    }

    /** Pull-to-refresh: spinner dikhao, delay (network simulate), phir fresh list lagao. */
    fun refresh(appState: AppState) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            delay(1200)
            val result = withContext(Dispatchers.Default) {
                applyQuickFilter(appState.filteredProducts(), _uiState.value.quickFilter)
            }
            _uiState.update { it.copy(products = result, isRefreshing = false) }
        }
    }

    private fun applyQuickFilter(products: List<Product>, filter: QuickFilter): List<Product> {
        return when (filter) {
            QuickFilter.ALL -> products
            // ₹499+ wale products free-delivery eligible hain (cart threshold ke hisab se)
            QuickFilter.FAST_DELIVERY -> products.filter { it.price >= 499 }
            QuickFilter.TRENDING -> products.filter { it.rating >= 4.5f }.sortedByDescending { it.rating }
            QuickFilter.DEALS -> products.filter { product ->
                val off = if (product.mrp > product.price) {
                    ((product.mrp - product.price) * 100) / product.mrp
                } else 0
                off >= 40
            }
            // Catalog ke last products ko "new arrivals" mana hai (p10, p11, p12, p13)
            QuickFilter.NEW -> products.filter { product ->
                val number = product.id.removePrefix("p").toIntOrNull() ?: 0
                number >= 10
            }
        }
    }
}
