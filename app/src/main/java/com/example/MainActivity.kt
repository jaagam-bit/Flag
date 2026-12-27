package com.example

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ProductCategories
import com.example.security.BiometricHelper
import com.example.ui.AppScreen
import com.example.ui.MarketplaceViewModel
import com.example.ui.components.ContactOwnerDialog
import com.example.ui.components.DeleteProductDialog
import com.example.ui.components.OwnerLoginDialog
import com.example.ui.components.ProductDetailBottomSheet
import com.example.ui.components.PsBrandLogo
import com.example.ui.components.SellerDashboardScreen
import com.example.ui.components.ShoppingCartBottomSheet
import com.example.ui.components.StoreContactInfo
import com.example.ui.components.StorefrontScreen
import com.example.ui.components.TopCatalogHeader
import com.example.ui.components.TricolorAccentRibbon
import com.example.ui.theme.AshokaNavy
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavySoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ParshavSalesTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Saffron
import com.example.ui.theme.SoftCanvas
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val viewModel: MarketplaceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE,
            ),
        )
        setContent {
            ParshavSalesTheme {
                ParshavSalesApp(
                    viewModel = viewModel,
                    activity = this,
                )
            }
        }
    }
}

@Composable
fun ParshavSalesApp(
    viewModel: MarketplaceViewModel,
    activity: FragmentActivity? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val canUseBiometric = remember(context, state.showLoginDialog) {
        activity != null && BiometricHelper.canAuthenticate(context)
    }
    var showContactDialog by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = state.currentScreen == AppScreen.STOREFRONT,
        drawerContent = {
            CategoryDrawerContent(
                selectedCategory = state.selectedCategory,
                filterTabs = state.filterTabs,
                shopLocation = state.shopLocation,
                isOwnerLoggedIn = state.isOwnerLoggedIn,
                onSelectCategory = { category ->
                    scope.launch { drawerState.close() }
                    viewModel.onCategorySelected(category)
                },
                onHomeClick = {
                    scope.launch { drawerState.close() }
                    viewModel.goHome()
                },
                onOwnerClick = {
                    scope.launch { drawerState.close() }
                    if (state.isOwnerLoggedIn) {
                        viewModel.navigateToSellerDashboard()
                    } else {
                        viewModel.openLoginDialog()
                    }
                },
                onCloseClick = { scope.launch { drawerState.close() } },
            )
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = SoftCanvas,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = AshokaNavyDeep,
                            contentColor = PureWhite,
                        )
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    when (state.currentScreen) {
                        AppScreen.STOREFRONT -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                TopCatalogHeader(
                                    searchQuery = state.searchQuery,
                                    onSearchQueryChange = viewModel::onSearchQueryChange,
                                    shopLocation = state.shopLocation,
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onHomeClick = viewModel::goHome,
                                    cartCount = state.totalCartCount,
                                    onCartClick = { showCartSheet = true },
                                    isOwnerLoggedIn = state.isOwnerLoggedIn,
                                    onOwnerButtonClick = {
                                        if (state.isOwnerLoggedIn) {
                                            viewModel.navigateToSellerDashboard()
                                        } else {
                                            viewModel.openLoginDialog()
                                        }
                                    },
                                    onLogoutClick = viewModel::logoutOwner,
                                    onContactClick = { showContactDialog = true },
                                )
                                StorefrontScreen(
                                    products = state.filteredProducts,
                                    totalCatalogCount = state.allProducts.size,
                                    selectedCategory = state.selectedCategory,
                                    filterTabs = state.filterTabs,
                                    searchQuery = state.searchQuery,
                                    shopLocation = state.shopLocation,
                                    scrollToTopTrigger = state.scrollToTopTrigger,
                                    cartQuantities = state.cartQuantities,
                                    onAddToCart = viewModel::addToCart,
                                    onIncrementCart = viewModel::incrementCart,
                                    onDecrementCart = viewModel::decrementCart,
                                    onCategorySelected = viewModel::onCategorySelected,
                                    onClearFilters = viewModel::clearFilters,
                                    onProductClick = viewModel::openProductDetail,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        AppScreen.SELLER_DASHBOARD -> {
                            SellerDashboardScreen(
                                products = state.allProducts,
                                shopLocation = state.shopLocation,
                                sellerCategories = state.sellerCategories,
                                editingProduct = state.editingProduct,
                                activeOrderGroups = state.activeOrderGroups,
                                completedOrders = state.completedOrders,
                                isSessionValid24h = state.isSessionValid24h,
                                sessionExpiresAt = state.sessionExpiresAt,
                                hasSavedCredentials = state.hasSavedCredentials,
                                onReenterCredentials = viewModel::forceReenterCredentials,
                                onForgetDevice = viewModel::forgetSavedDeviceCredentials,
                                onMarkGroupViewed = viewModel::markOrdersViewed,
                                onCompleteGroup = viewModel::completeOrders,
                                onRestoreOrder = viewModel::restoreOrder,
                                onDeleteOrders = viewModel::deleteOrders,
                                updateLogs = state.updateLogs,
                                lastUpdatedAt = state.lastUpdatedAt,
                                onClearUpdateLogs = viewModel::clearUpdateLogs,
                                onBackToStorefront = viewModel::navigateToStorefront,
                                onLogout = viewModel::logoutOwner,
                                onSaveLocation = viewModel::updateShopLocation,
                                onAddCategory = viewModel::addCustomCategory,
                                onRemoveCategory = viewModel::removeCustomCategory,
                                onStartEdit = viewModel::startEditingProduct,
                                onClearEdit = viewModel::clearEditingProduct,
                                onRequestDelete = viewModel::requestDeleteProduct,
                                onSaveProduct = viewModel::saveProduct,
                            )
                        }
                    }
                }
            }

            // Product Detail Sheet with Cart controls
            state.selectedProductDetail?.let { product ->
                ProductDetailBottomSheet(
                    product = product,
                    shopLocation = state.shopLocation,
                    cartQty = state.cartQuantities[product.id] ?: 0,
                    onAddToCart = { viewModel.addToCart(product.id) },
                    onIncrement = { viewModel.incrementCart(product.id) },
                    onDecrement = { viewModel.decrementCart(product.id) },
                    onOpenCart = {
                        viewModel.closeProductDetail()
                        showCartSheet = true
                    },
                    onDismiss = viewModel::closeProductDetail,
                )
            }

            // Shopping Cart Sheet (Flipkart-style, logs App & WhatsApp orders to Owner queue)
            if (showCartSheet) {
                ShoppingCartBottomSheet(
                    cartItems = state.cartItems,
                    estimatedTotal = state.cartEstimatedTotal,
                    shopLocation = state.shopLocation,
                    onIncrement = viewModel::incrementCart,
                    onDecrement = viewModel::decrementCart,
                    onClearCart = viewModel::clearCart,
                    onPlaceOrder = viewModel::placeOrder,
                    onDismiss = { showCartSheet = false },
                )
            }

            // Business Owner Login Modal (Username & Password + 24h Fingerprint/Screen Lock Unlock)
            if (state.showLoginDialog) {
                OwnerLoginDialog(
                    errorMessage = state.loginError,
                    isSessionValid24h = state.isSessionValid24h,
                    sessionExpiresAt = state.sessionExpiresAt,
                    hasSavedCredentials = state.hasSavedCredentials,
                    savedUsername = state.savedUsername,
                    canUseBiometricUnlock = canUseBiometric,
                    onBiometricUnlockClick = {
                        if (activity != null) {
                            BiometricHelper.promptUnlock(
                                activity = activity,
                                onSuccess = viewModel::unlockWithBiometricSuccess,
                                onError = viewModel::setBiometricError,
                            )
                        }
                    },
                    onDismiss = viewModel::closeLoginDialog,
                    onLogin = viewModel::attemptOwnerLogin,
                )
            }

            // Delete Confirmation Dialog
            state.pendingDeleteProduct?.let { target ->
                DeleteProductDialog(
                    product = target,
                    onDismiss = viewModel::cancelDeleteProduct,
                    onConfirm = viewModel::confirmDeleteProduct,
                )
            }

            // Owner Contact & Map Dialog
            if (showContactDialog) {
                ContactOwnerDialog(
                    shopLocation = state.shopLocation,
                    onDismiss = { showContactDialog = false },
                )
            }
        }
    }
}

@Composable
private fun CategoryDrawerContent(
    selectedCategory: String,
    filterTabs: List<String>,
    shopLocation: String,
    isOwnerLoggedIn: Boolean,
    onSelectCategory: (String) -> Unit,
    onHomeClick: () -> Unit,
    onOwnerClick: () -> Unit,
    onCloseClick: () -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = PureWhite,
        modifier = Modifier
            .widthIn(max = 300.dp)
            .fillMaxHeight()
            .testTag("category_drawer"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Drawer Header with Clickable PS Logo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AshokaNavyDeep)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onHomeClick() },
                    ) {
                        PsBrandLogo(size = 40.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                            Text(
                                text = stringResource(R.string.brand_tagline),
                                style = MaterialTheme.typography.labelSmall,
                                color = Saffron,
                            )
                        }
                    }
                    IconButton(onClick = onCloseClick) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.close_cd),
                            tint = PureWhite,
                        )
                    }
                }
                TricolorAccentRibbon(height = 3.dp)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 14.dp),
            ) {
                Text(
                    text = stringResource(R.string.browse_categories),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )

                filterTabs.forEach { category ->
                    val selected = category == selectedCategory
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = categoryDrawerIcon(category),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = AshokaNavySoft,
                            selectedIconColor = AshokaNavy,
                            selectedTextColor = AshokaNavy,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .testTag("drawer_item_${category.replace(" ", "_").lowercase()}"),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = CardBorder)
                Spacer(modifier = Modifier.height(10.dp))

                NavigationDrawerItem(
                    label = {
                        Text(
                            text = if (isOwnerLoggedIn) {
                                stringResource(R.string.seller_dashboard)
                            } else {
                                stringResource(R.string.owner_login)
                            },
                            style = MaterialTheme.typography.titleSmall,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.AdminPanelSettings,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    selected = false,
                    onClick = onOwnerClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("drawer_owner_login"),
                )
            }

            HorizontalDivider(color = CardBorder)
            val drawerContext = LocalContext.current
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .clickable { StoreContactInfo.openGoogleMaps(drawerContext, shopLocation) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("drawer_location_link"),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = Saffron,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = shopLocation,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                )
            }
        }
    }
}

private fun categoryDrawerIcon(category: String): ImageVector {
    return when (category) {
        ProductCategories.HOME -> Icons.Filled.Home
        ProductCategories.ALL -> Icons.Filled.GridView
        ProductCategories.FLAGS -> Icons.Filled.Flag
        ProductCategories.COMBOS -> Icons.Filled.LocalOffer
        ProductCategories.BADGES -> Icons.Filled.Star
        else -> Icons.Filled.Category
    }
}
