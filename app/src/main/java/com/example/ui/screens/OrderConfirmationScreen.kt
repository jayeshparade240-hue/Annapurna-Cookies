package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Order
import com.example.ui.components.pressScale
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@Composable
fun OrderConfirmationScreen(
    order: Order?,
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier,
    onDownloadInvoice: ((Order) -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        val badgeScale = remember { Animatable(0.55f) }
        LaunchedEffect(Unit) {
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        Box(
            modifier = Modifier
                .size(90.dp)
                .scale(badgeScale.value)
                .clip(CircleShape)
                .background(ButterYellow.copy(alpha = 0.65f))
                .border(2.dp, Caramel.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Order Placed",
                tint = DeepChocolate,
                modifier = Modifier.size(54.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Order Confirmed!",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = DeepChocolate,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Thank you for ordering from Annapurna Cookies. Your freshly baked batch is now being packed with care.",
            fontSize = 13.5.sp,
            color = WarmCocoa,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Order Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("confirmation_order_card"),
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
                    Column {
                        Text(text = "Order Identifier", fontSize = 11.5.sp, color = WarmCocoa)
                        Text(
                            text = order?.id ?: "—",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9999.dp))
                            .background(ButterYellow.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ORDER RECEIVED",
                            color = DeepChocolate,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = SoftBeige)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Delivery Details",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmCocoa
                )
                val recipientPrimary = order?.let {
                    it.clinicName.ifBlank { it.doctorName }.ifBlank { "Customer Order" }
                } ?: "—"
                Text(
                    text = recipientPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepChocolate,
                    modifier = Modifier.padding(top = 2.dp)
                )
                val formattedDestination = if (order == null) {
                    "—"
                } else {
                    buildString {
                        append(order.address)
                        if (order.address.isNotBlank() && !order.address.contains("Indore", ignoreCase = true)) {
                            append(", Indore")
                        }
                        if (order.pincode.isNotBlank() && !order.address.contains(order.pincode)) {
                            if (isNotEmpty()) append(" - ")
                            append(order.pincode)
                        }
                    }.ifBlank { "—" }
                }
                Text(
                    text = formattedDestination,
                    fontSize = 12.5.sp,
                    color = WarmCocoa
                )
                val contactLine = if (order != null) {
                    if (order.clinicName.isNotBlank() && order.doctorName.isNotBlank()) {
                        "${order.doctorName} • ${order.contactPhone}"
                    } else {
                        order.contactPhone
                    }
                } else {
                    "—"
                }
                Text(
                    text = contactLine,
                    fontSize = 12.5.sp,
                    color = WarmCocoa
                )

                if (!order?.gstin.isNullOrBlank()) {
                    Text(
                        text = "GSTIN: ${order?.gstin}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Caramel,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = SoftBeige)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Payment Mode", fontSize = 12.5.sp, color = WarmCocoa)
                    Text(order?.paymentMethod ?: "—", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = DeepChocolate)
                }
                if ((order?.discountAmount ?: 0.0) > 0.0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val promoTag = if (!order?.promoCode.isNullOrBlank()) " (${order?.promoCode})" else ""
                        Text("Promo Savings$promoTag", fontSize = 12.5.sp, color = CarePointSuccess, fontWeight = FontWeight.Medium)
                        Text("-₹${order?.discountAmount?.toInt() ?: 0}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = CarePointSuccess)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Amount", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = WarmCocoa)
                    Text("₹${order?.totalAmount?.toInt() ?: 0}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepChocolate)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = ButterYellow.copy(alpha = 0.3f)),
            border = BorderStroke(1.dp, ButterYellow)
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    tint = DeepChocolate,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Same-Day Warm Delivery",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )
                    Text(
                        text = "Follow live dispatch from our bakehouse to your doorstep inside My Orders.",
                        fontSize = 11.5.sp,
                        color = WarmCocoa
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        if (order != null && onDownloadInvoice != null) {
            OutlinedButton(
                onClick = { onDownloadInvoice(order) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirmation_invoice_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = DeepChocolate
                ),
                border = BorderStroke(1.dp, SoftBeige)
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = Caramel,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download / Share GST Invoice (PDF)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        val viewOrdersInteraction = remember { MutableInteractionSource() }
        Button(
            onClick = onViewOrders,
            interactionSource = viewOrdersInteraction,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .pressScale(viewOrdersInteraction, 0.97f)
                .testTag("confirmation_view_orders_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = DeepChocolate,
                contentColor = Cream
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("View in My Orders", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onContinueShopping,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("confirmation_continue_shopping_button"),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SoftBeige),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = DeepChocolate
            )
        ) {
            Text("Back to Cookie Menu", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}
