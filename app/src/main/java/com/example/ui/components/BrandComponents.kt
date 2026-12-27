package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AshokaNavy
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavySurface
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Saffron
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun PsBrandLogo(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val logoDesc = stringResource(R.string.ps_logo_cd)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .semantics { contentDescription = logoDesc },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = this.size.minDimension
            val radius = s / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(AshokaNavySurface, AshokaNavy, AshokaNavyDeep),
                    start = Offset.Zero,
                    end = Offset(this.size.width, this.size.height),
                ),
                radius = radius,
                center = center,
            )
            drawCircle(
                color = FestiveGold,
                radius = radius - s * 0.045f,
                center = center,
                style = Stroke(width = s * 0.04f),
            )
            val barWidth = s * 0.56f
            val barHeight = s * 0.09f
            val barLeft = (this.size.width - barWidth) / 2f
            drawRoundRect(
                color = Saffron,
                topLeft = Offset(barLeft, s * 0.19f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f),
            )
            drawRoundRect(
                color = EmeraldGreen,
                topLeft = Offset(barLeft, s * 0.72f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f),
            )
        }
        Text(
            text = "PS",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.39f).sp,
            color = PureWhite,
            letterSpacing = (-0.5).sp,
        )
    }
}

@Composable
fun TricolorAccentRibbon(
    height: Dp = 3.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(Saffron),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(PureWhite),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(height * 1.1f)
                    .clip(CircleShape)
                    .background(AshokaNavy),
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(EmeraldGreen),
        )
    }
}

@Composable
fun TopCatalogHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    shopLocation: String,
    onMenuClick: () -> Unit,
    onHomeClick: () -> Unit,
    cartCount: Int,
    onCartClick: () -> Unit,
    onContactClick: () -> Unit,
    isOwnerLoggedIn: Boolean,
    onOwnerButtonClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AshokaNavyDeep)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // Row 1: Hamburger Menu + Clickable PS Logo/Brand + Cart + Contact + OL
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
        ) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.testTag("hamburger_menu_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = stringResource(R.string.menu_cd),
                    tint = PureWhite,
                    modifier = Modifier.size(23.dp),
                )
            }

            // Clickable PS Logo & "Parshav Sales" -> returns Home immediately
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        focusManager.clearFocus()
                        onHomeClick()
                    }
                    .padding(horizontal = 2.dp, vertical = 4.dp)
                    .testTag("home_logo_button"),
            ) {
                PsBrandLogo(size = 34.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFD8A8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Compact Cart button with live badge and visible "Cart" heading
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .widthIn(min = 48.dp)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .semantics { contentDescription = "Cart, $cartCount items" }
                    .clickable { onCartClick() }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("header_cart_button"),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(
                                    containerColor = Saffron,
                                    contentColor = TextPrimary,
                                ) {
                                    Text(
                                        text = if (cartCount > 99) "99+" else cartCount.toString(),
                                        maxLines = 1,
                                    )
                                }
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.cart_label),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 11.sp,
                        ),
                        color = PureWhite,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.width(2.dp))

            // Compact Contacts button with Contacts icon and visible "Contacts" label
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .widthIn(min = 52.dp)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .semantics { contentDescription = "Contacts" }
                    .clickable { onContactClick() }
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .testTag("header_contact_button"),
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = EmeraldGreen,
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f)),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Contacts,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.contacts_label),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 11.sp,
                            ),
                            color = PureWhite,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (isOwnerLoggedIn) {
                IconButton(
                    onClick = onLogoutClick,
                    modifier = Modifier.testTag("header_logout_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.logout),
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = "Owner Panel" }
                        .clickable { onOwnerButtonClick() }
                        .testTag("seller_dashboard_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmeraldGreen,
                        border = BorderStroke(2.dp, PureWhite),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "OL",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                maxLines = 1,
                            )
                        }
                    }
                }
            } else {
                val ownerLoginLabel = stringResource(R.string.owner_login)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = ownerLoginLabel }
                        .clickable { onOwnerButtonClick() }
                        .testTag("owner_login_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1A2E8A),
                        border = BorderStroke(2.dp, Saffron),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "OL",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Row 2: Live Search Bar + Owner Shop Location Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 12.dp, end = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_cd),
                        tint = AshokaNavy,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                            cursorBrush = SolidColor(AshokaNavy),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input"),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.clear_search_cd),
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            // Live Owner Location Badge (clickable -> opens Google Maps)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PureWhite.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.18f)),
                modifier = Modifier
                    .widthIn(max = 136.dp)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { StoreContactInfo.openGoogleMaps(context, shopLocation) }
                    .testTag("owner_location_badge"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Saffron,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = shopLocation,
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        TricolorAccentRibbon(height = 3.dp)
    }
}
