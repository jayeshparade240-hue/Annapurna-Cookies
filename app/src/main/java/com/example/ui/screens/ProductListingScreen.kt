package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.components.ProductCard
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

enum class SortOption {
    DEFAULT, PRICE_LOW_HIGH, PRICE_HIGH_LOW, HIGHEST_DISCOUNT
}

@Composable
fun ProductListingScreen(
    categoryId: String?,
    categoryTitle: String,
    products: List<Product>,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: String? = null,
    onSearchQueryChange: ((String) -> Unit)? = null,
    cartQuantities: Map<String, Int> = emptyMap(),
    onIncrementCart: ((Product) -> Unit)? = null,
    onDecrementCart: ((Product) -> Unit)? = null,
    wishlistProductIds: Set<String> = emptySet(),
    onToggleWishlist: ((String) -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    var localSearchQuery by remember { mutableStateOf("") }
    val activeQuery = searchQuery ?: localSearchQuery
    val updateQuery: (String) -> Unit = onSearchQueryChange ?: { localSearchQuery = it }

    var sortOption by remember { mutableStateOf(SortOption.DEFAULT) }
    var sterileOnly by remember { mutableStateOf(false) }
    var inStockOnly by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, categoryId, activeQuery, sterileOnly, inStockOnly, sortOption) {
        val trimmedQuery = activeQuery.trim()
        products.filter { product ->
            val matchesCategory = categoryId == null || product.categoryId.equals(categoryId, ignoreCase = true)
            val matchesSterile = !sterileOnly || product.isSterile
            val matchesInStock = !inStockOnly || (product.inStock && product.stockCount > 0)
            val matchesQuery = trimmedQuery.isBlank() ||
                product.name.contains(trimmedQuery, ignoreCase = true) ||
                product.categoryName.contains(trimmedQuery, ignoreCase = true) ||
                product.categoryId.contains(trimmedQuery, ignoreCase = true) ||
                product.sku.contains(trimmedQuery, ignoreCase = true) ||
                product.description.contains(trimmedQuery, ignoreCase = true) ||
                product.composition.contains(trimmedQuery, ignoreCase = true) ||
                product.brandName.contains(trimmedQuery, ignoreCase = true) ||
                product.manufacturer.contains(trimmedQuery, ignoreCase = true) ||
                product.strength.contains(trimmedQuery, ignoreCase = true)
            matchesCategory && matchesSterile && matchesInStock && matchesQuery
        }.let { list ->
            when (sortOption) {
                SortOption.DEFAULT -> list
                SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.unitPrice }
                SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.unitPrice }
                SortOption.HIGHEST_DISCOUNT -> list.sortedByDescending { p ->
                    p.bulkTiers.maxOfOrNull { it.discountPercent } ?: 0
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Cream)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = categoryTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = DeepChocolate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Showing ${filteredProducts.size} freshly baked items",
                    fontSize = 12.5.sp,
                    color = WarmCocoa,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = activeQuery,
                    onValueChange = updateQuery,
                    placeholder = {
                        Text(
                            text = "Search cookies by flavor or collection...",
                            fontSize = 13.5.sp,
                            color = WarmCocoa.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search catalog",
                            tint = Caramel
                        )
                    },
                    trailingIcon = {
                        if (activeQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { updateQuery("") },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("catalog_search_clear_button")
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
                        .testTag("catalog_search_input"),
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

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = sterileOnly,
                        onClick = { sterileOnly = !sterileOnly },
                        label = { Text("Eggless Only", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = WarmCocoa,
                            selectedContainerColor = Caramel,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = sterileOnly,
                            borderColor = SoftBeige,
                            selectedBorderColor = Caramel
                        )
                    )

                    FilterChip(
                        selected = inStockOnly,
                        onClick = { inStockOnly = !inStockOnly },
                        label = { Text("In Stock Only", fontSize = 12.sp) },
                        modifier = Modifier.testTag("catalog_in_stock_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = WarmCocoa,
                            selectedContainerColor = Caramel,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = inStockOnly,
                            borderColor = SoftBeige,
                            selectedBorderColor = Caramel
                        )
                    )

                    FilterChip(
                        selected = sortOption == SortOption.PRICE_LOW_HIGH,
                        onClick = {
                            sortOption = if (sortOption == SortOption.PRICE_LOW_HIGH) SortOption.DEFAULT else SortOption.PRICE_LOW_HIGH
                        },
                        label = { Text("Price: Low to High", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = WarmCocoa,
                            selectedContainerColor = DeepChocolate,
                            selectedLabelColor = Cream
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = sortOption == SortOption.PRICE_LOW_HIGH,
                            borderColor = SoftBeige,
                            selectedBorderColor = DeepChocolate
                        )
                    )

                    FilterChip(
                        selected = sortOption == SortOption.HIGHEST_DISCOUNT,
                        onClick = {
                            sortOption = if (sortOption == SortOption.HIGHEST_DISCOUNT) SortOption.DEFAULT else SortOption.HIGHEST_DISCOUNT
                        },
                        label = { Text("Box Savings", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = WarmCocoa,
                            selectedContainerColor = DeepChocolate,
                            selectedLabelColor = Cream
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = sortOption == SortOption.HIGHEST_DISCOUNT,
                            borderColor = SoftBeige,
                            selectedBorderColor = DeepChocolate
                        )
                    )
                }
            }
            HorizontalDivider(thickness = 0.8.dp, color = SoftBeige)
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp)
        ) {
            if (filteredProducts.isEmpty()) {
                item(key = "catalog_empty_state", contentType = "empty_state") {
                    val hasFilters = activeQuery.isNotBlank() || sterileOnly || inStockOnly || sortOption != SortOption.DEFAULT
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 20.dp)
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
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(Cream)
                                    .border(1.dp, ButterYellow, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = Caramel,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No matching cookies found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (hasFilters) {
                                    "Try a different flavor, collection, or reset your active filters."
                                } else {
                                    "No cookies listed in this collection yet."
                                },
                                fontSize = 13.sp,
                                color = WarmCocoa,
                                textAlign = TextAlign.Center
                            )
                            if (hasFilters) {
                                Spacer(modifier = Modifier.height(14.dp))
                                OutlinedButton(
                                    onClick = {
                                        updateQuery("")
                                        sterileOnly = false
                                        inStockOnly = false
                                        sortOption = SortOption.DEFAULT
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, DeepChocolate)
                                ) {
                                    Text("Reset Filters", color = DeepChocolate, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = filteredProducts,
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
            }
        }
    }
}
