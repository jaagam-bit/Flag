package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CurrencyFormatter
import com.example.data.ProductImageResolver
import com.example.ui.OrderRecord
import com.example.ui.theme.AshokaNavy
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavySoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.ErrorRed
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

@Composable
fun DailyVerificationStatusBanner(
    isDailyEmailVerified: Boolean,
    dailyVerifyExpiresAt: Long?,
    linkedMobileMasked: String,
    onReverifyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val remainingLabel = remember(isDailyEmailVerified, dailyVerifyExpiresAt) {
        if (isDailyEmailVerified && dailyVerifyExpiresAt != null) {
            val leftMs = (dailyVerifyExpiresAt - System.currentTimeMillis()).coerceAtLeast(0L)
            val hrs = leftMs / 3_600_000L
            val mins = (leftMs % 3_600_000L) / 60_000L
            "${hrs}h ${mins}m left"
        } else {
            "Verification due"
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDailyEmailVerified) EmeraldSoft else SaffronSoft,
        border = BorderStroke(
            1.dp,
            if (isDailyEmailVerified) EmeraldGreen.copy(alpha = 0.4f) else Saffron.copy(alpha = 0.6f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("owner_daily_verify_banner"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = if (isDailyEmailVerified) EmeraldDark else AshokaNavy,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isDailyEmailVerified) {
                            "Daily email check active ($remainingLabel)"
                        } else {
                            "Daily email check required"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isDailyEmailVerified) EmeraldDark else TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Linked mobile: $linkedMobileMasked",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
            TextButton(
                onClick = onReverifyClick,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("owner_reverify_button"),
            ) {
                Text(if (isDailyEmailVerified) "Re-verify" else "Verify")
            }
        }
    }
}

@Composable
fun OrdersQueueCard(
    activeOrders: List<OrderRecord>,
    completedOrders: List<OrderRecord>,
    onMarkViewed: (Long) -> Unit,
    onCompleteOrder: (Long) -> Unit,
    onRestoreOrder: (Long) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCompleted by remember { mutableStateOf(false) }
    val formatter = remember {
        SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault())
    }
    val displayed = if (showCompleted) completedOrders else activeOrders

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("orders_queue_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Inventory2,
                    contentDescription = null,
                    tint = AshokaNavy,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Orders Received (First on Top)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = AshokaNavy,
                )
            }
            Text(
                text = "Tap any order to mark it viewed. Completed & dispatched orders move out of the active queue.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FilterChip(
                    selected = !showCompleted,
                    onClick = { showCompleted = false },
                    label = { Text("Active (${activeOrders.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AshokaNavy,
                        selectedLabelColor = PureWhite,
                    ),
                    modifier = Modifier.testTag("orders_tab_active"),
                )
                FilterChip(
                    selected = showCompleted,
                    onClick = { showCompleted = true },
                    label = { Text("Completed (${completedOrders.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldDark,
                        selectedLabelColor = PureWhite,
                    ),
                    modifier = Modifier.testTag("orders_tab_completed"),
                )
            }

            if (displayed.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SoftCanvas,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (!showCompleted) {
                            "No active orders yet. Cart orders sent via WhatsApp or the app appear here in sequence with photos, names, and quantities."
                        } else {
                            "No completed orders yet."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    displayed.forEachIndexed { idx, order ->
                        OrderQueueItemCard(
                            order = order,
                            queuePosition = if (!showCompleted) idx + 1 else null,
                            formatter = formatter,
                            onMarkViewed = { onMarkViewed(order.id) },
                            onComplete = { onCompleteOrder(order.id) },
                            onRestore = { onRestoreOrder(order.id) },
                            onDelete = { onDeleteOrder(order.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderQueueItemCard(
    order: OrderRecord,
    queuePosition: Int?,
    formatter: SimpleDateFormat,
    onMarkViewed: () -> Unit,
    onComplete: () -> Unit,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
) {
    val isDone = order.status == "completed"
    val isUnviewed = order.viewedAt == null

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (!isDone && isUnviewed) SaffronSoft.copy(alpha = 0.45f) else SoftCanvas,
        border = BorderStroke(
            width = 1.dp,
            color = if (!isDone && isUnviewed) Saffron else CardBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { if (isUnviewed) onMarkViewed() }
            .testTag("order_card_${order.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            // Header row: Order # + badges
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (queuePosition != null) {
                        "#${order.orderNumber} (Queue #$queuePosition)"
                    } else {
                        "#${order.orderNumber}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = AshokaNavyDeep,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (order.source == "WhatsApp") EmeraldSoft else AshokaNavySoft,
                    ) {
                        Text(
                            text = order.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (order.source == "WhatsApp") EmeraldDark else AshokaNavy,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = when {
                            isDone -> EmeraldDark
                            isUnviewed -> Saffron
                            else -> CardBorder
                        },
                    ) {
                        Text(
                            text = when {
                                isDone -> "Completed"
                                isUnviewed -> "New"
                                else -> "Viewed"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDone) PureWhite else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // Items with photos, names, and quantities
            order.items.forEach { item ->
                val fallbackRes = ProductImageResolver.fallbackDrawableRes(item.category)
                val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PureWhite)
                        .padding(8.dp),
                ) {
                    AsyncImage(
                        model = ProductImageResolver.resolveModel(item.imageSource),
                        contentDescription = item.name,
                        placeholder = previewPainter,
                        error = painterResource(fallbackRes),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftCanvas),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Qty: ${item.quantity} × ${CurrencyFormatter.formatCompact(item.unitPrice)} = ${CurrencyFormatter.formatCompact(item.subtotal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Estimated Total
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Estimated Total",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
                Text(
                    text = CurrencyFormatter.formatCompact(order.estimatedTotal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = AshokaNavy,
                )
            }

            HorizontalDivider(color = CardBorder)

            // Metadata timestamps
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (order.customerNote.isNotBlank()) {
                    Text(
                        text = "Customer / Note: ${order.customerNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                }
                Text(
                    text = "Placed: ${formatter.format(Date(order.createdAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
                Text(
                    text = "Owner Viewed: ${
                        order.viewedAt?.let { formatter.format(Date(it)) } ?: "Not viewed yet"
                    }",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (order.viewedAt != null) EmeraldDark else TextSecondary,
                )
                if (isDone && order.completedAt != null) {
                    Text(
                        text = "Completed & Dispatched: ${formatter.format(Date(order.completedAt))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldDark,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (!isDone) {
                    if (isUnviewed) {
                        OutlinedButton(
                            onClick = onMarkViewed,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("order_mark_viewed_${order.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Viewed")
                        }
                    }
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGreen,
                            contentColor = PureWhite,
                        ),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("order_complete_${order.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Dispatch",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onRestore,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("order_restore_${order.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Move Active")
                    }
                }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("order_delete_${order.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove order",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
