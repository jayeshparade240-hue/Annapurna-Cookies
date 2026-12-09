package com.example.ui.components.productdetails

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.model.ProductFaq
import com.example.ui.components.CarePointAsyncImage
import com.example.ui.components.pressScale
import com.example.ui.components.resolveCategoryDrawableRes
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa
import java.util.Locale
import kotlin.math.roundToInt

private val ExtrasCardShape = RoundedCornerShape(22.dp)

@Composable
fun ProductCustomerInfoSection(
    product: Product,
    modifier: Modifier = Modifier
) {
    val hasRatingsOrReviews = product.rating > 0.0 || product.reviews.isNotEmpty()
    val hasFaqs = product.faqs.isNotEmpty()
    if (!hasRatingsOrReviews && !hasFaqs) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (hasRatingsOrReviews) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBeige, ExtrasCardShape)
                    .testTag("section_customer_reviews"),
                shape = ExtrasCardShape,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ratings & Reviews",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                        if (product.rating > 0.0) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DeepChocolate)
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${String.format(Locale.getDefault(), "%.1f", product.rating)} ★",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ButterYellow
                                )
                                if (product.ratingCount > 0) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "• ${product.ratingCount} ratings",
                                        fontSize = 11.sp,
                                        color = Cream
                                    )
                                }
                            }
                        }
                    }

                    if (product.reviews.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        product.reviews.forEachIndexed { idx, review ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Cream)
                                    .border(1.dp, SoftBeige, RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = review.reviewerName,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepChocolate
                                    )
                                    if (review.rating > 0.0) {
                                        Text(
                                            text = "${String.format(Locale.getDefault(), "%.1f", review.rating)} ★",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Caramel
                                        )
                                    }
                                }
                                if (review.comment.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = review.comment,
                                        fontSize = 12.5.sp,
                                        color = WarmCocoa,
                                        lineHeight = 18.sp
                                    )
                                }
                                if (review.date.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = review.date,
                                        fontSize = 10.5.sp,
                                        color = WarmCocoa.copy(alpha = 0.65f)
                                    )
                                }
                            }
                            if (idx < product.reviews.lastIndex) {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }

        if (hasFaqs) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBeige, ExtrasCardShape)
                    .testTag("section_customer_faqs"),
                shape = ExtrasCardShape,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = null,
                            tint = Caramel,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Frequently Asked Questions",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    product.faqs.forEachIndexed { idx, faq ->
                        FaqAccordionItem(faq = faq)
                        if (idx < product.faqs.lastIndex) {
                            HorizontalDivider(color = SoftBeige)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FaqAccordionItem(faq: ProductFaq) {
    var expanded by remember(faq.question) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(vertical = 10.dp)
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = faq.question,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepChocolate,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Hide answer" else "Show answer",
                tint = Caramel,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(if (expanded) 180f else 0f)
            )
        }
        if (expanded) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = faq.answer,
                fontSize = 12.5.sp,
                color = WarmCocoa,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun ProductRecommendationsSection(
    currentProduct: Product,
    allProducts: List<Product>,
    onProductClick: ((Product) -> Unit)?,
    onAddRelatedToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    if (allProducts.isEmpty()) return

    val alternatives = remember(currentProduct.id, currentProduct.alternativeProductIds, currentProduct.composition, allProducts) {
        val explicit = currentProduct.alternativeProductIds.toSet()
        allProducts.filter { candidate ->
            candidate.id != currentProduct.id && (
                candidate.id in explicit ||
                    (currentProduct.composition.isNotBlank() &&
                        candidate.composition.equals(currentProduct.composition, ignoreCase = true))
                )
        }.take(8)
    }

    val alternativeIds = remember(alternatives) { alternatives.map { it.id }.toSet() }

    val similarAndRelated = remember(currentProduct.id, currentProduct.relatedProductIds, currentProduct.categoryId, allProducts, alternativeIds) {
        val explicit = currentProduct.relatedProductIds.toSet()
        allProducts.filter { candidate ->
            candidate.id != currentProduct.id &&
                candidate.id !in alternativeIds && (
                candidate.id in explicit ||
                    (currentProduct.categoryId.isNotBlank() &&
                        candidate.categoryId.equals(currentProduct.categoryId, ignoreCase = true))
                )
        }.take(8)
    }

    val usedIds = remember(alternativeIds, similarAndRelated) {
        alternativeIds + similarAndRelated.map { it.id }.toSet()
    }

    val recommended = remember(currentProduct.id, allProducts, usedIds) {
        allProducts.filter { candidate ->
            candidate.id != currentProduct.id &&
                candidate.id !in usedIds &&
                candidate.inStock
        }.take(6)
    }

    if (alternatives.isEmpty() && similarAndRelated.isEmpty() && recommended.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (alternatives.isNotEmpty()) {
            RelatedCarouselRow(
                title = "Similar Flavor Profiles",
                subtitle = if (currentProduct.composition.isNotBlank()) "Same recipe profile (${currentProduct.composition})" else null,
                items = alternatives,
                onProductClick = onProductClick,
                onAddToCart = onAddRelatedToCart,
                tag = "section_alternative_products"
            )
        }
        if (similarAndRelated.isNotEmpty()) {
            RelatedCarouselRow(
                title = "More Cookies Like This",
                subtitle = currentProduct.categoryName.takeIf { it.isNotBlank() }?.let { "More in $it" },
                items = similarAndRelated,
                onProductClick = onProductClick,
                onAddToCart = onAddRelatedToCart,
                tag = "section_similar_products"
            )
        }
        if (recommended.isNotEmpty()) {
            RelatedCarouselRow(
                title = "Baker's Recommendations",
                subtitle = null,
                items = recommended,
                onProductClick = onProductClick,
                onAddToCart = onAddRelatedToCart,
                tag = "section_recommended_products"
            )
        }
    }
}

@Composable
private fun RelatedCarouselRow(
    title: String,
    subtitle: String?,
    items: List<Product>,
    onProductClick: ((Product) -> Unit)?,
    onAddToCart: (Product) -> Unit,
    tag: String
) {
    Column(modifier = Modifier.fillMaxWidth().testTag(tag)) {
        Text(
            text = title,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.Bold,
            color = DeepChocolate
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = WarmCocoa,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(
                items = items,
                key = { it.id },
                contentType = { "related_product_card" }
            ) { item ->
                val itemDiscount = remember(item.id, item.mrp, item.unitPrice) {
                    if (item.mrp > item.unitPrice && item.mrp > 0.0) {
                        (((item.mrp - item.unitPrice) / item.mrp) * 100.0).roundToInt().coerceIn(1, 95)
                    } else 0
                }
                val cardInteraction = remember { MutableInteractionSource() }
                Card(
                    onClick = { onProductClick?.invoke(item) },
                    enabled = onProductClick != null,
                    interactionSource = cardInteraction,
                    modifier = Modifier
                        .width(172.dp)
                        .pressScale(cardInteraction, targetScale = 0.96f)
                        .border(1.dp, SoftBeige, RoundedCornerShape(18.dp))
                        .testTag("related_product_${item.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White,
                        disabledContainerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(102.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Cream),
                            contentAlignment = Alignment.Center
                        ) {
                            CarePointAsyncImage(
                                imageUrl = item.primaryImageUrl,
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                placeholder = {
                                    Image(
                                        painter = painterResource(
                                            id = resolveCategoryDrawableRes(item.categoryName.ifBlank { item.name })
                                        ),
                                        contentDescription = item.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.name,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 17.sp
                        )
                        if (item.packSize.isNotBlank()) {
                            Text(
                                text = item.packSize,
                                fontSize = 11.sp,
                                color = WarmCocoa,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${item.unitPrice.toInt()}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            if (itemDiscount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$itemDiscount% off",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Caramel
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onAddToCart(item) },
                            enabled = item.inStock && item.stockCount > 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DeepChocolate),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = if (item.inStock && item.stockCount > 0) "ADD" else "Sold Out",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }
                    }
                }
            }
        }
    }
}
