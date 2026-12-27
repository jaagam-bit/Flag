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
import java.security.MessageDigest
import java.security.SecureRandom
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
import org.json.JSONObject

enum class AppScreen {
    STOREFRONT,
    SELLER_DASHBOARD,
}

data class CartItemUi(
    val product: ProductEntity,
    val quantity: Int,
) {
    val lineTotal: Double get() = product.priceInr * quantity
}

data class UpdateLogEntry(
    val id: Long,
    val action: String,
    val detail: String,
    val timestamp: Long,
)

data class MarketplaceUiState(
    val currentScreen: AppScreen = AppScreen.STOREFRONT,
    val searchQuery: String = "",
    val selectedCategory: String = ProductCategories.HOME,
    val shopLocation: String = MarketplaceViewModel.DEFAULT_LOCATION,
    val sellerCategories: List<String> = ProductCategories.sellerCategories,
    val filterTabs: List<String> = ProductCategories.allFilterTabs,
    val allProducts: List<ProductEntity> = emptyList(),
    val filteredProducts: List<ProductEntity> = emptyList(),
    val cartQuantities: Map<Long, Int> = emptyMap(),
    val cartItems: List<CartItemUi> = emptyList(),
    val totalCartCount: Int = 0,
    val cartEstimatedTotal: Double = 0.0,
    val updateLogs: List<UpdateLogEntry> = emptyList(),
    val lastUpdatedAt: Long? = null,
    val isOwnerLoggedIn: Boolean = false,
    val showLoginDialog: Boolean = false,
    val loginError: String? = null,
    val otpExpiresAt: Long? = null,
    val generatedOtpPreview: String? = null,
    val otpStatusMessage: String? = null,
    val otpError: String? = null,
    val editingProduct: ProductEntity? = null,
    val selectedProductDetail: ProductEntity? = null,
    val pendingDeleteProduct: ProductEntity? = null,
    val scrollToTopTrigger: Int = 0,
)

class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProductRepository(ParshavDatabase.getInstance(application).productDao())
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val secureRandom = SecureRandom()

    private val currentScreen = MutableStateFlow(AppScreen.STOREFRONT)
    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(ProductCategories.HOME)
    private val shopLocation = MutableStateFlow(
        prefs.getString(KEY_SHOP_LOCATION, DEFAULT_LOCATION).orEmpty().ifBlank { DEFAULT_LOCATION }
    )
    private val sellerCategories = MutableStateFlow(loadSavedCategories())
    private val cartQuantities = MutableStateFlow(loadSavedCart())
    private val updateLogs = MutableStateFlow(loadSavedLogs())

    private val isOwnerLoggedIn = MutableStateFlow(false)
    private val showLoginDialog = MutableStateFlow(false)
    private val loginError = MutableStateFlow<String?>(null)
    private val otpState = MutableStateFlow(OtpState())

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

    private fun loadSavedCart(): Map<Long, Int> {
        val raw = prefs.getString(KEY_CART_JSON, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val id = k.toLongOrNull() ?: continue
                    val qty = obj.optInt(k, 0)
                    if (qty > 0) put(id, qty)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun persistCart(cart: Map<Long, Int>) {
        val obj = JSONObject()
        cart.forEach { (id, qty) ->
            if (qty > 0) obj.put(id.toString(), qty)
        }
        prefs.edit().putString(KEY_CART_JSON, obj.toString()).apply()
    }

    private fun loadSavedLogs(): List<UpdateLogEntry> {
        val raw = prefs.getString(KEY_LOGS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                UpdateLogEntry(
                    id = obj.optLong("id", i.toLong()),
                    action = obj.optString("action", "Updated"),
                    detail = obj.optString("detail", ""),
                    timestamp = obj.optLong("timestamp", 0L),
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistLogs(logs: List<UpdateLogEntry>) {
        val arr = JSONArray()
        logs.forEach { entry ->
            arr.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("action", entry.action)
                    .put("detail", entry.detail)
                    .put("timestamp", entry.timestamp)
            )
        }
        prefs.edit().putString(KEY_LOGS_JSON, arr.toString()).apply()
    }

    private fun recordUpdate(action: String, detail: String) {
        val now = System.currentTimeMillis()
        val entry = UpdateLogEntry(
            id = now * 1000L + secureRandom.nextInt(1000),
            action = action,
            detail = detail,
            timestamp = now,
        )
        val next = (listOf(entry) + updateLogs.value).take(50)
        updateLogs.value = next
        persistLogs(next)
    }

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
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

    private val extraState = combine(
        cartQuantities,
        updateLogs,
        otpState,
    ) { cart, logs, otp ->
        ExtraBundle(cart, logs, otp)
    }

    val uiState: StateFlow<MarketplaceUiState> = combine(
        filterState,
        ownerState,
        modalState,
        extraState,
    ) { filters, owner, modals, extra ->
        val productMap = filters.all.associateBy { it.id }
        val cartItems = extra.cart.mapNotNull { (id, qty) ->
            val product = productMap[id] ?: return@mapNotNull null
            if (qty > 0) CartItemUi(product, qty) else null
        }
        val totalCount = cartItems.sumOf { it.quantity }
        val estimatedTotal = cartItems.sumOf { it.lineTotal }

        MarketplaceUiState(
            currentScreen = owner.screen,
            searchQuery = modals.searchQuery,
            selectedCategory = filters.selectedCategory,
            shopLocation = owner.shopLocation,
            sellerCategories = filters.sellerCategories,
            filterTabs = listOf(ProductCategories.HOME, ProductCategories.ALL) + filters.sellerCategories,
            allProducts = filters.all,
            filteredProducts = filters.filtered,
            cartQuantities = extra.cart,
            cartItems = cartItems,
            totalCartCount = totalCount,
            cartEstimatedTotal = estimatedTotal,
            updateLogs = extra.logs,
            lastUpdatedAt = extra.logs.firstOrNull()?.timestamp,
            isOwnerLoggedIn = owner.isOwnerLoggedIn,
            showLoginDialog = owner.showLoginDialog,
            loginError = owner.loginError,
            otpExpiresAt = extra.otp.expiresAt,
            generatedOtpPreview = extra.otp.code,
            otpStatusMessage = extra.otp.statusMessage,
            otpError = extra.otp.error,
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
            cartQuantities = cartQuantities.value,
            updateLogs = updateLogs.value,
            lastUpdatedAt = updateLogs.value.firstOrNull()?.timestamp,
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

    fun addToCart(productId: Long) {
        val next = cartQuantities.value.toMutableMap()
        next[productId] = (next[productId] ?: 0) + 1
        cartQuantities.value = next
        persistCart(next)
        _toastMessage.tryEmit("Added to cart")
    }

    fun incrementCart(productId: Long) {
        val next = cartQuantities.value.toMutableMap()
        next[productId] = (next[productId] ?: 0) + 1
        cartQuantities.value = next
        persistCart(next)
    }

    fun decrementCart(productId: Long) {
        val next = cartQuantities.value.toMutableMap()
        val updated = (next[productId] ?: 0) - 1
        if (updated <= 0) {
            next.remove(productId)
        } else {
            next[productId] = updated
        }
        cartQuantities.value = next
        persistCart(next)
    }

    fun clearCart() {
        cartQuantities.value = emptyMap()
        persistCart(emptyMap())
        _toastMessage.tryEmit("Cart cleared")
    }

    fun clearUpdateLogs() {
        updateLogs.value = emptyList()
        persistLogs(emptyList())
        _toastMessage.tryEmit("Update log cleared")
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
        recordUpdate("Category Added", cleaned)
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
        recordUpdate("Category Removed", category)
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
        recordUpdate("Location Updated", cleaned)
        _toastMessage.tryEmit("Store location updated to \"$cleaned\"")
    }

    fun openLoginDialog() {
        if (isOwnerLoggedIn.value) {
            currentScreen.value = AppScreen.SELLER_DASHBOARD
        } else {
            loginError.value = null
            otpState.value = otpState.value.copy(error = null)
            showLoginDialog.value = true
        }
    }

    fun closeLoginDialog() {
        loginError.value = null
        otpState.value = OtpState()
        showLoginDialog.value = false
    }

    fun generateOwnerOtp(rawEmail: String) {
        val email = rawEmail.trim().lowercase()
        loginError.value = null
        if (email.isEmpty()) {
            otpState.value = OtpState(error = "Enter the linked email address first.")
            return
        }
        if (sha256Hex("$OWNER_SALT:$email") != OWNER_EMAIL_HASH) {
            otpState.value = OtpState(error = "This email is not linked to the owner account.")
            return
        }
        val code = (100000 + secureRandom.nextInt(900000)).toString()
        val expiresAt = System.currentTimeMillis() + OTP_TTL_MS
        otpState.value = OtpState(
            code = code,
            email = email,
            expiresAt = expiresAt,
            statusMessage = "OTP generated for 10 minutes. No email server is attached to this offline app preview, so enter the code shown below.",
            error = null,
        )
    }

    fun attemptOwnerLogin(rawEmail: String, rawOtp: String, password: String) {
        val email = rawEmail.trim().lowercase()
        val otp = rawOtp.trim()
        val activeOtp = otpState.value

        if (sha256Hex("$OWNER_SALT:$email") != OWNER_EMAIL_HASH) {
            loginError.value = "Email is not linked to the owner account."
            return
        }
        if (activeOtp.code == null || activeOtp.expiresAt == null || activeOtp.email != email) {
            loginError.value = "Please tap Send OTP first."
            return
        }
        if (System.currentTimeMillis() > activeOtp.expiresAt) {
            otpState.value = OtpState(error = "OTP expired after 10 minutes. Please generate a new OTP.")
            loginError.value = "OTP has expired. Request a new OTP."
            return
        }
        if (otp != activeOtp.code) {
            loginError.value = "Invalid 6-digit OTP."
            return
        }
        if (sha256Hex("$OWNER_SALT:$email:$password") != OWNER_EMAIL_PASS_HASH) {
            loginError.value = "Invalid email, OTP, or password."
            return
        }

        isOwnerLoggedIn.value = true
        loginError.value = null
        otpState.value = OtpState()
        showLoginDialog.value = false
        currentScreen.value = AppScreen.SELLER_DASHBOARD
        _toastMessage.tryEmit("Signed in to Business Owner Portal")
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
            if (cartQuantities.value.containsKey(target.id)) {
                val nextCart = cartQuantities.value.toMutableMap().apply { remove(target.id) }
                cartQuantities.value = nextCart
                persistCart(nextCart)
            }
            if (editingProduct.value?.id == target.id) {
                editingProduct.value = null
            }
            if (selectedProductDetail.value?.id == target.id) {
                selectedProductDetail.value = null
            }
            recordUpdate("Product Deleted", target.name)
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
                recordUpdate("Product Updated", "${name.trim()} (₹${priceInr.toInt()})")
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
                recordUpdate("Product Added", "${name.trim()} (₹${priceInr.toInt()})")
                _toastMessage.tryEmit("Published \"${name.trim()}\" to catalog!")
            }
        }
    }

    private data class OtpState(
        val code: String? = null,
        val email: String? = null,
        val expiresAt: Long? = null,
        val statusMessage: String? = null,
        val error: String? = null,
    )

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

    private data class ExtraBundle(
        val cart: Map<Long, Int>,
        val logs: List<UpdateLogEntry>,
        val otp: OtpState,
    )

    companion object {
        private const val PREFS_NAME = "parshav_store_prefs"
        private const val KEY_SHOP_LOCATION = "shop_location"
        private const val KEY_CATEGORIES_JSON = "custom_categories_json"
        private const val KEY_CART_JSON = "shopping_cart_json"
        private const val KEY_LOGS_JSON = "owner_update_logs_json"
        private const val OWNER_SALT = "parshav_salt_26jan"
        private const val OWNER_EMAIL_HASH =
            "2b6541c80f44566eb7777349fa41d43afa700f1eceb32685bb3e5de19197c5af"
        private const val OWNER_EMAIL_PASS_HASH =
            "88d74f49754bbd72b5f0a704e9547ff935f809207a65d47bdff7e363c50d6df1"
        private const val OTP_TTL_MS = 10L * 60L * 1000L
        const val DEFAULT_LOCATION = "Chandni Chowk, Delhi"
    }
}
