package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CurrencyFormatter
import com.example.data.ProductImageResolver
import com.example.ui.CartItemUi
import com.example.ui.OrderRecord
import com.example.ui.theme.AshokaNavy
import com.example.ui.theme.AshokaNavySoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftCanvas
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    productId: Long,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = AshokaNavySoft,
        border = BorderStroke(1.dp, AshokaNavy.copy(alpha = 0.25f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier.testTag("qty_dec_$productId"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "Decrease quantity",
                    tint = AshokaNavy,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = AshokaNavy,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(28.dp)
                    .testTag("qty_val_$productId"),
            )
            IconButton(
                onClick = onIncrement,
                modifier = Modifier.testTag("qty_inc_$productId"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Increase quantity",
                    tint = AshokaNavy,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingCartBottomSheet(
    cartItems: List<CartItemUi>,
    estimatedTotal: Double,
    shopLocation: String,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    onClearCart: () -> Unit,
    onPlaceOrder: (source: String, customerNote: String) -> OrderRecord?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customerName by remember { mutableStateOf("") }
    val totalUnits = cartItems.sumOf { it.quantity }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            // Sheet Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AshokaNavySoft),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = AshokaNavy,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Shopping Cart",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "$totalUnits ${if (totalUnits == 1) "item" else "items"} • Inquiry order only (no online payment)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cart_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close cart",
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = CardBorder)
            Spacer(modifier = Modifier.height(10.dp))

            if (cartItems.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Your cart is empty",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select products using \"Add to Cart\" to build your WhatsApp order.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                ) {
                    items(cartItems, key = { it.product.id }) { item ->
                        CartItemRow(
                            item = item,
                            onDecrement = { onDecrement(item.product.id) },
                            onIncrement = { onIncrement(item.product.id) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Your Name (groups repeat orders within 2 days)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cart_customer_name_input"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Estimated Total Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSoft,
                    border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Column {
                            Text(
                                text = "Estimated Total",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "No online payment • Final price confirmed on WhatsApp",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatCompact(estimatedTotal),
                            style = MaterialTheme.typography.headlineSmall,
                            color = EmeraldDark,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("cart_estimated_total"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onClearCart,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("cart_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear")
                    }

                    Button(
                        onClick = {
                            val ord = onPlaceOrder("App", customerName)
                            if (ord != null) {
                                customerName = ""
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AshokaNavy,
                            contentColor = PureWhite,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cart_place_order_button"),
                    ) {
                        Text(
                            text = "Place Order",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val itemsSnapshot = cartItems
                        val totalSnapshot = estimatedTotal
                        val noteSnapshot = customerName.trim()
                        val ord = onPlaceOrder("WhatsApp", noteSnapshot)
                        if (ord != null) {
                            val orderMessage = buildWhatsAppOrderMessage(
                                orderNumber = ord.orderNumber,
                                cartItems = itemsSnapshot,
                                estimatedTotal = totalSnapshot,
                                customerName = noteSnapshot,
                                shopLocation = shopLocation,
                            )
                            StoreContactInfo.openWhatsAppOrder(context, orderMessage)
                            customerName = ""
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = PureWhite,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cart_send_whatsapp_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Send Order on WhatsApp",
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .height(48.dp),
                ) {
                    Text("Continue Browsing")
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemUi,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    val fallbackRes = ProductImageResolver.fallbackDrawableRes(item.product.category)
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SoftCanvas,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.product.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
        ) {
            AsyncImage(
                model = ProductImageResolver.resolveModel(item.product.imageSource),
                contentDescription = item.product.name,
                placeholder = previewPainter,
                error = painterResource(fallbackRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PureWhite),
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${CurrencyFormatter.formatCompact(item.product.priceInr)} each",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    QuantityStepper(
                        quantity = item.quantity,
                        onDecrement = onDecrement,
                        onIncrement = onIncrement,
                        productId = item.product.id,
                    )
                    Text(
                        text = CurrencyFormatter.formatCompact(item.lineTotal),
                        style = MaterialTheme.typography.titleSmall,
                        color = AshokaNavy,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

private fun buildWhatsAppOrderMessage(
    orderNumber: Int,
    cartItems: List<CartItemUi>,
    estimatedTotal: Double,
    customerName: String,
    shopLocation: String,
): String {
    val lines = mutableListOf<String>()
    lines += "Hello ${StoreContactInfo.OWNER_NAME} (Parshav Sales),"
    lines += "Order #$orderNumber — I would like to inquire/order these items:"
    lines += ""
    cartItems.forEachIndexed { idx, item ->
        lines += "${idx + 1}. ${item.product.name}"
        lines += "   Qty: ${item.quantity} x ${CurrencyFormatter.formatCompact(item.product.priceInr)} = ${CurrencyFormatter.formatCompact(item.lineTotal)}"
    }
    lines += ""
    lines += "Estimated Total: ${CurrencyFormatter.formatCompact(estimatedTotal)}"
    lines += "(No online payment made — please confirm availability & final amount)"
    if (customerName.isNotEmpty()) {
        lines += "Customer Name: $customerName"
    }
    lines += "Store: $shopLocation"
    return lines.joinToString("\n")
}
