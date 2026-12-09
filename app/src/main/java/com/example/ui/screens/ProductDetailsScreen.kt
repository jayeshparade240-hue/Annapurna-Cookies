package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.components.pressScale
import com.example.ui.components.productdetails.ProductClinicalAccordions
import com.example.ui.components.productdetails.ProductCustomerInfoSection
import com.example.ui.components.productdetails.ProductDeliveryAndPolicyCard
import com.example.ui.components.productdetails.ProductDetailsGallery
import com.example.ui.components.productdetails.ProductHeaderAndTrustCard
import com.example.ui.components.productdetails.ProductPricingAndOffersCard
import com.example.ui.components.productdetails.ProductRecommendationsSection
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa
import kotlin.math.roundToInt

@Composable
fun ProductDetailsScreen(
    product: Product,
    onAddToCart: (Product, Int) -> Unit,
    modifier: Modifier = Modifier,
    deliveryLocation: String = "",
    onBuyNow: ((Product, Int) -> Unit)? = null,
    onChangeLocationClick: (() -> Unit)? = null,
    allProducts: List<Product> = emptyList(),
    onProductClick: ((Product) -> Unit)? = null,
    isWishlisted: Boolean = false,
    onToggleWishlist: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null
) {
    val isAvailableToOrder = product.inStock && product.stockCount > 0
    val maxQty = product.stockCount.coerceAtLeast(1)
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    val clampedQty = quantity.coerceIn(1, maxQty)
    val appliedUnitPrice = product.getTierPriceForQuantity(clampedQty)
    val totalEstimatedPrice = appliedUnitPrice * clampedQty
    val discountPercent = remember(product.id, product.mrp, appliedUnitPrice) {
        if (product.mrp > appliedUnitPrice && product.mrp > 0.0) {
            (((product.mrp - appliedUnitPrice) / product.mrp) * 100.0).roundToInt().coerceIn(1, 95)
        } else {
            0
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        val isWideLayout = maxWidth >= 700.dp

        if (isWideLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProductDetailsGallery(
                        product = product,
                        appliedUnitPrice = appliedUnitPrice,
                        isWishlisted = isWishlisted,
                        onToggleWishlist = onToggleWishlist,
                        onNavigateBack = onNavigateBack
                    )
                    PurchaseCtaCard(
                        product = product,
                        clampedQty = clampedQty,
                        totalEstimatedPrice = totalEstimatedPrice,
                        isAvailableToOrder = isAvailableToOrder,
                        onAddToCart = onAddToCart,
                        onBuyNow = onBuyNow
                    )
                    ProductDeliveryAndPolicyCard(
                        product = product,
                        deliveryLocation = deliveryLocation,
                        onChangeLocationClick = onChangeLocationClick
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProductHeaderAndTrustCard(product = product)
                    ProductPricingAndOffersCard(
                        product = product,
                        clampedQty = clampedQty,
                        maxQty = maxQty,
                        appliedUnitPrice = appliedUnitPrice,
                        discountPercent = discountPercent,
                        onQuantityChange = { quantity = it }
                    )
                    ProductClinicalAccordions(product = product)
                    ProductCustomerInfoSection(product = product)
                    ProductRecommendationsSection(
                        currentProduct = product,
                        allProducts = allProducts,
                        onProductClick = onProductClick,
                        onAddRelatedToCart = { related -> onAddToCart(related, 1) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProductDetailsGallery(
                        product = product,
                        appliedUnitPrice = appliedUnitPrice,
                        isWishlisted = isWishlisted,
                        onToggleWishlist = onToggleWishlist,
                        onNavigateBack = onNavigateBack
                    )
                    ProductHeaderAndTrustCard(product = product)
                    ProductPricingAndOffersCard(
                        product = product,
                        clampedQty = clampedQty,
                        maxQty = maxQty,
                        appliedUnitPrice = appliedUnitPrice,
                        discountPercent = discountPercent,
                        onQuantityChange = { quantity = it }
                    )
                    ProductDeliveryAndPolicyCard(
                        product = product,
                        deliveryLocation = deliveryLocation,
                        onChangeLocationClick = onChangeLocationClick
                    )
                    ProductClinicalAccordions(product = product)
                    ProductCustomerInfoSection(product = product)
                    ProductRecommendationsSection(
                        currentProduct = product,
                        allProducts = allProducts,
                        onProductClick = onProductClick,
                        onAddRelatedToCart = { related -> onAddToCart(related, 1) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    HorizontalDivider(color = SoftBeige)
                    PurchaseBarContent(
                        product = product,
                        clampedQty = clampedQty,
                        totalEstimatedPrice = totalEstimatedPrice,
                        isAvailableToOrder = isAvailableToOrder,
                        onAddToCart = onAddToCart,
                        onBuyNow = onBuyNow,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PurchaseCtaCard(
    product: Product,
    clampedQty: Int,
    totalEstimatedPrice: Double,
    isAvailableToOrder: Boolean,
    onAddToCart: (Product, Int) -> Unit,
    onBuyNow: ((Product, Int) -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        PurchaseBarContent(
            product = product,
            clampedQty = clampedQty,
            totalEstimatedPrice = totalEstimatedPrice,
            isAvailableToOrder = isAvailableToOrder,
            onAddToCart = onAddToCart,
            onBuyNow = onBuyNow,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun PurchaseBarContent(
    product: Product,
    clampedQty: Int,
    totalEstimatedPrice: Double,
    isAvailableToOrder: Boolean,
    onAddToCart: (Product, Int) -> Unit,
    onBuyNow: ((Product, Int) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val addInteraction = remember { MutableInteractionSource() }
    val buyInteraction = remember { MutableInteractionSource() }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total ($clampedQty ${if (clampedQty == 1) "box" else "boxes"})",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = WarmCocoa
            )
            Text(
                text = "₹${totalEstimatedPrice.toInt()}",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = DeepChocolate
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBuyNow != null) {
                OutlinedButton(
                    onClick = { onAddToCart(product, clampedQty) },
                    enabled = isAvailableToOrder,
                    interactionSource = addInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .pressScale(addInteraction, targetScale = 0.96f)
                        .height(50.dp)
                        .testTag("details_add_to_cart_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (isAvailableToOrder) DeepChocolate else SoftBeige
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = null,
                        tint = if (isAvailableToOrder) DeepChocolate else WarmCocoa.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add to Cart",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isAvailableToOrder) DeepChocolate else WarmCocoa.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = { onBuyNow(product, clampedQty) },
                    enabled = isAvailableToOrder,
                    interactionSource = buyInteraction,
                    modifier = Modifier
                        .weight(1.2f)
                        .pressScale(buyInteraction, targetScale = 0.96f)
                        .height(50.dp)
                        .testTag("details_buy_now_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepChocolate,
                        contentColor = Cream,
                        disabledContainerColor = SoftBeige,
                        disabledContentColor = WarmCocoa.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = ButterYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isAvailableToOrder) "Buy Now" else "Sold Out Today",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Button(
                    onClick = { onAddToCart(product, clampedQty) },
                    enabled = isAvailableToOrder,
                    interactionSource = addInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(addInteraction, targetScale = 0.96f)
                        .height(50.dp)
                        .testTag("details_add_to_cart_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepChocolate,
                        contentColor = Cream,
                        disabledContainerColor = SoftBeige,
                        disabledContentColor = WarmCocoa.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAvailableToOrder) "Add to Cart" else "Sold Out Today",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
