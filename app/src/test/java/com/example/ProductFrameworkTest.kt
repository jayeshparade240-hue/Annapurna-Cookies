package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.model.BulkTier
import com.example.model.Product
import com.example.model.ProductCoupon
import com.example.model.ProductFaq
import com.example.model.ProductOffer
import com.example.model.ProductReview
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
class ProductFrameworkTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun productDetailsFramework_hidesOptionalSections_whenFirestoreFieldsAreBlank() {
        val minimalProduct = Product(
            id = "prod_min",
            name = "Sterile Gauze Swabs",
            categoryId = "cat_dressings",
            categoryName = "Dressings",
            sku = "CP-GAU-01",
            packSize = "Pack of 100",
            unitPrice = 200.0,
            mrp = 250.0,
            inStock = true,
            stockCount = 20
        )

        composeTestRule.setContent {
            CarePointTheme {
                ProductDetailsScreen(
                    product = minimalProduct,
                    onAddToCart = { _, _ -> }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Sterile Gauze Swabs").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Fresh Baked Guarantee").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Cash on Delivery available").performScrollTo().assertIsDisplayed()

        // Ensure zero dummy data appears when optional Firestore fields are unset
        composeTestRule.onAllNodesWithText("Additional Bakery Offers").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Available Bakery Coupons").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("details_call_support_button").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("cookie lovers ordered recently", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Best before", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Crafted by", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("details_see_all_offers").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_uses_benefits").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_how_to_use").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_dosage_info").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_side_effects").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_safety_info").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_storage_instructions").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_customer_reviews").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_customer_faqs").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_alternative_products").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("section_similar_products").assertCountEquals(0)
    }

    @Test
    fun productDetailsFramework_rendersRealProductFields_accordions_andRelatedProducts() {
        val fullProduct = Product(
            id = "prod_full",
            name = "Surgical Examination Gloves",
            categoryId = "cat_gloves",
            categoryName = "Gloves",
            sku = "CP-GLV-99",
            overview = "Clinical-grade sterile examination gloves for dental and surgical procedures.",
            description = "Powder-free sterile surgical examination gloves packaged for operatory use.",
            packSize = "Box of 50 pairs",
            strength = "0.14mm Cuff Thickness",
            unitPrice = 500.0,
            mrp = 625.0,
            bulkTiers = listOf(
                BulkTier(1, 9, 500.0, 0),
                BulkTier(10, 49, 450.0, 10)
            ),
            isSterile = true,
            sterilizationMethod = "Gamma Irradiated",
            certification = "ISO 13485",
            inStock = true,
            stockCount = 40,
            isPrescriptionRequired = false,
            composition = "Natural Rubber Latex (Powder-Free)",
            brandName = "MedGuard Pro",
            manufacturer = "MedGuard Surgical Labs",
            usesAndBenefits = "Provides tactile sensitivity and sterile barrier protection during surgeries.",
            howToUse = "Inspect sterile pouch seal before donning on clean dry hands.",
            dosageInfo = "Single-use per patient procedure.",
            sideEffects = "May cause sensitivity in individuals allergic to natural rubber latex.",
            safetyInfo = "Do not reuse. Discard if pouch is punctured.",
            storageInstructions = "Store in a cool, dry place away from direct sunlight.",
            recentBuyCount = 24,
            expiryDate = "Dec 2028",
            returnPolicy = "Instant replacement for damaged sterile seals.",
            deliveryEta = "Same-day dispatch across Indore",
            estimatedDeliveryDate = "Tomorrow by 4:00 PM",
            writtenBy = "Dr. A. Mehta, MDS",
            reviewedBy = "QA Clinical Desk",
            lastUpdated = "18 Nov 2026",
            supportPhone = "+917310000000",
            rating = 4.7,
            ratingCount = 36,
            offers = listOf(
                ProductOffer(
                    title = "Clinic Bulk Pack Rebate",
                    subtitle = "10% instant unit discount on 10+ boxes",
                    promoCode = "BULK10"
                ),
                ProductOffer(
                    title = "First Clinic Supply Benefit",
                    subtitle = "Zero dispatch handling on qualifying orders",
                    promoCode = "CLINIC0"
                ),
                ProductOffer(
                    title = "Monthly Reorder Bonus",
                    subtitle = "Priority sterile batch allocation",
                    promoCode = "REORDER3"
                )
            ),
            coupons = listOf(
                ProductCoupon(
                    code = "CARE50",
                    title = "₹50 Off Clinical Orders",
                    description = "Valid on orders above ₹1000"
                )
            ),
            reviews = listOf(
                ProductReview(
                    reviewerName = "Apex Dental Clinic",
                    rating = 5.0,
                    comment = "Consistent tear resistance and sterile packaging.",
                    date = "12 Nov 2026"
                )
            ),
            faqs = listOf(
                ProductFaq(
                    question = "Are these gloves powder-free?",
                    answer = "Yes, each pair is chlorinated powder-free."
                )
            )
        )

        val alternativeProduct = Product(
            id = "prod_alt",
            name = "OrthoSterile Latex Gloves",
            categoryId = "cat_other",
            categoryName = "Surgical",
            composition = "Natural Rubber Latex (Powder-Free)",
            packSize = "Box of 50 pairs",
            unitPrice = 480.0,
            mrp = 600.0,
            inStock = true,
            stockCount = 18
        )
        val similarProduct = Product(
            id = "prod_sim",
            name = "Nitrile Sterile Gloves",
            categoryId = "cat_gloves",
            categoryName = "Gloves",
            packSize = "Box of 50 pairs",
            unitPrice = 540.0,
            mrp = 650.0,
            inStock = true,
            stockCount = 22
        )
        val recommendedProduct = Product(
            id = "prod_rec",
            name = "Chlorhexidine Hand Rub",
            categoryId = "cat_antiseptic",
            categoryName = "Antiseptics",
            packSize = "500 ml Bottle",
            unitPrice = 240.0,
            mrp = 300.0,
            inStock = true,
            stockCount = 30
        )

        var buyNowQty = 0
        var addedProductId = ""
        var clickedRelatedId = ""

        composeTestRule.setContent {
            CarePointTheme {
                ProductDetailsScreen(
                    product = fullProduct,
                    deliveryLocation = "Vijay Nagar, Indore, 452010",
                    allProducts = listOf(fullProduct, alternativeProduct, similarProduct, recommendedProduct),
                    onProductClick = { clickedRelatedId = it.id },
                    onAddToCart = { prod, _ -> addedProductId = prod.id },
                    onBuyNow = { _, qty -> buyNowQty = qty }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("24 cookie lovers ordered recently").assertIsDisplayed()
        composeTestRule.onNodeWithText("Collection: MedGuard Pro").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Baked by MedGuard Surgical Labs").performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Natural Rubber Latex (Powder-Free)").onFirst().performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("0.14mm Cuff Thickness").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_composition").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Vijay Nagar, Indore, 452010").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Estimated delivery: Tomorrow by 4:00 PM").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Additional Bakery Offers").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Code: CARE50").performScrollTo().assertIsDisplayed()

        // Expand 3rd offer via "See all offers (3)"
        composeTestRule.onAllNodesWithText("Monthly Reorder Bonus").assertCountEquals(0)
        composeTestRule.onNodeWithTag("details_see_all_offers").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Monthly Reorder Bonus").performScrollTo().assertIsDisplayed()

        // Expandable accordions & attribution
        composeTestRule.onNodeWithText("Crafted by Dr. A. Mehta, MDS").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Approved by QA Clinical Desk").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_uses_benefits_header").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Provides tactile sensitivity and sterile barrier protection during surgeries.").performScrollTo().assertIsDisplayed()

        // Customer Reviews & FAQs
        composeTestRule.onNodeWithText("Apex Dental Clinic").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Are these gloves powder-free?").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Yes, each pair is chlorinated powder-free.").performScrollTo().assertIsDisplayed()

        // Alternative, Similar, and Recommended sections
        composeTestRule.onNodeWithTag("section_alternative_products").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_similar_products").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_recommended_products").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_alternative_products").performScrollTo()
        composeTestRule.onNodeWithTag("related_product_prod_alt").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals("prod_alt", clickedRelatedId)

        composeTestRule.onAllNodesWithText("Best before Dec 2028").onFirst().performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("details_call_support_button").performScrollTo().assertIsDisplayed()

        // Tap "Get for ₹450 / box" tier row to update quantity to 10, test Add to Cart & Buy Now
        composeTestRule.onNodeWithText("Get for ₹450 / box").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("details_add_to_cart_button").performClick()
        assertEquals("prod_full", addedProductId)
        composeTestRule.onNodeWithTag("details_buy_now_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(10, buyNowQty)
    }

    @Test
    fun productDetailsFramework_supportsQuantitySelector_andDynamicProductSwitching() {
        val productA = Product(
            id = "prod_a",
            name = "Amoxicillin 500mg Strip",
            categoryId = "cat_pharma",
            categoryName = "Antibiotics",
            sku = "CP-AMX-500",
            strength = "500mg",
            packSize = "Strip of 10",
            unitPrice = 100.0,
            mrp = 120.0,
            inStock = true,
            stockCount = 15,
            usesAndBenefits = "Bacterial infection management."
        )
        val productB = Product(
            id = "prod_b",
            name = "Digital Thermometer",
            categoryId = "cat_diag",
            categoryName = "Diagnostics",
            sku = "CP-THM-01",
            packSize = "Single Unit",
            unitPrice = 300.0,
            mrp = 350.0,
            inStock = true,
            stockCount = 10
        )

        var activeProduct by androidx.compose.runtime.mutableStateOf(productA)
        var capturedQty = 0

        composeTestRule.setContent {
            CarePointTheme {
                ProductDetailsScreen(
                    product = activeProduct,
                    onAddToCart = { _, qty -> capturedQty = qty }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Amoxicillin 500mg Strip").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_uses_benefits").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("quantity_increment_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("₹200").assertIsDisplayed()

        composeTestRule.onNodeWithTag("quantity_decrement_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Total (1 box)").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("₹100").assertCountEquals(2)

        composeTestRule.onNodeWithTag("quantity_increment_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("details_add_to_cart_button").performClick()
        assertEquals(2, capturedQty)

        // Dynamically switch to product B (which has no usesAndBenefits or strength)
        composeTestRule.runOnIdle {
            activeProduct = productB
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Digital Thermometer").performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithTag("section_uses_benefits").assertCountEquals(0)
        // Quantity resets to 1 for the new product
        composeTestRule.onNodeWithText("Total (1 box)").assertIsDisplayed()
    }
}
