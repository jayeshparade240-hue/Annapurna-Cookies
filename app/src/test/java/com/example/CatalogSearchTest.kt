package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.model.CategoryEntity
import com.example.model.Product
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductListingScreen
import com.example.ui.theme.CarePointTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CatalogSearchTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleCategories = listOf(
        CategoryEntity(categoryId = "cat_gloves", name = "Gloves", isActive = true),
        CategoryEntity(categoryId = "cat_sutures", name = "Sutures", isActive = true),
        CategoryEntity(categoryId = "cat_syringes", name = "Syringes", isActive = true)
    )

    private val sampleProducts = listOf(
        Product(
            id = "p1",
            name = "Latex Surgical Gloves",
            categoryId = "cat_gloves",
            categoryName = "Gloves",
            sku = "CP-GLV-01",
            description = "Powder-free sterile surgical gloves",
            packSize = "Box of 50",
            unitPrice = 420.0,
            mrp = 520.0,
            inStock = true,
            stockCount = 30
        ),
        Product(
            id = "p2",
            name = "Vicryl Absorbable Suture",
            categoryId = "cat_sutures",
            categoryName = "Sutures",
            sku = "CP-SUT-02",
            description = "Braided synthetic absorbable suture",
            packSize = "Box of 12",
            unitPrice = 1150.0,
            mrp = 1400.0,
            inStock = true,
            stockCount = 18
        ),
        Product(
            id = "p3",
            name = "Dispovan 5ml Syringe",
            categoryId = "cat_syringes",
            categoryName = "Syringes",
            sku = "CP-SYR-05",
            description = "Single-use sterile hypodermic syringe",
            packSize = "Box of 100",
            unitPrice = 340.0,
            mrp = 400.0,
            inStock = true,
            stockCount = 45
        )
    )

    @Test
    fun productListingScreen_filtersByProductNameAndCategory_andClearsSearch() {
        composeTestRule.setContent {
            CarePointTheme {
                ProductListingScreen(
                    categoryId = null,
                    categoryTitle = "All Supplies",
                    products = sampleProducts,
                    onProductClick = {},
                    onAddToCart = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("catalog_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithText("Showing 3 freshly baked items").assertIsDisplayed()

        // Filter by product name
        composeTestRule.onNodeWithTag("catalog_search_input").performTextInput("Vicryl")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Showing 1 freshly baked items").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vicryl Absorbable Suture").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Latex Surgical Gloves").assertCountEquals(0)

        // Clear via search bar clear button
        composeTestRule.onNodeWithTag("catalog_search_clear_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Showing 3 freshly baked items").assertIsDisplayed()

        // Filter by category name ("Syringes" matches categoryName even though product name is "Dispovan 5ml Syringe")
        composeTestRule.onNodeWithTag("catalog_search_input").performTextInput("Syringes")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Showing 1 freshly baked items").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dispovan 5ml Syringe").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Vicryl Absorbable Suture").assertCountEquals(0)
    }

    @Test
    fun productListingScreen_showsEmptyStateAndResetFilters_onNonMatchingQuery() {
        composeTestRule.setContent {
            CarePointTheme {
                ProductListingScreen(
                    categoryId = null,
                    categoryTitle = "All Supplies",
                    products = sampleProducts,
                    onProductClick = {},
                    onAddToCart = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("catalog_search_input").performTextInput("NonExistentItemXYZ")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("No matching cookies found").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reset Filters").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Showing 3 freshly baked items").assertIsDisplayed()
        composeTestRule.onNodeWithText("Latex Surgical Gloves").assertIsDisplayed()
    }

    @Test
    fun homeScreen_pinnedSearchBar_filtersByNameAndCategory_andClears() {
        var query by mutableStateOf("")
        var selectedCat by mutableStateOf<String?>(null)

        composeTestRule.setContent {
            CarePointTheme {
                val filtered = sampleProducts.filter { p ->
                    val q = query.trim()
                    val matchesCat = selectedCat == null || p.categoryId == selectedCat
                    val matchesQ = q.isBlank() ||
                        p.name.contains(q, ignoreCase = true) ||
                        p.categoryName.contains(q, ignoreCase = true)
                    matchesCat && matchesQ
                }
                HomeScreen(
                    products = filtered,
                    categories = sampleCategories,
                    searchQuery = query,
                    onSearchQueryChange = { query = it },
                    selectedCategoryId = selectedCat,
                    onCategorySelect = { selectedCat = it },
                    onProductClick = {},
                    onAddToCart = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_lazy_list").performScrollToNode(hasText("3 baked"))
        composeTestRule.onNodeWithText("3 baked").assertIsDisplayed()

        // Search by category name
        composeTestRule.onNodeWithTag("home_search_input").performTextInput("Sutures")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_list").performScrollToNode(hasText("1 baked"))
        composeTestRule.onNodeWithText("1 baked").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vicryl Absorbable Suture").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Dispovan 5ml Syringe").assertCountEquals(0)

        // Clear search
        composeTestRule.onNodeWithTag("home_search_clear_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_list").performScrollToNode(hasText("3 baked"))
        composeTestRule.onNodeWithText("3 baked").assertIsDisplayed()
    }
}
