package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CurrencyFormatter
import com.example.data.ProductCategories
import com.example.data.ProductEntity
import com.example.data.ProductImageResolver
import com.example.ui.OrderRecord
import com.example.ui.UpdateLogEntry
import com.example.ui.theme.AshokaNavy
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavySoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Saffron
import com.example.ui.theme.SaffronSoft
import com.example.ui.theme.SoftCanvas
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun OwnerLoginDialog(
    errorMessage: String?,
    isDailyEmailVerified: Boolean,
    dailyVerifyExpiresAt: Long?,
    otpExpiresAt: Long?,
    generatedOtpPreview: String?,
    otpStatusMessage: String?,
    otpError: String?,
    onSendOtp: (String) -> Unit,
    onDismiss: () -> Unit,
    onLogin: (username: String, password: String, email: String, otp: String) -> Unit,
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableStateOf(0L) }

    LaunchedEffect(otpExpiresAt) {
        if (otpExpiresAt == null) {
            remainingSeconds = 0L
        } else {
            while (true) {
                val left = ((otpExpiresAt - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
                remainingSeconds = left
                if (left <= 0L) break
                delay(1000L)
            }
        }
    }

    val dailyRemainingText = remember(isDailyEmailVerified, dailyVerifyExpiresAt) {
        if (isDailyEmailVerified && dailyVerifyExpiresAt != null) {
            val leftMs = (dailyVerifyExpiresAt - System.currentTimeMillis()).coerceAtLeast(0L)
            val hrs = leftMs / 3_600_000L
            val mins = (leftMs % 3_600_000L) / 60_000L
            "${hrs}h ${mins}m remaining"
        } else {
            ""
        }
    }

    val mins = remainingSeconds / 60L
    val secs = remainingSeconds % 60L
    val timerLabel = if (otpExpiresAt != null) {
        if (remainingSeconds > 0L) {
            "OTP valid: %02d:%02d".format(mins, secs)
        } else {
            "OTP expired — tap Send OTP again"
        }
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        icon = { PsBrandLogo(size = 48.dp) },
        title = {
            Text(
                text = stringResource(R.string.owner_portal_title),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDailyEmailVerified) EmeraldSoft else SaffronSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (isDailyEmailVerified) {
                            "Today's email verification is active ($dailyRemainingText). Sign in with username and password."
                        } else {
                            "Once-a-day email check required. Verify your linked email OTP along with your username and password."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDailyEmailVerified) EmeraldDark else TextPrimary,
                        modifier = Modifier.padding(10.dp),
                    )
                }

                val shownError = errorMessage ?: otpError
                if (shownError != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ErrorSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = shownError,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                if (!isDailyEmailVerified) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Linked Email ID (Daily Check)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input"),
                    )

                    Button(
                        onClick = { onSendOtp(email) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Saffron,
                            contentColor = TextPrimary,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_send_otp_button"),
                    ) {
                        Text(
                            text = if (generatedOtpPreview != null) "Resend 6-Digit OTP" else "Send OTP (10 min)",
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    if (generatedOtpPreview != null && otpStatusMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AshokaNavySoft,
                            border = BorderStroke(1.dp, AshokaNavy.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(10.dp),
                            ) {
                                Text(
                                    text = otpStatusMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AshokaNavyDeep,
                                )
                                Text(
                                    text = "Preview OTP: $generatedOtpPreview",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AshokaNavy,
                                    modifier = Modifier.testTag("login_otp_preview_code"),
                                )
                                if (timerLabel != null) {
                                    Text(
                                        text = timerLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (remainingSeconds > 0L) EmeraldDark else ErrorRed,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = { Text("6-Digit OTP") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_otp_input"),
                    )
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(R.string.username_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_username_input"),
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.password_label)) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = "Toggle password visibility",
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = { onLogin(username, password, email, otpInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AshokaNavy,
                    contentColor = PureWhite,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("login_submit_button"),
            ) {
                Text(stringResource(R.string.sign_in))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SellerDashboardScreen(
    products: List<ProductEntity>,
    shopLocation: String,
    sellerCategories: List<String>,
    editingProduct: ProductEntity?,
    activeOrders: List<OrderRecord>,
    completedOrders: List<OrderRecord>,
    isDailyEmailVerified: Boolean,
    dailyVerifyExpiresAt: Long?,
    linkedMobileMasked: String,
    onReverifyDailyEmail: () -> Unit,
    onMarkOrderViewed: (Long) -> Unit,
    onCompleteOrder: (Long) -> Unit,
    onRestoreOrder: (Long) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    updateLogs: List<UpdateLogEntry>,
    lastUpdatedAt: Long?,
    onClearUpdateLogs: () -> Unit,
    onBackToStorefront: () -> Unit,
    onLogout: () -> Unit,
    onSaveLocation: (String) -> Unit,
    onAddCategory: (String) -> String?,
    onRemoveCategory: (String) -> Unit,
    onStartEdit: (ProductEntity) -> Unit,
    onClearEdit: () -> Unit,
    onRequestDelete: (ProductEntity) -> Unit,
    onSaveProduct: (
        name: String,
        priceInr: Double,
        category: String,
        description: String,
        imageUrl: String,
        pickedPhotoUri: Uri?,
        editingExisting: ProductEntity?,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBackToStorefront() }

    var locationInput by remember(shopLocation) { mutableStateOf(shopLocation) }
    var locationError by remember { mutableStateOf<String?>(null) }

    var newCategoryInput by remember { mutableStateOf("") }
    var categoryError by remember { mutableStateOf<String?>(null) }

    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var category by remember(sellerCategories) {
        mutableStateOf(sellerCategories.firstOrNull() ?: ProductCategories.FLAGS)
    }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri
            imageUrl = ""
        }
    }

    LaunchedEffect(editingProduct) {
        if (editingProduct != null) {
            name = editingProduct.name
            priceText = if (editingProduct.priceInr % 1.0 == 0.0) {
                editingProduct.priceInr.toInt().toString()
            } else {
                editingProduct.priceInr.toString()
            }
            category = editingProduct.category
            description = editingProduct.description
            imageUrl = if (editingProduct.imageSource.startsWith("http")) {
                editingProduct.imageSource
            } else {
                ""
            }
            pickedPhotoUri = null
            formError = null
        }
    }

    fun resetForm() {
        name = ""
        priceText = ""
        category = sellerCategories.firstOrNull() ?: ProductCategories.FLAGS
        description = ""
        imageUrl = ""
        pickedPhotoUri = null
        formError = null
        onClearEdit()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftCanvas),
    ) {
        // Seller Top Header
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
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                IconButton(
                    onClick = onBackToStorefront,
                    modifier = Modifier.testTag("seller_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_to_store),
                        tint = PureWhite,
                    )
                }
                PsBrandLogo(size = 36.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.seller_dashboard),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        maxLines = 1,
                    )
                    Text(
                        text = "Parshav Sales • Live Catalog",
                        style = MaterialTheme.typography.labelSmall,
                        color = Saffron,
                        maxLines = 1,
                    )
                }
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("seller_logout_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.logout),
                        tint = PureWhite,
                    )
                }
            }
            TricolorAccentRibbon(height = 3.dp)
        }

        val bottomNavInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            userScrollEnabled = true,
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 14.dp,
                bottom = bottomNavInset + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            // Daily Verification Status & Linked Mobile
            item(key = "daily_verify_banner") {
                DailyVerificationStatusBanner(
                    isDailyEmailVerified = isDailyEmailVerified,
                    dailyVerifyExpiresAt = dailyVerifyExpiresAt,
                    linkedMobileMasked = linkedMobileMasked,
                    onReverifyClick = onReverifyDailyEmail,
                )
            }

            // 0. Orders Received (Chronological FIFO — First Order on Top)
            item(key = "orders_queue_card") {
                OrdersQueueCard(
                    activeOrders = activeOrders,
                    completedOrders = completedOrders,
                    onMarkViewed = onMarkOrderViewed,
                    onCompleteOrder = onCompleteOrder,
                    onRestoreOrder = onRestoreOrder,
                    onDeleteOrder = onDeleteOrder,
                )
            }

            // 1. Set / Update Business Location Card
            item(key = "location_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = Saffron,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.shop_location_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = AshokaNavy,
                            )
                        }
                        Text(
                            text = "Displayed immediately in the header badge for all visitors.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                        if (locationError != null) {
                            Text(
                                text = locationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = locationInput,
                                onValueChange = {
                                    locationInput = it
                                    locationError = null
                                },
                                placeholder = { Text(stringResource(R.string.shop_location_hint)) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("seller_location_input"),
                            )
                            Button(
                                onClick = {
                                    if (locationInput.trim().isEmpty()) {
                                        locationError = "Enter a city or shop address."
                                    } else {
                                        onSaveLocation(locationInput.trim())
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AshokaNavy,
                                    contentColor = PureWhite,
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("seller_save_location_button"),
                            ) {
                                Text(text = "Save")
                            }
                        }
                    }
                }
            }

            // 2. Manage Item Categories Card
            item(key = "categories_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Category,
                                contentDescription = null,
                                tint = EmeraldGreen,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Manage Item Categories",
                                style = MaterialTheme.typography.headlineSmall,
                                color = AshokaNavy,
                            )
                        }
                        Text(
                            text = "Add your own categories. They appear immediately in the top strip, menu drawer, and product dropdown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                        if (categoryError != null) {
                            Text(
                                text = categoryError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = newCategoryInput,
                                onValueChange = {
                                    newCategoryInput = it
                                    categoryError = null
                                },
                                placeholder = { Text("e.g. Car Flags & Stickers") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("seller_new_category_input"),
                            )
                            Button(
                                onClick = {
                                    val error = onAddCategory(newCategoryInput)
                                    if (error != null) {
                                        categoryError = error
                                    } else {
                                        category = newCategoryInput.trim()
                                        newCategoryInput = ""
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldGreen,
                                    contentColor = PureWhite,
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("seller_add_category_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add")
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            sellerCategories.forEach { catName ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = AshokaNavySoft,
                                    border = BorderStroke(1.dp, CardBorder),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = 12.dp, end = 2.dp),
                                    ) {
                                        Text(
                                            text = catName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = AshokaNavy,
                                        )
                                        IconButton(
                                            onClick = { onRemoveCategory(catName) },
                                            modifier = Modifier.testTag("remove_cat_${catName.replace(" ", "_").lowercase()}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Remove $catName",
                                                tint = ErrorRed,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Upload / Edit Product Form Card
            item(key = "product_form") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, CardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (editingProduct != null) {
                                    stringResource(R.string.edit_product)
                                } else {
                                    stringResource(R.string.upload_product)
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                color = AshokaNavy,
                            )
                            if (editingProduct != null) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SaffronSoft,
                                ) {
                                    Text(
                                        text = "Editing",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        if (formError != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ErrorSoft,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = formError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorRed,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                formError = null
                            },
                            label = { Text(stringResource(R.string.product_name)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seller_name_input"),
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = priceText,
                                onValueChange = {
                                    priceText = it.filter { ch -> ch.isDigit() || ch == '.' }
                                    formError = null
                                },
                                label = { Text(stringResource(R.string.price_inr)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(0.42f)
                                    .testTag("seller_price_input"),
                            )

                            ExposedDropdownMenuBox(
                                expanded = categoryExpanded,
                                onExpandedChange = { categoryExpanded = it },
                                modifier = Modifier.weight(0.58f),
                            ) {
                                OutlinedTextField(
                                    value = category,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(stringResource(R.string.category_label)) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth(),
                                )
                                ExposedDropdownMenu(
                                    expanded = categoryExpanded,
                                    onDismissRequest = { categoryExpanded = false },
                                ) {
                                    sellerCategories.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                category = option
                                                categoryExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = {
                                description = it
                                formError = null
                            },
                            label = { Text(stringResource(R.string.short_description)) },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seller_desc_input"),
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("seller_pick_photo_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (pickedPhotoUri != null) "Photo Set" else stringResource(R.string.pick_gallery_photo),
                                    maxLines = 1,
                                )
                            }

                            OutlinedTextField(
                                value = imageUrl,
                                onValueChange = {
                                    imageUrl = it
                                    if (it.isNotBlank()) pickedPhotoUri = null
                                },
                                label = { Text(stringResource(R.string.image_url_label)) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("seller_url_input"),
                            )
                        }

                        if (pickedPhotoUri != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AshokaNavySoft)
                                    .padding(8.dp),
                            ) {
                                AsyncImage(
                                    model = pickedPhotoUri,
                                    contentDescription = "Selected preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.photo_selected),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AshokaNavy,
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                onClick = { resetForm() },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text(stringResource(R.string.reset_form))
                            }
                            Button(
                                onClick = {
                                    val parsedPrice = priceText.toDoubleOrNull()
                                    when {
                                        name.trim().isEmpty() -> formError = "Please enter a product name."
                                        parsedPrice == null || parsedPrice <= 0.0 -> formError = "Price must be a positive amount in ₹."
                                        description.trim().isEmpty() -> formError = "Please enter a short description."
                                        else -> {
                                            onSaveProduct(
                                                name,
                                                parsedPrice,
                                                category,
                                                description,
                                                imageUrl,
                                                pickedPhotoUri,
                                                editingProduct,
                                            )
                                            resetForm()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldGreen,
                                    contentColor = PureWhite,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("seller_save_product_button"),
                            ) {
                                Icon(
                                    imageVector = if (editingProduct != null) Icons.Filled.Save else Icons.Filled.Publish,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (editingProduct != null) {
                                        stringResource(R.string.update_product)
                                    } else {
                                        stringResource(R.string.save_product)
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // 3. Live Inventory List
            item(key = "inventory_header") {
                Text(
                    text = "${stringResource(R.string.live_inventory)} (${products.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            items(products, key = { it.id }) { item ->
                SellerInventoryRow(
                    product = item,
                    onEdit = { onStartEdit(item) },
                    onDelete = { onRequestDelete(item) },
                )
            }

            // 4. Update Tracking (Date & Time Log) Card
            item(key = "update_log_card") {
                UpdateTrackingCard(
                    updateLogs = updateLogs,
                    lastUpdatedAt = lastUpdatedAt,
                    onClearLogs = onClearUpdateLogs,
                )
            }
        }
    }
}

@Composable
private fun UpdateTrackingCard(
    updateLogs: List<UpdateLogEntry>,
    lastUpdatedAt: Long?,
    onClearLogs: () -> Unit,
) {
    val formatter = remember {
        SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault())
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_tracking_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = AshokaNavy,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Update Tracking",
                        style = MaterialTheme.typography.headlineSmall,
                        color = AshokaNavy,
                    )
                }
                if (updateLogs.isNotEmpty()) {
                    TextButton(
                        onClick = onClearLogs,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("clear_update_log_button"),
                    ) {
                        Text("Clear Log")
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldSoft,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (lastUpdatedAt != null && lastUpdatedAt > 0L) {
                        "Last updated: ${formatter.format(Date(lastUpdatedAt))}"
                    } else {
                        "Last updated: No changes recorded yet"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            if (updateLogs.isEmpty()) {
                Text(
                    text = "Every time you update location, categories, or products, the exact date and time will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    updateLogs.take(15).forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SoftCanvas,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = entry.action,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (entry.detail.isNotBlank()) {
                                    Text(
                                        text = entry.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = formatter.format(Date(entry.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerInventoryRow(
    product: ProductEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val fallbackRes = ProductImageResolver.fallbackDrawableRes(product.category)
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
        ) {
            AsyncImage(
                model = ProductImageResolver.resolveModel(product.imageSource),
                contentDescription = product.name,
                placeholder = previewPainter,
                error = painterResource(fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SoftCanvas),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldDark,
                    maxLines = 1,
                )
                Text(
                    text = CurrencyFormatter.formatCompact(product.priceInr),
                    style = MaterialTheme.typography.titleSmall,
                    color = AshokaNavy,
                )
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("seller_edit_${product.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.edit_cd),
                    tint = AshokaNavy,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("seller_delete_${product.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.delete_cd),
                    tint = ErrorRed,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun DeleteProductDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        icon = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(ErrorSoft),
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = null,
                    tint = ErrorRed,
                )
            }
        },
        title = {
            Text(
                text = "Remove product?",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
        },
        text = {
            Text(
                text = "\"${product.name}\" will be removed immediately from the live catalog.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed,
                    contentColor = PureWhite,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_delete_button"),
            ) {
                Text("Delete")
            }
        },
    )
}
