package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.model.AddressEntity
import com.example.model.CartItem
import com.example.model.CategoryEntity
import com.example.model.Order
import com.example.model.OrderItemRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.ui.components.ProductCard
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductListingScreen
import com.example.ui.theme.CarePointTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ImprovementsVerificationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun productListing_searchesCompositionAndBrand_andFiltersInStockOnly() {
        val products = listOf(
            Product(
                id = "p-amox",
                name = "Moxikind-CV 625 Tablet",
                brandName = "Mankind",
                composition = "Amoxycillin (500mg) + Clavulanic Acid (125mg)",
                categoryId = "cat-antibiotics",
                categoryName = "Antibiotics",
                unitPrice = 180.0,
                mrp = 220.0,
                inStock = true,
                stockCount = 25
            ),
            Product(
                id = "p-out",
                name = "Ceftriaxone 1g Vial",
                brandName = "Aristo",
                composition = "Ceftriaxone (1g)",
                categoryId = "cat-antibiotics",
                categoryName = "Antibiotics",
                unitPrice = 65.0,
                mrp = 80.0,
                inStock = false,
                stockCount = 0
            )
        )

        composeTestRule.setContent {
            CarePointTheme {
                ProductListingScreen(
                    categoryId = null,
                    categoryTitle = "All Supplies",
                    products = products,
                    onProductClick = {},
                    onAddToCart = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Showing 2 freshly baked items").assertIsDisplayed()

        // Toggle In Stock Only
        composeTestRule.onNodeWithTag("catalog_in_stock_chip").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Showing 1 freshly baked items").assertIsDisplayed()
        composeTestRule.onNodeWithText("Moxikind-CV 625 Tablet").assertIsDisplayed()

        // Search by composition ("Clavulanic")
        composeTestRule.onNodeWithTag("catalog_search_input").performTextInput("Clavulanic")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Moxikind-CV 625 Tablet").assertIsDisplayed()

        // Clear search and search by brand ("Mankind")
        composeTestRule.onNodeWithTag("catalog_search_clear_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("catalog_search_input").performTextInput("Mankind")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Moxikind-CV 625 Tablet").assertIsDisplayed()
    }

    @Test
    fun productCard_showsInlineStepperWhenInCart_andUpdatesQuantity() {
        val product = Product(
            id = "p-glove",
            name = "Sterile Nitrile Gloves",
            packSize = "Box of 100",
            unitPrice = 500.0,
            inStock = true,
            stockCount = 10
        )
        var qty by mutableIntStateOf(0)

        composeTestRule.setContent {
            CarePointTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ProductCard(
                        product = product,
                        onProductClick = {},
                        onAddToCart = { qty = 1 },
                        cartQuantity = qty,
                        onIncrementCart = { qty += 1 },
                        onDecrementCart = { qty = (qty - 1).coerceAtLeast(0) }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("add_to_cart_p-glove").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, qty)
        composeTestRule.onNodeWithTag("cart_stepper_p-glove", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("1 in Basket").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("cart_inc_p-glove").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(2, qty)
        composeTestRule.onNodeWithText("2 in Basket").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("cart_dec_p-glove").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("cart_dec_p-glove").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, qty)
        composeTestRule.onNodeWithTag("add_to_cart_p-glove").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun categoriesScreen_filtersCategoriesAndResetsEmptyState() {
        val categories = listOf(
            CategoryEntity(categoryId = "c-ortho", name = "Orthopedic Implants", shortDesc = "Titanium plates & screws"),
            CategoryEntity(categoryId = "c-dental", name = "Dental Consumables", shortDesc = "Endo files & composites")
        )

        composeTestRule.setContent {
            CarePointTheme {
                CategoriesScreen(
                    categories = categories,
                    products = emptyList(),
                    onCategoryClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Orthopedic Implants").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dental Consumables").assertIsDisplayed()

        composeTestRule.onNodeWithTag("categories_search_input").performTextInput("Dental")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Dental Consumables").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Orthopedic Implants").assertCountEquals(0)

        composeTestRule.onNodeWithTag("categories_search_clear_button").performClick()
        composeTestRule.onNodeWithTag("categories_search_input").performTextInput("UnknownSpec")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("No matching collections").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reset Search").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Orthopedic Implants").assertIsDisplayed()
    }

    @Test
    fun ordersScreen_rendersLineItems_reorderAndPendingCancelDialog() {
        val pendingOrder = Order(
            id = "CP-IND-101",
            date = "21 Nov 2026",
            items = emptyList(),
            subtotal = 900.0,
            gstAmount = 108.0,
            deliveryFee = 80.0,
            totalAmount = 1088.0,
            clinicName = "Indore Heart Care",
            doctorName = "Dr. Sharma",
            address = "Vijay Nagar, Indore",
            pincode = "452010",
            contactPhone = "9876543210",
            gstin = "",
            paymentMethod = "Cash on Delivery",
            status = OrderStatus.PENDING,
            lineItems = listOf(
                OrderItemRecord(
                    productId = "p1",
                    name = "Vicryl Suture",
                    quantity = 2,
                    unitPrice = 450.0,
                    subtotal = 900.0,
                    packSize = "Box of 12"
                )
            ),
            prescriptionReference = "MP-RX-4421"
        )
        val deliveredOrder = pendingOrder.copy(
            id = "CP-IND-100",
            status = OrderStatus.DELIVERED,
            prescriptionReference = ""
        )

        var reorderedId: String? = null
        var cancelledId: String? = null

        composeTestRule.setContent {
            CarePointTheme {
                OrdersScreen(
                    orders = listOf(pendingOrder, deliveredOrder),
                    onBrowseCatalog = {},
                    onReorder = { reorderedId = it.id },
                    onCancelOrder = { cancelledId = it.id }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Vicryl Suture (Box of 12) × 2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gift / Order Note: MP-RX-4421").assertIsDisplayed()

        // Trigger reorder
        composeTestRule.onNodeWithTag("order_reorder_CP-IND-101").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals("CP-IND-101", reorderedId)

        // Delivered order does not render cancel button
        composeTestRule.onAllNodesWithTag("order_cancel_CP-IND-100").assertCountEquals(0)

        // Pending order cancel opens confirmation dialog
        composeTestRule.onNodeWithTag("order_cancel_CP-IND-101").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("order_cancel_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("order_cancel_confirm_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("CP-IND-101", cancelledId)
    }

    @Test
    fun checkoutScreen_displaysSavedAddressesAndRxReferenceWhenRequired() {
        var address by mutableStateOf("")
        var pincode by mutableStateOf("")
        var rxRef by mutableStateOf("")
        val saved = listOf(
            AddressEntity(
                addressId = "addr_1",
                fullName = "Apollo Clinic",
                phone = "9826012345",
                address = "14 MG Road, South Tukoganj",
                pincode = "452001"
            )
        )

        composeTestRule.setContent {
            CarePointTheme {
                CheckoutScreen(
                    clinicName = "Apollo Clinic",
                    onClinicNameChange = {},
                    doctorName = "Dr. Mehta",
                    onDoctorNameChange = {},
                    address = address,
                    onAddressChange = { address = it },
                    pincode = pincode,
                    onPincodeChange = { pincode = it },
                    phone = "9826012345",
                    onPhoneChange = {},
                    gstin = "",
                    onGstinChange = {},
                    latitude = null,
                    longitude = null,
                    isFetchingLocation = false,
                    locationError = null,
                    onFetchLiveLocation = {},
                    onClearCoordinates = {},
                    errorMessage = null,
                    itemCount = 1,
                    totalAmount = 1200.0,
                    onProceedToPayment = {},
                    savedAddresses = saved,
                    onSelectAddress = {
                        address = it.address
                        pincode = it.pincode
                    },
                    onSaveAddressClick = {},
                    requiresPrescriptionRef = true,
                    prescriptionRef = rxRef,
                    onPrescriptionRefChange = { rxRef = it }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("saved_address_chip_addr_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals("14 MG Road, South Tukoganj", address)
        assertEquals("452001", pincode)

        composeTestRule.onNodeWithTag("checkout_rx_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("checkout_rx_input").performScrollTo().performTextInput("MP-DOC-991")
        composeTestRule.waitForIdle()
        assertEquals("MP-DOC-991", rxRef)
    }

    @Test
    fun productPerItemGstCalculation_handlesCustomAndDefaultRates() {
        val fivePctItem = CartItem(
            product = Product(id = "g1", name = "Insulin Syringe", gstPercent = 5.0),
            quantity = 2,
            unitPriceApplied = 100.0
        )
        val eighteenPctItem = CartItem(
            product = Product(id = "g2", name = "ECG Monitor", gstPercent = 18.0),
            quantity = 1,
            unitPriceApplied = 1000.0
        )
        val defaultTwelvePct = CartItem(
            product = Product(id = "g3", name = "Surgical Gloves"),
            quantity = 1,
            unitPriceApplied = 500.0
        )

        val items = listOf(fivePctItem, eighteenPctItem, defaultTwelvePct)
        val gst = items.sumOf { it.subtotal * (it.product.gstPercent / 100.0) }
        // (200 * 0.05 = 10) + (1000 * 0.18 = 180) + (500 * 0.12 = 60) = 250.0
        assertEquals(250.0, gst, 0.001)
        assertTrue(defaultTwelvePct.product.gstPercent == 12.0)
    }
}
