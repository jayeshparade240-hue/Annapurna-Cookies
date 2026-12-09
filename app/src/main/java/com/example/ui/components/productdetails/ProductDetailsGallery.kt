package com.example.ui.components.productdetails

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.components.CarePointAsyncImage
import com.example.ui.components.ProductImageZoomDialog
import com.example.ui.components.hasValidImagePayload
import com.example.ui.components.resolveCategoryDrawableRes
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import kotlinx.coroutines.launch

private val GalleryCardShape = RoundedCornerShape(28.dp)

@Composable
fun ProductDetailsGallery(
    product: Product,
    appliedUnitPrice: Double,
    modifier: Modifier = Modifier,
    isWishlisted: Boolean = false,
    onToggleWishlist: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val productImages = remember(product.id, product.imageUrl, product.imageUrls) {
        product.allImageUrls.filter { hasValidImagePayload(it) }
    }
    var showZoomDialog by remember(product.id) { mutableStateOf(false) }
    var zoomStartPage by remember(product.id) { mutableIntStateOf(0) }
    val heroPagerState = if (productImages.size > 1) {
        rememberPagerState(pageCount = { productImages.size })
    } else {
        null
    }

    if (showZoomDialog && productImages.isNotEmpty()) {
        ProductImageZoomDialog(
            productName = product.name,
            images = productImages,
            initialPage = heroPagerState?.currentPage ?: zoomStartPage,
            onDismiss = { showZoomDialog = false }
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = GalleryCardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(312.dp)
                    .background(Cream)
                    .then(
                        if (productImages.isNotEmpty()) {
                            Modifier
                                .clickable {
                                    zoomStartPage = heroPagerState?.currentPage ?: 0
                                    showZoomDialog = true
                                }
                                .testTag("product_hero_image_zoom_trigger")
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                val placeholderContent: @Composable () -> Unit = {
                    Image(
                        painter = painterResource(
                            id = resolveCategoryDrawableRes(product.categoryName.ifBlank { product.name })
                        ),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (heroPagerState != null) {
                    HorizontalPager(
                        state = heroPagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        CarePointAsyncImage(
                            imageUrl = productImages[page],
                            contentDescription = "${product.name} (${page + 1} of ${productImages.size})",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            placeholder = { placeholderContent() }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(9999.dp))
                            .background(DeepChocolate.copy(alpha = 0.8f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${heroPagerState.currentPage + 1} / ${productImages.size}",
                            color = Cream,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                            .clip(RoundedCornerShape(9999.dp))
                            .background(DeepChocolate.copy(alpha = 0.45f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(productImages.size) { index ->
                            val selected = index == heroPagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) ButterYellow else Color.White.copy(alpha = 0.55f))
                            )
                        }
                    }
                } else {
                    CarePointAsyncImage(
                        imageUrl = productImages.firstOrNull(),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        placeholder = { placeholderContent() }
                    )
                }

                // Subtle top scrim for floating back / wishlist controls
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.34f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Top Overlay Row: Back + Recent Buyers on left, Wishlist + Share + Zoom on right
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .then(if (onNavigateBack != null) Modifier.statusBarsPadding() else Modifier)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onNavigateBack != null) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.94f))
                                    .border(1.dp, SoftBeige, CircleShape)
                                    .testTag("details_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = DeepChocolate,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (product.recentBuyCount > 0) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(ButterYellow.copy(alpha = 0.96f))
                                    .border(1.dp, Caramel.copy(alpha = 0.45f), RoundedCornerShape(9999.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = null,
                                    tint = DeepChocolate,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${product.recentBuyCount} cookie lovers ordered recently",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onToggleWishlist != null) {
                            IconButton(
                                onClick = onToggleWishlist,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.94f))
                                    .border(1.dp, SoftBeige, CircleShape)
                                    .testTag("details_wishlist_button")
                            ) {
                                Icon(
                                    imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (isWishlisted) "Remove from wishlist" else "Save to wishlist",
                                    tint = if (isWishlisted) Caramel else DeepChocolate,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val shareBody = buildString {
                                    append(product.name)
                                    if (product.strength.isNotBlank()) append(" • ${product.strength}")
                                    if (product.composition.isNotBlank()) append(" (${product.composition})")
                                    if (product.packSize.isNotBlank()) append("\nPack: ${product.packSize}")
                                    append("\nPrice: ₹${appliedUnitPrice.toInt()}")
                                }
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, product.name)
                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Annapurna Cookies"))
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.94f))
                                .border(1.dp, SoftBeige, CircleShape)
                                .testTag("details_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share cookie",
                                tint = DeepChocolate,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                // Bottom-right Zoom & Certification Badges
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (product.certification.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(Color.White.copy(alpha = 0.95f))
                                .border(1.dp, SoftBeige, RoundedCornerShape(9999.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = Caramel,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = product.certification,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                        }
                    }
                    if (productImages.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(DeepChocolate.copy(alpha = 0.78f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = "Zoom cookie photo",
                                tint = Cream,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Zoom",
                                color = Cream,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (heroPagerState != null && productImages.size > 1) {
                HorizontalDivider(color = SoftBeige)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    productImages.forEachIndexed { index, url ->
                        val isSelected = heroPagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) Caramel else SoftBeige,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .background(Cream)
                                .clickable {
                                    coroutineScope.launch {
                                        heroPagerState.animateScrollToPage(index)
                                    }
                                }
                                .testTag("product_thumbnail_$index")
                        ) {
                            CarePointAsyncImage(
                                imageUrl = url,
                                contentDescription = "${product.name} thumbnail ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}
