package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CartItem
import com.example.model.PromoDeal
import com.example.ui.components.BakeryEmptyStateCard
import com.example.ui.components.CarePointAsyncImage
import com.example.ui.components.QuantitySelector
import com.example.ui.components.pressScale
import com.example.ui.components.resolveCategoryDrawableRes
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointError
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    subtotal: Double,
    gstAmount: Double,
    deliveryFee: Double,
    total: Double,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onProceedToCheckout: () -> Unit,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier,
    availablePromos: List<PromoDeal> = emptyList(),
    promoInput: String = "",
    onPromoInputChange: (String) -> Unit = {},
    appliedPromoCode: String? = null,
    promoDiscountAmount: Double = 0.0,
    promoError: String? = null,
    onApplyPromo: (String) -> Unit = {},
    onRemovePromo: () -> Unit = {},
    bottomBarOffset: Dp = 0.dp
) {
    if (cartItems.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Cream)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            BakeryEmptyStateCard(
                title = "Your Cookie Basket is Empty",
                subtitle = "Explore warm chocolate chip, artisanal butter, and stuffed choco lava cookies baked fresh every morning.",
                ctaLabel = "Explore Cookies",
                onCtaClick = onBrowseCatalog,
                ctaTestTag = "empty_cart_browse_button"
            )
        }
    } else {
        val hasStockIssue = remember(cartItems) {
            cartItems.any { !it.product.inStock || it.product.stockCount <= 0 || it.quantity > it.product.stockCount }
        }
        val totalQuantity = remember(cartItems) { cartItems.sumOf { it.quantity } }

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Cream)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("cart_lazy_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                item(key = "cart_header", contentType = "header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Your Cookie Bag",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            Text(
                                text = "$totalQuantity ${if (totalQuantity == 1) "box" else "boxes"} handcrafted for you",
                                fontSize = 12.5.sp,
                                color = WarmCocoa,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = onClearCart,
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("clear_cart_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SoftBeige),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = CarePointError
                            )
                        ) {
                            Text("Clear", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Free delivery progress indicator
                item(key = "cart_delivery_progress", contentType = "delivery_banner") {
                    val freeDeliveryProgress = (subtotal / 1000.0).toFloat().coerceIn(0f, 1f)
                    val isFreeDelivery = subtotal >= 1000.0
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isFreeDelivery) Color(0xFFECFDF5) else Color.White
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isFreeDelivery) Color(0xFFA7F3D0) else SoftBeige
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isFreeDelivery) Color(0xFFD1FAE5) else ButterYellow.copy(alpha = 0.45f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = if (isFreeDelivery) CarePointSuccess else Caramel,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isFreeDelivery) {
                                        "Complimentary Bakehouse Delivery unlocked!"
                                    } else {
                                        "Add ₹${(1000.0 - subtotal).toInt()} more for complimentary delivery"
                                    },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isFreeDelivery) Color(0xFF065F46) else DeepChocolate
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { freeDeliveryProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(9999.dp)),
                                color = if (isFreeDelivery) CarePointSuccess else Caramel,
                                trackColor = SoftBeige.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                // Cart Items
                items(
                    items = cartItems,
                    key = { it.product.id },
                    contentType = { "cart_item" }
                ) { item ->
                    val fallbackRes = resolveCategoryDrawableRes(
                        item.product.categoryName.ifBlank { item.product.categoryId }
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_item_${item.product.id}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SoftBeige),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                CarePointAsyncImage(
                                    imageUrl = item.product.primaryImageUrl,
                                    contentDescription = item.product.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Cream),
                                    placeholder = {
                                        Image(
                                            painter = painterResource(id = fallbackRes),
                                            contentDescription = item.product.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.product.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepChocolate,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 20.sp
                                    )
                                    val metaLine = listOfNotNull(
                                        item.product.packSize.takeIf { it.isNotBlank() },
                                        item.product.strength.takeIf { it.isNotBlank() },
                                        item.product.sku.takeIf { it.isNotBlank() }?.let { "SKU: $it" }
                                    ).joinToString(" • ")
                                    if (metaLine.isNotBlank()) {
                                        Text(
                                            text = metaLine,
                                            fontSize = 11.5.sp,
                                            color = WarmCocoa,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 3.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.padding(top = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "₹${item.unitPriceApplied.toInt()}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepChocolate
                                        )
                                        Text(
                                            text = " / box",
                                            fontSize = 11.sp,
                                            color = WarmCocoa
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onRemoveItem(item.product.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("cart_remove_${item.product.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Remove Item",
                                        tint = WarmCocoa.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = SoftBeige.copy(alpha = 0.8f))
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                QuantitySelector(
                                    quantity = item.quantity,
                                    onQuantityChange = { onUpdateQuantity(item.product.id, it) },
                                    minQuantity = 0,
                                    maxQuantity = item.product.stockCount.coerceAtLeast(1)
                                )

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Item Subtotal",
                                        fontSize = 11.sp,
                                        color = WarmCocoa
                                    )
                                    Text(
                                        text = "₹${item.subtotal.toInt()}",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepChocolate
                                    )
                                }
                            }

                            if (!item.product.inStock || item.product.stockCount <= 0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Sold out today — remove this item to proceed with checkout.",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CarePointError
                                )
                            } else if (item.quantity > item.product.stockCount) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Only ${item.product.stockCount} boxes available in today's batch. Reduce quantity to proceed.",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CarePointError
                                )
                            }
                        }
                    }
                }

                // Promo & Coupon Redemption
                item(key = "cart_promo", contentType = "promo") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_coupon_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SoftBeige),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = Caramel,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Bakery Coupons & Promos",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (!appliedPromoCode.isNullOrBlank() && promoDiscountAmount > 0.0) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFECFDF5))
                                        .border(1.dp, Color(0xFFA7F3D0), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("cart_coupon_applied_banner"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalOffer,
                                            contentDescription = null,
                                            tint = CarePointSuccess,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "$appliedPromoCode applied",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF065F46)
                                            )
                                            Text(
                                                text = "You save ₹${promoDiscountAmount.toInt()} on this basket",
                                                fontSize = 11.5.sp,
                                                color = Color(0xFF047857)
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = onRemovePromo,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("cart_coupon_remove_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove Coupon",
                                            tint = CarePointError,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Remove",
                                            color = CarePointError,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = promoInput,
                                        onValueChange = onPromoInputChange,
                                        placeholder = { Text("Enter promo code", fontSize = 13.sp) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("cart_coupon_input"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = DeepChocolate,
                                            unfocusedBorderColor = SoftBeige,
                                            focusedContainerColor = Cream.copy(alpha = 0.5f),
                                            unfocusedContainerColor = Cream.copy(alpha = 0.5f)
                                        )
                                    )
                                    Button(
                                        onClick = { onApplyPromo(promoInput) },
                                        enabled = promoInput.isNotBlank(),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("cart_coupon_apply_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DeepChocolate,
                                            contentColor = Cream
                                        )
                                    ) {
                                        Text("Apply", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    }
                                }
                            }

                            if (!promoError.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = promoError,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = CarePointError,
                                    modifier = Modifier.testTag("cart_coupon_error")
                                )
                            }

                            if (availablePromos.isNotEmpty() && (appliedPromoCode.isNullOrBlank() || promoDiscountAmount <= 0.0)) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Available bakery offers:",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = WarmCocoa
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    availablePromos.forEach { deal ->
                                        val discountTag = when {
                                            deal.discountPercent > 0 -> "${deal.discountPercent}% OFF"
                                            deal.discountAmount > 0.0 -> "₹${deal.discountAmount.toInt()} OFF"
                                            else -> deal.title
                                        }
                                        val minTag = if (deal.minOrderAmount > 0.0) " • Min ₹${deal.minOrderAmount.toInt()}" else ""
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Cream)
                                                .border(1.dp, Caramel.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                                .clickable { onApplyPromo(deal.code) }
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                                .testTag("cart_promo_chip_${deal.code}"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = deal.code,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DeepChocolate
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "$discountTag$minTag",
                                                fontSize = 11.sp,
                                                color = WarmCocoa
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Price Breakdown Card
                item(key = "cart_summary", contentType = "summary") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SoftBeige),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Price Breakdown",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            BreakdownRow(
                                label = "Subtotal",
                                value = "₹${subtotal.toInt()}"
                            )

                            if (promoDiscountAmount > 0.0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                val codeTag = if (!appliedPromoCode.isNullOrBlank()) " ($appliedPromoCode)" else ""
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("cart_summary_discount_row"),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Discount$codeTag",
                                        fontSize = 13.5.sp,
                                        color = CarePointSuccess,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "-₹${promoDiscountAmount.toInt()}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CarePointSuccess
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            BreakdownRow(
                                label = "GST (Included / Tax Credit)",
                                value = "₹${gstAmount.toInt()}"
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Delivery Fee",
                                    fontSize = 13.5.sp,
                                    color = WarmCocoa
                                )
                                Text(
                                    text = if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (deliveryFee == 0.0) CarePointSuccess else DeepChocolate
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = SoftBeige)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Amount",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate
                                )
                                Text(
                                    text = "₹${total.toInt()}",
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate
                                )
                            }
                        }
                    }
                }
            }

            // Sticky Checkout Bar cleanly spaced above any floating bottom nav pill
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = Color.White,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, SoftBeige)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Amount",
                                fontSize = 11.5.sp,
                                color = WarmCocoa
                            )
                            Text(
                                text = "₹${total.toInt()}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }

                        val checkoutInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onProceedToCheckout,
                            enabled = !hasStockIssue,
                            interactionSource = checkoutInteraction,
                            modifier = Modifier
                                .height(52.dp)
                                .pressScale(checkoutInteraction, 0.96f)
                                .testTag("cart_proceed_checkout_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepChocolate,
                                contentColor = Cream,
                                disabledContainerColor = SoftBeige,
                                disabledContentColor = WarmCocoa
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = if (hasStockIssue) "Resolve Stock Issue" else "Checkout",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            if (!hasStockIssue) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    if (bottomBarOffset > 0.dp) {
                        Spacer(modifier = Modifier.height(bottomBarOffset))
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            color = WarmCocoa
        )
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = DeepChocolate
        )
    }
}
