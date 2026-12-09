package com.example.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CategoryEntity
import com.example.model.Product
import com.example.ui.components.BakeryEmptyStateCard
import com.example.ui.components.CarePointAsyncImage
import com.example.ui.components.CategoryChip
import com.example.ui.components.HomeCatalogSkeleton
import com.example.ui.components.ProductCard
import com.example.ui.components.pressScale
import com.example.ui.components.resolveCategoryDrawableRes
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa
import kotlinx.coroutines.launch

private val HeroGradientScrim = Brush.verticalGradient(
    listOf(
        Color.Transparent,
        DeepChocolate.copy(alpha = 0.55f),
        DeepChocolate.copy(alpha = 0.94f)
    )
)

private val CategoryPhotoScrim = Brush.verticalGradient(
    listOf(
        Color.Transparent,
        DeepChocolate.copy(alpha = 0.84f)
    )
)

private data class ShowcaseTile(
    val title: String,
    @DrawableRes val imageRes: Int,
    val queryKeyword: String
)

private val showcaseCategories = listOf(
    ShowcaseTile("Chocolate Chip", R.drawable.img_annapurna_hero_1796830990778, "chocolate"),
    ShowcaseTile("Butter Cookies", R.drawable.img_cat_butter_dryfruit_1796830990770, "butter"),
    ShowcaseTile("Choco Lava", R.drawable.img_cat_choco_lava_1796830991726, "lava"),
    ShowcaseTile("Dry Fruit", R.drawable.img_cat_butter_dryfruit_1796830990770, "dry"),
    ShowcaseTile("Oatmeal", R.drawable.img_cookie_hero_1796829116403, "oat"),
    ShowcaseTile("Premium Collection", R.drawable.img_special_gift_box_1796830995363, "gift")
)

@Composable
fun HomeScreen(
    products: List<Product>,
    categories: List<CategoryEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategoryId: String?,
    onCategorySelect: (String?) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier,
    cartQuantities: Map<String, Int> = emptyMap(),
    onIncrementCart: ((Product) -> Unit)? = null,
    onDecrementCart: ((Product) -> Unit)? = null,
    wishlistProductIds: Set<String> = emptySet(),
    onToggleWishlist: ((String) -> Unit)? = null,
    isLoading: Boolean = false,
    onExploreCategoriesClick: (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val isSearching = searchQuery.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        // Minimalist Pinned Bakery Search Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Cream)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search chocolate chip, butter, choco lava...",
                        fontSize = 13.5.sp,
                        color = WarmCocoa.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search cookies",
                        tint = Caramel
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_search_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search",
                                tint = WarmCocoa
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input"),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Caramel,
                    unfocusedBorderColor = SoftBeige,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = DeepChocolate,
                    unfocusedTextColor = DeepChocolate
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("home_lazy_list"),
            contentPadding = PaddingValues(bottom = 118.dp)
        ) {
            // 1. Editorial Hero Section
            if (!isSearching) {
                item(key = "home_banner", contentType = "banner") {
                    val heroCtaInteraction = remember { MutableInteractionSource() }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("home_wholesale_banner"),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepChocolate),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(276.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_annapurna_hero_1796830990778),
                                contentDescription = "Annapurna Cookies freshly baked chocolate chip cookies",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(HeroGradientScrim)
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(22.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9999.dp))
                                        .background(Caramel)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "ANNAPURNA ARTISAN BAKERY",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "Little Moments.\nBig Cookie Happiness.",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Cream,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 32.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "Freshly baked treats made to make your day sweeter.",
                                    color = Cream.copy(alpha = 0.88f),
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        if (onExploreCategoriesClick != null && categories.isNotEmpty()) {
                                            onExploreCategoriesClick()
                                        } else {
                                            coroutineScope.launch {
                                                listState.animateScrollToItem(2)
                                            }
                                        }
                                    },
                                    interactionSource = heroCtaInteraction,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ButterYellow,
                                        contentColor = DeepChocolate
                                    ),
                                    modifier = Modifier
                                        .pressScale(heroCtaInteraction, targetScale = 0.95f)
                                        .height(48.dp)
                                        .testTag("home_hero_explore_cta")
                                ) {
                                    Text(
                                        text = "Explore Cookies",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Photographic Category Section
            if (!isSearching) {
                item(key = "home_categories_section", contentType = "categories_carousel") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Bakehouse Collections",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            Text(
                                text = "Handcrafted daily across six signature styles",
                                fontSize = 12.sp,
                                color = WarmCocoa
                            )
                        }
                        if (onExploreCategoriesClick != null) {
                            TextButton(
                                onClick = onExploreCategoriesClick,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(
                                    text = "See All",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Caramel
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (categories.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "ALL_COOKIES", contentType = "category_card") {
                                PhotoCategoryCard(
                                    name = "All Cookies",
                                    imageUrl = "",
                                    fallbackRes = R.drawable.img_annapurna_hero_1796830990778,
                                    isSelected = selectedCategoryId == null,
                                    onClick = { onCategorySelect(null) },
                                    modifier = Modifier.testTag("category_chip_ALL")
                                )
                            }
                            items(
                                items = categories,
                                key = { it.categoryId },
                                contentType = { "category_card" }
                            ) { category ->
                                val title = category.name.ifBlank { category.categoryId }
                                PhotoCategoryCard(
                                    name = title,
                                    imageUrl = category.imageUrl,
                                    fallbackRes = resolveCategoryDrawableRes(title),
                                    isSelected = selectedCategoryId == category.categoryId,
                                    onClick = { onCategorySelect(category.categoryId) },
                                    modifier = Modifier.testTag("category_chip_${category.categoryId}")
                                )
                            }
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = showcaseCategories,
                                key = { it.title }
                            ) { tile ->
                                PhotoCategoryCard(
                                    name = tile.title,
                                    imageUrl = "",
                                    fallbackRes = tile.imageRes,
                                    isSelected = searchQuery.equals(tile.queryKeyword, ignoreCase = true),
                                    onClick = {
                                        onSearchQueryChange(
                                            if (searchQuery.equals(tile.queryKeyword, ignoreCase = true)) "" else tile.queryKeyword
                                        )
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
            } else if (categories.isNotEmpty()) {
                item(key = "search_category_chips", contentType = "categories_carousel") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "ALL_SEARCH_CHIP") {
                            CategoryChip(
                                label = "All Cookies",
                                isSelected = selectedCategoryId == null,
                                onClick = { onCategorySelect(null) },
                                modifier = Modifier.testTag("category_chip_ALL")
                            )
                        }
                        items(items = categories, key = { "search_${it.categoryId}" }) { category ->
                            CategoryChip(
                                label = category.name.ifBlank { category.categoryId },
                                isSelected = selectedCategoryId == category.categoryId,
                                onClick = { onCategorySelect(category.categoryId) },
                                modifier = Modifier.testTag("category_chip_${category.categoryId}"),
                                imageUrl = category.imageUrl
                            )
                        }
                    }
                }
            }

            // 3. Customer Favourites (Bestsellers) Header
            item(key = "home_catalog_header", contentType = "catalog_header") {
                val activeCategoryName = remember(categories, selectedCategoryId) {
                    categories.find { it.categoryId == selectedCategoryId }?.name
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeCategoryName ?: if (isSearching) "Matching Cookies" else "Customer Favourites",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isSearching) {
                            Text(
                                text = "Most-loved golden batches ordered warm today",
                                fontSize = 12.sp,
                                color = WarmCocoa
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9999.dp))
                            .background(ButterYellow.copy(alpha = 0.72f))
                            .border(1.dp, SoftBeige, RoundedCornerShape(9999.dp))
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${products.size} baked",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                    }
                }
            }

            // 4. Shimmer Skeleton, Empty State, or Bestseller Cards
            if (isLoading && products.isEmpty()) {
                item(key = "home_skeleton", contentType = "skeleton") {
                    HomeCatalogSkeleton()
                }
            } else if (products.isEmpty()) {
                item(key = "home_empty_state", contentType = "empty_state") {
                    val isFiltering = searchQuery.isNotBlank() || selectedCategoryId != null
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        if (isFiltering) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(1.dp, SoftBeige, RoundedCornerShape(24.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No matching cookies found",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepChocolate
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Try searching another flavor or clear active collection filters.",
                                        fontSize = 13.sp,
                                        color = WarmCocoa
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    OutlinedButton(
                                        onClick = {
                                            onSearchQueryChange("")
                                            onCategorySelect(null)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, DeepChocolate)
                                    ) {
                                        Text("Reset Filters", color = DeepChocolate, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        } else {
                            BakeryEmptyStateCard(
                                title = "Fresh Cookies Baking Soon",
                                subtitle = "Today's small-batch cookies from the Annapurna bakehouse will appear right here as soon as they come out of the oven.",
                                ctaLabel = if (onExploreCategoriesClick != null) "Explore Collections" else null,
                                onCtaClick = onExploreCategoriesClick
                            )
                        }
                    }
                }
            } else {
                items(
                    items = products,
                    key = { it.id },
                    contentType = { "product_card" }
                ) { product ->
                    ProductCard(
                        product = product,
                        onProductClick = { onProductClick(product) },
                        onAddToCart = { onAddToCart(product) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        cartQuantity = cartQuantities[product.id] ?: 0,
                        onIncrementCart = onIncrementCart?.let { fn -> { fn(product) } },
                        onDecrementCart = onDecrementCart?.let { fn -> { fn(product) } },
                        isWishlisted = wishlistProductIds.contains(product.id),
                        onToggleWishlist = onToggleWishlist?.let { fn -> { fn(product.id) } }
                    )
                }

                // 5. New Arrivals Horizontal Section (only when multiple live products exist and not filtering)
                if (!isSearching && selectedCategoryId == null && products.size >= 2) {
                    val freshArrivals = products.asReversed().take(6)
                    item(key = "home_new_arrivals", contentType = "new_arrivals") {
                        Spacer(modifier = Modifier.height(20.dp))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    text = "New Arrivals",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate
                                )
                                Text(
                                    text = "Fresh from the oven • Small-batch releases",
                                    fontSize = 12.sp,
                                    color = WarmCocoa
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(
                                    items = freshArrivals,
                                    key = { "arrival_${it.id}" }
                                ) { product ->
                                    NewArrivalHorizontalCard(
                                        product = product,
                                        onClick = { onProductClick(product) },
                                        onAddClick = { onAddToCart(product) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Special Collection Gift Box Editorial Feature
            if (!isSearching) {
                item(key = "home_special_collection", contentType = "special_collection") {
                    val giftInteraction = remember { MutableInteractionSource() }
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .pressScale(giftInteraction, targetScale = 0.985f)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = giftInteraction,
                                indication = ripple(),
                                onClick = {
                                    if (onExploreCategoriesClick != null) {
                                        onExploreCategoriesClick()
                                    } else {
                                        coroutineScope.launch { listState.animateScrollToItem(0) }
                                    }
                                }
                            ),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepChocolate),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(174.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_special_gift_box_1796830995363),
                                    contentDescription = "Annapurna Special Collection Luxury Cookie Gift Box",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(14.dp)
                                        .clip(RoundedCornerShape(9999.dp))
                                        .background(DeepChocolate.copy(alpha = 0.9f))
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CardGiftcard,
                                            contentDescription = null,
                                            tint = ButterYellow,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "SPECIAL COLLECTION",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ButterYellow,
                                            letterSpacing = 0.8.sp
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Assorted Luxury Gift Tins",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Cream,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Ribbon-tied keepsake tins curated with dark chocolate chunk, pistachio butter, and molten cocoa treats.",
                                    fontSize = 13.sp,
                                    color = Cream.copy(alpha = 0.85f),
                                    lineHeight = 19.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Browse Gift Collections",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ButterYellow
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = ButterYellow,
                                        modifier = Modifier.size(16.dp)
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

@Composable
private fun PhotoCategoryCard(
    name: String,
    imageUrl: String,
    @DrawableRes fallbackRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = modifier
            .width(136.dp)
            .height(152.dp)
            .pressScale(interaction, targetScale = 0.95f)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) Caramel else SoftBeige,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DeepChocolate),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 5.dp else 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CarePointAsyncImage(
                imageUrl = imageUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                placeholder = {
                    Image(
                        painter = painterResource(id = fallbackRes),
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CategoryPhotoScrim)
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(9999.dp))
                        .background(ButterYellow)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Active",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )
                }
            }
            Text(
                text = name,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = Cream,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun NewArrivalHorizontalCard(
    product: Product,
    onClick: () -> Unit,
    onAddClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val isAvailable = product.inStock && product.stockCount > 0

    Card(
        modifier = Modifier
            .width(214.dp)
            .pressScale(interaction, targetScale = 0.96f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, SoftBeige, RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Cream)
            ) {
                CarePointAsyncImage(
                    imageUrl = product.primaryImageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    placeholder = {
                        Image(
                            painter = painterResource(
                                id = resolveCategoryDrawableRes(product.categoryName.ifBlank { product.name })
                            ),
                            contentDescription = product.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )
                if (product.rating > 0.0) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(9999.dp))
                            .background(Color.White.copy(alpha = 0.94f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Caramel,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = String.format("%.1f", product.rating),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepChocolate
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = product.name,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = DeepChocolate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (product.packSize.isNotBlank()) {
                Text(
                    text = product.packSize,
                    fontSize = 11.5.sp,
                    color = WarmCocoa,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹${product.unitPrice.toInt()}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepChocolate
                )
                IconButton(
                    onClick = onAddClick,
                    enabled = isAvailable,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isAvailable) DeepChocolate else SoftBeige)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add ${product.name}",
                        tint = if (isAvailable) Cream else WarmCocoa.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
