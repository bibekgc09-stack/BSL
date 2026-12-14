package com.bibekgc09stack.socialshop.ui

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibekgc09stack.socialshop.data.MockData
import com.bibekgc09stack.socialshop.data.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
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
 * UI sirf isko observe karta hai (collectAsState) — har change yahan se
 * [StateFlow] ke through aata hai, screen kabhi block nahi hoti.
 */
data class HomeUiState(
    val products: List<Product> = MockData.products,
    val isRefreshing: Boolean = false,
    val quickFilter: QuickFilter = QuickFilter.ALL,
)

/** Saare active filters ek saath — derivation isi ek jagah se hoti hai, isliye koi mismatch nahi hota. */
private data class FeedInput(
    val searchQuery: String,
    val category: String,
    val shopFilterId: String?,
    val quickFilter: QuickFilter,
)

/**
 * Home feed ka ViewModel.
 *
 * Deterministic derivation: shared filters ([AppState] ke snapshot fields) ko
 * [snapshotFlow] se flow me badla gaya hai, phir [combine] karke quick-filter
 * flow ke saath joda hai. Usi ek jagah ([filterProducts]) se final list banti hai —
 * isliye search + category + shop + quick chip ka koi bhi combination hamesha
 * saaf, predictable result deta hai. Filtering [Dispatchers.Default] par hoti hai.
 */
class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _quickFilter = MutableStateFlow(QuickFilter.ALL)

    // Bind ek hi baar hota hai (HomeScreen se LaunchedEffect(Unit) me call hota hai)
    private var bound = false

    fun bind(appState: AppState) {
        if (bound) return
        bound = true
        viewModelScope.launch {
            combine(
                snapshotFlow {
                    Triple(appState.searchQuery, appState.selectedCategory, appState.shopFilterId)
                },
                _quickFilter,
            ) { (search, category, shop), quick ->
                FeedInput(search, category, shop, quick)
            }
                .distinctUntilChanged()
                .collectLatest { input ->
                    val result = withContext(Dispatchers.Default) { filterProducts(input) }
                    _uiState.update { it.copy(products = result, quickFilter = input.quickFilter) }
                }
        }
    }

    /** Chip select: sirf quick-filter flow badlo, combine collector khud feed update karega. */
    fun selectQuickFilter(filter: QuickFilter) {
        _quickFilter.value = filter
    }

    /**
     * Saare filters ek saath reset: search + category + shop (AppState) AUR quick chip.
     * Iske baad feed hamesha full list par wapas aati hai — khaali screen par atakna khatam.
     */
    fun clearAllFilters(appState: AppState) {
        appState.clearFilters()
        _quickFilter.value = QuickFilter.ALL
    }

    /** Pull-to-refresh: spinner dikhao, delay (network simulate), phir fresh list lagao. */
    fun refresh(appState: AppState) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            delay(1200)
            val input = FeedInput(
                searchQuery = appState.searchQuery,
                category = appState.selectedCategory,
                shopFilterId = appState.shopFilterId,
                quickFilter = _quickFilter.value,
            )
            val result = withContext(Dispatchers.Default) { filterProducts(input) }
            _uiState.update { it.copy(products = result, quickFilter = input.quickFilter, isRefreshing = false) }
        }
    }

    /** Ek hi derivation: pehle shared filters (search/category/shop), phir quick chip. */
    private fun filterProducts(input: FeedInput): List<Product> {
        val q = input.searchQuery.trim().lowercase()
        val shared = MockData.products.filter { p ->
            val categoryOk = input.category == "All" || p.category == input.category
            val shopOk = input.shopFilterId == null || p.shopId == input.shopFilterId
            val queryOk = q.isEmpty() ||
                p.title.contains(q, ignoreCase = true) ||
                p.category.contains(q, ignoreCase = true) ||
                p.description.contains(q, ignoreCase = true)
            categoryOk && shopOk && queryOk
        }
        return applyQuickFilter(shared, input.quickFilter)
    }

    private fun applyQuickFilter(products: List<Product>, filter: QuickFilter): List<Product> {
        return when (filter) {
            QuickFilter.ALL -> products
            // ₹499+ wale products free-delivery eligible hain (cart threshold ke hisab se)
            QuickFilter.FAST_DELIVERY -> products.filter { it.price >= 499 }
            QuickFilter.TRENDING -> products.filter { it.rating >= 4.5f }.sortedByDescending { it.rating }
            QuickFilter.DEALS -> products.filter { product ->
                val off = discountPercent(product)
                off >= 40
            }
            // Catalog ke last products ko "new arrivals" mana hai (p10, p11, p12, p13)
            QuickFilter.NEW -> products.filter { product ->
                val number = product.id.removePrefix("p").toIntOrNull() ?: 0
                number >= 10
            }
        }
    }

    private fun discountPercent(product: Product): Int =
        if (product.mrp > product.price) ((product.mrp - product.price) * 100) / product.mrp else 0
}
