package com.example.ui.components.productdetails

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PriceCheck
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.components.BulkPricingTable
import com.example.ui.components.PrescriptionBadge
import com.example.ui.components.QuantitySelector
import com.example.ui.components.SterileBadge
import com.example.ui.components.StockBadge
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.CarePointSuccess
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa
import java.util.Locale

private val SectionCardShape = RoundedCornerShape(22.dp)
private val WarmOfferBg = Color(0xFFFCF4E6)
private val WarmOfferBorder = Color(0xFFE7CEAA)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductHeaderAndTrustCard(
    product: Product,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SoftBeige, SectionCardShape),
        shape = SectionCardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            val categoryLabel = product.categoryName.ifBlank { product.categoryId }
            if (categoryLabel.isNotBlank() || product.sku.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (categoryLabel.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(ButterYellow.copy(alpha = 0.68f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = categoryLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    if (product.sku.isNotBlank()) {
                        Text(
                            text = "SKU: ${product.sku}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = WarmCocoa.copy(alpha = 0.72f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = DeepChocolate
            )

            val shortTeaser = product.description.ifBlank { product.overview }.trim()
            if (shortTeaser.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = shortTeaser,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }

            if (product.brandName.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Collection: ${product.brandName}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Caramel
                )
            }

            if (product.manufacturer.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Baked by ${product.manufacturer}",
                    fontSize = 12.sp,
                    color = WarmCocoa
                )
            }

            if (product.composition.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Cream)
                        .border(1.dp, SoftBeige, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.composition,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeepChocolate
                    )
                }
            }

            if (product.strength.isNotBlank() || product.packSize.isNotBlank() || product.rating > 0.0) {
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (product.rating > 0.0) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(DeepChocolate)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(Locale.getDefault(), "%.1f", product.rating),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Cream
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = ButterYellow,
                                modifier = Modifier.size(13.dp)
                            )
                            if (product.ratingCount > 0) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "(${product.ratingCount})",
                                    fontSize = 11.sp,
                                    color = Cream.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    if (product.strength.isNotBlank()) {
                        MetadataPill(label = "Batch Spec", value = product.strength)
                    }
                    if (product.packSize.isNotBlank()) {
                        MetadataPill(label = "Pack Size", value = product.packSize)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9999.dp))
                        .background(Color(0xFFE6F4EC))
                        .border(1.dp, CarePointSuccess.copy(alpha = 0.25f), RoundedCornerShape(9999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = CarePointSuccess,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Fresh Baked Guarantee",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF165B36)
                    )
                }
                StockBadge(inStock = product.inStock, stockCount = product.stockCount)
                if (product.isSterile || product.sterilizationMethod.isNotBlank()) {
                    SterileBadge(isSterile = product.isSterile, sterilizationMethod = product.sterilizationMethod)
                }
                if (product.isPrescriptionRequired) {
                    PrescriptionBadge()
                }
            }
        }
    }
}

@Composable
private fun MetadataPill(label: String, value: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Cream)
            .border(1.dp, SoftBeige, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ",
            fontSize = 11.sp,
            color = WarmCocoa
        )
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = DeepChocolate
        )
    }
}

@Composable
fun ProductPricingAndOffersCard(
    product: Product,
    clampedQty: Int,
    maxQty: Int,
    appliedUnitPrice: Double,
    discountPercent: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showAllOffers by remember(product.id) { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SoftBeige, SectionCardShape),
            shape = SectionCardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${appliedUnitPrice.toInt()}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            if (product.mrp > appliedUnitPrice) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "MRP ₹${product.mrp.toInt()}",
                                    fontSize = 14.sp,
                                    color = WarmCocoa.copy(alpha = 0.65f),
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                            if (discountPercent > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Caramel)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "$discountPercent% off",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        val packSubLine = if (product.packSize.isNotBlank()) {
                            "Pack: ${product.packSize} • GST calculated at checkout"
                        } else {
                            "GST calculated at checkout"
                        }
                        Text(
                            text = packSubLine,
                            fontSize = 11.5.sp,
                            color = WarmCocoa,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Quantity",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WarmCocoa,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                        QuantitySelector(
                            quantity = clampedQty,
                            onQuantityChange = onQuantityChange,
                            maxQuantity = maxQty
                        )
                    }
                }

                val discountedTiers = remember(product.id, product.bulkTiers) {
                    product.bulkTiers.filter { it.discountPercent > 0 }
                }
                if (discountedTiers.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SoftBeige)
                    Spacer(modifier = Modifier.height(10.dp))
                    discountedTiers.forEachIndexed { idx, tier ->
                        val isTierSelected = clampedQty >= tier.minQty &&
                            (tier.maxQty == null || clampedQty <= tier.maxQty)
                        val canReachTier = product.stockCount >= tier.minQty
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isTierSelected) ButterYellow.copy(alpha = 0.6f) else Cream)
                                .border(
                                    width = 1.dp,
                                    color = if (isTierSelected) Caramel else SoftBeige,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = canReachTier) {
                                    onQuantityChange(tier.minQty.coerceIn(1, maxQty))
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Get for ₹${tier.unitPrice.toInt()} / box",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate
                                )
                                Text(
                                    text = "On orders of ${tier.minQty}+ boxes (${tier.discountPercent}% party savings)",
                                    fontSize = 11.sp,
                                    color = WarmCocoa
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Apply tier quantity ${tier.minQty}",
                                tint = if (isTierSelected) DeepChocolate else Caramel
                            )
                        }
                        if (idx < discountedTiers.lastIndex) {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }
                }

                if (product.bulkTiers.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    BulkPricingTable(tiers = product.bulkTiers, currentQuantity = clampedQty)
                }
            }
        }

        if (product.offers.isNotEmpty() || product.coupons.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBeige, SectionCardShape),
                shape = SectionCardShape,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                        .animateContentSize()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (product.offers.isNotEmpty()) "Additional Bakery Offers" else "Available Bakery Coupons",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                        if (product.offers.size > 2) {
                            Text(
                                text = if (showAllOffers) "Show less" else "See all offers (${product.offers.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Caramel,
                                modifier = Modifier
                                    .clickable { showAllOffers = !showAllOffers }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .testTag("details_see_all_offers")
                            )
                        }
                    }

                    if (product.offers.isNotEmpty()) {
                        val visibleOffers = if (showAllOffers || product.offers.size <= 2) {
                            product.offers
                        } else {
                            product.offers.take(2)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(WarmOfferBg)
                                .border(1.dp, WarmOfferBorder, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            visibleOffers.forEachIndexed { index, offer ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalOffer,
                                        contentDescription = null,
                                        tint = Caramel,
                                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (offer.title.isNotBlank()) {
                                            Text(
                                                text = offer.title,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DeepChocolate
                                            )
                                        }
                                        if (offer.subtitle.isNotBlank()) {
                                            Text(
                                                text = offer.subtitle,
                                                fontSize = 12.sp,
                                                color = WarmCocoa
                                            )
                                        }
                                        if (offer.promoCode.isNotBlank()) {
                                            CouponChip(
                                                code = offer.promoCode,
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(offer.promoCode))
                                                    Toast.makeText(context, "Copied code ${offer.promoCode}", Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        }
                                    }
                                }
                                if (index < visibleOffers.lastIndex) {
                                    HorizontalDivider(color = WarmOfferBorder)
                                }
                            }
                        }
                    }

                    if (product.coupons.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            product.coupons.forEach { coupon ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Cream)
                                        .border(1.dp, SoftBeige, RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ConfirmationNumber,
                                            contentDescription = null,
                                            tint = Caramel,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            if (coupon.title.isNotBlank()) {
                                                Text(
                                                    text = coupon.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DeepChocolate
                                                )
                                            }
                                            if (coupon.description.isNotBlank()) {
                                                Text(
                                                    text = coupon.description,
                                                    fontSize = 11.5.sp,
                                                    color = WarmCocoa
                                                )
                                            }
                                        }
                                    }
                                    if (coupon.code.isNotBlank()) {
                                        CouponChip(
                                            code = coupon.code,
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(coupon.code))
                                                Toast.makeText(context, "Copied coupon ${coupon.code}", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CouponChip(code: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(1.dp, Caramel, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Code: $code",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = DeepChocolate
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Default.ContentCopy,
            contentDescription = "Copy code $code",
            tint = Caramel,
            modifier = Modifier.size(12.dp)
        )
    }
}

@Composable
fun ProductDeliveryAndPolicyCard(
    product: Product,
    deliveryLocation: String,
    onChangeLocationClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SoftBeige, SectionCardShape),
            shape = SectionCardShape,
            colors = CardDefaults.cardColors(containerColor = Cream),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmOfferBg)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(DeepChocolate),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = ButterYellow,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.deliveryEta.ifBlank { "Fresh Delivery Information" },
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )
                    if (product.estimatedDeliveryDate.isNotBlank()) {
                        Text(
                            text = "Estimated delivery: ${product.estimatedDeliveryDate}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Caramel,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Caramel,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = deliveryLocation.ifBlank { "Set delivery address in Profile" },
                            fontSize = 11.5.sp,
                            color = WarmCocoa,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (onChangeLocationClick != null) {
                    Text(
                        text = if (deliveryLocation.isBlank()) "Set" else "Edit",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ButterYellow.copy(alpha = 0.7f))
                            .clickable(onClick = onChangeLocationClick)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SoftBeige, SectionCardShape),
            shape = SectionCardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Freshness, Storage & Delivery",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepChocolate
                )
                PolicyInfoRow(
                    icon = Icons.Default.Payments,
                    title = "Cash on Delivery available",
                    subtitle = "Check your cookie boxes on delivery before paying."
                )
                if (product.returnPolicy.isNotBlank()) {
                    HorizontalDivider(color = SoftBeige)
                    PolicyInfoRow(
                        icon = Icons.AutoMirrored.Filled.AssignmentReturn,
                        title = "Freshness Promise",
                        subtitle = product.returnPolicy
                    )
                }
                if (product.expiryDate.isNotBlank()) {
                    HorizontalDivider(color = SoftBeige)
                    PolicyInfoRow(
                        icon = Icons.Default.EventAvailable,
                        title = "Best before ${product.expiryDate}",
                        subtitle = "Freshly baked shelf life varies by batch."
                    )
                }
                HorizontalDivider(color = SoftBeige)
                PolicyInfoRow(
                    icon = Icons.Default.PriceCheck,
                    title = "Price & Delivery Info",
                    subtitle = "Box pricing, discounts, GST, and delivery charges are clearly itemized before confirmation."
                )

                if (product.supportPhone.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${product.supportPhone}"))
                            runCatching { context.startActivity(dialIntent) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("details_call_support_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DeepChocolate)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            tint = DeepChocolate,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Call Bakery Desk",
                            color = DeepChocolate,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicyInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = Cream,
            shape = CircleShape,
            border = BorderStroke(1.dp, SoftBeige),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Caramel,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepChocolate
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = WarmCocoa,
                lineHeight = 17.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
