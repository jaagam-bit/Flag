package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AshokaNavy
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavySoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Saffron
import com.example.ui.theme.SaffronSoft
import com.example.ui.theme.SoftCanvas
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

object StoreContactInfo {
    const val OWNER_NAME = "Vikash Kumar Jain"
    const val PRIMARY_PHONE = "9412611325"
    const val SECONDARY_PHONE = "9045465611"
    const val TERTIARY_PHONE = "8779893126"
    val phones = listOf(PRIMARY_PHONE, SECONDARY_PHONE, TERTIARY_PHONE)

    fun phoneLabel(index: Int): String = when (index) {
        0 -> "Primary (Call, WhatsApp & Orders)"
        1 -> "Secondary (Call & WhatsApp)"
        else -> "Third (Call & WhatsApp)"
    }

    fun openDialer(context: Context, phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$phone"))
        runCatching { context.startActivity(intent) }
    }

    fun openWhatsApp(context: Context, phone: String) {
        val uri = Uri.parse("https://wa.me/91$phone?text=${Uri.encode("Hello Vikash Kumar Jain, I saw your Parshav Sales Republic Day catalog.")}")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }

    fun openWhatsAppOrder(context: Context, orderText: String) {
        val uri = Uri.parse("https://wa.me/91$PRIMARY_PHONE?text=${Uri.encode(orderText)}")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }

    fun openGoogleMaps(context: Context, location: String) {
        val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(location)}")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }
}

@Composable
fun StoreMapCard(
    shopLocation: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("store_map_card")
            .clickable { StoreContactInfo.openGoogleMaps(context, shopLocation) },
    ) {
        Column {
            // Stylized clickable map preview with pin pointing to live owner location
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .background(Color(0xFFE7EEF6)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Soft map blocks & roads
                    drawRect(Color(0xFFDCE7F2), topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.55f))
                    drawRect(Color(0xFFD7EBD7), topLeft = Offset(w * 0.62f, h * 0.12f), size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.42f))
                    drawRect(Color(0xFFE1EAE0), topLeft = Offset(w * 0.08f, h * 0.65f), size = androidx.compose.ui.geometry.Size(w * 0.35f, h * 0.3f))
                    // Roads
                    drawLine(Color.White, Offset(0f, h * 0.52f), Offset(w, h * 0.46f), strokeWidth = 18f)
                    drawLine(Color.White, Offset(w * 0.48f, 0f), Offset(w * 0.52f, h), strokeWidth = 16f)
                    drawLine(Color(0xFFFFE5B4), Offset(w * 0.18f, 0f), Offset(w * 0.85f, h), strokeWidth = 10f)
                }

                // Center Location Pin Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AshokaNavy,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Store location pin",
                                tint = Saffron,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PureWhite,
                        shadowElevation = 2.dp,
                    ) {
                        Text(
                            text = shopLocation,
                            style = MaterialTheme.typography.labelMedium,
                            color = AshokaNavyDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                // Open Google Maps chip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AshokaNavyDeep.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = null,
                            tint = Saffron,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Open Google Maps",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }

            // Compact footer strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Parshav Sales • ${StoreContactInfo.OWNER_NAME}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = shopLocation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "Directions →",
                    style = MaterialTheme.typography.labelLarge,
                    color = AshokaNavy,
                )
            }
        }
    }
}

@Composable
fun ContactOwnerDialog(
    shopLocation: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Contacts",
                    style = MaterialTheme.typography.headlineSmall,
                    color = AshokaNavy,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("contact_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close contacts",
                        tint = AshokaNavyDeep,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AshokaNavySoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(AshokaNavy),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = PureWhite,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = StoreContactInfo.OWNER_NAME,
                                style = MaterialTheme.typography.titleMedium,
                                color = AshokaNavyDeep,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Owner • Call & WhatsApp available",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }

                StoreContactInfo.phones.forEachIndexed { idx, phone ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftCanvas,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = StoreContactInfo.phoneLabel(idx),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldDark,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "+91 $phone",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedButton(
                                    onClick = { StoreContactInfo.openDialer(context, phone) },
                                    shape = RoundedCornerShape(9.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("contact_call_$phone"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Call")
                                }
                                Button(
                                    onClick = { StoreContactInfo.openWhatsApp(context, phone) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldGreen,
                                        contentColor = PureWhite,
                                    ),
                                    shape = RoundedCornerShape(9.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("contact_whatsapp_$phone"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Chat,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("WhatsApp")
                                }
                            }
                        }
                    }
                }

                // Embedded clickable Google Maps preview button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SaffronSoft,
                    border = BorderStroke(1.dp, Saffron.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { StoreContactInfo.openGoogleMaps(context, shopLocation) },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = AshokaNavy,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = shopLocation,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Tap to open location in Google Maps",
                                style = MaterialTheme.typography.labelSmall,
                                color = AshokaNavy,
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            tint = AshokaNavy,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
    )
}
