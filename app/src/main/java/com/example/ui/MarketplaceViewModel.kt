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
import com.example.security.DeviceCredentialStore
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

data class OrderItemRecord(
    val productId: Long,
    val name: String,
    val category: String,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double,
    val imageSource: String,
)

data class OrderRecord(
    val id: Long,
    val orderNumber: Int,
    val source: String, // "WhatsApp" or "App"
    val status: String, // "active" or "completed"
    val customerNote: String,
    val storeLocation: String,
    val items: List<OrderItemRecord>,
    val estimatedTotal: Double,
    val createdAt: Long,
    val viewedAt: Long?,
    val completedAt: Long?,
)

data class GroupedOrderUi(
    val customerKey: String,
    val customerName: String,
    val orders: List<OrderRecord>,
    val orderIds: List<Long>,
    val orderNumbers: List<Int>,
    val sources: List<String>,
    val notes: List<String>,
    val items: List<OrderItemRecord>,
    val estimatedTotal: Double,
    val firstAt: Long,
    val latestAt: Long,
    val allViewed: Boolean,
    val latestViewedAt: Long?,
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
    val orders: List<OrderRecord> = emptyList(),
    val activeOrders: List<OrderRecord> = emptyList(),
    val activeOrderGroups: List<GroupedOrderUi> = emptyList(),
    val completedOrders: List<OrderRecord> = emptyList(),
    val updateLogs: List<UpdateLogEntry> = emptyList(),
    val lastUpdatedAt: Long? = null,
    val isOwnerLoggedIn: Boolean = false,
    val isSessionValid24h: Boolean = false,
    val sessionExpiresAt: Long? = null,
    val hasSavedCredentials: Boolean = false,
    val savedUsername: String? = null,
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
    private val credentialStore = DeviceCredentialStore(application)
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
    private val orders = MutableStateFlow(loadSavedOrders())
    private val lastCredLoginAt = MutableStateFlow(credentialStore.getLastCredentialLoginAt())
    private val hasSavedCreds = MutableStateFlow(credentialStore.hasSavedCredentials())
    private val savedUsernameState = MutableStateFlow(
        credentialStore.getSavedCredentials()?.username
    )

    private val isOwnerLoggedIn = MutableStateFlow(false)
    private val showLoginDialog = MutableStateFlow(false)
    private val loginError = MutableStateFlow<String?>(null)

    private val editingProduct = MutableStateFlow<ProductEntity?>(null)
    private val selectedProductDetail = MutableStateFlow<ProductEntity?>(null)
    private val pendingDeleteProduct = MutableStateFlow<ProductEntity?>(null)
    private val scrollToTopTrigger = MutableStateFlow(0)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private fun isSessionWithin24h(ts: Long?): Boolean {
        return ts != null &&
            credentialStore.hasSavedCredentials() &&
            (System.currentTimeMillis() - ts) < DeviceCredentialStore.TWENTY_FOUR_HOURS_MS
    }

    private fun refreshCredentialState() {
        lastCredLoginAt.value = credentialStore.getLastCredentialLoginAt()
        val hasCreds = credentialStore.hasSavedCredentials()
        hasSavedCreds.value = hasCreds
        savedUsernameState.value = if (hasCreds) credentialStore.getSavedCredentials()?.username else null
    }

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

    private fun loadSavedOrders(): List<OrderRecord> {
        val raw = prefs.getString(KEY_ORDERS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val itemsArr = obj.optJSONArray("items") ?: JSONArray()
                val items = (0 until itemsArr.length()).mapNotNull { j ->
                    val itObj = itemsArr.optJSONObject(j) ?: return@mapNotNull null
                    OrderItemRecord(
                        productId = itObj.optLong("productId", 0L),
                        name = itObj.optString("name", "Item"),
                        category = itObj.optString("category", ProductCategories.FLAGS),
                        quantity = itObj.optInt("quantity", 1),
                        unitPrice = itObj.optDouble("unitPrice", 0.0),
                        subtotal = itObj.optDouble("subtotal", 0.0),
                        imageSource = itObj.optString("imageSource", ""),
                    )
                }
                val viewedRaw = obj.optLong("viewedAt", 0L)
                val completedRaw = obj.optLong("completedAt", 0L)
                OrderRecord(
                    id = obj.optLong("id", i.toLong()),
                    orderNumber = obj.optInt("orderNumber", i + 1),
                    source = obj.optString("source", "App"),
                    status = obj.optString("status", "active"),
                    customerNote = obj.optString("customerNote", ""),
                    storeLocation = obj.optString("storeLocation", DEFAULT_LOCATION),
                    items = items,
                    estimatedTotal = obj.optDouble("estimatedTotal", 0.0),
                    createdAt = obj.optLong("createdAt", 0L),
                    viewedAt = viewedRaw.takeIf { it > 0L },
                    completedAt = completedRaw.takeIf { it > 0L },
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistOrders(list: List<OrderRecord>) {
        val arr = JSONArray()
        list.forEach { ord ->
            val itemsArr = JSONArray()
            ord.items.forEach { it ->
                itemsArr.put(
                    JSONObject()
                        .put("productId", it.productId)
                        .put("name", it.name)
                        .put("category", it.category)
                        .put("quantity", it.quantity)
                        .put("unitPrice", it.unitPrice)
                        .put("subtotal", it.subtotal)
                        .put("imageSource", it.imageSource)
                )
            }
            arr.put(
                JSONObject()
                    .put("id", ord.id)
                    .put("orderNumber", ord.orderNumber)
                    .put("source", ord.source)
                    .put("status", ord.status)
                    .put("customerNote", ord.customerNote)
                    .put("storeLocation", ord.storeLocation)
                    .put("items", itemsArr)
                    .put("estimatedTotal", ord.estimatedTotal)
                    .put("createdAt", ord.createdAt)
                    .put("viewedAt", ord.viewedAt ?: 0L)
                    .put("completedAt", ord.completedAt ?: 0L)
            )
        }
        prefs.edit().putString(KEY_ORDERS_JSON, arr.toString()).apply()
    }

    private fun nextOrderNumber(): Int {
        val saved = prefs.getInt(KEY_ORDER_SEQ, 0)
        val maxExisting = orders.value.maxOfOrNull { it.orderNumber } ?: 0
        val next = maxOf(saved, maxExisting) + 1
        prefs.edit().putInt(KEY_ORDER_SEQ, next).apply()
        return next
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
        orders,
        lastCredLoginAt,
        hasSavedCreds,
    ) { cart, logs, allOrders, loginTs, hasCreds ->
        ExtraBundle(cart, logs, allOrders, loginTs, hasCreds)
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
        val activeOrders = extra.orders
            .filter { it.status != "completed" }
            .sortedBy { it.createdAt } // FIFO: oldest / first received on top
        val activeOrderGroups = groupActiveOrders(activeOrders)
        val completedOrders = extra.orders
            .filter { it.status == "completed" }
            .sortedByDescending { it.completedAt ?: it.createdAt }
        val sessionOk = isSessionWithin24h(extra.lastCredLoginAt)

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
            orders = extra.orders,
            activeOrders = activeOrders,
            activeOrderGroups = activeOrderGroups,
            completedOrders = completedOrders,
            updateLogs = extra.logs,
            lastUpdatedAt = extra.logs.firstOrNull()?.timestamp,
            isOwnerLoggedIn = owner.isOwnerLoggedIn,
            isSessionValid24h = sessionOk,
            sessionExpiresAt = extra.lastCredLoginAt?.let { it + DeviceCredentialStore.TWENTY_FOUR_HOURS_MS },
            hasSavedCredentials = extra.hasSavedCredentials,
            savedUsername = if (sessionOk) savedUsernameState.value else null,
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
            cartQuantities = cartQuantities.value,
            orders = orders.value,
            activeOrders = orders.value.filter { it.status != "completed" }.sortedBy { it.createdAt },
            activeOrderGroups = groupActiveOrders(
                orders.value.filter { it.status != "completed" }.sortedBy { it.createdAt }
            ),
            completedOrders = orders.value.filter { it.status == "completed" }.sortedByDescending { it.completedAt ?: it.createdAt },
            updateLogs = updateLogs.value,
            lastUpdatedAt = updateLogs.value.firstOrNull()?.timestamp,
            isSessionValid24h = isSessionWithin24h(lastCredLoginAt.value),
            sessionExpiresAt = lastCredLoginAt.value?.let { it + DeviceCredentialStore.TWENTY_FOUR_HOURS_MS },
            hasSavedCredentials = hasSavedCreds.value,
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

    fun placeOrder(source: String, customerNote: String): OrderRecord? {
        val currentItems = uiState.value.cartItems
        if (currentItems.isEmpty()) {
            _toastMessage.tryEmit("Add items to your cart first")
            return null
        }
        val now = System.currentTimeMillis()
        val record = OrderRecord(
            id = now * 1000L + secureRandom.nextInt(1000),
            orderNumber = nextOrderNumber(),
            source = if (source == "WhatsApp") "WhatsApp" else "App",
            status = "active",
            customerNote = customerNote.trim(),
            storeLocation = shopLocation.value,
            items = currentItems.map { ci ->
                OrderItemRecord(
                    productId = ci.product.id,
                    name = ci.product.name,
                    category = ci.product.category,
                    quantity = ci.quantity,
                    unitPrice = ci.product.priceInr,
                    subtotal = ci.lineTotal,
                    imageSource = ci.product.imageSource,
                )
            },
            estimatedTotal = currentItems.sumOf { it.lineTotal },
            createdAt = now,
            viewedAt = null,
            completedAt = null,
        )
        val custKey = extractCustomerKey(record.customerNote)
        val custDisplay = extractDisplayCustomerName(record.customerNote)
        val groupedWithCount = if (custKey.isNotEmpty()) {
            orders.value.count { existing ->
                existing.status != "completed" &&
                    extractCustomerKey(existing.customerNote) == custKey &&
                    kotlin.math.abs(record.createdAt - existing.createdAt) <= GROUP_WINDOW_MS
            }
        } else {
            0
        }
        val nextOrders = orders.value + record
        orders.value = nextOrders
        persistOrders(nextOrders)
        cartQuantities.value = emptyMap()
        persistCart(emptyMap())
        val toastText = when {
            source == "WhatsApp" && groupedWithCount > 0 && custDisplay.isNotEmpty() ->
                "Added Order #${record.orderNumber} to $custDisplay's list & opening WhatsApp"
            source == "WhatsApp" ->
                "Order #${record.orderNumber} logged & opening WhatsApp"
            groupedWithCount > 0 && custDisplay.isNotEmpty() ->
                "Added Order #${record.orderNumber} to $custDisplay's combined active list"
            else ->
                "Order #${record.orderNumber} sent to Owner view"
        }
        _toastMessage.tryEmit(toastText)
        return record
    }

    fun markOrdersViewed(orderIds: List<Long>) {
        if (orderIds.isEmpty()) return
        val idSet = orderIds.toSet()
        val now = System.currentTimeMillis()
        var changed = false
        val next = orders.value.map { ord ->
            if (ord.id in idSet && ord.viewedAt == null) {
                changed = true
                ord.copy(viewedAt = now)
            } else {
                ord
            }
        }
        if (changed) {
            orders.value = next
            persistOrders(next)
        }
    }

    fun completeOrders(orderIds: List<Long>) {
        if (orderIds.isEmpty()) return
        val idSet = orderIds.toSet()
        val now = System.currentTimeMillis()
        val orderNums = mutableListOf<Int>()
        val next = orders.value.map { ord ->
            if (ord.id in idSet) {
                orderNums += ord.orderNumber
                ord.copy(
                    viewedAt = ord.viewedAt ?: now,
                    status = "completed",
                    completedAt = now,
                )
            } else {
                ord
            }
        }
        orders.value = next
        persistOrders(next)
        if (orderNums.isNotEmpty()) {
            val label = orderNums.sorted().joinToString(", ") { "#$it" }
            recordUpdate("Order Completed", "Order $label dispatched")
            _toastMessage.tryEmit("Order $label completed & removed from active list")
        }
    }

    fun restoreOrder(orderId: Long) {
        val next = orders.value.map { ord ->
            if (ord.id == orderId) {
                ord.copy(status = "active", completedAt = null)
            } else {
                ord
            }
        }
        orders.value = next
        persistOrders(next)
        _toastMessage.tryEmit("Order moved back to Active")
    }

    fun deleteOrders(orderIds: List<Long>) {
        if (orderIds.isEmpty()) return
        val idSet = orderIds.toSet()
        val next = orders.value.filterNot { it.id in idSet }
        orders.value = next
        persistOrders(next)
        _toastMessage.tryEmit(if (orderIds.size > 1) "Combined orders removed" else "Order removed")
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
        refreshCredentialState()
        if (isOwnerLoggedIn.value && isSessionWithin24h(lastCredLoginAt.value)) {
            currentScreen.value = AppScreen.SELLER_DASHBOARD
        } else {
            if (!isSessionWithin24h(lastCredLoginAt.value)) {
                isOwnerLoggedIn.value = false
            }
            loginError.value = null
            showLoginDialog.value = true
        }
    }

    fun closeLoginDialog() {
        loginError.value = null
        showLoginDialog.value = false
    }

    fun forceReenterCredentials() {
        credentialStore.clearSessionTimestamp()
        refreshCredentialState()
        isOwnerLoggedIn.value = false
        currentScreen.value = AppScreen.STOREFRONT
        loginError.value = null
        showLoginDialog.value = true
    }

    fun forgetSavedDeviceCredentials() {
        credentialStore.clearAll()
        refreshCredentialState()
        isOwnerLoggedIn.value = false
        editingProduct.value = null
        currentScreen.value = AppScreen.STOREFRONT
        loginError.value = null
        showLoginDialog.value = false
        _toastMessage.tryEmit("Saved device credentials removed")
    }

    fun unlockWithBiometricSuccess() {
        refreshCredentialState()
        if (!isSessionWithin24h(lastCredLoginAt.value)) {
            loginError.value = "24-hour check due. Please re-enter your username and password."
            return
        }
        val saved = credentialStore.getSavedCredentials()
        if (saved == null) {
            loginError.value = "No saved credentials found on this device. Please sign in."
            return
        }
        val normalizedUser = saved.username.trim().lowercase()
        val userOk = sha256Hex("$OWNER_SALT:$normalizedUser") == OWNER_USER_HASH
        val credOk = sha256Hex("$OWNER_SALT:$normalizedUser:${saved.password}") == OWNER_CRED_HASH
        if (!userOk || !credOk) {
            credentialStore.clearAll()
            refreshCredentialState()
            loginError.value = "Saved credentials are no longer valid. Please sign in again."
            return
        }
        isOwnerLoggedIn.value = true
        loginError.value = null
        showLoginDialog.value = false
        currentScreen.value = AppScreen.SELLER_DASHBOARD
        _toastMessage.tryEmit("Unlocked Business Owner Portal")
    }

    fun setBiometricError(message: String) {
        loginError.value = message
    }

    fun attemptOwnerLogin(rawUsername: String, password: String) {
        val exactUsername = rawUsername.trim()
        val normalizedUser = exactUsername.lowercase()
        if (exactUsername.isEmpty() || password.isEmpty()) {
            loginError.value = "Enter both username and password."
            return
        }

        val userOk = sha256Hex("$OWNER_SALT:$normalizedUser") == OWNER_USER_HASH
        val credOk = sha256Hex("$OWNER_SALT:$normalizedUser:$password") == OWNER_CRED_HASH
        if (!userOk || !credOk) {
            loginError.value = "Invalid username or password."
            return
        }

        val now = System.currentTimeMillis()
        credentialStore.saveCredentials(
            username = exactUsername,
            password = password,
            loginTimestamp = now,
        )
        refreshCredentialState()
        isOwnerLoggedIn.value = true
        loginError.value = null
        showLoginDialog.value = false
        currentScreen.value = AppScreen.SELLER_DASHBOARD
        _toastMessage.tryEmit("Signed in & saved on this device (24h session)")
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

    // No email/OTP state needed; credentials are encrypted on-device with Android Keystore.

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
        val orders: List<OrderRecord>,
        val lastCredLoginAt: Long?,
        val hasSavedCredentials: Boolean,
    )

    companion object {
        private const val PREFS_NAME = "parshav_store_prefs"
        private const val KEY_SHOP_LOCATION = "shop_location"
        private const val KEY_CATEGORIES_JSON = "custom_categories_json"
        private const val KEY_CART_JSON = "shopping_cart_json"
        private const val KEY_LOGS_JSON = "owner_update_logs_json"
        private const val KEY_ORDERS_JSON = "owner_orders_json"
        private const val KEY_ORDER_SEQ = "owner_order_seq"

        private const val OWNER_SALT = "parshav_salt_26jan"
        private const val OWNER_USER_HASH =
            "f1cdcf65e83fd0448c5dd81f54f0a95d2abd8f4e6baa632733d159f00a5ff861"
        private const val OWNER_CRED_HASH =
            "9470902718d266241e483ed60e3b3a775b5989aad0243233a44dd07d22cfb9c6"

        const val GROUP_WINDOW_MS = 2L * 24L * 60L * 60L * 1000L
        const val DEFAULT_LOCATION = "Chandni Chowk, Delhi"

        private val CUSTOMER_SEPARATOR_REGEX = Regex("\\s*[—\\-–,|]\\s*")
        private val WHITESPACE_REGEX = Regex("\\s+")

        fun extractCustomerKey(rawNote: String): String {
            val cleaned = rawNote.trim()
            if (cleaned.isEmpty()) return ""
            return cleaned.split(CUSTOMER_SEPARATOR_REGEX)
                .firstOrNull()
                .orEmpty()
                .trim()
                .replace(WHITESPACE_REGEX, " ")
                .lowercase()
        }

        fun extractDisplayCustomerName(rawNote: String): String {
            val cleaned = rawNote.trim()
            if (cleaned.isEmpty()) return ""
            return cleaned.split(CUSTOMER_SEPARATOR_REGEX)
                .firstOrNull()
                .orEmpty()
                .trim()
                .replace(WHITESPACE_REGEX, " ")
        }

        fun groupActiveOrders(activeList: List<OrderRecord>): List<GroupedOrderUi> {
            val sorted = activeList.sortedBy { it.createdAt }
            class MutableGroup(
                val customerKey: String,
                val customerName: String,
                val orders: MutableList<OrderRecord>,
                val orderIds: MutableList<Long>,
                val orderNumbers: MutableList<Int>,
                val sources: MutableList<String>,
                val notes: MutableList<String>,
                val itemsMap: LinkedHashMap<String, OrderItemRecord>,
                var estimatedTotal: Double,
                val firstAt: Long,
                var latestAt: Long,
                var allViewed: Boolean,
                var latestViewedAt: Long?,
            )

            val groups = mutableListOf<MutableGroup>()
            for (ord in sorted) {
                val key = extractCustomerKey(ord.customerNote)
                val ts = ord.createdAt
                val target = if (key.isNotEmpty()) {
                    groups.firstOrNull { g ->
                        g.customerKey == key && kotlin.math.abs(ts - g.latestAt) <= GROUP_WINDOW_MS
                    }
                } else {
                    null
                }
                if (target != null) {
                    target.orders += ord
                    target.orderIds += ord.id
                    target.orderNumbers += ord.orderNumber
                    target.latestAt = maxOf(target.latestAt, ts)
                    if (ord.source !in target.sources) target.sources += ord.source
                    if (ord.customerNote.isNotBlank() && ord.customerNote !in target.notes) {
                        target.notes += ord.customerNote
                    }
                    target.estimatedTotal += ord.estimatedTotal
                    if (ord.viewedAt == null) target.allViewed = false
                    if (ord.viewedAt != null && (target.latestViewedAt == null || ord.viewedAt > target.latestViewedAt!!)) {
                        target.latestViewedAt = ord.viewedAt
                    }
                    ord.items.forEach { it ->
                        val itemKey = if (it.productId != 0L) it.productId.toString() else it.name
                        val existing = target.itemsMap[itemKey]
                        if (existing != null) {
                            target.itemsMap[itemKey] = existing.copy(
                                quantity = existing.quantity + it.quantity,
                                subtotal = existing.subtotal + it.subtotal,
                            )
                        } else {
                            target.itemsMap[itemKey] = it
                        }
                    }
                } else {
                    val map = LinkedHashMap<String, OrderItemRecord>()
                    ord.items.forEach { it ->
                        val itemKey = if (it.productId != 0L) it.productId.toString() else it.name
                        val existing = map[itemKey]
                        if (existing != null) {
                            map[itemKey] = existing.copy(
                                quantity = existing.quantity + it.quantity,
                                subtotal = existing.subtotal + it.subtotal,
                            )
                        } else {
                            map[itemKey] = it
                        }
                    }
                    groups += MutableGroup(
                        customerKey = key,
                        customerName = extractDisplayCustomerName(ord.customerNote),
                        orders = mutableListOf(ord),
                        orderIds = mutableListOf(ord.id),
                        orderNumbers = mutableListOf(ord.orderNumber),
                        sources = mutableListOf(ord.source),
                        notes = if (ord.customerNote.isNotBlank()) mutableListOf(ord.customerNote) else mutableListOf(),
                        itemsMap = map,
                        estimatedTotal = ord.estimatedTotal,
                        firstAt = ts,
                        latestAt = ts,
                        allViewed = ord.viewedAt != null,
                        latestViewedAt = ord.viewedAt,
                    )
                }
            }
            return groups.map { g ->
                GroupedOrderUi(
                    customerKey = g.customerKey,
                    customerName = g.customerName,
                    orders = g.orders,
                    orderIds = g.orderIds,
                    orderNumbers = g.orderNumbers,
                    sources = g.sources,
                    notes = g.notes,
                    items = g.itemsMap.values.toList(),
                    estimatedTotal = g.estimatedTotal,
                    firstAt = g.firstAt,
                    latestAt = g.latestAt,
                    allViewed = g.allViewed,
                    latestViewedAt = g.latestViewedAt,
                )
            }
        }
    }
}
