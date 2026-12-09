package com.example

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import coil.request.ImageRequest
import coil.request.ImageResult
import coil.request.SuccessResult
import com.example.model.CartItem
import com.example.model.CategoryEntity
import com.example.model.Product
import com.example.model.ProductEntity
import com.example.ui.components.CarePointImageLoader
import com.example.ui.components.CategoryChip
import com.example.ui.components.ProductCard
import com.example.ui.components.buildDataUriCacheKey
import com.example.ui.components.decodeBase64ImageToByteArray
import com.example.ui.components.hasValidImagePayload
import com.example.ui.components.resolveAsyncImageModel
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ProductDetailsScreen
import com.example.ui.theme.CarePointTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Base64ImageSupportTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Valid 1x1 transparent PNG Base64 data URI
    private val samplePngDataUri =
        "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII="

    private val sampleJpegDataUri =
        "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQEASABIAAD/2wBDAP//////////////////////////////////////////////////////////////////////////////////////wgALCAABAAEBAREA/8QAFBABAAAAAAAAAAAAAAAAAAAAAP/aAAgBAQABPxA="

    @Test
    fun decodeBase64ImageToByteArray_decodesDataUriAndHandlesInvalidInputs() {
        val decodedPng = decodeBase64ImageToByteArray(samplePngDataUri)
        assertNotNull(decodedPng)
        assertTrue(decodedPng!!.isNotEmpty())
        // PNG magic bytes: 89 50 4E 47
        assertEquals(0x89.toByte(), decodedPng[0])
        assertEquals(0x50.toByte(), decodedPng[1])
        assertEquals(0x4E.toByte(), decodedPng[2])
        assertEquals(0x47.toByte(), decodedPng[3])

        val decodedJpeg = decodeBase64ImageToByteArray(sampleJpegDataUri)
        assertNotNull(decodedJpeg)
        // JPEG SOI marker: FF D8
        assertEquals(0xFF.toByte(), decodedJpeg!![0])
        assertEquals(0xD8.toByte(), decodedJpeg[1])

        assertNull(decodeBase64ImageToByteArray(""))
        assertNull(decodeBase64ImageToByteArray("https://example.com/photo.jpg"))
        assertNull(decodeBase64ImageToByteArray("data:image/jpeg;base64,"))
        assertNull(decodeBase64ImageToByteArray("data:image/jpeg;base64,a"))
        assertNull(decodeBase64ImageToByteArray("data:image/jpeg;base64,==="))
    }

    @Test
    fun hasValidImagePayload_andCacheKey_areFastAndDeterministic() {
        assertTrue(hasValidImagePayload(samplePngDataUri))
        assertTrue(hasValidImagePayload("https://cdn.example.com/item.jpg"))
        assertFalse(hasValidImagePayload(""))
        assertFalse(hasValidImagePayload("   "))
        assertFalse(hasValidImagePayload("data:image/jpeg;base64,"))

        val key1 = buildDataUriCacheKey(samplePngDataUri)
        val key2 = buildDataUriCacheKey(samplePngDataUri)
        val key3 = buildDataUriCacheKey(sampleJpegDataUri)
        assertEquals(key1, key2)
        assertNotEquals(key1, key3)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val loader1 = CarePointImageLoader.get(context)
        val loader2 = CarePointImageLoader.get(context)
        assertSame(loader1, loader2)

        val request = ImageRequest.Builder(context)
            .data(samplePngDataUri)
            .size(64, 64)
            .allowHardware(false)
            .build()
        var execResult: ImageResult? = null
        val thread = Thread {
            execResult = runBlocking { loader1.execute(request) }
        }
        thread.start()
        val deadline = System.currentTimeMillis() + 10_000L
        while (thread.isAlive && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertTrue(execResult is SuccessResult)
    }

    @Test
    fun resolveAsyncImageModel_returnsByteArrayForDataUriAndStringForHttpUrl() {
        val resolvedDataUri = resolveAsyncImageModel(samplePngDataUri)
        assertTrue(resolvedDataUri is ByteArray)
        assertArrayEquals(decodeBase64ImageToByteArray(samplePngDataUri), resolvedDataUri as ByteArray)

        val httpsUrl = "  https://cdn.example.com/gloves.jpg  "
        assertEquals("https://cdn.example.com/gloves.jpg", resolveAsyncImageModel(httpsUrl))
        assertNull(resolveAsyncImageModel("   "))
    }

    @Test
    fun productAndCategoryEntities_preserveImageUrlAndImageUrls() {
        val entity = ProductEntity(
            productId = "p1",
            name = "Surgical Gloves",
            imageUrl = sampleJpegDataUri,
            imageUrls = listOf(sampleJpegDataUri, samplePngDataUri)
        )
        assertEquals(sampleJpegDataUri, entity.imageUrl)
        assertEquals(2, entity.imageUrls.size)

        val category = CategoryEntity(
            categoryId = "cat1",
            name = "Gloves",
            imageUrl = samplePngDataUri
        )
        assertEquals(samplePngDataUri, category.imageUrl)

        val productFromUrlsOnly = Product(
            id = "p2",
            name = "Scalpel Blade",
            imageUrl = "",
            imageUrls = listOf(samplePngDataUri, sampleJpegDataUri)
        )
        assertEquals(samplePngDataUri, productFromUrlsOnly.primaryImageUrl)
        assertEquals(listOf(samplePngDataUri, sampleJpegDataUri), productFromUrlsOnly.allImageUrls)
    }

    @Test
    fun productCardAndDetails_renderWithBase64ImageUrls() {
        val product = Product(
            id = "prod_img",
            name = "EO Sterile Dressing Kit",
            categoryId = "cat_kit",
            categoryName = "Surgical Kits",
            sku = "CP-KIT-09",
            packSize = "Box of 10",
            unitPrice = 320.0,
            mrp = 400.0,
            inStock = true,
            stockCount = 25,
            imageUrl = samplePngDataUri,
            imageUrls = listOf(samplePngDataUri, sampleJpegDataUri)
        )

        composeTestRule.setContent {
            CarePointTheme {
                ProductCard(
                    product = product,
                    onProductClick = {},
                    onAddToCart = {}
                )
            }
        }

        composeTestRule.onNodeWithText("EO Sterile Dressing Kit").assertIsDisplayed()
    }

    @Test
    fun productDetailsScreen_rendersMultiImagePagerIndicator_forImageUrls() {
        val product = Product(
            id = "prod_gallery",
            name = "Micro Surgical Forceps",
            categoryId = "cat_inst",
            categoryName = "Instruments",
            sku = "CP-INS-12",
            packSize = "Single Unit",
            unitPrice = 850.0,
            mrp = 1000.0,
            inStock = true,
            stockCount = 12,
            imageUrl = "",
            imageUrls = listOf(samplePngDataUri, sampleJpegDataUri)
        )

        composeTestRule.setContent {
            CarePointTheme {
                ProductDetailsScreen(
                    product = product,
                    onAddToCart = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("1 / 2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Micro Surgical Forceps").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun categoriesAndCartScreens_renderWithBase64Images() {
        val category = CategoryEntity(
            categoryId = "cat_sutures",
            name = "Sutures",
            imageUrl = samplePngDataUri,
            isActive = true,
            shortDesc = "Absorbable & non-absorbable sutures"
        )
        val product = Product(
            id = "prod_suture",
            name = "Vicryl Suture 3-0",
            categoryId = "cat_sutures",
            categoryName = "Sutures",
            sku = "CP-SUT-30",
            packSize = "Box of 12",
            unitPrice = 1200.0,
            mrp = 1400.0,
            inStock = true,
            stockCount = 40,
            imageUrls = listOf(samplePngDataUri)
        )

        composeTestRule.setContent {
            CarePointTheme {
                androidx.compose.foundation.layout.Column {
                    CategoryChip(
                        label = category.name,
                        isSelected = true,
                        onClick = {},
                        imageUrl = category.imageUrl
                    )
                    CategoriesScreen(
                        categories = listOf(category),
                        products = listOf(product),
                        onCategoryClick = {},
                        modifier = androidx.compose.ui.Modifier.weight(1f)
                    )
                    CartScreen(
                        cartItems = listOf(CartItem(product = product, quantity = 1, unitPriceApplied = 1200.0)),
                        subtotal = 1200.0,
                        gstAmount = 144.0,
                        deliveryFee = 0.0,
                        total = 1344.0,
                        onUpdateQuantity = { _, _ -> },
                        onRemoveItem = {},
                        onClearCart = {},
                        onProceedToCheckout = {},
                        onBrowseCatalog = {},
                        modifier = androidx.compose.ui.Modifier.weight(1f)
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("cart_lazy_list").performScrollToNode(hasText("Vicryl Suture 3-0"))
        composeTestRule.onNodeWithText("Vicryl Suture 3-0").assertIsDisplayed()
        composeTestRule.onAllNodesWithContentDescription("Sutures").assertCountEquals(2)
        composeTestRule.onAllNodesWithTag("product_hero_image_zoom_trigger").assertCountEquals(0)
    }

    @Test
    fun productDetailsScreen_supportsZoomInAndZoomOut_onItemImagesOnly() {
        val product = Product(
            id = "prod_zoom",
            name = "Surgical Retractor",
            categoryId = "cat_inst",
            categoryName = "Instruments",
            sku = "CP-RET-01",
            packSize = "Single Unit",
            unitPrice = 1500.0,
            mrp = 1800.0,
            inStock = true,
            stockCount = 8,
            imageUrls = listOf(samplePngDataUri, sampleJpegDataUri)
        )

        composeTestRule.setContent {
            CarePointTheme {
                ProductDetailsScreen(
                    product = product,
                    onAddToCart = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithTag("product_hero_image_zoom_trigger").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("zoom_dialog_container").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.0x").assertIsDisplayed()
        composeTestRule.onNodeWithTag("zoom_out_button").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("zoom_in_button").assertIsEnabled()

        composeTestRule.onNodeWithTag("zoom_in_button").performClick()
        composeTestRule.onNodeWithText("1.5x").assertIsDisplayed()
        composeTestRule.onNodeWithTag("zoom_out_button").assertIsEnabled()

        composeTestRule.onNodeWithTag("zoom_in_button").performClick()
        composeTestRule.onNodeWithText("2.0x").assertIsDisplayed()

        composeTestRule.onNodeWithTag("zoom_out_button").performClick()
        composeTestRule.onNodeWithText("1.5x").assertIsDisplayed()

        composeTestRule.onNodeWithTag("zoom_reset_button").performClick()
        composeTestRule.onNodeWithText("1.0x").assertIsDisplayed()
        composeTestRule.onNodeWithTag("zoom_out_button").assertIsNotEnabled()

        composeTestRule.onNodeWithTag("zoom_close_button").performClick()
        composeTestRule.onAllNodesWithTag("zoom_dialog_container").assertCountEquals(0)
    }
}
