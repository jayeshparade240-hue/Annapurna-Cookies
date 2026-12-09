package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.location.LocationAddressHelper
import com.example.model.AddressEntity
import com.example.model.CustomerProfile
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.components.AnnapurnaBrandMark
import com.example.ui.components.OrderLiveTrackingCard
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointError
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

private enum class ProfileSheetType {
    NONE, SAVED_ADDRESSES, HELP_SUPPORT, ABOUT_US, PRIVACY_POLICY
}

@Composable
fun ProfileScreen(
    profile: CustomerProfile,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    orders: List<Order> = emptyList(),
    onViewOrders: () -> Unit = {},
    onBrowseCatalog: () -> Unit = {},
    savedAddresses: List<AddressEntity> = emptyList()
) {
    val context = LocalContext.current
    val featuredOrder = remember(orders) {
        orders.firstOrNull {
            it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED
        } ?: orders.firstOrNull()
    }
    var showFullTimeline by remember(featuredOrder?.id) {
        mutableStateOf(
            featuredOrder != null &&
                featuredOrder.status != OrderStatus.DELIVERED &&
                featuredOrder.status != OrderStatus.CANCELLED
        )
    }
    var activeDialog by remember { mutableStateOf(ProfileSheetType.NONE) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Minimalist Luxury Customer Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBeige),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnnapurnaBrandMark(size = 52.dp, cornerRadius = 16.dp)

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.doctorName.ifBlank { profile.clinicName.ifBlank { "Cookie Connoisseur" } },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = profile.clinicName.ifBlank { profile.email.ifBlank { "Annapurna Cookies Member" } },
                            fontSize = 12.5.sp,
                            color = WarmCocoa,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 5.dp)
                                .clip(RoundedCornerShape(9999.dp))
                                .background(ButterYellow.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (profile.uid.isNotBlank()) "VERIFIED ACCOUNT" else "SIGNED OUT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }
                    }
                }
            }
        }

        // Real-Time Order Tracking Preview
        item(key = "profile_live_order_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_live_order_section"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Live Order Tracking",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                        Text(
                            text = if (featuredOrder != null) {
                                "Order ${featuredOrder.id} • Owner House to Your House"
                            } else {
                                "Real-time transit from Owner Bakery to your doorstep"
                            },
                            fontSize = 12.sp,
                            color = WarmCocoa
                        )
                    }
                    if (featuredOrder != null && featuredOrder.status != OrderStatus.CANCELLED) {
                        TextButton(
                            onClick = { showFullTimeline = !showFullTimeline },
                            modifier = Modifier.testTag("profile_tracker_toggle_timeline")
                        ) {
                            Text(
                                text = if (showFullTimeline) "Compact" else "Timeline",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = if (showFullTimeline) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = DeepChocolate,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (featuredOrder != null) {
                    OrderLiveTrackingCard(
                        order = featuredOrder,
                        compact = !showFullTimeline
                    )
                    OutlinedButton(
                        onClick = onViewOrders,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_view_all_orders_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DeepChocolate),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = DeepChocolate
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = DeepChocolate,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "View All Orders (${orders.size})",
                            fontWeight = FontWeight.SemiBold,
                            color = DeepChocolate
                        )
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_live_order_empty"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SoftBeige)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(ButterYellow.copy(alpha = 0.55f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = DeepChocolate,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "No Active Cookie Orders",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepChocolate
                                    )
                                    Text(
                                        text = "Once you order warm cookies, live tracking from Owner House to your home will appear right here.",
                                        fontSize = 12.sp,
                                        color = WarmCocoa,
                                        lineHeight = 17.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = onBrowseCatalog,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_browse_catalog_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, DeepChocolate),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepChocolate)
                            ) {
                                Text(
                                    text = "Explore Cookies",
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepChocolate
                                )
                            }
                        }
                    }
                }
            }
        }

        if (profile.doctorName.isBlank() || profile.address.isBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ButterYellow.copy(alpha = 0.3f)),
                    border = BorderStroke(1.dp, ButterYellow)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = DeepChocolate,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Complete your name & delivery address to speed up cookie checkout.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = DeepChocolate,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        // Customer Information Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBeige),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Customer Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                        TextButton(
                            onClick = onEditProfile,
                            modifier = Modifier.testTag("profile_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Caramel,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", fontWeight = FontWeight.Bold, color = DeepChocolate)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ProfileDetailRow(
                        icon = Icons.Default.Email,
                        title = "Account Email",
                        value = profile.email.ifBlank { "Not provided" }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SoftBeige)
                    Spacer(modifier = Modifier.height(10.dp))

                    ProfileDetailRow(
                        icon = Icons.Default.Call,
                        title = "Contact Phone",
                        value = profile.phone.ifBlank { "Not provided" }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SoftBeige)
                    Spacer(modifier = Modifier.height(10.dp))

                    val formattedAddress = buildString {
                        if (profile.address.isNotBlank()) {
                            append(profile.address)
                            if (profile.city.isNotBlank()) append(", ${profile.city}")
                            if (profile.pincode.isNotBlank()) append(" - ${profile.pincode}")
                        }
                        if (profile.latitude != null && profile.longitude != null) {
                            if (isNotEmpty()) append("\n")
                            append("GPS: ${LocationAddressHelper.formatCoordinates(profile.latitude, profile.longitude)}")
                        }
                    }.ifBlank { "Not provided" }

                    ProfileDetailRow(
                        icon = Icons.Default.LocationOn,
                        title = "Primary Delivery Address",
                        value = formattedAddress
                    )

                    if (profile.gstin.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = SoftBeige)
                        Spacer(modifier = Modifier.height(10.dp))
                        ProfileDetailRow(
                            icon = Icons.Default.Receipt,
                            title = "GSTIN",
                            value = profile.gstin
                        )
                    }
                }
            }
        }

        // Minimalist Menu Card (My Orders, Saved Addresses, Help & Support, About Us, Privacy Policy)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBeige),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        title = "My Orders",
                        subtitle = "${orders.size} placed cookie orders",
                        onClick = onViewOrders,
                        testTag = "profile_menu_my_orders"
                    )
                    HorizontalDivider(color = SoftBeige, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuItem(
                        icon = Icons.Default.LocationOn,
                        title = "Saved Addresses",
                        subtitle = if (savedAddresses.isEmpty()) "Manage delivery addresses" else "${savedAddresses.size} saved destination(s)",
                        onClick = { activeDialog = ProfileSheetType.SAVED_ADDRESSES },
                        testTag = "profile_menu_saved_addresses"
                    )
                    HorizontalDivider(color = SoftBeige, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        title = "Help & Support",
                        subtitle = "Indore bakehouse customer concierge",
                        onClick = { activeDialog = ProfileSheetType.HELP_SUPPORT },
                        testTag = "profile_menu_help_support"
                    )
                    HorizontalDivider(color = SoftBeige, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuItem(
                        icon = Icons.Default.Info,
                        title = "About Us",
                        subtitle = "The Annapurna Cookies craft & promise",
                        onClick = { activeDialog = ProfileSheetType.ABOUT_US },
                        testTag = "profile_menu_about_us"
                    )
                    HorizontalDivider(color = SoftBeige, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuItem(
                        icon = Icons.Default.PrivacyTip,
                        title = "Privacy Policy",
                        subtitle = "Order, location & invoice data usage",
                        onClick = { activeDialog = ProfileSheetType.PRIVACY_POLICY },
                        testTag = "profile_menu_privacy_policy"
                    )
                }
            }
        }

        // Logout Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_sign_out_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CarePointError.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = CarePointError
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
            }
        }
    }

    when (activeDialog) {
        ProfileSheetType.SAVED_ADDRESSES -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ProfileSheetType.NONE },
                containerColor = Cream,
                titleContentColor = DeepChocolate,
                textContentColor = WarmCocoa,
                title = { Text("Saved Addresses", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (savedAddresses.isEmpty() && profile.address.isBlank()) {
                            Text("No saved delivery addresses yet. Add your primary delivery address in your profile or during checkout.")
                        } else {
                            if (profile.address.isNotBlank()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(1.dp, SoftBeige, RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Text("Primary Address", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Caramel)
                                    Text(profile.address, fontSize = 13.sp, color = DeepChocolate, fontWeight = FontWeight.SemiBold)
                                    if (profile.pincode.isNotBlank()) {
                                        Text("${profile.city.ifBlank { "Indore" }} • ${profile.pincode}", fontSize = 11.5.sp, color = WarmCocoa)
                                    }
                                }
                            }
                            savedAddresses.forEach { addr ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(1.dp, SoftBeige, RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(addr.fullName.ifBlank { "Saved Destination" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepChocolate)
                                    Text(addr.address, fontSize = 12.5.sp, color = WarmCocoa)
                                    Text("Indore • ${addr.pincode} • ${addr.phone}", fontSize = 11.sp, color = WarmCocoa)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            activeDialog = ProfileSheetType.NONE
                            onEditProfile()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepChocolate, contentColor = Cream)
                    ) {
                        Text("Edit Primary Address")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = ProfileSheetType.NONE }) {
                        Text("Close", color = DeepChocolate)
                    }
                }
            )
        }

        ProfileSheetType.HELP_SUPPORT -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ProfileSheetType.NONE },
                containerColor = Cream,
                titleContentColor = DeepChocolate,
                textContentColor = WarmCocoa,
                title = { Text("Help & Support", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Annapurna Cookies Indore Bakehouse Desk")
                        Text("Bakehouse Hours: 8:00 AM – 9:30 PM Daily")
                        Text("For bulk gifting, wedding hampers, or live delivery assistance, tap below to reach our concierge team.")
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            activeDialog = ProfileSheetType.NONE
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+917314002200"))
                            runCatching { context.startActivity(dialIntent) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepChocolate, contentColor = Cream)
                    ) {
                        Text("Call Bakehouse")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = ProfileSheetType.NONE }) {
                        Text("Close", color = DeepChocolate)
                    }
                }
            )
        }

        ProfileSheetType.ABOUT_US -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ProfileSheetType.NONE },
                containerColor = Cream,
                titleContentColor = DeepChocolate,
                textContentColor = WarmCocoa,
                title = { Text("About Annapurna Cookies", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Annapurna Cookies is an artisan Indore bakehouse crafting small-batch cookies with cultured butter, Belgian couverture chocolate, and slow-roasted nuts. Every box is baked fresh and dispatched warm from our bakehouse straight to your doorstep."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = ProfileSheetType.NONE }) {
                        Text("Close", fontWeight = FontWeight.Bold, color = DeepChocolate)
                    }
                }
            )
        }

        ProfileSheetType.PRIVACY_POLICY -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ProfileSheetType.NONE },
                containerColor = Cream,
                titleContentColor = DeepChocolate,
                textContentColor = WarmCocoa,
                title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Your Google Sign-In identity, delivery address, optional GPS coordinates, and order history are stored securely in your private cloud account strictly to fulfill cookie deliveries, provide real-time tracking, and generate GST tax invoices."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = ProfileSheetType.NONE }) {
                        Text("Close", fontWeight = FontWeight.Bold, color = DeepChocolate)
                    }
                }
            )
        }

        ProfileSheetType.NONE -> Unit
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Cream)
                .border(1.dp, SoftBeige, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Caramel,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = DeepChocolate
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = WarmCocoa,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = title,
            tint = WarmCocoa.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    title: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Cream)
                .border(1.dp, SoftBeige, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Caramel,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, fontSize = 11.sp, color = WarmCocoa)
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepChocolate,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}
