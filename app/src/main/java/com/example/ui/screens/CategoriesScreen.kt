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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CategoryEntity
import com.example.model.Product
import com.example.ui.components.CarePointAsyncImage
import com.example.ui.components.pressScale
import com.example.ui.components.resolveCategoryDrawableRes
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.Caramel
import com.example.ui.theme.Cream
import com.example.ui.theme.DeepChocolate
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.WarmCocoa

@Composable
fun CategoriesScreen(
    categories: List<CategoryEntity>,
    products: List<Product>,
    onCategoryClick: (CategoryEntity) -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: String? = null,
    onSearchQueryChange: ((String) -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    var localSearchQuery by remember { mutableStateOf("") }
    val activeQuery = searchQuery ?: localSearchQuery
    val updateQuery: (String) -> Unit = onSearchQueryChange ?: { localSearchQuery = it }

    val productCountsByCategory = remember(products) {
        products.groupingBy { it.categoryId.lowercase() }.eachCount()
    }

    val filteredCategories = remember(categories, activeQuery) {
        val trimmed = activeQuery.trim()
        if (trimmed.isBlank()) {
            categories
        } else {
            categories.filter { category ->
                category.name.contains(trimmed, ignoreCase = true) ||
                    category.shortDesc.contains(trimmed, ignoreCase = true) ||
                    category.categoryId.contains(trimmed, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Cream)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            OutlinedTextField(
                value = activeQuery,
                onValueChange = updateQuery,
                placeholder = {
                    Text(
                        text = "Explore cookie collections by flavor or style...",
                        fontSize = 13.5.sp,
                        color = WarmCocoa.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search categories",
                        tint = Caramel
                    )
                },
                trailingIcon = {
                    if (activeQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { updateQuery("") },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("categories_search_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear category search",
                                tint = WarmCocoa
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("categories_search_input"),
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
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 118.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "categories_header", contentType = "header") {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = "Explore Collections",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = DeepChocolate
                    )
                    Text(
                        text = "Freshly baked molten fillings, pure cultured-butter classics, and celebration tins.",
                        fontSize = 13.sp,
                        color = WarmCocoa,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            if (filteredCategories.isEmpty()) {
                item(key = "categories_empty", contentType = "empty_state") {
                    val isSearching = categories.isNotEmpty() && activeQuery.isNotBlank()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, SoftBeige, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Cream)
                                    .border(1.dp, ButterYellow, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isSearching) Icons.Default.Search else Icons.Default.Category,
                                    contentDescription = null,
                                    tint = Caramel,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isSearching) "No matching collections" else "No collections available yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DeepChocolate
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isSearching) {
                                    "Try another collection name or clear your search query."
                                } else {
                                    "Cookie collections published to the bakehouse catalog will appear here automatically."
                                },
                                fontSize = 13.sp,
                                color = WarmCocoa,
                                textAlign = TextAlign.Center
                            )
                            if (isSearching) {
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = { updateQuery("") },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, DeepChocolate)
                                ) {
                                    Text("Reset Search", color = DeepChocolate, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = filteredCategories,
                    key = { it.categoryId },
                    contentType = { "category_card" }
                ) { category ->
                    val productCount = productCountsByCategory[category.categoryId.lowercase()] ?: 0
                    val displayName = category.name.ifBlank { category.categoryId }
                    val description = category.shortDesc.ifBlank { "Fresh handcrafted cookie assortment" }
                    val interaction = remember { MutableInteractionSource() }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressScale(interaction, targetScale = 0.975f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, SoftBeige, RoundedCornerShape(22.dp))
                            .clickable(
                                interactionSource = interaction,
                                indication = ripple(),
                                onClick = { onCategoryClick(category) }
                            )
                            .testTag("category_card_${category.categoryId}"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CarePointAsyncImage(
                                imageUrl = category.imageUrl,
                                contentDescription = displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Cream)
                                    .border(1.dp, SoftBeige, RoundedCornerShape(18.dp)),
                                placeholder = {
                                    Image(
                                        painter = painterResource(id = resolveCategoryDrawableRes(displayName)),
                                        contentDescription = displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepChocolate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = description,
                                    fontSize = 12.5.sp,
                                    color = WarmCocoa,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9999.dp))
                                        .background(
                                            if (productCount > 0) ButterYellow.copy(alpha = 0.72f)
                                            else Cream
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (productCount > 0) "$productCount Varieties" else "Baking Fresh Soon",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (productCount > 0) DeepChocolate else WarmCocoa
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = "View Collection",
                                tint = Caramel,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
