package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.model.CartItem
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.ui.components.ProductCard
import com.example.ui.components.QuantitySelector
import com.example.ui.screens.CartScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailsScreen
import com.example.ui.theme.CarePointTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CarePointBugFixTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun sampleProduct(inStock: Boolean, stockCount: Int) = Product(
        id = "prod_1",
        name = "Sterile Surgical Gloves",
        categoryId = "cat_gloves",
        categoryName = "Gloves",
        sku = "CP-GLV-01",
        description = "Latex free surgical gloves",
        packSize = "Box of 50",
        unitPrice = 450.0,
        mrp = 600.0,
        isSterile = true,
        sterilizationMethod = "EO Sterile",
        certification = "ISO 13485",
        inStock = inStock,
        stockCount = stockCount
    )

    private fun sampleOrder() = Order(
        id = "CP-IND-999111",
        date = "17 Nov 2026, 03:45 PM",
        items = emptyList(),
        subtotal = 1000.0,
        gstAmount = 120.0,
        deliveryFee = 0.0,
        totalAmount = 1120.0,
        clinicName = "Apollo Care Clinic",
        doctorName = "Dr. Sharma",
        address = "Vijay Nagar Square, Indore, MP",
        pincode = "452010",
        contactPhone = "9876543210",
        gstin = "",
        paymentMethod = "Cash on Delivery",
        status = OrderStatus.PENDING,
        itemsSummary = "Sterile Surgical Gloves (x2)"
    )

    @Test
    fun productCard_disablesAddToCart_whenOutOfStock() {
        val outOfStockProduct = sampleProduct(inStock = false, stockCount = 0)
        composeTestRule.setContent {
            CarePointTheme {
                ProductCard(
                    product = outOfStockProduct,
                    onProductClick = {},
                    onAddToCart = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("add_to_cart_prod_1").assertIsNotEnabled()
    }

    @Test
    fun productDetails_disablesAddToCart_whenOutOfStock() {
        val outOfStockProduct = sampleProduct(inStock = false, stockCount = 0)
        composeTestRule.setContent {
            CarePointTheme {
                ProductDetailsScreen(
                    product = outOfStockProduct,
                    onAddToCart = { _, _ -> }
                )
            }
        }
        composeTestRule.onNodeWithTag("details_add_to_cart_button").assertIsNotEnabled()
    }

    @Test
    fun quantitySelector_respectsMaxQuantity() {
        var qty by mutableIntStateOf(2)
        composeTestRule.setContent {
            CarePointTheme {
                QuantitySelector(
                    quantity = qty,
                    onQuantityChange = { qty = it },
                    minQuantity = 1,
                    maxQuantity = 3
                )
            }
        }

        composeTestRule.onNodeWithTag("quantity_increment_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(3, qty)

        composeTestRule.onNodeWithTag("quantity_increment_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(3, qty)
    }

    @Test
    fun cartScreen_blocksCheckout_whenItemExceedsStock_andEnablesWhenFixed() {
        val lowStockProduct = sampleProduct(inStock = true, stockCount = 2)
        var currentCart by mutableStateOf(
            listOf(CartItem(product = lowStockProduct, quantity = 5, unitPriceApplied = 450.0))
        )

        composeTestRule.setContent {
            CarePointTheme {
                CartScreen(
                    cartItems = currentCart,
                    subtotal = 2250.0,
                    gstAmount = 270.0,
                    deliveryFee = 0.0,
                    total = 2520.0,
                    onUpdateQuantity = { _, _ -> },
                    onRemoveItem = {},
                    onClearCart = {},
                    onProceedToCheckout = {},
                    onBrowseCatalog = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("cart_lazy_list")
            .performScrollToNode(hasText("Only 2 boxes available in today's batch. Reduce quantity to proceed."))
        composeTestRule.onNodeWithText("Only 2 boxes available in today's batch. Reduce quantity to proceed.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cart_proceed_checkout_button").assertIsNotEnabled()

        currentCart = listOf(CartItem(product = lowStockProduct, quantity = 2, unitPriceApplied = 450.0))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cart_proceed_checkout_button").assertIsEnabled()
    }

    @Test
    fun ordersScreen_formatsIndoreAddressWithoutDuplication() {
        val order = sampleOrder()
        composeTestRule.setContent {
            CarePointTheme {
                OrdersScreen(orders = listOf(order), onBrowseCatalog = {})
            }
        }
        composeTestRule.onNodeWithText("Vijay Nagar Square, Indore, MP - 452010").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sterile Surgical Gloves (x2)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Order Total").assertIsDisplayed()
    }

    @Test
    fun orderConfirmationScreen_formatsIndoreAddressWithoutDuplication() {
        val order = sampleOrder()
        composeTestRule.setContent {
            CarePointTheme {
                OrderConfirmationScreen(
                    order = order,
                    onViewOrders = {},
                    onContinueShopping = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Vijay Nagar Square, Indore, MP - 452010").assertIsDisplayed()
    }
}
