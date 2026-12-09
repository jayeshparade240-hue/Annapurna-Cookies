package com.example.ui.components.productdetails

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

private val AccordionCardShape = RoundedCornerShape(22.dp)

@Composable
fun ExpandableClinicalSection(
    title: String,
    initiallyExpanded: Boolean = false,
    tag: String? = null,
    subtitle: String? = null,
    resetKey: String = "",
    content: @Composable () -> Unit
) {
    var expanded by remember(resetKey, title) { mutableStateOf(initiallyExpanded) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "accordion_chevron"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SoftBeige, AccordionCardShape)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        shape = AccordionCardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .then(if (tag != null) Modifier.testTag("${tag}_header") else Modifier),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )
                    if (!subtitle.isNullOrBlank() && !expanded) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = WarmCocoa.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = Caramel,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(rotation)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)
                ) {
                    HorizontalDivider(color = SoftBeige)
                    Spacer(modifier = Modifier.height(10.dp))
                    content()
                }
            }
        }
    }
}

@Composable
fun ProductClinicalAccordions(
    product: Product,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val hasOverview = product.overview.isNotBlank() ||
            product.features.isNotEmpty() ||
            product.writtenBy.isNotBlank() ||
            product.reviewedBy.isNotBlank() ||
            product.lastUpdated.isNotBlank()

        if (hasOverview) {
            ExpandableClinicalSection(
                title = "Cookie Overview",
                initiallyExpanded = true,
                tag = "section_product_overview",
                subtitle = product.overview.ifBlank { product.features.firstOrNull() },
                resetKey = product.id
            ) {
                if (product.overview.isNotBlank()) {
                    Text(
                        text = product.overview,
                        fontSize = 13.5.sp,
                        color = WarmCocoa,
                        lineHeight = 20.sp
                    )
                }
                if (product.features.isNotEmpty()) {
                    if (product.overview.isNotBlank()) Spacer(modifier = Modifier.height(10.dp))
                    product.features.forEach { feature ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Caramel,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = feature,
                                fontSize = 13.sp,
                                color = WarmCocoa,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
                if (product.writtenBy.isNotBlank() || product.reviewedBy.isNotBlank() || product.lastUpdated.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Cream)
                            .padding(12.dp)
                    ) {
                        if (product.writtenBy.isNotBlank()) {
                            Text(
                                text = "Crafted by ${product.writtenBy}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepChocolate
                            )
                        }
                        if (product.reviewedBy.isNotBlank()) {
                            Text(
                                text = "Approved by ${product.reviewedBy}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WarmCocoa,
                                modifier = Modifier.padding(top = if (product.writtenBy.isNotBlank()) 2.dp else 0.dp)
                            )
                        }
                        if (product.lastUpdated.isNotBlank()) {
                            Text(
                                text = "Last updated: ${product.lastUpdated}",
                                fontSize = 11.sp,
                                color = WarmCocoa.copy(alpha = 0.72f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (product.description.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Flavor & Description",
                initiallyExpanded = !hasOverview,
                tag = "section_product_description",
                subtitle = product.description,
                resetKey = product.id
            ) {
                Text(
                    text = product.description,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.usesAndBenefits.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Tasting Notes & Highlights",
                tag = "section_uses_benefits",
                subtitle = product.usesAndBenefits,
                resetKey = product.id
            ) {
                Text(
                    text = product.usesAndBenefits,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.composition.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Ingredients",
                tag = "section_composition",
                subtitle = product.composition,
                resetKey = product.id
            ) {
                Text(
                    text = product.composition,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.howToUse.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Serving & Warm-Up Guide",
                tag = "section_how_to_use",
                subtitle = product.howToUse,
                resetKey = product.id
            ) {
                Text(
                    text = product.howToUse,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.dosageInfo.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Portion & Weight Info",
                tag = "section_dosage_info",
                subtitle = product.dosageInfo,
                resetKey = product.id
            ) {
                Text(
                    text = product.dosageInfo,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.sideEffects.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Allergen & Dietary Info",
                tag = "section_side_effects",
                subtitle = product.sideEffects,
                resetKey = product.id
            ) {
                Text(
                    text = product.sideEffects,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.safetyInfo.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Freshness & Allergen Notice",
                tag = "section_safety_info",
                subtitle = product.safetyInfo,
                resetKey = product.id
            ) {
                Text(
                    text = product.safetyInfo,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.storageInstructions.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Storage Instructions",
                tag = "section_storage_instructions",
                subtitle = product.storageInstructions,
                resetKey = product.id
            ) {
                Text(
                    text = product.storageInstructions,
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.expiryDate.isNotBlank()) {
            ExpandableClinicalSection(
                title = "Shelf Life & Best Before",
                tag = "section_expiry_info",
                subtitle = "Best before ${product.expiryDate}",
                resetKey = product.id
            ) {
                Text(
                    text = "Best Before: ${product.expiryDate}\nShelf life and bake batch code are printed on the fresh-sealed cookie box and invoice.",
                    fontSize = 13.5.sp,
                    color = WarmCocoa,
                    lineHeight = 20.sp
                )
            }
        }

        if (product.specifications.isNotEmpty()) {
            ExpandableClinicalSection(
                title = "Bakery & Batch Details",
                tag = "section_specifications",
                subtitle = "${product.specifications.size} bakery details",
                resetKey = product.id
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, SoftBeige, RoundedCornerShape(12.dp))
                ) {
                    product.specifications.entries.forEachIndexed { index, (key, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (index % 2 == 0) Cream else Color.White)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = key,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = WarmCocoa
                            )
                            Text(
                                text = value,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }
                        if (index < product.specifications.size - 1) {
                            HorizontalDivider(color = SoftBeige)
                        }
                    }
                }
            }
        }
    }
}
