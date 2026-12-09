package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CartItem
import com.example.ui.components.pressScale
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

data class PaymentOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val isRecommended: Boolean = false
)

@Composable
fun PaymentScreen(
    selectedPaymentMethod: String,
    onPaymentMethodSelect: (String) -> Unit,
    subtotal: Double,
    gstAmount: Double,
    deliveryFee: Double,
    totalAmount: Double,
    clinicName: String,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onConfirmOrder: () -> Unit,
    modifier: Modifier = Modifier,
    promoCode: String = "",
    discountAmount: Double = 0.0,
    cartItems: List<CartItem> = emptyList()
) {
    val codOption = PaymentOption(
        id = "Cash on Delivery",
        title = "Cash on Delivery",
        subtitle = "Pay comfortably at your doorstep when warm cookies arrive",
        icon = Icons.Default.Payments,
        isRecommended = true
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            CheckoutStepperHeader(activeStep = 3)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Order Summary & Payment",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = DeepChocolate
            )
            Text(
                text = "Review your bakehouse summary and confirm delivery for ${clinicName.ifBlank { "your order" }}",
                fontSize = 12.5.sp,
                color = WarmCocoa,
                modifier = Modifier.padding(top = 3.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Step 3: Payment Method (immediately visible without scrolling)
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DeepChocolate,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            val isSelected = selectedPaymentMethod == codOption.id || selectedPaymentMethod.isBlank()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 2.dp,
                        color = DeepChocolate,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onPaymentMethodSelect(codOption.id) }
                    .testTag("payment_option_cod"),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeepChocolate),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = codOption.icon,
                            contentDescription = "Cash on Delivery",
                            tint = ButterYellow,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = codOption.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ButterYellow.copy(alpha = 0.65f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SELECTED",
                                    color = DeepChocolate,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = codOption.subtitle,
                            fontSize = 11.5.sp,
                            color = WarmCocoa,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    RadioButton(
                        selected = isSelected,
                        onClick = { onPaymentMethodSelect(codOption.id) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = DeepChocolate,
                            unselectedColor = WarmCocoa
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Step 2: Order Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBeige),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Order Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )

                    if (cartItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        cartItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val packSuffix = item.product.packSize.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                                Text(
                                    text = "${item.product.name}$packSuffix × ${item.quantity}",
                                    fontSize = 12.sp,
                                    color = WarmCocoa,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "₹${item.subtotal.toInt()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepChocolate
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = SoftBeige.copy(alpha = 0.8f))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", fontSize = 13.sp, color = WarmCocoa)
                        Text("₹${subtotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DeepChocolate)
                    }
                    if (discountAmount > 0.0) {
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_promo_discount_row"),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val codeSuffix = if (promoCode.isNotBlank()) " ($promoCode)" else ""
                            Text("Discount$codeSuffix", fontSize = 13.sp, color = CarePointSuccess, fontWeight = FontWeight.Medium)
                            Text("-₹${discountAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CarePointSuccess)
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("GST (IGST / CGST)", fontSize = 13.sp, color = WarmCocoa)
                        Text("₹${gstAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DeepChocolate)
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Delivery Fee", fontSize = 13.sp, color = WarmCocoa)
                        Text(
                            if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (deliveryFee == 0.0) CarePointSuccess else DeepChocolate
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = SoftBeige)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Amount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepChocolate)
                        Text("₹${totalAmount.toInt()}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepChocolate)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Verified Assurance Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, SoftBeige, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = Caramel,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Fresh-Baked Guarantee & GST Invoice",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )
                    Text(
                        text = "Your digital GST invoice is generated instantly once your order is placed.",
                        fontSize = 11.5.sp,
                        color = WarmCocoa
                    )
                }
            }
        }

        // Bottom Sticky CTA Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color.White,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, SoftBeige)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                if (errorMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFEF2F2))
                            .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            color = Color(0xFFB91C1C),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Cash on Delivery", fontSize = 11.5.sp, color = WarmCocoa)
                        Text(
                            text = "₹${totalAmount.toInt()}",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                    }

                    val confirmInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onConfirmOrder,
                        enabled = !isSubmitting,
                        interactionSource = confirmInteraction,
                        modifier = Modifier
                            .height(52.dp)
                            .pressScale(confirmInteraction, 0.96f)
                            .testTag("payment_confirm_order_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepChocolate,
                            contentColor = Cream
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Cream,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Place Cookie Order",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
