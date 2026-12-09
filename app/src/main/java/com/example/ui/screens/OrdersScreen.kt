package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.components.BakeryEmptyStateCard
import com.example.ui.components.OrderLiveTrackingCard
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointError
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@Composable
fun OrdersScreen(
    orders: List<Order>,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier,
    onReorder: ((Order) -> Unit)? = null,
    onCancelOrder: ((Order) -> Unit)? = null,
    onDownloadInvoice: ((Order) -> Unit)? = null
) {
    var pendingCancelOrder by remember { mutableStateOf<Order?>(null) }

    if (orders.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Cream)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            BakeryEmptyStateCard(
                title = "No Cookie Orders Yet",
                subtitle = "Your warm bakehouse orders, live delivery tracking, and GST invoices will appear here once you place an order.",
                ctaLabel = "Explore Cookies",
                onCtaClick = onBrowseCatalog,
                ctaTestTag = "orders_empty_browse_button"
            )
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(Cream),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "orders_header", contentType = "header") {
                val activeCount = remember(orders) {
                    orders.count { it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Cookie Orders",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                        Text(
                            text = "Real-time Owner House to Home tracking",
                            fontSize = 12.sp,
                            color = WarmCocoa,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (activeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(Color(0xFFDCFCE7))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("orders_active_live_badge")
                            ) {
                                Text(
                                    text = "$activeCount live",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF166534)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(ButterYellow.copy(alpha = 0.65f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${orders.size} orders",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }
                    }
                }
            }

            itemsIndexed(
                items = orders,
                key = { _, order -> order.id },
                contentType = { _, _ -> "order_card" }
            ) { index, order ->
                var showLiveTracker by remember(order.id) {
                    mutableStateOf(index == 0 && order.status != OrderStatus.CANCELLED)
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_item_${order.id}"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SoftBeige),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = order.id,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate
                                )
                                Text(
                                    text = order.date,
                                    fontSize = 11.sp,
                                    color = WarmCocoa
                                )
                            }

                            val statusBg = when (order.status) {
                                OrderStatus.DELIVERED -> Color(0xFFDCFCE7)
                                OrderStatus.DISPATCHED -> ButterYellow
                                OrderStatus.CANCELLED -> Color(0xFFFFDAD6)
                                else -> Cream
                            }
                            val statusText = when (order.status) {
                                OrderStatus.DELIVERED -> Color(0xFF166534)
                                OrderStatus.DISPATCHED -> DeepChocolate
                                OrderStatus.CANCELLED -> CarePointError
                                else -> Caramel
                            }
                            val statusIcon = when (order.status) {
                                OrderStatus.DELIVERED -> Icons.Default.CheckCircle
                                OrderStatus.DISPATCHED -> Icons.Default.LocalShipping
                                else -> Icons.Default.PendingActions
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(statusBg)
                                    .border(1.dp, statusText.copy(alpha = 0.2f), RoundedCornerShape(9999.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = statusText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = order.status.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = SoftBeige)
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = order.clinicName.ifBlank { order.doctorName.ifBlank { "Customer Order" } },
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                        val formattedAddress = remember(order.id, order.address, order.pincode) {
                            buildString {
                                append(order.address)
                                if (order.address.isNotBlank() && !order.address.contains("Indore", ignoreCase = true)) {
                                    append(", Indore")
                                }
                                if (order.pincode.isNotBlank() && !order.address.contains(order.pincode)) {
                                    if (isNotEmpty()) append(" - ")
                                    append(order.pincode)
                                }
                            }.ifBlank { "Indore" }
                        }
                        Text(
                            text = formattedAddress,
                            fontSize = 12.sp,
                            color = WarmCocoa,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        if (order.lineItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            var showAllItems by remember(order.id) { mutableStateOf(false) }
                            val visibleItems = if (showAllItems || order.lineItems.size <= 2) {
                                order.lineItems
                            } else {
                                order.lineItems.take(2)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Cream)
                                    .border(1.dp, SoftBeige, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                visibleItems.forEach { record ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val packSuffix = if (record.packSize.isNotBlank()) " (${record.packSize})" else ""
                                        Text(
                                            text = "${record.name}$packSuffix × ${record.quantity}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = WarmCocoa,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "₹${record.subtotal.toInt()}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepChocolate
                                        )
                                    }
                                }
                                if (order.lineItems.size > 2) {
                                    Text(
                                        text = if (showAllItems) {
                                            "Show fewer items"
                                        } else {
                                            "+ ${order.lineItems.size - 2} more items"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Caramel,
                                        modifier = Modifier
                                            .clickable { showAllItems = !showAllItems }
                                            .padding(top = 2.dp)
                                    )
                                }
                            }
                        } else if (order.itemsSummary.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Cream)
                                    .border(1.dp, SoftBeige, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = order.itemsSummary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = WarmCocoa,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (order.prescriptionReference.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Gift / Order Note: ${order.prescriptionReference}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Caramel
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Payment: ${order.paymentMethod.ifBlank { "Cash on Delivery" }}",
                                    fontSize = 11.5.sp,
                                    color = WarmCocoa
                                )
                                Text(
                                    text = "Incl. GST: ₹${order.gstAmount.toInt()}",
                                    fontSize = 11.5.sp,
                                    color = Caramel,
                                    fontWeight = FontWeight.Medium
                                )
                                if (order.discountAmount > 0.0) {
                                    val codeTag = if (order.promoCode.isNotBlank()) " (${order.promoCode})" else ""
                                    Text(
                                        text = "Promo$codeTag: -₹${order.discountAmount.toInt()}",
                                        fontSize = 11.5.sp,
                                        color = CarePointSuccess,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (order.status == OrderStatus.DELIVERED) "Total Paid" else "Order Total",
                                    fontSize = 11.sp,
                                    color = WarmCocoa
                                )
                                Text(
                                    text = "₹${order.totalAmount.toInt()}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate
                                )
                            }
                        }

                        val canReorder = onReorder != null && (order.lineItems.isNotEmpty() || order.items.isNotEmpty())
                        val canCancel = onCancelOrder != null && order.status == OrderStatus.PENDING
                        val canDownloadInvoice = onDownloadInvoice != null

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = SoftBeige)
                        Spacer(modifier = Modifier.height(12.dp))

                        if (canCancel || canReorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (canCancel) {
                                    OutlinedButton(
                                        onClick = { pendingCancelOrder = order },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("order_cancel_${order.id}"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, CarePointError)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Cancel,
                                            contentDescription = null,
                                            tint = CarePointError,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Cancel Order",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CarePointError
                                        )
                                    }
                                }
                                if (canReorder) {
                                    OutlinedButton(
                                        onClick = { onReorder?.invoke(order) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("order_reorder_${order.id}"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, DeepChocolate)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            tint = DeepChocolate,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Reorder",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DeepChocolate
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (canDownloadInvoice) {
                            OutlinedButton(
                                onClick = { onDownloadInvoice?.invoke(order) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("order_invoice_${order.id}"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SoftBeige),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Cream.copy(alpha = 0.45f),
                                    contentColor = DeepChocolate
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = Caramel,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Download / Share GST Invoice (PDF)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepChocolate
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        OutlinedButton(
                            onClick = { showLiveTracker = !showLiveTracker },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("order_track_${order.id}"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (showLiveTracker) DeepChocolate else SoftBeige
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (showLiveTracker) ButterYellow.copy(alpha = 0.3f) else Color.Transparent,
                                contentColor = DeepChocolate
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = null,
                                tint = DeepChocolate,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showLiveTracker) {
                                    "Hide Live Tracking (Owner → Home)"
                                } else {
                                    "Track Live (Owner → Home)"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepChocolate
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showLiveTracker) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = DeepChocolate,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        AnimatedVisibility(visible = showLiveTracker) {
                            OrderLiveTrackingCard(
                                order = order,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    val targetCancelOrder = pendingCancelOrder
    if (targetCancelOrder != null && onCancelOrder != null) {
        AlertDialog(
            onDismissRequest = { pendingCancelOrder = null },
            modifier = Modifier.testTag("order_cancel_dialog"),
            containerColor = Cream,
            titleContentColor = DeepChocolate,
            textContentColor = WarmCocoa,
            title = {
                Text(
                    text = "Cancel Pending Order?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Order ${targetCancelOrder.id} will be marked as Cancelled before dispatch. You can reorder items anytime from order history."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingCancelOrder = null
                        onCancelOrder(targetCancelOrder)
                    },
                    modifier = Modifier.testTag("order_cancel_confirm_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CarePointError)
                ) {
                    Text("Cancel Order")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelOrder = null }) {
                    Text("Keep Order", color = DeepChocolate)
                }
            }
        )
    }
}
