package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa
import kotlin.math.roundToInt

private val ProductCardShape = RoundedCornerShape(24.dp)
private val PhotoChamberShape = RoundedCornerShape(20.dp)
private val PillShape = RoundedCornerShape(9999.dp)

@Composable
fun getCategoryIcon(categoryKey: String = ""): ImageVector {
    val normalized = categoryKey.lowercase()
    return when {
        normalized.contains("gift") || normalized.contains("tin") || normalized.contains("box") || normalized.contains("assort") -> Icons.Default.CardGiftcard
        normalized.contains("brownie") || normalized.contains("cake") || normalized.contains("lava") -> Icons.Default.Cake
        normalized.contains("coffee") || normalized.contains("cafe") || normalized.contains("mocha") || normalized.contains("espresso") -> Icons.Default.LocalCafe
        normalized.contains("butter") || normalized.contains("shortbread") || normalized.contains("classic") -> Icons.Default.BakeryDining
        else -> Icons.Default.Cookie
    }
}

@Composable
fun ProductCard(
    product: Product,
    onProductClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
    cartQuantity: Int = 0,
    onIncrementCart: (() -> Unit)? = null,
    onDecrementCart: (() -> Unit)? = null,
    isWishlisted: Boolean = false,
    onToggleWishlist: (() -> Unit)? = null
) {
    val isAvailableToOrder = product.inStock && product.stockCount > 0
    val cardInteraction = remember { MutableInteractionSource() }
    val addInteraction = remember { MutableInteractionSource() }

    val discountPct = remember(product.id, product.mrp, product.unitPrice) {
        if (product.mrp > product.unitPrice && product.mrp > 0.0) {
            (((product.mrp - product.unitPrice) / product.mrp) * 100.0).roundToInt().coerceIn(1, 95)
        } else {
            0
        }
    }
    val maxBulkSavings = remember(product.id, product.bulkTiers) {
        product.bulkTiers.maxOfOrNull { it.discountPercent } ?: 0
    }
    val subtitleText = remember(product.id, product.description, product.overview) {
        product.overview.ifBlank { product.description }.trim()
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(cardInteraction, targetScale = 0.985f)
            .clip(ProductCardShape)
            .border(1.dp, SoftBeige, ProductCardShape)
            .clickable(
                interactionSource = cardInteraction,
                indication = ripple(),
                onClick = onProductClick
            )
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Photo-First Bakery Showcase Chamber
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .clip(PhotoChamberShape)
                    .background(Cream)
            ) {
                CarePointAsyncImage(
                    imageUrl = product.primaryImageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                    placeholder = {
                        Image(
                            painter = painterResource(
                                id = resolveCategoryDrawableRes(product.categoryName.ifBlank { product.name })
                            ),
                            contentDescription = product.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                )

                // Subtle bottom vignette for crisp badge readability
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.14f),
                                    Color.Transparent,
                                    DeepChocolate.copy(alpha = 0.34f)
                                )
                            )
                        )
                )

                // Top-left discount or eggless pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (discountPct > 0) {
                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(Caramel)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$discountPct% OFF",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                    if (product.isSterile) {
                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(ButterYellow.copy(alpha = 0.94f))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "EGGLESS",
                                color = DeepChocolate,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.3.sp
                            )
                        }
                    }
                }

                // Top-right wishlist toggle or rating pill
                if (onToggleWishlist != null) {
                    IconButton(
                        onClick = onToggleWishlist,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(48.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isWishlisted) "Remove from favourites" else "Save to favourites",
                                tint = if (isWishlisted) Caramel else DeepChocolate,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Bottom-left Pack Size chip & Bottom-right Rating pill
                if (product.packSize.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .clip(PillShape)
                            .background(DeepChocolate.copy(alpha = 0.86f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = product.packSize,
                            color = Cream,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (product.rating > 0.0) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(PillShape)
                            .background(Color.White.copy(alpha = 0.95f))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Caramel,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = String.format("%.1f", product.rating),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                if (product.categoryName.isNotBlank()) {
                    Text(
                        text = product.categoryName.uppercase(),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = Caramel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepChocolate,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (subtitleText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitleText,
                        fontSize = 13.sp,
                        color = WarmCocoa,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StockBadge(inStock = product.inStock, stockCount = product.stockCount)
                    if (maxBulkSavings > 0) {
                        Row(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(ButterYellow.copy(alpha = 0.7f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalOffer,
                                contentDescription = null,
                                tint = DeepChocolate,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Save $maxBulkSavings% boxes",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Price + Add Button / Stepper Row
                if (isAvailableToOrder && cartQuantity > 0 && onIncrementCart != null && onDecrementCart != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "₹${product.unitPrice.toInt()}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            if (product.mrp > product.unitPrice) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "₹${product.mrp.toInt()}",
                                    fontSize = 13.sp,
                                    color = WarmCocoa.copy(alpha = 0.7f),
                                    textDecoration = TextDecoration.LineThrough,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Cream)
                                .border(1.dp, Caramel.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .testTag("cart_stepper_${product.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = onDecrementCart,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("cart_dec_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease ${product.name} quantity",
                                    tint = DeepChocolate
                                )
                            }
                            Text(
                                text = "$cartQuantity in Basket",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DeepChocolate
                            )
                            IconButton(
                                onClick = onIncrementCart,
                                enabled = cartQuantity < product.stockCount,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("cart_inc_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase ${product.name} quantity",
                                    tint = if (cartQuantity < product.stockCount) DeepChocolate else WarmCocoa.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "₹${product.unitPrice.toInt()}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            if (product.mrp > product.unitPrice) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "₹${product.mrp.toInt()}",
                                    fontSize = 13.sp,
                                    color = WarmCocoa.copy(alpha = 0.7f),
                                    textDecoration = TextDecoration.LineThrough,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onAddToCart,
                            enabled = isAvailableToOrder,
                            interactionSource = addInteraction,
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                            modifier = Modifier
                                .pressScale(addInteraction, targetScale = 0.94f)
                                .height(48.dp)
                                .testTag("add_to_cart_${product.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepChocolate,
                                contentColor = Cream,
                                disabledContainerColor = SoftBeige,
                                disabledContentColor = WarmCocoa.copy(alpha = 0.65f)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAvailableToOrder) "Add" else "Sold Out",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
