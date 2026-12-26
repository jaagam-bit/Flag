package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ParshavDatabase
import com.example.data.ProductCategories
import com.example.data.ProductEntity
import com.example.data.ProductImageResolver
import com.example.data.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

enum class AppScreen {
    STOREFRONT,
    SELLER_DASHBOARD,
}

data class MarketplaceUiState(
    val currentScreen: AppScreen = AppScreen.STOREFRONT,
    val searchQuery: String = "",
    val selectedCategory: String = ProductCategories.HOME,
    val shopLocation: String = MarketplaceViewModel.DEFAULT_LOCATION,
    val sellerCategories: List<String> = ProductCategories.sellerCategories,
    val filterTabs: List<String> = ProductCategories.allFilterTabs,
    val allProducts: List<ProductEntity> = emptyList(),
    val filteredProducts: List<ProductEntity> = emptyList(),
    val isOwnerLoggedIn: Boolean = false,
    val showLoginDialog: Boolean = false,
    val loginError: String? = null,
    val editingProduct: ProductEntity? = null,
    val selectedProductDetail: ProductEntity? = null,
    val pendingDeleteProduct: ProductEntity? = null,
    val scrollToTopTrigger: Int = 0,
)

class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProductRepository(ParshavDatabase.getInstance(application).productDao())
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val currentScreen = MutableStateFlow(AppScreen.STOREFRONT)
    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(ProductCategories.HOME)
    private val shopLocation = MutableStateFlow(
        prefs.getString(KEY_SHOP_LOCATION, DEFAULT_LOCATION).orEmpty().ifBlank { DEFAULT_LOCATION }
    )
    private val sellerCategories = MutableStateFlow(loadSavedCategories())
    private val isOwnerLoggedIn = MutableStateFlow(false)
    private val showLoginDialog = MutableStateFlow(false)
    private val loginError = MutableStateFlow<String?>(null)
    private val editingProduct = MutableStateFlow<ProductEntity?>(null)
    private val selectedProductDetail = MutableStateFlow<ProductEntity?>(null)
    private val pendingDeleteProduct = MutableStateFlow<ProductEntity?>(null)
    private val scrollToTopTrigger = MutableStateFlow(0)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private fun loadSavedCategories(): List<String> {
        val raw = prefs.getString(KEY_CATEGORIES_JSON, null) ?: return ProductCategories.sellerCategories
        return runCatching {
            val arr = JSONArray(raw)
            val list = (0 until arr.length()).mapNotNull { i ->
                arr.optString(i).trim().takeIf { it.isNotEmpty() }
            }
            if (list.isNotEmpty()) list else ProductCategories.sellerCategories
        }.getOrDefault(ProductCategories.sellerCategories)
    }

    private fun persistCategories(categories: List<String>) {
        val arr = JSONArray()
        categories.forEach { arr.put(it) }
        prefs.edit().putString(KEY_CATEGORIES_JSON, arr.toString()).apply()
    }

    private val filterState = combine(
        searchQuery,
        selectedCategory,
        repository.allProducts,
        sellerCategories,
    ) { query, category, products, cats ->
        val trimmed = query.trim().lowercase()
        val isAll = category == ProductCategories.HOME || category == ProductCategories.ALL
        val filtered = products.filter { item ->
            val matchesCat = isAll || item.category == category
            val matchesQuery = trimmed.isEmpty() ||
                item.name.lowercase().contains(trimmed) ||
                item.description.lowercase().contains(trimmed) ||
                item.category.lowercase().contains(trimmed)
            matchesCat && matchesQuery
        }
        FilterBundle(products, filtered, category, cats)
    }

    private val ownerState = combine(
        currentScreen,
        isOwnerLoggedIn,
        showLoginDialog,
        loginError,
        shopLocation,
    ) { screen, loggedIn, loginOpen, err, location ->
        OwnerBundle(screen, loggedIn, loginOpen, err, location)
    }

    private val modalState = combine(
        editingProduct,
        selectedProductDetail,
        pendingDeleteProduct,
        scrollToTopTrigger,
        searchQuery,
    ) { editing, detail, pendingDel, scrollTick, query ->
        ModalBundle(editing, detail, pendingDel, scrollTick, query)
    }

    val uiState: StateFlow<MarketplaceUiState> = combine(
        filterState,
        ownerState,
        modalState,
    ) { filters, owner, modals ->
        MarketplaceUiState(
            currentScreen = owner.screen,
            searchQuery = modals.searchQuery,
            selectedCategory = filters.selectedCategory,
            shopLocation = owner.shopLocation,
            sellerCategories = filters.sellerCategories,
            filterTabs = listOf(ProductCategories.HOME, ProductCategories.ALL) + filters.sellerCategories,
            allProducts = filters.all,
            filteredProducts = filters.filtered,
            isOwnerLoggedIn = owner.isOwnerLoggedIn,
            showLoginDialog = owner.showLoginDialog,
            loginError = owner.loginError,
            editingProduct = modals.editingProduct,
            selectedProductDetail = modals.selectedProductDetail,
            pendingDeleteProduct = modals.pendingDeleteProduct,
            scrollToTopTrigger = modals.scrollToTopTrigger,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MarketplaceUiState(
            shopLocation = shopLocation.value,
            sellerCategories = sellerCategories.value,
            filterTabs = listOf(ProductCategories.HOME, ProductCategories.ALL) + sellerCategories.value,
        ),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun onCategorySelected(category: String) {
        selectedCategory.value = category
        currentScreen.value = AppScreen.STOREFRONT
        if (category == ProductCategories.HOME) {
            searchQuery.value = ""
            scrollToTopTrigger.value += 1
        }
    }

    fun addCustomCategory(rawName: String): String? {
        val cleaned = rawName.trim()
        if (cleaned.isEmpty()) return "Enter a category name."
        if (cleaned.equals(ProductCategories.HOME, ignoreCase = true) ||
            cleaned.equals(ProductCategories.ALL, ignoreCase = true) ||
            sellerCategories.value.any { it.equals(cleaned, ignoreCase = true) }
        ) {
            return "That category already exists."
        }
        val next = sellerCategories.value + cleaned
        sellerCategories.value = next
        persistCategories(next)
        _toastMessage.tryEmit("Category \"$cleaned\" added live!")
        return null
    }

    fun removeCustomCategory(category: String) {
        val current = sellerCategories.value
        if (current.size <= 1) {
            _toastMessage.tryEmit("Keep at least one category")
            return
        }
        val next = current.filterNot { it == category }
        sellerCategories.value = next
        persistCategories(next)
        if (selectedCategory.value == category) {
            selectedCategory.value = ProductCategories.ALL
        }
        _toastMessage.tryEmit("Removed category \"$category\"")
    }

    fun goHome() {
        searchQuery.value = ""
        selectedCategory.value = ProductCategories.HOME
        currentScreen.value = AppScreen.STOREFRONT
        selectedProductDetail.value = null
        scrollToTopTrigger.value += 1
    }

    fun clearFilters() {
        searchQuery.value = ""
        selectedCategory.value = ProductCategories.ALL
    }

    fun openProductDetail(product: ProductEntity) {
        selectedProductDetail.value = product
    }

    fun closeProductDetail() {
        selectedProductDetail.value = null
    }

    fun updateShopLocation(newLocation: String) {
        val cleaned = newLocation.trim()
        if (cleaned.isEmpty()) return
        shopLocation.value = cleaned
        prefs.edit().putString(KEY_SHOP_LOCATION, cleaned).apply()
        _toastMessage.tryEmit("Store location updated to \"$cleaned\"")
    }

    fun openLoginDialog() {
        if (isOwnerLoggedIn.value) {
            currentScreen.value = AppScreen.SELLER_DASHBOARD
        } else {
            loginError.value = null
            showLoginDialog.value = true
        }
    }

    fun closeLoginDialog() {
        loginError.value = null
        showLoginDialog.value = false
    }

    fun attemptOwnerLogin(username: String, password: String) {
        if (username.trim() == DEMO_ADMIN_USER && password == DEMO_ADMIN_PASS) {
            isOwnerLoggedIn.value = true
            loginError.value = null
            showLoginDialog.value = false
            currentScreen.value = AppScreen.SELLER_DASHBOARD
            _toastMessage.tryEmit("Signed in to Business Owner Portal")
        } else {
            loginError.value = "Invalid username or password. Demo: admin / password123"
        }
    }

    fun navigateToStorefront() {
        currentScreen.value = AppScreen.STOREFRONT
    }

    fun navigateToSellerDashboard() {
        if (isOwnerLoggedIn.value) {
            currentScreen.value = AppScreen.SELLER_DASHBOARD
        } else {
            openLoginDialog()
        }
    }

    fun logoutOwner() {
        isOwnerLoggedIn.value = false
        editingProduct.value = null
        currentScreen.value = AppScreen.STOREFRONT
        _toastMessage.tryEmit("Logged out of Owner Portal")
    }

    fun startEditingProduct(product: ProductEntity) {
        editingProduct.value = product
    }

    fun clearEditingProduct() {
        editingProduct.value = null
    }

    fun requestDeleteProduct(product: ProductEntity) {
        pendingDeleteProduct.value = product
    }

    fun cancelDeleteProduct() {
        pendingDeleteProduct.value = null
    }

    fun confirmDeleteProduct() {
        val target = pendingDeleteProduct.value ?: return
        pendingDeleteProduct.value = null
        viewModelScope.launch {
            repository.deleteProduct(target.id)
            if (editingProduct.value?.id == target.id) {
                editingProduct.value = null
            }
            if (selectedProductDetail.value?.id == target.id) {
                selectedProductDetail.value = null
            }
            _toastMessage.tryEmit("Deleted \"${target.name}\"")
        }
    }

    fun saveProduct(
        name: String,
        priceInr: Double,
        category: String,
        description: String,
        imageUrl: String,
        pickedPhotoUri: Uri?,
        editingExisting: ProductEntity?,
    ) {
        viewModelScope.launch {
            val resolvedImage = when {
                pickedPhotoUri != null -> withContext(Dispatchers.IO) {
                    ProductImageResolver.copyPickedPhotoToInternalStorage(
                        getApplication(),
                        pickedPhotoUri,
                    )
                } ?: ProductImageResolver.defaultDrawableForCategory(category)
                imageUrl.isNotBlank() -> imageUrl.trim()
                editingExisting != null -> editingExisting.imageSource
                else -> ProductImageResolver.defaultDrawableForCategory(category)
            }

            if (editingExisting != null) {
                repository.updateProduct(
                    editingExisting.copy(
                        name = name.trim(),
                        priceInr = priceInr,
                        category = category,
                        description = description.trim(),
                        imageSource = resolvedImage,
                    )
                )
                editingProduct.value = null
                _toastMessage.tryEmit("Updated \"${name.trim()}\" live!")
            } else {
                repository.addProduct(
                    ProductEntity(
                        name = name.trim(),
                        priceInr = priceInr,
                        category = category,
                        description = description.trim(),
                        rating = 4.9,
                        reviewCount = 1,
                        imageSource = resolvedImage,
                        badgeTag = "New Arrival",
                        createdAt = System.currentTimeMillis(),
                    )
                )
                _toastMessage.tryEmit("Published \"${name.trim()}\" to catalog!")
            }
        }
    }

    private data class FilterBundle(
        val all: List<ProductEntity>,
        val filtered: List<ProductEntity>,
        val selectedCategory: String,
        val sellerCategories: List<String>,
    )

    private data class OwnerBundle(
        val screen: AppScreen,
        val isOwnerLoggedIn: Boolean,
        val showLoginDialog: Boolean,
        val loginError: String?,
        val shopLocation: String,
    )

    private data class ModalBundle(
        val editingProduct: ProductEntity?,
        val selectedProductDetail: ProductEntity?,
        val pendingDeleteProduct: ProductEntity?,
        val scrollToTopTrigger: Int,
        val searchQuery: String,
    )

    companion object {
        private const val PREFS_NAME = "parshav_store_prefs"
        private const val KEY_SHOP_LOCATION = "shop_location"
        private const val KEY_CATEGORIES_JSON = "custom_categories_json"
        const val DEFAULT_LOCATION = "Chandni Chowk, Delhi"
        const val DEMO_ADMIN_USER = "admin"
        const val DEMO_ADMIN_PASS = "password123"
    }
}
